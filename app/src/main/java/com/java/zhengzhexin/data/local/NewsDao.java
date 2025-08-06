package com.java.zhengzhexin.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface NewsDao {

    // 插入或更新新闻
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertOrUpdate(NewsEntity news);

    // 批量插入或更新新闻
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertOrUpdateAll(List<NewsEntity> newsList);

    // 标记新闻为已读
    @Query("UPDATE news SET isRead = 1 WHERE newsID = :newsId")
    void markAsRead(String newsId);

    // 切换收藏状态
    @Query("UPDATE news SET isFavorite = :isFavorite WHERE newsID = :newsId")
    void setFavorite(String newsId, boolean isFavorite);

    // 获取所有新闻（按时间倒序）
    @Query("SELECT * FROM news ORDER BY timestamp DESC")
    LiveData<List<NewsEntity>> getAllNews();

    // 获取所有收藏的新闻
    @Query("SELECT * FROM news WHERE isFavorite = 1 ORDER BY timestamp DESC")
    LiveData<List<NewsEntity>> getFavoriteNews();

    // 获取所有已读新闻
    @Query("SELECT * FROM news WHERE isRead = 1 ORDER BY timestamp DESC")
    LiveData<List<NewsEntity>> getReadNews();

    // 根据ID获取单个新闻
    @Query("SELECT * FROM news WHERE newsID = :newsId")
    LiveData<NewsEntity> getNewsById(String newsId);

    // 检查新闻是否存在
    @Query("SELECT COUNT(*) FROM news WHERE newsID = :newsId")
    int newsExists(String newsId);

    // 删除所有新闻
    @Query("DELETE FROM news")
    void deleteAll();

    // 添加摘要的方法
    @Query("UPDATE news SET aiSummary = :summary WHERE newsID = :newsId")
    void updateSummary(String newsId, String summary);

    // 同步方法，用于后台线程
    @Query("SELECT * FROM news WHERE newsID = :newsId")
    NewsEntity getNewsByIdSync(String newsId);

    // 增加按时间范围查询的方法
    @Query("SELECT * FROM news WHERE publishTime BETWEEN :startDate AND :endDate ORDER BY timestamp DESC")
    LiveData<List<NewsEntity>> getNewsByDateRange(String startDate, String endDate);

    // 增加搜索历史记录的方法
    @Query("SELECT DISTINCT title FROM news WHERE isRead = 1 ORDER BY timestamp DESC LIMIT 10")
    LiveData<List<String>> getRecentSearchTitles();

    // 增加删除旧记录的方法
    @Query("DELETE FROM news WHERE timestamp IN (SELECT timestamp FROM news ORDER BY timestamp ASC LIMIT :count)")
    void deleteOldest(int count);

    // 添加获取新闻数量的方法
    @Query("SELECT COUNT(*) FROM news")
    int getCount();

    // 新增获取新闻总数的方法
    @Query("SELECT COUNT(*) FROM news")
    LiveData<Integer> getTotalCount();

    // 添加按分类获取新闻的方法
    @Query("SELECT * FROM news ORDER BY timestamp DESC LIMIT :limit OFFSET :offset")
    LiveData<List<NewsEntity>> getNews(int limit, int offset);

}
