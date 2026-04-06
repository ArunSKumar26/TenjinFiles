package com.yethi.tenjin.tasks.model;

import lombok.Data;

@Data
public class RecordRequest {
	private boolean enableRecord;
	private String parentActionId;
}
