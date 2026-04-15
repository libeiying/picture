package com.li.picture.model;

import java.util.ArrayList;
import java.util.List;

public class SearchAndDownloadResponse {
    private List<String> queriesUsed = new ArrayList<>();
    private int searchedCount;
    private DownloadImagesResponse downloadSummary;
    private String manifestPath;
    private int generatedSuccessCount;
    private int generatedFailedCount;
    private int persistedCount;
    private List<GeneratedImageRecordView> generatedRecords = new ArrayList<>();

    public List<String> getQueriesUsed() {
        return queriesUsed;
    }

    public void setQueriesUsed(List<String> queriesUsed) {
        this.queriesUsed = queriesUsed;
    }

    public int getSearchedCount() {
        return searchedCount;
    }

    public void setSearchedCount(int searchedCount) {
        this.searchedCount = searchedCount;
    }

    public DownloadImagesResponse getDownloadSummary() {
        return downloadSummary;
    }

    public void setDownloadSummary(DownloadImagesResponse downloadSummary) {
        this.downloadSummary = downloadSummary;
    }

    public String getManifestPath() {
        return manifestPath;
    }

    public void setManifestPath(String manifestPath) {
        this.manifestPath = manifestPath;
    }

    public int getGeneratedSuccessCount() {
        return generatedSuccessCount;
    }

    public void setGeneratedSuccessCount(int generatedSuccessCount) {
        this.generatedSuccessCount = generatedSuccessCount;
    }

    public int getGeneratedFailedCount() {
        return generatedFailedCount;
    }

    public void setGeneratedFailedCount(int generatedFailedCount) {
        this.generatedFailedCount = generatedFailedCount;
    }

    public int getPersistedCount() {
        return persistedCount;
    }

    public void setPersistedCount(int persistedCount) {
        this.persistedCount = persistedCount;
    }

    public List<GeneratedImageRecordView> getGeneratedRecords() {
        return generatedRecords;
    }

    public void setGeneratedRecords(List<GeneratedImageRecordView> generatedRecords) {
        this.generatedRecords = generatedRecords;
    }
}
