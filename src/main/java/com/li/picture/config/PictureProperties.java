package com.li.picture.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "picture")
public class PictureProperties {

    private final Pexels pexels = new Pexels();
    private final Llm llm = new Llm();
    private final Download download = new Download();
    private final Filter filter = new Filter();
    private final Generated generated = new Generated();
    private final Multimodal multimodal = new Multimodal();
    private final Generation generation = new Generation();

    public Pexels getPexels() {
        return pexels;
    }

    public Llm getLlm() {
        return llm;
    }

    public Download getDownload() {
        return download;
    }

    public Filter getFilter() {
        return filter;
    }

    public Generated getGenerated() {
        return generated;
    }

    public Multimodal getMultimodal() {
        return multimodal;
    }

    public Generation getGeneration() {
        return generation;
    }

    public static class Pexels {
        private String apiKey = "";
        private String baseUrl = "https://api.pexels.com";
        private int defaultPerPage = 30;
        private int maxPages = 3;

        public String getApiKey() {
            return apiKey;
        }

        public void setApiKey(String apiKey) {
            this.apiKey = apiKey;
        }

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public int getDefaultPerPage() {
            return defaultPerPage;
        }

        public void setDefaultPerPage(int defaultPerPage) {
            this.defaultPerPage = defaultPerPage;
        }

        public int getMaxPages() {
            return maxPages;
        }

        public void setMaxPages(int maxPages) {
            this.maxPages = maxPages;
        }
    }

    public static class Llm {
        private boolean enabled = true;
        private String model = "gpt-4o-mini";
        private String apiKey = "";
        private String baseUrl = "https://dashscope.aliyuncs.com/compatible-mode/v1";

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }

        public String getApiKey() {
            return apiKey;
        }

        public void setApiKey(String apiKey) {
            this.apiKey = apiKey;
        }

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }
    }

    public static class Download {
        private String baseDir = "downloads";
        private int maxConcurrency = 4;
        private int connectTimeoutMs = 5000;
        private int readTimeoutMs = 20000;

        public String getBaseDir() {
            return baseDir;
        }

        public void setBaseDir(String baseDir) {
            this.baseDir = baseDir;
        }

        public int getMaxConcurrency() {
            return maxConcurrency;
        }

        public void setMaxConcurrency(int maxConcurrency) {
            this.maxConcurrency = maxConcurrency;
        }

        public int getConnectTimeoutMs() {
            return connectTimeoutMs;
        }

        public void setConnectTimeoutMs(int connectTimeoutMs) {
            this.connectTimeoutMs = connectTimeoutMs;
        }

        public int getReadTimeoutMs() {
            return readTimeoutMs;
        }

        public void setReadTimeoutMs(int readTimeoutMs) {
            this.readTimeoutMs = readTimeoutMs;
        }
    }

    public static class Filter {
        private int minWidth = 1280;
        private int minHeight = 720;
        private List<String> allowedOrientations = List.of("landscape", "portrait", "square");

        public int getMinWidth() {
            return minWidth;
        }

        public void setMinWidth(int minWidth) {
            this.minWidth = minWidth;
        }

        public int getMinHeight() {
            return minHeight;
        }

        public void setMinHeight(int minHeight) {
            this.minHeight = minHeight;
        }

        public List<String> getAllowedOrientations() {
            return allowedOrientations;
        }

        public void setAllowedOrientations(List<String> allowedOrientations) {
            this.allowedOrientations = allowedOrientations;
        }
    }

    public static class Generated {
        private String baseDir = "generated";

        public String getBaseDir() {
            return baseDir;
        }

        public void setBaseDir(String baseDir) {
            this.baseDir = baseDir;
        }
    }

    public static class Multimodal {
        private String model = "gpt-4o-mini";
        private int timeoutMs = 30000;

        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }

        public int getTimeoutMs() {
            return timeoutMs;
        }

        public void setTimeoutMs(int timeoutMs) {
            this.timeoutMs = timeoutMs;
        }
    }

    public static class Generation {
        private String model = "gpt-image-1";
        private String size = "1024x1024";
        private int timeoutMs = 60000;
        private int maxPerSource = 1;

        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }

        public String getSize() {
            return size;
        }

        public void setSize(String size) {
            this.size = size;
        }

        public int getTimeoutMs() {
            return timeoutMs;
        }

        public void setTimeoutMs(int timeoutMs) {
            this.timeoutMs = timeoutMs;
        }

        public int getMaxPerSource() {
            return maxPerSource;
        }

        public void setMaxPerSource(int maxPerSource) {
            this.maxPerSource = maxPerSource;
        }
    }
}
