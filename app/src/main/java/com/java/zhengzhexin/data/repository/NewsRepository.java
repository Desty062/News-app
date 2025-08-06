package com.java.zhengzhexin.data.repository;

import android.app.Application;
import android.graphics.Color;

import androidx.lifecycle.LiveData;

import com.java.zhengzhexin.data.local.AppDatabase;
import com.java.zhengzhexin.data.local.NewsDao;
import com.java.zhengzhexin.data.local.NewsConverter;
import com.java.zhengzhexin.data.local.NewsEntity;
import com.java.zhengzhexin.data.remote.NewsFetcher;
import com.java.zhengzhexin.data.remote.NewsItem;
import com.java.zhengzhexin.data.remote.NewsResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class NewsRepository {
    private final NewsDao newsDao;
    private final ExecutorService executor;
    private final NewsFetcher newsFetcher;
    private static final int MAX_LOCAL_STORAGE = 1000;
    public NewsRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        newsDao = db.newsDao();
        executor = Executors.newSingleThreadExecutor();
        newsFetcher = new NewsFetcher(application, this);
    }

    // 保存新闻列表到数据库
    public void saveNews(List<NewsItem> newsItems) {

        executor.execute(() -> {
            List<NewsEntity> entities = new ArrayList<>();
            for (NewsItem item : newsItems) {
                String newsId = item.getNewsID();
                NewsEntity entity = newsDao.getNewsByIdSync(newsId);
                if (entity != null) {
                    // 保留已有状态
                    boolean wasRead = entity.isRead();
                    boolean wasFavorite = entity.isFavorite();
                    String existingSummary = entity.getAiSummary();
                    updateCoreFields(entity, item);
                    // 恢复状态
                    entity.setRead(wasRead);
                    entity.setFavorite(wasFavorite);
                    entity.setAiSummary(existingSummary);
                    entities.add(entity); // 需要保留，因为我们要更新这条记录
                }
                else {
                    entities.add(NewsConverter.toEntity(item));
                }
            }
            newsDao.insertOrUpdateAll(entities);
            // 限制本地存储数量
            if (newsDao.getCount() > 1000) {
                newsDao.deleteOldest(200); // 删除最旧的200条
            }
        });
    }

    private void updateCoreFields(NewsEntity entity, NewsItem item) {
        entity.setTitle(item.getTitle());
        entity.setContent(item.getContent());
        entity.setPublishTime(item.getPublishTime());
        entity.setPublisher(item.getPublisher());
        entity.setCategory(item.getCategory());
        entity.setImage(NewsConverter.getFirstNonEmptyImage(item.getImage()));
        entity.setVideo(item.getVideo());
        entity.setLanguage(item.getLanguage());
        entity.setCrawlTime(item.getCrawlTime());
        // ...更新其他核心字段，但不修改isRead/isFavorite...
        entity.setTimestamp(System.currentTimeMillis()); // 在update时更新一下"最后更新时间"。
    }
    // 标记新闻为已读
    public void markAsRead(String newsId) {
        executor.execute(() -> newsDao.markAsRead(newsId));
    }

    // 切换收藏状态
    public void toggleFavorite(String newsId) {
        executor.execute(() -> {
            NewsEntity news = newsDao.getNewsByIdSync(newsId);
            if (news != null) {
                newsDao.setFavorite(newsId, !news.isFavorite());
            }
        });
    }

    // 获取所有新闻
    public LiveData<List<NewsEntity>> getAllNews() {
        return newsDao.getAllNews();
    }

    // 获取收藏的新闻
    public LiveData<List<NewsEntity>> getFavoriteNews() {
        return newsDao.getFavoriteNews();
    }

    // 获取已读新闻
    public LiveData<List<NewsEntity>> getReadNews() {
        return newsDao.getReadNews();
    }

    // 根据ID获取新闻
    public LiveData<NewsEntity> getNewsById(String newsId) {
        return newsDao.getNewsById(newsId);
    }

    // 增加按时间范围查询的方法
    public LiveData<List<NewsEntity>> getNewsByDateRange(String startDate, String endDate) {
        return newsDao.getNewsByDateRange(startDate, endDate);
    }

    // 增加获取搜索历史的方法
    public LiveData<List<String>> getRecentSearchTitles() {
        return newsDao.getRecentSearchTitles();
    }

    // 检查新闻是否存在
    public boolean newsExists(String newsId) {
        return newsDao.newsExists(newsId) > 0;
    }

    // 添加网络请求方法
    public void fetchNews(String category, int page, int pageSize, String startDate, String endDate, NewsCallback callback) {
        executor.execute(() -> {
            newsFetcher.fetchNews(
                    String.valueOf(pageSize),
                    String.valueOf(page),
                    startDate, // 使用传入的开始时间
                    endDate,   // 使用传入的结束时间
                    "",       // keywords
                    "全部".equals(category) ? "" : category,
                    new NewsFetcher.NewsCallback() {
                        @Override
                        public void onSuccess(List<NewsItem> newsList, int total) {
                            saveNews(newsList);
                            callback.onSuccess(newsList);
                        }

                        @Override
                        public void onFailure(String errorMessage) {
                            callback.onFailure(errorMessage);
                        }
                    }
            );
        });
    }


    public interface NewsCallback {
        void onSuccess(List<NewsItem> newsItems);
        void onFailure(String errorMessage);
    }

    // 更新ai摘要的方法
    public void updateSummary(String newsId, String summary) {
        executor.execute(() -> newsDao.updateSummary(newsId, summary));
    }

    // 添加搜索方法
    public void searchNews(String query, String category, int page, int pageSize, String startDate, String endDate, NewsCallback callback) {
        executor.execute(() -> {
            newsFetcher.fetchNews(
                    String.valueOf(pageSize),
                    String.valueOf(page),
                    startDate, // 传入开始时间
                    endDate,   // 传入结束时间
                    query,
                    "全部".equals(category) ? "" : category,
                    new NewsFetcher.NewsCallback() {
                        @Override
                        public void onSuccess(List<NewsItem> newsList, int total) {
                            saveNews(newsList);
                            callback.onSuccess(newsList);
                        }

                        @Override
                        public void onFailure(String errorMessage) {
                            callback.onFailure(errorMessage);
                        }
                    }
            );
        });
    }

    public LiveData<List<NewsEntity>> getPagedNews(int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        return newsDao.getNews(pageSize, offset);
    }

    // 新增获取新闻总数的方法
    public LiveData<Integer> getTotalCount() {
        return newsDao.getTotalCount();
    }

    // 新增删除旧新闻方法
    public void deleteOldNews() {
        executor.execute(() -> {
            int excess = newsDao.getCount() - MAX_LOCAL_STORAGE;
            if (excess > 0) {
                newsDao.deleteOldest(excess);
            }
        });
    }
}