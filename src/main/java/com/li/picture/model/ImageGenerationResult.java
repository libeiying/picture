package com.li.picture.model;

public class ImageGenerationResult {
    private String generatedImageUrl;
    private String revisedPrompt;
    private String generatedLocalPath;

    public String getGeneratedImageUrl() {
        return generatedImageUrl;
    }

    public void setGeneratedImageUrl(String generatedImageUrl) {
        this.generatedImageUrl = generatedImageUrl;
    }

    public String getRevisedPrompt() {
        return revisedPrompt;
    }

    public void setRevisedPrompt(String revisedPrompt) {
        this.revisedPrompt = revisedPrompt;
    }

    public String getGeneratedLocalPath() {
        return generatedLocalPath;
    }

    public void setGeneratedLocalPath(String generatedLocalPath) {
        this.generatedLocalPath = generatedLocalPath;
    }
}
