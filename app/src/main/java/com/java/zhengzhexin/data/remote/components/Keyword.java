package com.java.zhengzhexin.data.remote.components;

import com.google.gson.annotations.SerializedName;

// 关键词类
public class Keyword {
    @SerializedName("score")
    private double score;

    @SerializedName("word")
    private String word;

    // Getters and Setters
    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }

    public String getWord() { return word; }
    public void setWord(String word) { this.word = word; }
}
