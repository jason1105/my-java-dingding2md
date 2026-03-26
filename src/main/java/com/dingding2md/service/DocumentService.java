package com.dingding2md.service;

import com.dingding2md.client.DingTalkClient;
import com.dingding2md.config.AppConfig;
import com.dingding2md.converter.DocumentConverter;
import com.dingding2md.model.ConvertResult;
import com.dingding2md.model.DingTalkDocument;
import com.dingding2md.model.DingTalkToken;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentService {

    private final DingTalkClient dingTalkClient;
    private final DocumentConverter documentConverter;
    private final AppConfig appConfig;

    // 缓存access_token
    private String cachedToken;
    private long tokenExpireTime;

    /**
     * 转换钉钉文档为Markdown
     */
    public ConvertResult convertToMarkdown(String docUrl) {
        return convertToMarkdown(docUrl, null);
    }

    /**
     * 转换钉钉文档为Markdown
     */
    public ConvertResult convertToMarkdown(String docUrl, String docId) {
        try {
            // 获取access_token
            String accessToken = getAccessToken();
            if (accessToken == null) {
                return ConvertResult.failure("获取access_token失败");
            }

            // 提取文档ID
            if (docId == null || docId.isEmpty()) {
                docId = dingTalkClient.extractDocIdFromUrl(docUrl);
            }
            if (docId == null || docId.isEmpty()) {
                return ConvertResult.failure("无法从URL提取文档ID，请直接提供docId参数");
            }

            // 获取文档内容
            DingTalkDocument document = dingTalkClient.getDocument(accessToken, docId);
            if (document == null || !document.isSuccess()) {
                String errorMsg = document != null ? document.getErrmsg() : "获取文档失败";
                return ConvertResult.failure(errorMsg);
            }

            // 转换为Markdown
            String markdown = documentConverter.convert(document);
            String fileName = documentConverter.getFileName(document);

            return ConvertResult.success(markdown, fileName);

        } catch (Exception e) {
            log.error("转换文档失败", e);
            return ConvertResult.failure("转换失败: " + e.getMessage());
        }
    }

    /**
     * 转换并保存到文件
     */
    public ConvertResult convertAndSave(String docUrl) {
        return convertAndSave(docUrl, null, null);
    }

    /**
     * 转换并保存到指定目录
     */
    public ConvertResult convertAndSave(String docUrl, String outputDir) {
        return convertAndSave(docUrl, null, outputDir);
    }

    /**
     * 转换并保存到文件
     */
    public ConvertResult convertAndSave(String docUrl, String docId, String outputDir) {
        ConvertResult result = convertToMarkdown(docUrl, docId);
        if (!result.isSuccess()) {
            return result;
        }

        try {
            // 确定输出目录
            if (outputDir == null || outputDir.isEmpty()) {
                outputDir = appConfig.getOutput().getPath();
            }

            // 创建输出目录
            Path outputPath = Path.of(outputDir);
            Files.createDirectories(outputPath);

            // 写入文件
            Path filePath = outputPath.resolve(result.getFileName());
            Files.writeString(filePath, result.getMarkdown());

            log.info("文件已保存: {}", filePath.toAbsolutePath());
            return result;

        } catch (IOException e) {
            log.error("保存文件失败", e);
            return ConvertResult.failure("保存文件失败: " + e.getMessage());
        }
    }

    /**
     * 获取access_token（带缓存）
     */
    private synchronized String getAccessToken() {
        // 检查缓存
        if (cachedToken != null && System.currentTimeMillis() < tokenExpireTime) {
            return cachedToken;
        }

        // 获取新token
        DingTalkToken token = dingTalkClient.getAccessToken();
        if (token != null && token.isSuccess()) {
            cachedToken = token.getAccessToken();
            // 提前5分钟过期
            tokenExpireTime = System.currentTimeMillis() + (token.getExpiresIn() - 300) * 1000;
            return cachedToken;
        }

        log.error("获取access_token失败: {}", token != null ? token.getErrmsg() : "未知错误");
        return null;
    }
}