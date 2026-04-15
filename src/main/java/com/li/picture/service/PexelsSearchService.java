package com.li.picture.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.li.picture.config.PictureProperties;
import com.li.picture.model.SearchImageItem;
import com.li.picture.model.SearchImagesResponse;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class PexelsSearchService {

    private final PictureProperties properties;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public PexelsSearchService(PictureProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofMillis(properties.getDownload().getConnectTimeoutMs()))
            .build();
    }

    public SearchImagesResponse search(String query, int page, int perPage, String orientation) {
        if (!StringUtils.hasText(properties.getPexels().getApiKey())) {
            throw new IllegalStateException("PEXELS_API_KEY 未配置，无法调用 Pexels API。");
        }
        try {
            String url = buildUrl(query, page, perPage, orientation);
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .GET()
                .timeout(Duration.ofMillis(properties.getDownload().getReadTimeoutMs()))
                .header("Authorization", properties.getPexels().getApiKey())
                .header("Accept", "application/json")
                .header("User-Agent", "picture-mcp/1.0")
                .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 300) {
                String body = response.body() == null ? "" : response.body().trim();
                if (response.statusCode() == 401 || response.statusCode() == 403) {
                    throw new IllegalStateException(
                        "Pexels 鉴权失败（status=" + response.statusCode() + "）。请检查：1) API Key 是否正确且有效；2) base-url 必须为 https://api.pexels.com；3) Key 是否有调用权限。响应体: " + body
                    );
                }
                throw new IllegalStateException("Pexels API 调用失败，status=" + response.statusCode() + "，响应体: " + body);
            }
            return parseResponse(response.body());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("调用 Pexels API 异常: " + e.getMessage(), e);
        } catch (IOException e) {
            throw new IllegalStateException("调用 Pexels API 异常: " + e.getMessage(), e);
        }
    }

    private String buildUrl(String query, int page, int perPage, String orientation) {
        String baseUrl = normalizeBaseUrl(properties.getPexels().getBaseUrl());
        StringBuilder builder = new StringBuilder(baseUrl)
            .append("/v1/search?query=")
            .append(URLEncoder.encode(query, StandardCharsets.UTF_8))
            .append("&page=")
            .append(page)
            .append("&per_page=")
            .append(perPage);
        if (StringUtils.hasText(orientation)) {
            builder.append("&orientation=").append(URLEncoder.encode(orientation, StandardCharsets.UTF_8));
        }
        return builder.toString();
    }

    private String normalizeBaseUrl(String configuredBaseUrl) {
        String baseUrl = StringUtils.hasText(configuredBaseUrl) ? configuredBaseUrl.trim() : "https://api.pexels.com";
        if (baseUrl.contains("www.pexels.com")) {
            return "https://api.pexels.com";
        }
        return baseUrl;
    }

    private SearchImagesResponse parseResponse(String body) throws IOException {
        JsonNode root = objectMapper.readTree(body);
        SearchImagesResponse response = new SearchImagesResponse();
        response.setTotalResults(root.path("total_results").asInt(0));
        List<SearchImageItem> items = new ArrayList<>();
        for (JsonNode photo : root.path("photos")) {
            SearchImageItem item = new SearchImageItem();
            item.setImageId(photo.path("id").asLong());
            item.setPhotographer(photo.path("photographer").asText(""));
            item.setSourcePageUrl(photo.path("url").asText(""));
            item.setWidth(photo.path("width").asInt(0));
            item.setHeight(photo.path("height").asInt(0));
            item.setAvgColor(photo.path("avg_color").asText(""));
            item.setDownloadUrl(photo.path("src").path("medium").asText(""));
            item.setOrientation(resolveOrientation(item.getWidth(), item.getHeight()));
            items.add(item);
        }
        response.setItems(items);
        return response;
    }

    private String resolveOrientation(int width, int height) {
        if (width == height) {
            return "square";
        }
        return width > height ? "landscape" : "portrait";
    }
}
