package com.yethi.tenjin.tasks;

import com.yethi.tenjin.executor.ActionResult;

import lombok.Data;

@Data
public class TaskInitializedResponse {
	private long taskId;
	private ActionResult result;
	private String remarks;
}
