package com.java.zhengzhexin.data.local;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.Objects;

@Entity(tableName = "news")
public class NewsEntity {
    @PrimaryKey
    @NonNull
    private String newsID;

    private String title;
    private String content;
    private String publishTime;
    private String publisher;
    private String category;
    private String image;
    private String video;
    private String language;
    private String crawlTime;

    // 自定义字段
    private boolean isRead;      // 是否已读
    private boolean isFavorite;  // 是否收藏
    private long timestamp;      // 保存时间戳，用于排序
    private String aiSummary;

    public NewsEntity(@NonNull String newsID) {
        this.newsID = newsID;
        this.isRead = false;
        this.isFavorite = false;
        this.timestamp = System.currentTimeMillis();
    }

    // Getters and Setters
    @NonNull
    public String getNewsID() {
        return newsID;
    }

    public void setNewsID(@NonNull String newsID) {
        this.newsID = newsID;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getPublishTime() {
        return publishTime;
    }

    public void setPublishTime(String publishTime) {
        this.publishTime = publishTime;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getVideo() {
        return video;
    }

    public void setVideo(String video) {
        this.video = video;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getCrawlTime() {
        return crawlTime;
    }

    public void setCrawlTime(String crawlTime) {
        this.crawlTime = crawlTime;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
    }

    public boolean isFavorite() {
        return isFavorite;
    }

    public void setFavorite(boolean favorite) {
        isFavorite = favorite;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String getAiSummary() {
        return aiSummary;
    }

    public void setAiSummary(String aiSummary) {
        this.aiSummary = aiSummary;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        NewsEntity that = (NewsEntity) o;

        // 比较所有字段
        return isRead == that.isRead &&
                isFavorite == that.isFavorite &&
                timestamp == that.timestamp &&
                Objects.equals(newsID, that.newsID) &&
                Objects.equals(title, that.title) &&
                Objects.equals(content, that.content) &&
                Objects.equals(publishTime, that.publishTime) &&
                Objects.equals(publisher, that.publisher) &&
                Objects.equals(category, that.category) &&
                Objects.equals(image, that.image) &&
                Objects.equals(video, that.video) &&
                Objects.equals(language, that.language) &&
                Objects.equals(crawlTime, that.crawlTime) &&
                Objects.equals(aiSummary, that.aiSummary); // 新增
    }

    @Override
    public int hashCode() {
        return Objects.hash(newsID, title, content, publishTime, publisher, category,
                image, video, language, crawlTime, isRead, isFavorite, timestamp, aiSummary);
    }
}
