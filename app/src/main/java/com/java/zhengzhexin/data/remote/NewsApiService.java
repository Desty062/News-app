package com.java.zhengzhexin.data.remote;

import java.util.Map;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;
import retrofit2.http.QueryMap;


public interface NewsApiService {
    @GET("svc/news/queryNewsList")
    Call<NewsResponse> queryNews(
            @Query("size") String size,
            @Query("page") String page,
            @Query("startDate") String startDate,
            @Query("endDate") String endDate,
            @Query("words") String keywords,
            @Query("categories") String category
    );
}
