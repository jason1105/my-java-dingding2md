package com.dingding2md.converter;

import com.dingding2md.config.AppConfig;
import com.dingding2md.model.DingTalkDocument;
import com.dingding2md.model.DingTalkDocument.Block;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class MarkdownConverterTest {

    private MarkdownConverter converter;
    private AppConfig appConfig;

    @BeforeEach
    void setUp() {
        appConfig = new AppConfig();
        appConfig.setImageHandling(AppConfig.ImageHandling.KEEP_URL);
        converter = new MarkdownConverter(appConfig);
    }

    @Test
    void testConvertWithTitle() {
        DingTalkDocument doc = new DingTalkDocument();
        doc.setTitle("测试文档");

        String result = converter.convert(doc);

        assertTrue(result.startsWith("# 测试文档"));
    }

    @Test
    void testConvertHeading() {
        DingTalkDocument doc = new DingTalkDocument();
        Block block = new Block();
        block.setType("heading");
        block.setData(Map.of("level", 2, "text", "二级标题"));
        doc.setBlocks(List.of(block));

        String result = converter.convert(doc);

        assertTrue(result.contains("## 二级标题"));
    }

    @Test
    void testConvertParagraph() {
        DingTalkDocument doc = new DingTalkDocument();
        Block block = new Block();
        block.setType("paragraph");
        block.setData(Map.of("text", "这是一段文字"));
        doc.setBlocks(List.of(block));

        String result = converter.convert(doc);

        assertTrue(result.contains("这是一段文字"));
    }

    @Test
    void testConvertCodeBlock() {
        DingTalkDocument doc = new DingTalkDocument();
        Block block = new Block();
        block.setType("code_block");
        block.setData(Map.of("language", "java", "code", "public class Test {}"));
        doc.setBlocks(List.of(block));

        String result = converter.convert(doc);

        assertTrue(result.contains("```java"));
        assertTrue(result.contains("public class Test {}"));
    }

    @Test
    void testConvertImage() {
        DingTalkDocument doc = new DingTalkDocument();
        Block block = new Block();
        block.setType("image");
        block.setData(Map.of("url", "https://example.com/image.png", "alt", "测试图片"));
        doc.setBlocks(List.of(block));

        String result = converter.convert(doc);

        assertTrue(result.contains("![测试图片](https://example.com/image.png)"));
    }

    @Test
    void testConvertTable() {
        DingTalkDocument doc = new DingTalkDocument();
        Block block = new Block();
        block.setType("table");
        block.setData(Map.of("rows", List.of(
                List.of("姓名", "年龄"),
                List.of("张三", "25")
        )));
        doc.setBlocks(List.of(block));

        String result = converter.convert(doc);

        assertTrue(result.contains("| 姓名 | 年龄 |"));
        assertTrue(result.contains("| 张三 | 25 |"));
    }

    @Test
    void testGetFileName() {
        DingTalkDocument doc = new DingTalkDocument();
        doc.setTitle("我的文档");

        String fileName = converter.getFileName(doc);

        assertEquals("我的文档.md", fileName);
    }

    @Test
    void testGetFileNameWithSpecialChars() {
        DingTalkDocument doc = new DingTalkDocument();
        doc.setTitle("文档/测试:名称");

        String fileName = converter.getFileName(doc);

        assertFalse(fileName.contains("/"));
        assertFalse(fileName.contains(":"));
    }
}