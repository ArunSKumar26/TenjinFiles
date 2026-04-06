package com.yethi.tenjin.tasks.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AgentCommandDto {
    private Long id;
    private String commandData;
    private boolean priority = false;
}
