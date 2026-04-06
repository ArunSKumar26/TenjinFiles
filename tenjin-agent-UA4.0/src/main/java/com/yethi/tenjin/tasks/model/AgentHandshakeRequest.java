package com.yethi.tenjin.tasks.model;

import lombok.Data;

@Data
public class AgentHandshakeRequest {
    private String hostName;
    private String port;
    private String osType;
    private String version;
}