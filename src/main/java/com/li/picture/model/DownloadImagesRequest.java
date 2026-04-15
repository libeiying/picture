package com.li.picture.model;

import java.util.ArrayList;
import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "图片下载请求参数")
public class DownloadImagesRequest {
    @Schema(description = "任务 ID（不传则服务端生成）", example = "westlake-task-001")
    private String taskId;
    @Schema(description = "待下载图片列表（通常来自 search_images 结果）", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<SearchImageItem> items = new ArrayList<>();
    @Schema(description = "最多下载数量", example = "20", defaultValue = "20")
    private Integer maxDownloads;
    @Schema(description = "目标下载目录（可选，默认按系统配置目录）", example = "downloads/custom")
    private String targetDir;

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public List<SearchImageItem> getItems() {
        return items;
    }

    public void setItems(List<SearchImageItem> items) {
        this.items = items;
    }

    public Integer getMaxDownloads() {
        return maxDownloads;
    }

    public void setMaxDownloads(Integer maxDownloads) {
        this.maxDownloads = maxDownloads;
    }

    public String getTargetDir() {
        return targetDir;
    }

    public void setTargetDir(String targetDir) {
        this.targetDir = targetDir;
    }
}
