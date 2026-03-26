package com.dingding2md.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class DingTalkDocument {

    private Integer errcode;
    private String errmsg;

    @JsonProperty("doc_id")
    private String docId;

    private String title;
    private String content;
    private List<Block> blocks;

    @Data
    public static class Block {
        private String type;
        private Map<String, Object> data;
        private List<Block> children;
    }

    public boolean isSuccess() {
        return errcode != null && errcode == 0;
    }
}