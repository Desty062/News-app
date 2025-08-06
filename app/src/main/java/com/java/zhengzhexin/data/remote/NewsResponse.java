package com.java.zhengzhexin.data.remote;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class NewsResponse {
    @SerializedName("pageSize")
    private String pageSize; // 使用String兼容JSON中的字符串数字

    @SerializedName("total")
    private int total;

    @SerializedName("data")
    private List<NewsItem> data;

    // Getters and Setters
    public String getPageSize() { return pageSize; }
    public void setPageSize(String pageSize) { this.pageSize = pageSize; }

    public int getTotal() { return total; }
    public void setTotal(int total) { this.total = total; }

    public List<NewsItem> getData() { return data; }
    public void setData(List<NewsItem> data) { this.data = data; }
}

// 新闻条目类


