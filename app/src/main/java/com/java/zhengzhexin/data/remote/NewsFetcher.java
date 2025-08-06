package com.java.zhengzhexin.data.remote;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;

import com.java.zhengzhexin.data.repository.NewsRepository;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class NewsFetcher {
    private static final String TAG = "NewsFetcher";
    private static final String BASE_URL = "https://api2.newsminer.net/";
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    private final NewsApiService apiService;
    private final NewsRepository newsRepository;
    public NewsFetcher(Application application, NewsRepository newsRepository) {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService = retrofit.create(NewsApiService.class);
        this.newsRepository = newsRepository; // 外部传入
    }

    /**
     * 获取新闻列表
     *
     * @param pageSize 每页新闻数量
     * @param page 页码
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @param keywords 关键词（可选）
     * @param category 新闻类别（可选）
     * @param callback 结果回调
     */
    public void fetchNews(String pageSize, String page, String startDate, String endDate,
                          String keywords, String category, NewsCallback callback) {

        // 替换所有 null 值为空字符串
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA);

        String safePageSize = (pageSize == null || pageSize.isEmpty()) ? "20" : pageSize; // 修改处
        String safePage = (page == null || page.isEmpty()) ? "1" : page; // 修改处
        String safeStartDate = "";
        String safeEndDate = "";
        String safeKeywords = keywords != null ? keywords : "";
        String safeCategory = category != null ? category : "";

        // 自动设置endDate为当前时间（如果未提供）
        try {
            if (startDate != null && !startDate.isEmpty()) {
                // 验证并格式化日期时间
                Date date = sdf.parse(startDate);
                safeStartDate = sdf.format(date);
            }

            if (endDate != null && !endDate.isEmpty()) {
                // 验证并格式化日期时间
                Date date = sdf.parse(endDate);
                safeEndDate = sdf.format(date);
            } else {
                // 结束时间默认为当前时间
                safeEndDate = sdf.format(new Date());
            }
        } catch (ParseException e) {
            callback.onFailure("日期格式错误: " + e.getMessage());
            return;
        }

        // 发起API请求
        Call<NewsResponse> call = apiService.queryNews(
                safePageSize,
                safePage,
                safeStartDate,
                safeEndDate,  // 使用处理后的 endDate
                safeKeywords,
                safeCategory
        );

        call.enqueue(new Callback<NewsResponse>() {
            @Override
            public void onResponse(@NonNull Call<NewsResponse> call, @NonNull Response<NewsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    NewsResponse newsResponse = response.body();
                    List<NewsItem> newsList = newsResponse.getData();
                    int total = newsResponse.getTotal();
                    // 保存到数据库
                    newsRepository.saveNews(newsList);
                    callback.onSuccess(newsList, total);
                } else {
                    String errorMsg = "API响应失败: " + response.code();
                    if (response.errorBody() != null) {
                        try {
                            errorMsg += " - " + response.errorBody().string();
                        } catch (Exception e) {
                            Log.e(TAG, "解析错误信息失败", e);
                        }
                    }
                    callback.onFailure(errorMsg);
                }
            }

            @Override
            public void onFailure(@NonNull Call<NewsResponse> call, @NonNull Throwable t) {
                String errorMsg = "网络请求失败: " + t.getMessage();
                Log.e(TAG, errorMsg, t);
                callback.onFailure(errorMsg);
            }
        });
    }

    /**
     * 回调接口，用于处理获取新闻的结果
     */
    public interface NewsCallback {
        void onSuccess(List<NewsItem> newsList, int total);
        void onFailure(String errorMessage);
    }
}