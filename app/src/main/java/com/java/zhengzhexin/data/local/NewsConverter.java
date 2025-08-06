package com.java.zhengzhexin.data.local;

import com.java.zhengzhexin.data.remote.NewsItem;

import java.util.List;

public class NewsConverter {

    public static String getFirstNonEmptyImage(List<String> images) {
        if (images != null && !images.isEmpty()) {
            for (String img : images) {
                if (img != null && !img.trim().isEmpty()) {
                    return img;
                }
            }
        }
        return ""; // 默认空字符串
    }
    public static NewsEntity toEntity(NewsItem remoteItem) {
        NewsEntity entity = new NewsEntity(remoteItem.getNewsID());
        entity.setTitle(remoteItem.getTitle());
        entity.setContent(remoteItem.getContent());
        entity.setPublishTime(remoteItem.getPublishTime());
        entity.setPublisher(remoteItem.getPublisher());
        entity.setCategory(remoteItem.getCategory());
        entity.setImage(getFirstNonEmptyImage(remoteItem.getImage()));
        entity.setVideo(remoteItem.getVideo());
        entity.setLanguage(remoteItem.getLanguage());
        entity.setCrawlTime(remoteItem.getCrawlTime());

        // 默认状态
        entity.setRead(false);
        entity.setFavorite(false);

        return entity;
    }
}