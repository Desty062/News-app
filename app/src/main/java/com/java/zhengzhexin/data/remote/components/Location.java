package com.java.zhengzhexin.data.remote.components;

import com.google.gson.annotations.SerializedName;

// 位置类（包含经纬度）
public class Location {
    @SerializedName("lng")
    private Double lng; // 使用Double兼容可能的空值

    @SerializedName("count")
    private int count;

    @SerializedName("linkedURL")
    private String linkedURL;

    @SerializedName("lat")
    private Double lat;

    @SerializedName("mention")
    private String mention;

    // Getters and Setters
}
