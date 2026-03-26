package com.dingding2md.client;

import com.dingding2md.config.DingTalkConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DingTalkClientTest {

    private DingTalkClient client;
    private DingTalkConfig config;

    @BeforeEach
    void setUp() {
        config = new DingTalkConfig();
        config.setAppKey("test-key");
        config.setAppSecret("test-secret");
        DingTalkConfig.ApiConfig apiConfig = new DingTalkConfig.ApiConfig();
        apiConfig.setBaseUrl("https://oapi.dingtalk.com");
        apiConfig.setTimeout(30000);
        config.setApi(apiConfig);

        client = new DingTalkClient(config);
    }

    @Test
    void testExtractDocIdFromUrlWithDocIdParam() {
        String url = "https://dingtalk.com/doc?docId=abc123";

        String docId = client.extractDocIdFromUrl(url);

        assertEquals("abc123", docId);
    }

    @Test
    void testExtractDocIdFromUrlWithPath() {
        String url = "https://dingtalk.com/doc/xyz789";

        String docId = client.extractDocIdFromUrl(url);

        assertEquals("xyz789", docId);
    }

    @Test
    void testExtractDocIdFromUrlWithQueryParams() {
        String url = "https://dingtalk.com/doc?docId=abc123&other=param";

        String docId = client.extractDocIdFromUrl(url);

        assertEquals("abc123", docId);
    }

    @Test
    void testExtractDocIdFromNullUrl() {
        String docId = client.extractDocIdFromUrl(null);
        assertNull(docId);

        docId = client.extractDocIdFromUrl("");
        assertNull(docId);
    }
}