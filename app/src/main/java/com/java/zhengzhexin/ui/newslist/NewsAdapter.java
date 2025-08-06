package com.java.zhengzhexin.ui.newslist;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.java.zhengzhexin.R;
import com.java.zhengzhexin.data.local.NewsEntity;

import org.ocpsoft.prettytime.PrettyTime;

import java.util.Date;
import java.util.Locale;

public class NewsAdapter extends ListAdapter<NewsEntity, NewsAdapter.NewsViewHolder> {
    private final PrettyTime prettyTime = new PrettyTime(Locale.CHINA);
    private final OnNewsClickListener clickListener;

    public NewsAdapter(OnNewsClickListener clickListener) {
        super(new DiffUtil.ItemCallback<NewsEntity>() {
            @Override
            public boolean areItemsTheSame(@NonNull NewsEntity oldItem, @NonNull NewsEntity newItem) {
                return oldItem.getNewsID().equals(newItem.getNewsID());
            }

            @Override
            public boolean areContentsTheSame(@NonNull NewsEntity oldItem, @NonNull NewsEntity newItem) {
                return oldItem.equals(newItem);
            }
        });
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public NewsAdapter.NewsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_news, parent, false);
        return new NewsAdapter.NewsViewHolder(view); // 这里
    }

    @Override
    public void onBindViewHolder(@NonNull NewsAdapter.NewsViewHolder holder, int position) {
        NewsEntity news = getItem(position);
        holder.bind(news);
    }

    class NewsViewHolder extends RecyclerView.ViewHolder {
        private final TextView titleTextView;
        private final TextView sourceTextView;
        private final TextView timeTextView;
        private final ImageView thumbnailImageView;
        private final ImageView videoIndicator;

        NewsViewHolder(View itemView) {
            super(itemView);
            titleTextView = itemView.findViewById(R.id.news_title);
            sourceTextView = itemView.findViewById(R.id.news_source);
            timeTextView = itemView.findViewById(R.id.news_time);
            thumbnailImageView = itemView.findViewById(R.id.news_thumbnail);
            videoIndicator = itemView.findViewById(R.id.video_indicator);
            View readIndicator = itemView.findViewById(R.id.read_indicator);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    NewsEntity news = getItem(position);
                    // 通过接口回调处理点击事件
                    if (clickListener != null) {
                        clickListener.onNewsClick(news.getNewsID());
                    }
                }
            });
        }

        void bind(NewsEntity news) {
            titleTextView.setText(news.getTitle());
            sourceTextView.setText(news.getPublisher());
            timeTextView.setText(formatTime(news.getPublishTime()));

            // 加载缩略图
            if (news.getImage() != null && !news.getImage().isEmpty()) {
                Glide.with(itemView.getContext())
                        .load(news.getImage())
                        .placeholder(R.drawable.placeholder_image)
                        .error(R.drawable.error_image)
                        .override(300, 200) // 添加尺寸限制
                        .centerCrop()
                        .into(thumbnailImageView);
                thumbnailImageView.setVisibility(View.VISIBLE);
            } else {
                thumbnailImageView.setVisibility(View.GONE);
            }

            // 显示视频指示器
            videoIndicator.setVisibility(
                    news.getVideo() != null && !news.getVideo().isEmpty() ?
                            View.VISIBLE : View.GONE);

            // 已读状态指示器 - 改为灰色背景
            if (news.isRead()) {
                itemView.setBackgroundColor(Color.argb(30, 128, 128, 128));
            } else {
                itemView.setBackgroundColor(Color.TRANSPARENT);
            }
        }

        private String formatTime(String time) {
            try {
                Date date = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA).parse(time);
                return prettyTime.format(date);
            } catch (Exception e) {
                return time;
            }
        }
    }

    @Override
    public void onViewRecycled(@NonNull NewsViewHolder holder) {
        super.onViewRecycled(holder);
        Glide.with(holder.itemView).clear(holder.thumbnailImageView); // 释放资源
    }
}