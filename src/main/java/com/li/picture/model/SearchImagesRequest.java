package com.li.picture.model;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "图片搜索请求参数")
public class SearchImagesRequest {
    @Schema(description = "搜索关键词（建议英文关键词）", example = "west lake hangzhou", requiredMode = Schema.RequiredMode.REQUIRED)
    private String query;
    @Schema(description = "页码（从 1 开始）", example = "1", defaultValue = "1")
    private Integer page;
    @Schema(description = "每页返回数量（Pexels 最大 80）", example = "30", defaultValue = "30")
    private Integer perPage;
    @Schema(description = "构图方向：landscape/portrait/square", example = "landscape")
    private String orientation;

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public Integer getPage() {
        return page;
    }

    public void setPage(Integer page) {
        this.page = page;
    }

    public Integer getPerPage() {
        return perPage;
    }

    public void setPerPage(Integer perPage) {
        this.perPage = perPage;
    }

    public String getOrientation() {
        return orientation;
    }

    public void setOrientation(String orientation) {
        this.orientation = orientation;
    }
}
