package com.li.picture.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.li.picture.config.PictureProperties;
import com.li.picture.model.DownloadImagesRequest;
import com.li.picture.model.DownloadImagesResponse;
import com.li.picture.model.DownloadRecord;
import com.li.picture.model.ManifestData;
import com.li.picture.model.SearchImageItem;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class ImageDownloadService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final DateTimeFormatter TS_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final PictureProperties properties;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public ImageDownloadService(PictureProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofMillis(properties.getDownload().getConnectTimeoutMs()))
            .build();
    }

    public DownloadImagesResponse download(DownloadImagesRequest request, List<String> queryContext) {
        String taskId = StringUtils.hasText(request.getTaskId()) ? request.getTaskId() : UUID.randomUUID().toString();
        int maxDownloads = request.getMaxDownloads() == null ? 20 : Math.max(1, request.getMaxDownloads());
        Path taskDir = buildTaskDir(taskId, request.getTargetDir());

        int downloaded = 0;
        int skipped = 0;
        int failed = 0;
        int rank = 1;
        List<DownloadRecord> records = new ArrayList<>();

        for (SearchImageItem item : request.getItems()) {
            if (downloaded >= maxDownloads) {
                break;
            }
            Path filePath = taskDir.resolve(rank + "_" + item.getImageId() + ".jpg");
            if (Files.exists(filePath)) {
                skipped++;
                rank++;
                continue;
            }
            try {
                HttpRequest httpRequest = HttpRequest.newBuilder(URI.create(item.getDownloadUrl()))
                    .timeout(Duration.ofMillis(properties.getDownload().getReadTimeoutMs()))
                    .GET()
                    .build();
                HttpResponse<byte[]> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofByteArray());
                if (response.statusCode() >= 300) {
                    failed++;
                    rank++;
                    continue;
                }
                Files.write(filePath, response.body());
                downloaded++;
                records.add(buildRecord(item, filePath, "downloaded"));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                failed++;
            } catch (IOException e) {
                failed++;
            }
            rank++;
        }

        Path manifestPath = taskDir.resolve("manifest.json");
        writeManifest(manifestPath, taskId, queryContext, records);

        DownloadImagesResponse response = new DownloadImagesResponse();
        response.setDownloadedCount(downloaded);
        response.setSkippedCount(skipped);
        response.setFailedCount(failed);
        response.setManifestPath(manifestPath.toString());
        return response;
    }

    private Path buildTaskDir(String taskId, String targetDir) {
        try {
            String baseDir = StringUtils.hasText(targetDir) ? targetDir : properties.getDownload().getBaseDir();
            Path dir = Paths.get(baseDir, DATE_FORMAT.format(LocalDate.now()), taskId);
            Files.createDirectories(dir);
            return dir;
        } catch (IOException e) {
            throw new IllegalStateException("创建下载目录失败", e);
        }
    }

    private void writeManifest(Path path, String taskId, List<String> queryContext, List<DownloadRecord> records) {
        ManifestData data = new ManifestData();
        data.setTaskId(taskId);
        data.setSource("pexels");
        data.setGeneratedAt(TS_FORMAT.format(LocalDateTime.now()));
        data.setQueryContext(queryContext);
        data.setDownloads(records);
        try {
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(path.toFile(), data);
        } catch (IOException e) {
            throw new IllegalStateException("写入 manifest 失败", e);
        }
    }

    private DownloadRecord buildRecord(SearchImageItem item, Path filePath, String status) {
        DownloadRecord record = new DownloadRecord();
        record.setImageId(item.getImageId());
        record.setLocalPath(filePath.toString());
        record.setSourcePageUrl(item.getSourcePageUrl());
        record.setDownloadUrl(item.getDownloadUrl());
        record.setPhotographer(item.getPhotographer());
        record.setWidth(item.getWidth());
        record.setHeight(item.getHeight());
        record.setDownloadedAt(TS_FORMAT.format(LocalDateTime.now()));
        record.setStatus(status);
        return record;
    }
}
