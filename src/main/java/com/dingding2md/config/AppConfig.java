package com.dingding2md.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "app")
public class AppConfig {

    private String mode = "server";
    private OutputConfig output = new OutputConfig();
    private ImageHandling imageHandling = ImageHandling.DOWNLOAD;
    private ServerConfig server = new ServerConfig();

    @Data
    public static class OutputConfig {
        private String path = "./output";
    }

    @Data
    public static class ServerConfig {
        private int port = 8080;
    }

    public enum ImageHandling {
        DOWNLOAD,
        KEEP_URL,
        BASE64
    }
}