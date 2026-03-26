package com.dingding2md.controller;

import com.dingding2md.model.ConvertResult;
import com.dingding2md.service.DocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ApiController {

    private final DocumentService documentService;

    @PostMapping("/convert")
    public ResponseEntity<ConvertResult> convert(@RequestBody ConvertRequest request) {
        ConvertResult result = documentService.convertToMarkdown(
                request.getDocUrl(),
                request.getDocId()
        );
        return ResponseEntity.ok(result);
    }

    @PostMapping("/convert/download")
    public ResponseEntity<byte[]> convertAndDownload(@RequestBody ConvertRequest request) {
        ConvertResult result = documentService.convertToMarkdown(
                request.getDocUrl(),
                request.getDocId()
        );

        if (!result.isSuccess()) {
            return ResponseEntity.badRequest().build();
        }

        byte[] content = result.getMarkdown().getBytes(StandardCharsets.UTF_8);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + result.getFileName() + "\"")
                .contentType(MediaType.TEXT_PLAIN)
                .body(content);
    }

    @lombok.Data
    public static class ConvertRequest {
        private String docUrl;
        private String docId;
    }
}