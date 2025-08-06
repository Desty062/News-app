package com.java.zhengzhexin.data.remote;

import com.google.gson.annotations.SerializedName;
import com.google.gson.annotations.JsonAdapter;
import com.java.zhengzhexin.data.remote.components.Keyword;
import com.java.zhengzhexin.data.remote.components.Location;
import com.java.zhengzhexin.data.remote.components.Organization;
import com.java.zhengzhexin.data.remote.components.Person;
import com.java.zhengzhexin.data.remote.components.RelevanceItem;
import com.java.zhengzhexin.data.remote.components.TimeRelevance;

import java.util.List;

public class NewsItem {
    @SerializedName("image")
    @JsonAdapter(ImageListDeserializer.class) // 添加自定义反序列化器
    private List<String> image; // 从String改为List<String>

    @SerializedName("publishTime")
    private String publishTime;

    @SerializedName("keywords")
    private List<Keyword> keywords;

    @SerializedName("language")
    private String language;

    @SerializedName("video")
    private String video;

    @SerializedName("title")
    private String title;

    @SerializedName("when")
    private List<TimeRelevance> when;

    @SerializedName("content")
    private String content;

    @SerializedName("persons")
    private List<Person> persons;

    @SerializedName("newsID")
    private String newsID;

    @SerializedName("crawlTime")
    private String crawlTime;

    @SerializedName("organizations")
    private List<Organization> organizations;

    @SerializedName("publisher")
    private String publisher;

    @SerializedName("locations")
    private List<Location> locations;

    @SerializedName("where")
    private List<RelevanceItem> where;

    @SerializedName("category")
    private String category;

    @SerializedName("who")
    private List<RelevanceItem> who;

    // Getters and Setters (省略详细代码以节省空间)
    public List<String> getImage() { return image; }
//    public void setImage(List<String> image) { this.image = image; }

    public String getPublishTime() { return publishTime; }
    public void setPublishTime(String publishTime) { this.publishTime = publishTime; }

    public List<Keyword> getKeywords() { return keywords; }
    public void setKeywords(List<Keyword> keywords) { this.keywords = keywords; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public String getVideo() { return video; }
    public void setVideo(String video) { this.video = video; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public List<TimeRelevance> getWhen() { return when; }
    public void setWhen(List<TimeRelevance> when) { this.when = when; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public List<Person> getPersons() { return persons; }
    public void setPersons(List<Person> persons) { this.persons = persons; }

    public String getNewsID() { return newsID; }
    public void setNewsID(String newsID) { this.newsID = newsID; }

    public String getCrawlTime() { return crawlTime; }
    public void setCrawlTime(String crawlTime) { this.crawlTime = crawlTime; }

    public List<Organization> getOrganizations() { return organizations; }
    public void setOrganizations(List<Organization> organizations) { this.organizations = organizations; }

    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) { this.publisher = publisher; }

    public List<Location> getLocations() { return locations; }
    public void setLocations(List<Location> locations) { this.locations = locations; }

    public List<RelevanceItem> getWhere() { return where; }
    public void setWhere(List<RelevanceItem> where) { this.where = where; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public List<RelevanceItem> getWho() { return who; }
    public void setWho(List<RelevanceItem> who) { this.who = who; }
}
