package com.li.picture.model;

import java.util.ArrayList;
import java.util.List;

public class ManifestData {
    private String taskId;
    private String generatedAt;
    private String source;
    private List<String> queryContext = new ArrayList<>();
    private List<DownloadRecord> downloads = new ArrayList<>();

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(String generatedAt) {
        this.generatedAt = generatedAt;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public List<String> getQueryContext() {
        return queryContext;
    }

    public void setQueryContext(List<String> queryContext) {
        this.queryContext = queryContext;
    }

    public List<DownloadRecord> getDownloads() {
        return downloads;
    }

    public void setDownloads(List<DownloadRecord> downloads) {
        this.downloads = downloads;
    }
}
