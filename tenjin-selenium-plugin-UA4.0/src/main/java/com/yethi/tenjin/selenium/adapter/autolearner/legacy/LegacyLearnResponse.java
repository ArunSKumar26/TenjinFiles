package com.yethi.tenjin.selenium.adapter.autolearner.legacy;

import java.util.Date;
import java.util.List;

import lombok.Data;

@Data
public class LegacyLearnResponse {
	private long taskId;
	private LegacyLearnRequest request;
	private List<LocationLearningResult> locations;
	private long elapsedTime;
	private Date startTime;
	private Date endTime;
	private LearningResult result;
	private String remarks;
}
