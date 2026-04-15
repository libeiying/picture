package com.li.picture.model;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "提示词生成请求参数")
public class GeneratePromptRequest {
    @Schema(description = "业务描述（自然语言输入）", example = "我想要西湖的照片，清晨，真实摄影风格", requiredMode = Schema.RequiredMode.REQUIRED)
    private String businessDescription;
    @Schema(description = "风格提示词", example = "realistic photo")
    private String styleHint;
    @Schema(description = "最大扩展关键词数量", example = "5", defaultValue = "5")
    private Integer maxQueryCount;

    public String getBusinessDescription() {
        return businessDescription;
    }

    public void setBusinessDescription(String businessDescription) {
        this.businessDescription = businessDescription;
    }

    public String getStyleHint() {
        return styleHint;
    }

    public void setStyleHint(String styleHint) {
        this.styleHint = styleHint;
    }

    public Integer getMaxQueryCount() {
        return maxQueryCount;
    }

    public void setMaxQueryCount(Integer maxQueryCount) {
        this.maxQueryCount = maxQueryCount;
    }
}
