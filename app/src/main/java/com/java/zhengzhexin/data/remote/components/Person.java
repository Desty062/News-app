package com.java.zhengzhexin.data.remote.components;

import com.google.gson.annotations.SerializedName;

// 人物类
public class Person {
    @SerializedName("count")
    private int count;

    @SerializedName("linkedURL")
    private String linkedURL; // 可能为空字符串

    @SerializedName("mention")
    private String mention;

    // Getters and Setters
}
