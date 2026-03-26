package com.dingding2md.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConvertResult {

    private boolean success;
    private String markdown;
    private String fileName;
    private String errorMessage;

    public static ConvertResult success(String markdown, String fileName) {
        return ConvertResult.builder()
                .success(true)
                .markdown(markdown)
                .fileName(fileName)
                .build();
    }

    public static ConvertResult failure(String errorMessage) {
        return ConvertResult.builder()
                .success(false)
                .errorMessage(errorMessage)
                .build();
    }
}