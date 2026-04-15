package com.li.picture.mcp;

import com.li.picture.model.DownloadImagesRequest;
import com.li.picture.model.DownloadImagesResponse;
import com.li.picture.model.GeneratePromptRequest;
import com.li.picture.model.GeneratedPrompt;
import com.li.picture.model.SearchAndDownloadRequest;
import com.li.picture.model.SearchAndDownloadResponse;
import com.li.picture.model.SearchImagesRequest;
import com.li.picture.model.SearchImagesResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * MCP 图片工具接口控制器。
 * 提供提示词生成、图片搜索、图片下载以及一体化编排能力。
 */
@Tag(name = "MCP 图片工具", description = "图片提示词生成、搜索、下载与一体化流程接口")
@RestController
@RequestMapping("/api/mcp/tools")
public class McpToolController {

    private final McpToolService mcpToolService;

    public McpToolController(McpToolService mcpToolService) {
        this.mcpToolService = mcpToolService;
    }

    /**
     * 生成结构化图片搜索提示词。
     */
    @Operation(summary = "生成搜索提示词", description = "根据业务描述和风格提示生成主关键词、扩展词与排除词")
    @PostMapping("/generate_search_prompt")
    public GeneratedPrompt generateSearchPrompt(@RequestBody GeneratePromptRequest request) {
        return mcpToolService.generateSearchPrompt(request);
    }

    /**
     * 按关键词搜索 Pexels 图片。
     */
    @Operation(summary = "搜索图片", description = "调用 Pexels API 按关键词分页搜索图片")
    @PostMapping("/search_images")
    public SearchImagesResponse searchImages(@RequestBody SearchImagesRequest request) {
        return mcpToolService.searchImages(request);
    }

    /**
     * 批量下载图片并落地 manifest。
     */
    @Operation(summary = "下载图片", description = "按输入图片列表执行批量下载，并输出 manifest 路径")
    @PostMapping("/download_images")
    public DownloadImagesResponse downloadImages(@RequestBody DownloadImagesRequest request) {
        return mcpToolService.downloadImages(request);
    }

    /**
     * 一体化执行提示词生成、搜索、重排与下载。
     */
    @Operation(summary = "一体化搜索下载并解析", description = "执行完整流程：业务意图 -> 提示词 -> 搜索 -> 过滤/重排 -> 下载 -> 多模态解析 -> 落库")
    @PostMapping("/search_and_download")
    public SearchAndDownloadResponse searchAndDownload(@RequestBody SearchAndDownloadRequest request) {
        return mcpToolService.searchAndDownload(request);
    }
}
