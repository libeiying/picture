package com.li.picture.model;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "图片搜索结果项")
public class SearchImageItem {
    @Schema(description = "图片 ID", example = "123456789")
    private long imageId;
    @Schema(description = "摄影师名称", example = "Tom Lee")
    private String photographer;
    @Schema(description = "图片来源详情页 URL", example = "https://www.pexels.com/photo/example/")
    private String sourcePageUrl;
    @Schema(description = "图片下载地址（默认中等尺寸）", example = "https://images.pexels.com/photos/123456/pexels-photo-123456.jpeg")
    private String downloadUrl;
    @Schema(description = "图片宽度", example = "1920")
    private int width;
    @Schema(description = "图片高度", example = "1080")
    private int height;
    @Schema(description = "图片主色调", example = "#A1B2C3")
    private String avgColor;
    @Schema(description = "构图方向：landscape/portrait/square", example = "landscape")
    private String orientation;
    @Schema(description = "相关性评分（重排后）", example = "2.3")
    private double relevanceScore;

    public long getImageId() {
        return imageId;
    }

    public void setImageId(long imageId) {
        this.imageId = imageId;
    }

    public String getPhotographer() {
        return photographer;
    }

    public void setPhotographer(String photographer) {
        this.photographer = photographer;
    }

    public String getSourcePageUrl() {
        return sourcePageUrl;
    }

    public void setSourcePageUrl(String sourcePageUrl) {
        this.sourcePageUrl = sourcePageUrl;
    }

    public String getDownloadUrl() {
        return downloadUrl;
    }

    public void setDownloadUrl(String downloadUrl) {
        this.downloadUrl = downloadUrl;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public String getAvgColor() {
        return avgColor;
    }

    public void setAvgColor(String avgColor) {
        this.avgColor = avgColor;
    }

    public String getOrientation() {
        return orientation;
    }

    public void setOrientation(String orientation) {
        this.orientation = orientation;
    }

    public double getRelevanceScore() {
        return relevanceScore;
    }

    public void setRelevanceScore(double relevanceScore) {
        this.relevanceScore = relevanceScore;
    }
}
