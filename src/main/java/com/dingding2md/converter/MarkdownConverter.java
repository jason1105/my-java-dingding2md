package com.dingding2md.converter;

import com.dingding2md.config.AppConfig;
import com.dingding2md.model.DingTalkDocument;
import com.dingding2md.model.DingTalkDocument.Block;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.web.reactive.function.client.WebClient;

@Slf4j
@Component
@RequiredArgsConstructor
public class MarkdownConverter implements DocumentConverter {

    private final AppConfig appConfig;
    private static final Pattern FILENAME_PATTERN = Pattern.compile("[\\\\/:*?\"<>|]");

    @Override
    public String convert(DingTalkDocument document) {
        StringBuilder markdown = new StringBuilder();

        // 添加标题
        if (document.getTitle() != null && !document.getTitle().isEmpty()) {
            markdown.append("# ").append(document.getTitle()).append("\n\n");
        }

        // 转换内容块
        if (document.getBlocks() != null) {
            for (Block block : document.getBlocks()) {
                markdown.append(convertBlock(block, 0));
            }
        } else if (document.getContent() != null) {
            // 如果内容是原始JSON或文本
            markdown.append(document.getContent());
        }

        return markdown.toString();
    }

    private String convertBlock(Block block, int level) {
        if (block == null || block.getType() == null) {
            return "";
        }

        StringBuilder result = new StringBuilder();
        String type = block.getType();
        Map<String, Object> data = block.getData();

        switch (type.toLowerCase()) {
            case "heading":
            case "header":
                result.append(convertHeading(data));
                break;
            case "paragraph":
            case "text":
                result.append(convertParagraph(data));
                break;
            case "bullet_list":
            case "ordered_list":
            case "list":
                result.append(convertList(block, type));
                break;
            case "code":
            case "code_block":
                result.append(convertCodeBlock(data));
                break;
            case "image":
                result.append(convertImage(data));
                break;
            case "table":
                result.append(convertTable(data));
                break;
            case "quote":
            case "blockquote":
                result.append(convertQuote(data));
                break;
            case "divider":
            case "hr":
                result.append("---\n\n");
                break;
            default:
                // 尝试从data中提取文本
                if (data != null && data.containsKey("text")) {
                    result.append(data.get("text")).append("\n\n");
                }
                log.debug("未知块类型: {}", type);
        }

        // 处理子块
        if (block.getChildren() != null && !block.getChildren().isEmpty()) {
            for (Block child : block.getChildren()) {
                result.append(convertBlock(child, level + 1));
            }
        }

        return result.toString();
    }

    private String convertHeading(Map<String, Object> data) {
        if (data == null) return "";
        int level = data.containsKey("level") ? ((Number) data.get("level")).intValue() : 1;
        level = Math.max(1, Math.min(6, level));
        String text = getString(data, "text", "");
        return "#".repeat(level) + " " + text + "\n\n";
    }

    private String convertParagraph(Map<String, Object> data) {
        if (data == null) return "";
        String text = getString(data, "text", "");
        // 处理行内格式
        text = processInlineFormat(text, data);
        return text + "\n\n";
    }

    private String convertList(Block block, String type) {
        StringBuilder result = new StringBuilder();
        List<Block> items = block.getChildren();
        if (items == null || items.isEmpty()) {
            return "";
        }

        boolean ordered = "ordered_list".equalsIgnoreCase(type);
        int index = 1;

        for (Block item : items) {
            String prefix = ordered ? (index++ + ". ") : "- ";
            String text = "";
            if (item.getData() != null) {
                text = getString(item.getData(), "text", "");
            }
            result.append(prefix).append(text).append("\n");
        }
        result.append("\n");
        return result.toString();
    }

    private String convertCodeBlock(Map<String, Object> data) {
        if (data == null) return "```\n```\n\n";
        String language = getString(data, "language", "");
        String code = getString(data, "code", getString(data, "text", ""));
        return "```" + language + "\n" + code + "\n```\n\n";
    }

    private String convertImage(Map<String, Object> data) {
        if (data == null) return "";
        String url = getString(data, "url", getString(data, "src", ""));
        String alt = getString(data, "alt", "image");

        if (url.isEmpty()) {
            return "";
        }

        // 根据配置处理图片
        switch (appConfig.getImageHandling()) {
            case DOWNLOAD:
                url = downloadImage(url, alt);
                break;
            case BASE64:
                url = convertToBase64(url);
                break;
            case KEEP_URL:
            default:
                // 保持原URL
                break;
        }

        return "![" + alt + "](" + url + ")\n\n";
    }

    private String convertTable(Map<String, Object> data) {
        if (data == null) return "";
        StringBuilder result = new StringBuilder();

        @SuppressWarnings("unchecked")
        List<List<String>> rows = (List<List<String>>) data.get("rows");
        if (rows == null || rows.isEmpty()) {
            return "";
        }

        // 表头
        List<String> header = rows.get(0);
        result.append("|");
        for (String cell : header) {
            result.append(" ").append(cell).append(" |");
        }
        result.append("\n");

        // 分隔线
        result.append("|");
        for (int i = 0; i < header.size(); i++) {
            result.append(" --- |");
        }
        result.append("\n");

        // 数据行
        for (int i = 1; i < rows.size(); i++) {
            List<String> row = rows.get(i);
            result.append("|");
            for (String cell : row) {
                result.append(" ").append(cell).append(" |");
            }
            result.append("\n");
        }
        result.append("\n");

        return result.toString();
    }

    private String convertQuote(Map<String, Object> data) {
        if (data == null) return "";
        String text = getString(data, "text", "");
        return "> " + text.replace("\n", "\n> ") + "\n\n";
    }

    private String processInlineFormat(String text, Map<String, Object> data) {
        // 处理粗体、斜体、链接等
        if (data == null) return text;

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> marks = (List<Map<String, Object>>) data.get("marks");
        if (marks == null) return text;

        for (Map<String, Object> mark : marks) {
            String type = getString(mark, "type", "");
            switch (type) {
                case "bold":
                    text = "**" + text + "**";
                    break;
                case "italic":
                    text = "*" + text + "*";
                    break;
                case "code":
                    text = "`" + text + "`";
                    break;
                case "link":
                    String href = getString(mark, "href", "");
                    text = "[" + text + "](" + href + ")";
                    break;
            }
        }
        return text;
    }

    private String getString(Map<String, Object> map, String key, String defaultValue) {
        if (map == null || !map.containsKey(key)) {
            return defaultValue;
        }
        Object value = map.get(key);
        return value != null ? value.toString() : defaultValue;
    }

    private String downloadImage(String url, String alt) {
        try {
            // 创建images目录
            Path outputDir = Path.of(appConfig.getOutput().getPath(), "images");
            Files.createDirectories(outputDir);

            // 生成文件名
            String ext = ".png";
            if (url.contains(".")) {
                String urlExt = url.substring(url.lastIndexOf("."));
                if (urlExt.length() <= 5) {
                    ext = urlExt.split("[?]")[0];
                }
            }
            String fileName = sanitizeFileName(alt) + "_" + System.currentTimeMillis() + ext;
            Path filePath = outputDir.resolve(fileName);

            // 下载图片
            WebClient.create().get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(byte[].class)
                    .block();

            return "images/" + fileName;
        } catch (Exception e) {
            log.warn("图片下载失败: {}", url, e);
            return url;
        }
    }

    private String convertToBase64(String url) {
        try {
            byte[] imageBytes = WebClient.create().get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(byte[].class)
                    .block();
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(imageBytes);
        } catch (Exception e) {
            log.warn("图片转Base64失败: {}", url, e);
            return url;
        }
    }

    @Override
    public String getFileName(DingTalkDocument document) {
        String title = document.getTitle();
        if (title == null || title.isEmpty()) {
            title = "document";
        }
        return sanitizeFileName(title) + ".md";
    }

    private String sanitizeFileName(String name) {
        if (name == null) return "document";
        return FILENAME_PATTERN.matcher(name).replaceAll("_").trim();
    }
}