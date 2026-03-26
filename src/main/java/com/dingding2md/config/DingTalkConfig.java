package com.dingding2md.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "dingtalk")
public class DingTalkConfig {

    private String appKey;
    private String appSecret;
    private ApiConfig api = new ApiConfig();

    @Data
    public static class ApiConfig {
        private String baseUrl = "https://oapi.dingtalk.com";
        private int timeout = 30000;
    }
}