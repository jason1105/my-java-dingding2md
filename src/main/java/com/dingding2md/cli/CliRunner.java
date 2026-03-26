package com.dingding2md.cli;

import com.dingding2md.config.AppConfig;
import com.dingding2md.model.ConvertResult;
import com.dingding2md.service.DocumentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Slf4j
@Component
@ConditionalOnProperty(name = "app.mode", havingValue = "cli")
@Command(name = "dingding2md", mixinStandardHelpOptions = true,
        description = "钉钉文档转Markdown工具")
@RequiredArgsConstructor
public class CliRunner implements CommandLineRunner, Runnable {

    private final DocumentService documentService;
    private final AppConfig appConfig;

    @Option(names = {"-u", "--url"}, description = "钉钉文档URL")
    private String docUrl;

    @Option(names = {"-i", "--id"}, description = "文档ID")
    private String docId;

    @Option(names = {"-o", "--output"}, description = "输出目录 (默认: ./output)")
    private String outputDir;

    @Option(names = {"--server"}, description = "以服务模式运行")
    private boolean serverMode;

    @Option(names = {"-p", "--port"}, description = "服务端口 (默认: 8080)")
    private int port = 8080;

    @Override
    public void run(String... args) throws Exception {
        // 由Spring Boot调用
    }

    @Override
    public void run() {
        // 如果指定了服务模式，提示用户
        if (serverMode) {
            System.out.println("请使用配置 app.mode=server 启动服务模式");
            return;
        }

        // 校验参数
        if ((docUrl == null || docUrl.isEmpty()) && (docId == null || docId.isEmpty())) {
            System.err.println("错误: 请指定文档URL (--url) 或文档ID (--id)");
            System.err.println("使用 --help 查看帮助信息");
            return;
        }

        // 设置输出目录
        if (outputDir == null || outputDir.isEmpty()) {
            outputDir = appConfig.getOutput().getPath();
        }

        // 执行转换
        System.out.println("开始转换钉钉文档...");
        System.out.println("文档URL: " + (docUrl != null ? docUrl : "未指定"));
        System.out.println("文档ID: " + (docId != null ? docId : "从URL提取"));
        System.out.println("输出目录: " + outputDir);
        System.out.println();

        ConvertResult result = documentService.convertAndSave(docUrl, docId, outputDir);

        if (result.isSuccess()) {
            System.out.println("转换成功!");
            System.out.println("文件名: " + result.getFileName());
            System.out.println("输出路径: " + Path.of(outputDir, result.getFileName()).toAbsolutePath());

            // 输出预览
            String markdown = result.getMarkdown();
            if (markdown.length() > 500) {
                System.out.println("\n内容预览:");
                System.out.println(markdown.substring(0, 500) + "...");
            } else {
                System.out.println("\n转换内容:");
                System.out.println(markdown);
            }
        } else {
            System.err.println("转换失败: " + result.getErrorMessage());
        }
    }
}