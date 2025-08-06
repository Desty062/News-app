package com.java.zhengzhexin.ui.newslist;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.annotation.NonNull;

import com.java.zhengzhexin.data.local.NewsConverter;
import com.java.zhengzhexin.data.remote.NewsItem;
import com.java.zhengzhexin.data.repository.NewsRepository;
import com.java.zhengzhexin.data.local.NewsEntity;

import java.util.HashSet;
import java.util.List;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.Set;

public class NewsViewModel extends AndroidViewModel {
    private final NewsRepository repository;
    private final MutableLiveData<String> currentCategory = new MutableLiveData<>("全部");
    private final MutableLiveData<List<NewsEntity>> currentNews = new MutableLiveData<>();
    private final List<String> categories = new ArrayList<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> resetList = new MutableLiveData<>();
    private int currentPage = 1;
    private static final int PAGE_SIZE = 20;

    public NewsViewModel(Application application) {
        super(application);
        repository = new NewsRepository(application);
        // 初始化分类
        if (categories.isEmpty()) {
            categories.addAll(Arrays.asList("全部", "娱乐", "军事", "教育", "文化", "健康", "财经", "体育", "汽车", "科技", "社会"));
        }
    }

    public LiveData<List<NewsEntity>> getAllNews() {
        return repository.getAllNews();
    }

    public LiveData<List<NewsEntity>> getFavoriteNews() {
        return repository.getFavoriteNews();
    }

    public LiveData<List<NewsEntity>> getReadNews() {
        return repository.getReadNews();
    }

    public LiveData<NewsEntity> getNewsById(String newsId) {
        return repository.getNewsById(newsId);
    }

    public void markAsRead(String newsId) {
        repository.markAsRead(newsId);
    }

    public void toggleFavorite(String newsId) {
        repository.toggleFavorite(newsId);
    }
    // 新添加的方法

    public LiveData<List<NewsEntity>> getCurrentNews() {
        return currentNews;
    }

    public List<String> getCategories() {
        return categories;
    }

    public void setCurrentCategory(String category) {
        currentCategory.setValue(category);
    }

    public LiveData<String> getCurrentCategory() {
        return currentCategory;
    }

    // 获取加载状态
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    // 获取错误信息
    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    // 获取列表重置信号
    public LiveData<Boolean> getResetList() {
        return resetList;
    }

    // 添加搜索方法 // !!需要补充!!
    // 实现搜索方法
    public void searchNews(String query, String category, int page, String startDate, String endDate) {
        isLoading.setValue(true);
        repository.searchNews(query, category, page, PAGE_SIZE, startDate, endDate, new NewsRepository.NewsCallback() {
            @Override
            public void onSuccess(List<NewsItem> newsList) {
//                repository.deleteOldNews();
                List<NewsEntity> entities = new ArrayList<>();
                for (NewsItem item : newsList) {
                    entities.add(NewsConverter.toEntity(item));
                }
                currentNews.postValue(entities); // 关键更新

                isLoading.postValue(false);
                if (page == 1) {
                    resetList.postValue(true);
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                isLoading.postValue(false);
                NewsViewModel.this.errorMessage.postValue("搜索失败: " + errorMessage);
            }
        });
    }

    // 实现刷新方法
    public void refreshNews(String category, String startDate, String endDate) {
        isLoading.setValue(true);
        currentPage = 1;
        resetList.setValue(true);

        // 添加日期参数和回调
        repository.fetchNews(category, currentPage, PAGE_SIZE, startDate, endDate, new NewsRepository.NewsCallback() {
            @Override
            public void onSuccess(List<NewsItem> newsList) {
                isLoading.postValue(false);
            }

            @Override
            public void onFailure(String errorMessage) {
                isLoading.postValue(false);
                NewsViewModel.this.errorMessage.postValue("刷新失败: " + errorMessage);
            }
        });
    }

    // 实现加载更多方法
    public void loadMoreNews(String category, int page, String startDate, String endDate) {
        isLoading.setValue(true);
        currentPage = page;

        // 添加日期参数和回调
        repository.fetchNews(category, currentPage, PAGE_SIZE, startDate, endDate, new NewsRepository.NewsCallback() {
            @Override
            public void onSuccess(List<NewsItem> newsList) {
                isLoading.postValue(false);
                if (newsList.size() < PAGE_SIZE) {
                    errorMessage.postValue("没有更多数据");
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                isLoading.postValue(false);
                NewsViewModel.this.errorMessage.postValue("加载失败: " + errorMessage);
                currentPage--; // 回退页码
                Log.e("NewsViewModel", "加载更多失败", new Exception(errorMessage));
            }
        });
    }

    public void addCategory(String category) {
        if (!categories.contains(category)) {
            categories.add(category);
            // 持久化保存到本地（如SharedPreferences）
            saveCategories();
        }
    }

    public void removeCategory(String category) {
        if (categories.contains(category) && !"全部".equals(category)) {
            categories.remove(category);
            // 持久化保存到本地
            saveCategories();
        }
    }

    private void saveCategories() {
        // 实现分类持久化逻辑
        // 例如使用SharedPreferences
        SharedPreferences prefs = getApplication().getSharedPreferences("app_prefs", Context.MODE_PRIVATE);
        Set<String> categorySet = new HashSet<>(categories);
        prefs.edit().putStringSet("user_categories", categorySet).apply();
    }

    // 增加新方法
    public LiveData<List<NewsEntity>> getNewsByDateRange(String startDate, String endDate) {
        return repository.getNewsByDateRange(startDate, endDate);
    }

    public LiveData<List<String>> getRecentSearchTitles() {
        return repository.getRecentSearchTitles();
    }

    public LiveData<List<NewsEntity>> getPagedNews(int page, int pageSize) {
        return repository.getPagedNews(page, pageSize);
    }

    // 新增获取新闻总数的方法
    public LiveData<Integer> getTotalCount() {
        return repository.getTotalCount();
    }

    // NewsViewModel.java 中添加新方法
    public void deleteOldNews() {
        repository.deleteOldNews();
    }
}