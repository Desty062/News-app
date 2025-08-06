package com.java.zhengzhexin.data.remote;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class ImageListDeserializer implements JsonDeserializer<List<String>> {
    @Override
    public List<String> deserialize(JsonElement json, Type typeOfT,
                                    JsonDeserializationContext context)
            throws JsonParseException {
        List<String> images = new ArrayList<>();

        if (json.isJsonPrimitive()) {
            String imageString = json.getAsString();
            // 处理空数组或部分为空的情况
            if (imageString.equals("[]") || imageString.isEmpty()) {
                return images;
            }

            // 去除首尾方括号并分割
            String cleaned = imageString.substring(1, imageString.length() - 1);
            String[] parts = cleaned.split(",");

            for (String part : parts) {
                String trimmed = part.trim();
                // 跳过空元素
                if (!trimmed.isEmpty()) {
                    // 处理URL引号（如果有）
                    if (trimmed.startsWith("\"") && trimmed.endsWith("\"")) {
                        trimmed = trimmed.substring(1, trimmed.length() - 1);
                    }
                    images.add(trimmed);
                }
            }
        }
        return images;
    }
}