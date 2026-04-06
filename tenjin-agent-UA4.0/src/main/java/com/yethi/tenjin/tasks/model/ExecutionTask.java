package com.yethi.tenjin.tasks.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ExecutionTask {
	private String type;
	private String plugin;
	private Long taskId;
	private String data;
}
