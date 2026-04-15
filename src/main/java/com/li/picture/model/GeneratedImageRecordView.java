package com.li.picture.model;

public class GeneratedImageRecordView {
    private Long id;
    private String taskId;
    private Long sourceImageId;
    private String sourceLocalPath;
    private String sourcePageUrl;
    private String imageCaption;
    private String generationPrompt;
    private String generatedImageUrl;
    private String generatedLocalPath;
    private String status;
    private String errorMessage;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public Long getSourceImageId() {
        return sourceImageId;
    }

    public void setSourceImageId(Long sourceImageId) {
        this.sourceImageId = sourceImageId;
    }

    public String getSourceLocalPath() {
        return sourceLocalPath;
    }

    public void setSourceLocalPath(String sourceLocalPath) {
        this.sourceLocalPath = sourceLocalPath;
    }

    public String getSourcePageUrl() {
        return sourcePageUrl;
    }

    public void setSourcePageUrl(String sourcePageUrl) {
        this.sourcePageUrl = sourcePageUrl;
    }

    public String getImageCaption() {
        return imageCaption;
    }

    public void setImageCaption(String imageCaption) {
        this.imageCaption = imageCaption;
    }

    public String getGenerationPrompt() {
        return generationPrompt;
    }

    public void setGenerationPrompt(String generationPrompt) {
        this.generationPrompt = generationPrompt;
    }

    public String getGeneratedImageUrl() {
        return generatedImageUrl;
    }

    public void setGeneratedImageUrl(String generatedImageUrl) {
        this.generatedImageUrl = generatedImageUrl;
    }

    public String getGeneratedLocalPath() {
        return generatedLocalPath;
    }

    public void setGeneratedLocalPath(String generatedLocalPath) {
        this.generatedLocalPath = generatedLocalPath;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
