package com.li.picture.model;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "一体化搜索并下载请求参数")
public class SearchAndDownloadRequest {
    @Schema(description = "业务描述（可直接使用自然语言）", example = "我想要西湖的照片，晴天，真实摄影风格，横图", requiredMode = Schema.RequiredMode.REQUIRED)
    private String businessDescription;
    @Schema(description = "任务 ID（不传则自动生成）", example = "westlake-fullflow-001")
    private String taskId;
    @Schema(description = "本次最多下载数量", example = "20", defaultValue = "20")
    private Integer maxDownloads;
    @Schema(description = "最小图片宽度", example = "1280", defaultValue = "1280")
    private Integer minWidth;
    @Schema(description = "最小图片高度", example = "720", defaultValue = "720")
    private Integer minHeight;
    @Schema(description = "期望构图方向：landscape/portrait/square", example = "landscape")
    private String orientation;
    @Schema(description = "风格提示（用于提示词生成）", example = "realistic photo")
    private String styleHint;
    @Schema(description = "每张素材图最多生成张数", example = "1", defaultValue = "1")
    private Integer generateCountPerSource;
    @Schema(description = "是否将生成图片保存到本地", example = "true", defaultValue = "true")
    private Boolean saveGeneratedToLocal;
    @Schema(description = "是否在响应中返回生成记录详情", example = "true", defaultValue = "true")
    private Boolean includeGeneratedInResponse;

    public String getBusinessDescription() {
        return businessDescription;
    }

    public void setBusinessDescription(String businessDescription) {
        this.businessDescription = businessDescription;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public Integer getMaxDownloads() {
        return maxDownloads;
    }

    public void setMaxDownloads(Integer maxDownloads) {
        this.maxDownloads = maxDownloads;
    }

    public Integer getMinWidth() {
        return minWidth;
    }

    public void setMinWidth(Integer minWidth) {
        this.minWidth = minWidth;
    }

    public Integer getMinHeight() {
        return minHeight;
    }

    public void setMinHeight(Integer minHeight) {
        this.minHeight = minHeight;
    }

    public String getOrientation() {
        return orientation;
    }

    public void setOrientation(String orientation) {
        this.orientation = orientation;
    }

    public String getStyleHint() {
        return styleHint;
    }

    public void setStyleHint(String styleHint) {
        this.styleHint = styleHint;
    }

    public Integer getGenerateCountPerSource() {
        return generateCountPerSource;
    }

    public void setGenerateCountPerSource(Integer generateCountPerSource) {
        this.generateCountPerSource = generateCountPerSource;
    }

    public Boolean getSaveGeneratedToLocal() {
        return saveGeneratedToLocal;
    }

    public void setSaveGeneratedToLocal(Boolean saveGeneratedToLocal) {
        this.saveGeneratedToLocal = saveGeneratedToLocal;
    }

    public Boolean getIncludeGeneratedInResponse() {
        return includeGeneratedInResponse;
    }

    public void setIncludeGeneratedInResponse(Boolean includeGeneratedInResponse) {
        this.includeGeneratedInResponse = includeGeneratedInResponse;
    }
}
