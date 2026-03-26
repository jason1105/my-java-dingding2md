package com.dingding2md.client;

import com.dingding2md.config.DingTalkConfig;
import com.dingding2md.model.DingTalkDocument;
import com.dingding2md.model.DingTalkToken;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Slf4j
@Component
@RequiredArgsConstructor
public class DingTalkClient {

    private final DingTalkConfig config;
    private WebClient webClient;

    private WebClient getWebClient() {
        if (webClient == null) {
            webClient = WebClient.builder()
                    .baseUrl(config.getApi().getBaseUrl())
                    .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(10 * 1024 * 1024))
                    .build();
        }
        return webClient;
    }

    /**
     * 获取企业访问凭证 (access_token)
     */
    public DingTalkToken getAccessToken() {
        log.info("获取钉钉access_token");
        return getWebClient().get()
                .uri(uriBuilder -> uriBuilder
                        .path("/gettoken")
                        .queryParam("appkey", config.getAppKey())
                        .queryParam("appsecret", config.getAppSecret())
                        .build())
                .retrieve()
                .bodyToMono(DingTalkToken.class)
                .timeout(Duration.ofMillis(config.getApi().getTimeout()))
                .block();
    }

    /**
     * 根据文档ID获取文档内容
     */
    public DingTalkDocument getDocument(String accessToken, String docId) {
        log.info("获取文档内容: {}", docId);
        return getWebClient().get()
                .uri(uriBuilder -> uriBuilder
                        .path("/doc/get")
                        .queryParam("access_token", accessToken)
                        .queryParam("doc_id", docId)
                        .build())
                .retrieve()
                .bodyToMono(DingTalkDocument.class)
                .timeout(Duration.ofMillis(config.getApi().getTimeout()))
                .block();
    }

    /**
     * 从URL中提取文档ID
     * 钉钉文档URL格式: https://xxx.dingtalk.com/xxx?docId=xxx 或 /doc/xxx
     */
    public String extractDocIdFromUrl(String url) {
        if (url == null || url.isEmpty()) {
            return null;
        }
        // 尝试从查询参数中提取
        if (url.contains("docId=")) {
            int start = url.indexOf("docId=") + 6;
            int end = url.indexOf("&", start);
            if (end == -1) {
                end = url.length();
            }
            return url.substring(start, end);
        }
        // 尝试从路径中提取 /doc/xxx
        if (url.contains("/doc/")) {
            int start = url.lastIndexOf("/doc/") + 5;
            int end = url.indexOf("?", start);
            if (end == -1) {
                end = url.length();
            }
            return url.substring(start, end);
        }
        return null;
    }
}