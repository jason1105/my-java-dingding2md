package com.dingding2md.converter;

import com.dingding2md.model.DingTalkDocument;

public interface DocumentConverter {

    /**
     * 将钉钉文档转换为Markdown格式
     */
    String convert(DingTalkDocument document);

    /**
     * 获取转换后的文件名
     */
    String getFileName(DingTalkDocument document);
}