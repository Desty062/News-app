package com.java.zhengzhexin.ui.detail;

import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.VideoView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.java.zhengzhexin.R;
import com.java.zhengzhexin.data.local.NewsEntity;
import com.java.zhengzhexin.data.repository.NewsRepository;
import com.java.zhengzhexin.ui.newslist.NewsViewModel;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class NewsDetailActivity extends AppCompatActivity {

    private VideoView videoView;
    private TextView titleView;
    private TextView sourceView;
    private TextView timeView;
    private TextView contentView;
    private TextView summaryView;
    private ImageView imageView;
    private TextView summaryLabel;

    private NewsViewModel viewModel;
    // 添加状态跟踪
    private final Map<String, Boolean> summaryGeneratingMap = new ConcurrentHashMap<>();

    private ImageButton favoriteButton;
    private boolean isFavorite;
    // 控制视频播放
    private LinearLayout controlsContainer;
    private ImageButton btnPlayPause;
    private ImageButton btnReplay;
    private TextView tvTime;
    private Handler progressHandler = new Handler();
    private Runnable progressRunnable;
    private boolean wasPlaying = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_news_detail);

        // 初始化视图
        titleView = findViewById(R.id.news_title);
        sourceView = findViewById(R.id.news_source);
        timeView = findViewById(R.id.news_time);
        contentView = findViewById(R.id.news_content);
        summaryView = findViewById(R.id.news_summary);
        videoView = findViewById(R.id.news_video);
        favoriteButton = findViewById(R.id.favorite_button);
        summaryLabel = findViewById(R.id.summary_label);
        imageView = findViewById(R.id.news_image);
        // 初始化视频控制视图
        controlsContainer = findViewById(R.id.controls_container);
        btnPlayPause = findViewById(R.id.btn_play_pause);
        btnReplay = findViewById(R.id.btn_replay);
        tvTime = findViewById(R.id.tv_time);

        // 获取传递的新闻ID
        String newsId = getIntent().getStringExtra("news_id");

        // 初始化ViewModel
        viewModel = new ViewModelProvider(this).get(NewsViewModel.class);

        // 观察新闻数据变化
        viewModel.getNewsById(newsId).observe(this, news -> {
            if (news != null) {
                updateUI(news);
                isFavorite = news.isFavorite();
                updateFavoriteIcon();
            }
        });

        favoriteButton.setOnClickListener(v -> {
            viewModel.toggleFavorite(newsId);
            isFavorite = !isFavorite;
            updateFavoriteIcon();
        });
    }

    private void updateFavoriteIcon() {
        if (isFavorite) {
            favoriteButton.setImageResource(R.drawable.ic_favorite);
            favoriteButton.setColorFilter(Color.RED);
        } else {
            favoriteButton.setImageResource(R.drawable.ic_favorite_border);
            favoriteButton.setColorFilter(Color.GRAY);
        }
    }

    private void updateUI(NewsEntity news) {
        titleView.setText(news.getTitle());
        contentView.setText(news.getContent());
        sourceView.setText(news.getPublisher());
        timeView.setText(formatTime(news.getPublishTime()));
        setupVideoPlayer(news.getVideo());
        setupImage(news.getImage());

        // 显示摘要或生成摘要
        if (news.getAiSummary() != null && !news.getAiSummary().isEmpty()) {
            summaryLabel.setVisibility(View.VISIBLE);
            summaryView.setText(news.getAiSummary());
        } else {
            summaryLabel.setVisibility(View.GONE);
            generateSummary(news);
        }
    }
    private void setupImage(String imageUrl) {
        if (imageUrl != null && !imageUrl.isEmpty() && !"[]".equals(imageUrl)) {
            try {
                // 使用Glide加载图片
                Glide.with(this)
                        .load(imageUrl)
                        .placeholder(R.drawable.placeholder_image) // 占位图
                        .error(R.drawable.error_image) // 错误图
                        .into(imageView);
                imageView.setVisibility(View.VISIBLE);
            } catch (Exception e) {
                imageView.setVisibility(View.GONE);
            }
        } else {
            imageView.setVisibility(View.GONE);
        }
    }

    private void generateSummary(NewsEntity news) {
        String newsId = news.getNewsID();
        // 防止重复生成
        if (summaryGeneratingMap.containsKey(newsId)) {
            return;
        }
        // 如果摘要已存在（可能在生成过程中其他线程设置了）
        if (news.getAiSummary() != null && !news.getAiSummary().isEmpty()) {
            return;
        }
        summaryGeneratingMap.put(newsId, true);
        // 使用线程池执行网络请求
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            try {
                // 1. 创建GLM API请求
                String apiKey = "5321bee832014e099e0d8a184da03125.5hWo77sf9Xk332ah"; // API密钥
                String apiUrl = "https://open.bigmodel.cn/api/paas/v4/chat/completions";

                // 2. 构建请求体
                JSONObject requestBody = new JSONObject();
                requestBody.put("model", "glm-4-plus"); // 使用GLM-4模型

                JSONArray messages = new JSONArray();
                JSONObject systemMessage = new JSONObject();
                systemMessage.put("role", "system");
                systemMessage.put("content", "你是一位新闻摘要专家，请为以下新闻生成一段简洁的摘要，不超过100字");
                messages.put(systemMessage);

                JSONObject userMessage = new JSONObject();
                userMessage.put("role", "user");
                userMessage.put("content", "新闻标题：" + news.getTitle() + "\n新闻内容：" + news.getContent());
                messages.put(userMessage);

                requestBody.put("messages", messages);

                // 3. 发送请求
                OkHttpClient client = new OkHttpClient();
                MediaType JSON = MediaType.parse("application/json; charset=utf-8");
                RequestBody body = RequestBody.create(JSON, requestBody.toString());

                Request request = new Request.Builder()
                        .url(apiUrl)
                        .addHeader("Authorization", "Bearer " + apiKey)
                        .post(body)
                        .build();

                // 4. 处理响应
                Response response = client.newCall(request).execute();
                if (response.isSuccessful()) {
                    JSONObject jsonResponse = new JSONObject(response.body().string());
                    String summary = jsonResponse.getJSONArray("choices")
                            .getJSONObject(0)
                            .getJSONObject("message")
                            .getString("content");

                    // 5. 更新UI和数据库
                    runOnUiThread(() -> {
                        summaryLabel.setVisibility(View.VISIBLE); // 显示标签
                        summaryView.setText(summary);
                        NewsRepository repository = new NewsRepository(getApplication());
                        repository.updateSummary(news.getNewsID(), summary);
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
                // 生成默认摘要
                String content = news.getContent();
                String defaultSummary = "【AI摘要】\n" +
                        (content.length() > 100 ? content.substring(0, 100) + "..." : content);
                runOnUiThread(() -> {
                    summaryLabel.setVisibility(View.VISIBLE); // 显示标签
                    summaryView.setText(defaultSummary);
                });
            } finally {
                // 清除生成状态
                summaryGeneratingMap.remove(newsId);
            }
        });
    }

    private void setupVideoPlayer(String videoUrl) {

        if (videoUrl != null && !videoUrl.isEmpty() && !"[]".equals(videoUrl)) {
            try {
            // 确保容器可见
                findViewById(R.id.video_container).setVisibility(View.VISIBLE);

            // 设置视频源
                videoView.setVideoURI(Uri.parse(videoUrl));

            // 设置错误监听
                videoView.setOnErrorListener((mp, what, extra) -> {
                    Log.e("VideoPlayer", "Error code: " + what + ", extra: " + extra);
                    findViewById(R.id.video_container).setVisibility(View.GONE);
                    return true;
                });

            // 准备完成监听
                videoView.setOnPreparedListener(mp -> {
                // 设置循环播放
                    mp.setLooping(true);

                // 开始播放
                    videoView.start();

                // 更新控制按钮状态
                    updatePlayButton(false);

                // 设置时间显示
                    updateTimeDisplay();

                // 显示控制条
                    controlsContainer.setVisibility(View.VISIBLE);

                // 设置进度更新
                    setupProgressTracking();
                });

            // 视频点击监听（显示/隐藏控制条）
                videoView.setOnClickListener(v -> {
                    if (controlsContainer.getVisibility() == View.VISIBLE) {
                        controlsContainer.setVisibility(View.GONE);
                    } else {
                        controlsContainer.setVisibility(View.VISIBLE);

                    // 5秒后自动隐藏控制条
                        new Handler().postDelayed(() -> {
                            if (videoView.isPlaying()) {
                                controlsContainer.setVisibility(View.GONE);
                            }
                        }, 5000);
                    }
                });

            // 播放/暂停按钮点击
                btnPlayPause.setOnClickListener(v -> togglePlayPause());

            // 重播按钮点击
                btnReplay.setOnClickListener(v -> replayVideo());

            } catch (Exception e) {
                Log.e("VideoPlayer", "Playback failed", e);
                findViewById(R.id.video_container).setVisibility(View.GONE);
            }
        }
        else {
            findViewById(R.id.video_container).setVisibility(View.GONE);
        }
    }

    private void setupProgressTracking() {
        progressRunnable = new Runnable() {
            @Override
            public void run() {
                if (videoView.isPlaying()) {
                    // 直接调用updateTimeDisplay更新显示
                    updateTimeDisplay();

                    // 每秒钟更新一次
                    progressHandler.postDelayed(this, 1000);
                }
            }
        };
        progressHandler.post(progressRunnable);
    }

    private String formatTime(int millis) {
        int seconds = millis / 1000;
        int minutes = seconds / 60;
        seconds = seconds % 60;
        return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
    }

    private void togglePlayPause() {
        if (videoView.isPlaying()) {
            videoView.pause();
            updatePlayButton(true);
        } else {
            videoView.start();
            updatePlayButton(false);
            setupProgressTracking();
        }
    }

    private void updatePlayButton(boolean isPaused) {
        btnPlayPause.setImageResource(isPaused ?
                R.drawable.ic_play : R.drawable.ic_pause);
    }

    private void replayVideo() {
        videoView.seekTo(0);
        if (!videoView.isPlaying()) {
            videoView.start();
            updatePlayButton(false);
        }
        setupProgressTracking();
    }

    private String formatTime(String time) {
        try {
            // 转换时间格式：从"yyyy-MM-dd HH:mm:ss"到更友好的格式
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA);
            Date date = inputFormat.parse(time);

            SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy年MM月dd日 HH:mm", Locale.CHINA);
            return outputFormat.format(date);
        } catch (Exception e) {
            return time; // 解析失败时返回原始字符串
        }
    }

    private void updateTimeDisplay() {
        if (videoView != null && tvTime != null) {
            int current = videoView.getCurrentPosition();
            int total = videoView.getDuration();

            // 使用现有的formatTime方法格式化时间
            String currentTime = formatTime(current);
            String totalTime = formatTime(total);

            // 更新UI显示
            tvTime.setText(currentTime + " / " + totalTime);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();

        // 记录暂停前的播放状态
        wasPlaying = videoView.isPlaying();

        // 暂停播放并更新UI
        if (videoView.isPlaying()) {
            videoView.pause();
            updatePlayButton(true); // 更新按钮为播放状态
        }

        // 移除进度更新回调
        if (progressHandler != null && progressRunnable != null) {
            progressHandler.removeCallbacks(progressRunnable);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 清理Handler防止内存泄漏
        if (progressHandler != null) {
            progressHandler.removeCallbacksAndMessages(null);
        }
        videoView.stopPlayback();
    }

    @Override
    protected void onResume() {
        super.onResume();

        // 确保视频容器可见且视频准备就绪
        if (findViewById(R.id.video_container).getVisibility() == View.VISIBLE) {
            // 如果之前是播放状态，恢复播放
            if (wasPlaying) {
                videoView.start();
                updatePlayButton(false); // 更新按钮为暂停状态

                // 重新启动进度更新
                if (progressHandler != null) {
                    setupProgressTracking();
                }
            }

            // 控制条在恢复时隐藏（5秒后自动隐藏）
            controlsContainer.setVisibility(View.GONE);

            // 设置5秒后自动隐藏控制条（如果正在播放）
            if (videoView.isPlaying()) {
                new Handler().postDelayed(() -> {
                    if (videoView.isPlaying()) {
                        controlsContainer.setVisibility(View.GONE);
                    }
                }, 5000);
            }
        }
    }
}