package com.li.picture.model;

import java.util.ArrayList;
import java.util.List;

public class SearchImagesResponse {
    private int totalResults;
    private List<SearchImageItem> items = new ArrayList<>();

    public int getTotalResults() {
        return totalResults;
    }

    public void setTotalResults(int totalResults) {
        this.totalResults = totalResults;
    }

    public List<SearchImageItem> getItems() {
        return items;
    }

    public void setItems(List<SearchImageItem> items) {
        this.items = items;
    }
}
