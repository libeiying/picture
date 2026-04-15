package com.li.picture.mcp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.li.picture.config.PictureProperties;
import com.li.picture.entity.GeneratedImageRecordEntity;
import com.li.picture.model.DownloadRecord;
import com.li.picture.model.DownloadImagesRequest;
import com.li.picture.model.DownloadImagesResponse;
import com.li.picture.model.GeneratePromptRequest;
import com.li.picture.model.GeneratedImageRecordView;
import com.li.picture.model.GeneratedPrompt;
import com.li.picture.model.ImageDescriptionResult;
import com.li.picture.model.ManifestData;
import com.li.picture.model.SearchAndDownloadRequest;
import com.li.picture.model.SearchAndDownloadResponse;
import com.li.picture.model.SearchImageItem;
import com.li.picture.model.SearchImagesRequest;
import com.li.picture.model.SearchImagesResponse;
import com.li.picture.orchestrator.LlmOrchestratorService;
import com.li.picture.service.GeneratedImageRecordService;
import com.li.picture.service.ImageDownloadService;
import com.li.picture.service.ImageFilterService;
import com.li.picture.service.MultimodalImageService;
import com.li.picture.service.PexelsSearchService;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class McpToolService {

    private static final Logger log = LoggerFactory.getLogger(McpToolService.class);

    private final LlmOrchestratorService llmOrchestratorService;
    private final PexelsSearchService pexelsSearchService;
    private final ImageFilterService imageFilterService;
    private final ImageDownloadService imageDownloadService;
    private final MultimodalImageService multimodalImageService;
    private final GeneratedImageRecordService generatedImageRecordService;
    private final ObjectMapper objectMapper;
    private final PictureProperties properties;

    public McpToolService(
        LlmOrchestratorService llmOrchestratorService,
        PexelsSearchService pexelsSearchService,
        ImageFilterService imageFilterService,
        ImageDownloadService imageDownloadService,
        MultimodalImageService multimodalImageService,
        GeneratedImageRecordService generatedImageRecordService,
        ObjectMapper objectMapper,
        PictureProperties properties
    ) {
        this.llmOrchestratorService = llmOrchestratorService;
        this.pexelsSearchService = pexelsSearchService;
        this.imageFilterService = imageFilterService;
        this.imageDownloadService = imageDownloadService;
        this.multimodalImageService = multimodalImageService;
        this.generatedImageRecordService = generatedImageRecordService;
        this.objectMapper = objectMapper;
        this.properties = properties;
    }

    public GeneratedPrompt generateSearchPrompt(GeneratePromptRequest request) {
        return llmOrchestratorService.generatePrompt(request);
    }

    public SearchImagesResponse searchImages(SearchImagesRequest request) {
        int page = request.getPage() == null ? 1 : request.getPage();
        int perPage = request.getPerPage() == null ? properties.getPexels().getDefaultPerPage() : request.getPerPage();
        return pexelsSearchService.search(request.getQuery(), page, perPage, request.getOrientation());
    }

    public DownloadImagesResponse downloadImages(DownloadImagesRequest request) {
        return imageDownloadService.download(request, List.of("manual-download"));
    }

    public SearchAndDownloadResponse searchAndDownload(SearchAndDownloadRequest request) {
        String taskId = StringUtils.hasText(request.getTaskId()) ? request.getTaskId() : UUID.randomUUID().toString();
        GeneratePromptRequest promptRequest = new GeneratePromptRequest();
        promptRequest.setBusinessDescription(request.getBusinessDescription());
        promptRequest.setStyleHint(request.getStyleHint());
        promptRequest.setMaxQueryCount(properties.getPexels().getMaxPages());
        GeneratedPrompt prompt = llmOrchestratorService.generatePrompt(promptRequest);

        log.info(
            "Prompt generated. taskId={}, businessDescription={}, styleHint={}, primaryQuery={}, expandedQueries={}, negativeKeywords={}, orientationHint={}",
            taskId,
            request.getBusinessDescription(),
            request.getStyleHint(),
            prompt.getPrimaryQuery(),
            prompt.getExpandedQueries(),
            prompt.getNegativeKeywords(),
            prompt.getOrientationHint()
        );

        List<String> queries = new ArrayList<>();
        queries.add(prompt.getPrimaryQuery());
        queries.addAll(prompt.getExpandedQueries());
        log.info("Search queries ready. taskId={}, queries={}", taskId, queries);

        List<SearchImageItem> allItems = new ArrayList<>();
        for (String query : queries) {
            SearchImagesResponse result = pexelsSearchService.search(query, 1, properties.getPexels().getDefaultPerPage(), chooseOrientation(request, prompt));
            allItems.addAll(result.getItems());
            log.info("Search finished. taskId={}, query={}, resultCount={}", taskId, query, result.getItems().size());
        }

        List<SearchImageItem> filtered = imageFilterService.filter(
            allItems,
            request.getMinWidth(),
            request.getMinHeight(),
            chooseOrientation(request, prompt)
        );
        log.info("Filter finished. taskId={}, beforeCount={}, afterCount={}", taskId, allItems.size(), filtered.size());
        List<SearchImageItem> reranked = llmOrchestratorService.rerank(request.getBusinessDescription(), filtered);
        log.info("Rerank finished. taskId={}, rerankedCount={}", taskId, reranked.size());

        DownloadImagesRequest downloadRequest = new DownloadImagesRequest();
        downloadRequest.setTaskId(taskId);
        downloadRequest.setItems(reranked);
        downloadRequest.setMaxDownloads(request.getMaxDownloads());
        DownloadImagesResponse downloadResponse = imageDownloadService.download(downloadRequest, queries);
        log.info(
            "Download finished. taskId={}, downloadedCount={}, skippedCount={}, failedCount={}, manifestPath={}",
            taskId,
            downloadResponse.getDownloadedCount(),
            downloadResponse.getSkippedCount(),
            downloadResponse.getFailedCount(),
            downloadResponse.getManifestPath()
        );

        SearchAndDownloadResponse response = new SearchAndDownloadResponse();
        response.setQueriesUsed(queries);
        response.setSearchedCount(allItems.size());
        response.setDownloadSummary(downloadResponse);
        response.setManifestPath(downloadResponse.getManifestPath());
        GeneratedFlowResult generatedFlowResult = runDescribeAndPersist(taskId, request, downloadResponse);
        response.setGeneratedSuccessCount(generatedFlowResult.successCount());
        response.setGeneratedFailedCount(generatedFlowResult.failedCount());
        response.setPersistedCount(generatedFlowResult.persistedCount());
        if (Boolean.FALSE.equals(request.getIncludeGeneratedInResponse())) {
            response.setGeneratedRecords(List.of());
        } else {
            response.setGeneratedRecords(generatedFlowResult.views());
        }
        return response;
    }

    private String chooseOrientation(SearchAndDownloadRequest request, GeneratedPrompt prompt) {
        if (StringUtils.hasText(request.getOrientation())) {
            return request.getOrientation();
        }
        return prompt.getOrientationHint();
    }

    private GeneratedFlowResult runDescribeAndPersist(
        String taskId,
        SearchAndDownloadRequest request,
        DownloadImagesResponse downloadResponse
    ) {
        ManifestData manifestData = readManifest(downloadResponse.getManifestPath());
        List<GeneratedImageRecordEntity> entities = new ArrayList<>();
        int success = 0;
        int failed = 0;

        for (DownloadRecord source : manifestData.getDownloads()) {
            if (!"downloaded".equalsIgnoreCase(source.getStatus())) {
                continue;
            }
            GeneratedImageRecordEntity entity = new GeneratedImageRecordEntity();
            entity.setTaskId(taskId);
            entity.setSourceImageId(source.getImageId());
            entity.setSourceLocalPath(source.getLocalPath());
            entity.setSourcePageUrl(source.getSourcePageUrl());
            entity.setCreatedAt(LocalDateTime.now());
            entity.setUpdatedAt(LocalDateTime.now());
            try {
                ImageDescriptionResult description = multimodalImageService.describeImage(
                    Paths.get(source.getLocalPath()),
                    request.getBusinessDescription()
                );
                entity.setImageCaption(description.getCaption());
                entity.setImageTags(String.join(",", description.getTags()));
                entity.setGenerationPrompt(buildDescriptionPrompt(request, description));
                entity.setStatus("success");
                success++;
            } catch (Exception ex) {
                entity.setStatus("failed");
                entity.setErrorMessage(ex.getMessage());
                failed++;
                log.warn(
                    "Describe flow failed. taskId={}, sourceImageId={}, error={}",
                    taskId,
                    source.getImageId(),
                    ex.getMessage()
                );
            }
            entities.add(entity);
        }

        int persisted = entities.isEmpty() ? 0 : generatedImageRecordService.saveBatch(entities);
        List<GeneratedImageRecordView> views = entities.stream().map(this::toView).collect(Collectors.toList());
        log.info(
            "Describe and persist finished. taskId={}, sourceCount={}, describeSuccess={}, describeFailed={}, persistedCount={}",
            taskId,
            manifestData.getDownloads().size(),
            success,
            failed,
            persisted
        );
        return new GeneratedFlowResult(success, failed, persisted, views);
    }

    private ManifestData readManifest(String manifestPath) {
        try {
            return objectMapper.readValue(Paths.get(manifestPath).toFile(), ManifestData.class);
        } catch (Exception ex) {
            throw new IllegalStateException("读取 manifest 失败: " + manifestPath, ex);
        }
    }

    private String buildDescriptionPrompt(SearchAndDownloadRequest request, ImageDescriptionResult description) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请解析素材图内容并给出结构化描述。");
        if (StringUtils.hasText(request.getBusinessDescription())) {
            prompt.append("业务描述：").append(request.getBusinessDescription()).append("。");
        }
        if (StringUtils.hasText(request.getStyleHint())) {
            prompt.append("风格：").append(request.getStyleHint()).append("。");
        }
        if (StringUtils.hasText(description.getCaption())) {
            prompt.append("参考素材描述：").append(description.getCaption()).append("。");
        }
        return prompt.toString();
    }

    private GeneratedImageRecordView toView(GeneratedImageRecordEntity entity) {
        GeneratedImageRecordView view = new GeneratedImageRecordView();
        view.setId(entity.getId());
        view.setTaskId(entity.getTaskId());
        view.setSourceImageId(entity.getSourceImageId());
        view.setSourceLocalPath(entity.getSourceLocalPath());
        view.setSourcePageUrl(entity.getSourcePageUrl());
        view.setImageCaption(entity.getImageCaption());
        view.setGenerationPrompt(entity.getGenerationPrompt());
        view.setGeneratedImageUrl(entity.getGeneratedImageUrl());
        view.setGeneratedLocalPath(entity.getGeneratedLocalPath());
        view.setStatus(entity.getStatus());
        view.setErrorMessage(entity.getErrorMessage());
        return view;
    }

    private record GeneratedFlowResult(
        int successCount,
        int failedCount,
        int persistedCount,
        List<GeneratedImageRecordView> views
    ) {
    }
}
