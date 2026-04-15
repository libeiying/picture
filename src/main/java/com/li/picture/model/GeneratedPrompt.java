package com.li.picture.model;

import java.util.ArrayList;
import java.util.List;

public class GeneratedPrompt {
    private String primaryQuery;
    private List<String> expandedQueries = new ArrayList<>();
    private List<String> negativeKeywords = new ArrayList<>();
    private String orientationHint;

    public String getPrimaryQuery() {
        return primaryQuery;
    }

    public void setPrimaryQuery(String primaryQuery) {
        this.primaryQuery = primaryQuery;
    }

    public List<String> getExpandedQueries() {
        return expandedQueries;
    }

    public void setExpandedQueries(List<String> expandedQueries) {
        this.expandedQueries = expandedQueries;
    }

    public List<String> getNegativeKeywords() {
        return negativeKeywords;
    }

    public void setNegativeKeywords(List<String> negativeKeywords) {
        this.negativeKeywords = negativeKeywords;
    }

    public String getOrientationHint() {
        return orientationHint;
    }

    public void setOrientationHint(String orientationHint) {
        this.orientationHint = orientationHint;
    }
}
