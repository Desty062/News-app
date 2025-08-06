package com.java.zhengzhexin.data.remote.components;

import com.google.gson.annotations.SerializedName;

// 组织类
public class Organization {
    @SerializedName("count")
    private int count;

    @SerializedName("linkedURL")
    private String linkedURL;

    @SerializedName("mention")
    private String mention;

    // Getters and Setters
}
