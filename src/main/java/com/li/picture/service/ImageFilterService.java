package com.li.picture.service;

import com.li.picture.config.PictureProperties;
import com.li.picture.model.SearchImageItem;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class ImageFilterService {

    private final PictureProperties pictureProperties;

    public ImageFilterService(PictureProperties pictureProperties) {
        this.pictureProperties = pictureProperties;
    }

    public List<SearchImageItem> filter(List<SearchImageItem> items, Integer minWidth, Integer minHeight, String orientation) {
        int width = minWidth == null ? pictureProperties.getFilter().getMinWidth() : minWidth;
        int height = minHeight == null ? pictureProperties.getFilter().getMinHeight() : minHeight;
        Set<String> allowed = new HashSet<>(pictureProperties.getFilter().getAllowedOrientations());
        Set<String> dedupe = new HashSet<>();
        List<SearchImageItem> result = new ArrayList<>();
        for (SearchImageItem item : items) {
            if (item.getWidth() < width || item.getHeight() < height) {
                continue;
            }
            if (StringUtils.hasText(orientation) && !orientation.equalsIgnoreCase(item.getOrientation())) {
                continue;
            }
            if (!allowed.contains(item.getOrientation().toLowerCase(Locale.ROOT))) {
                continue;
            }
            String key = item.getImageId() + ":" + hash(item.getDownloadUrl());
            if (dedupe.add(key)) {
                result.add(item);
            }
        }
        return result;
    }

    private String hash(String text) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest((text == null ? "" : text).getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder();
            for (byte b : bytes) {
                builder.append(String.format("%02x", b));
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 不可用", e);
        }
    }
}
