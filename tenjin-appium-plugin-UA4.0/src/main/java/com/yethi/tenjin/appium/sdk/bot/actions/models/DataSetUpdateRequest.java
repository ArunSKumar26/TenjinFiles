package com.yethi.tenjin.appium.sdk.bot.actions.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DataSetUpdateRequest {
	private String testStepRunActionId;
	private String startTime;
	private String endTime;
}
