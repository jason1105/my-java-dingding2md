package com.dingding2md.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class DingTalkToken {

    private Integer errcode;
    private String errmsg;

    @JsonProperty("access_token")
    private String accessToken;

    @JsonProperty("expires_in")
    private Long expiresIn;

    public boolean isSuccess() {
        return errcode != null && errcode == 0;
    }
}