package com.li.picture.orchestrator;

import com.li.picture.config.PictureProperties;
import com.li.picture.model.GeneratePromptRequest;
import com.li.picture.model.GeneratedPrompt;
import com.li.picture.model.SearchImageItem;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class LlmOrchestratorService {

    private final PictureProperties pictureProperties;

    public LlmOrchestratorService(PictureProperties pictureProperties) {
        this.pictureProperties = pictureProperties;
    }

    public GeneratedPrompt generatePrompt(GeneratePromptRequest request) {
        GeneratedPrompt prompt = new GeneratedPrompt();
        String description = safeText(request.getBusinessDescription());
        String styleHint = safeText(request.getStyleHint());

        String merged = (description + " " + styleHint).trim();
        String normalized = merged.toLowerCase(Locale.ROOT);
        int maxQueryCount = request.getMaxQueryCount() == null ? 5 : Math.max(1, request.getMaxQueryCount());

        Set<String> queries = new LinkedHashSet<>();
        if (StringUtils.hasText(merged)) {
            queries.add(merged);
            queries.add(normalized.replace("，", " ").replace(",", " ").trim());
        }
        for (String token : splitWords(normalized)) {
            if (token.length() >= 3) {
                queries.add(token);
            }
            if (queries.size() >= maxQueryCount) {
                break;
            }
        }

        List<String> queryList = new ArrayList<>(queries);
        if (queryList.isEmpty()) {
            queryList.add("business team meeting");
        }

        prompt.setPrimaryQuery(queryList.get(0));
        prompt.setExpandedQueries(queryList.stream().skip(1).limit(Math.max(0, maxQueryCount - 1)).toList());
        prompt.setNegativeKeywords(List.of("illustration", "cartoon", "3d render"));
        prompt.setOrientationHint(detectOrientation(normalized));
        return prompt;
    }

    public List<SearchImageItem> rerank(String businessDescription, List<SearchImageItem> candidates) {
        String normalizedDesc = safeText(businessDescription).toLowerCase(Locale.ROOT);
        List<String> keywords = splitWords(normalizedDesc);
        for (SearchImageItem item : candidates) {
            double score = 0.0;
            String info = (safeText(item.getPhotographer()) + " " + safeText(item.getSourcePageUrl())).toLowerCase(Locale.ROOT);
            for (String keyword : keywords) {
                if (info.contains(keyword)) {
                    score += 1.0;
                }
            }
            if (item.getWidth() >= pictureProperties.getFilter().getMinWidth()) {
                score += 0.3;
            }
            if (item.getHeight() >= pictureProperties.getFilter().getMinHeight()) {
                score += 0.3;
            }
            item.setRelevanceScore(score);
        }
        return candidates.stream()
            .sorted(Comparator.comparingDouble(SearchImageItem::getRelevanceScore).reversed())
            .toList();
    }

    private List<String> splitWords(String text) {
        if (!StringUtils.hasText(text)) {
            return List.of();
        }
        return Arrays.stream(text.split("[\\s_\\-]+"))
            .map(String::trim)
            .filter(token -> token.length() >= 2)
            .distinct()
            .toList();
    }

    private String detectOrientation(String description) {
        if (description.contains("portrait") || description.contains("竖图")) {
            return "portrait";
        }
        if (description.contains("square") || description.contains("方图")) {
            return "square";
        }
        return "landscape";
    }

    private String safeText(String text) {
        return text == null ? "" : text.trim();
    }
}
