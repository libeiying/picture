package com.li.picture.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.li.picture.config.PictureProperties;
import com.li.picture.model.ImageDescriptionResult;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class MultimodalImageService {
    private static final String DEFAULT_COMPATIBLE_BASE_URL = "https://dashscope.aliyuncs.com/compatible-mode/v1";

    private final PictureProperties properties;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public MultimodalImageService(PictureProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofMillis(properties.getDownload().getConnectTimeoutMs()))
            .build();
    }

    public ImageDescriptionResult describeImage(Path localImagePath, String businessDescription) {
        if (!StringUtils.hasText(properties.getLlm().getApiKey())) {
            return buildFallbackDescription(localImagePath, businessDescription);
        }
        try {
            String mimeType = Files.probeContentType(localImagePath);
            if (!StringUtils.hasText(mimeType)) {
                mimeType = "image/jpeg";
            }
            String base64Image = Base64.getEncoder().encodeToString(Files.readAllBytes(localImagePath));
            String prompt = "请描述这张图片的主体、场景、风格，返回简洁中文描述。";
            if (StringUtils.hasText(businessDescription)) {
                prompt += "业务意图：" + businessDescription;
            }

            String payload = objectMapper.createObjectNode()
                .put("model", properties.getMultimodal().getModel())
                .set("messages", objectMapper.createArrayNode()
                    .add(objectMapper.createObjectNode()
                        .put("role", "user")
                        .set("content", objectMapper.createArrayNode()
                            .add(objectMapper.createObjectNode().put("type", "text").put("text", prompt))
                            .add(objectMapper.createObjectNode().put("type", "image_url")
                                .set("image_url", objectMapper.createObjectNode()
                                    .put("url", "data:" + mimeType + ";base64," + base64Image)))))
                )
                .toString();

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(appendPath(resolveBaseUrl(), "/chat/completions")))
                .timeout(Duration.ofMillis(properties.getMultimodal().getTimeoutMs()))
                .header("Authorization", "Bearer " + properties.getLlm().getApiKey())
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload))
                .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 300) {
                return buildFallbackDescription(localImagePath, businessDescription);
            }
            JsonNode root = objectMapper.readTree(response.body());
            String caption = root.path("choices").path(0).path("message").path("content").asText();
            if (!StringUtils.hasText(caption)) {
                caption = "图片内容描述生成失败，使用业务描述作为替代。";
            }
            ImageDescriptionResult result = new ImageDescriptionResult();
            result.setCaption(caption.trim());
            result.setTags(extractTags(caption));
            return result;
        } catch (Exception ex) {
            return buildFallbackDescription(localImagePath, businessDescription);
        }
    }

    private ImageDescriptionResult buildFallbackDescription(Path localImagePath, String businessDescription) {
        String fileName = localImagePath == null ? "unknown.jpg" : localImagePath.getFileName().toString();
        ImageDescriptionResult result = new ImageDescriptionResult();
        result.setCaption("素材图 " + fileName + "，按业务意图进行重绘。意图：" + businessDescription);
        result.setTags(extractTags(businessDescription));
        return result;
    }

    private List<String> extractTags(String text) {
        List<String> tags = new ArrayList<>();
        if (!StringUtils.hasText(text)) {
            return tags;
        }
        String normalized = text.replace("，", " ").replace(",", " ").replace("。", " ");
        for (String token : normalized.split("\\s+")) {
            String trimmed = token.trim();
            if (trimmed.length() >= 2 && tags.stream().noneMatch(trimmed::equalsIgnoreCase)) {
                tags.add(trimmed);
            }
            if (tags.size() >= 8) {
                break;
            }
        }
        return tags;
    }

    private String appendPath(String baseUrl, String path) {
        String trimmed = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        return trimmed + path;
    }

    private String resolveBaseUrl() {
        String configured = properties.getLlm().getBaseUrl();
        if (StringUtils.hasText(configured)) {
            return configured;
        }
        return DEFAULT_COMPATIBLE_BASE_URL;
    }
}
