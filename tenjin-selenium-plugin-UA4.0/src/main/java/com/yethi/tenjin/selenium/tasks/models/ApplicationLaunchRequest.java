package com.yethi.tenjin.selenium.tasks.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.yethi.tenjin.ApplicationUnderTest;
import com.yethi.tenjin.Function;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ApplicationLaunchRequest {
	
	private ApplicationUnderTest application;
	private Function function;
	private LauncherMode launcherMode;
	
	/* For recording element */
	private Long botId;
	private String botId1;
	private String testBotName;
}
