package com.java.zhengzhexin.data.remote.components;

import com.google.gson.annotations.SerializedName;

// 通用相关项类（用于where/who字段）
public class RelevanceItem {
    @SerializedName("score")
    private double score;

    @SerializedName("word")
    private String word;

    // Getters and Setters
}
