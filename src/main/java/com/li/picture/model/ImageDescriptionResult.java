package com.li.picture.model;

import java.util.ArrayList;
import java.util.List;

public class ImageDescriptionResult {
    private String caption;
    private List<String> tags = new ArrayList<>();

    public String getCaption() {
        return caption;
    }

    public void setCaption(String caption) {
        this.caption = caption;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }
}
