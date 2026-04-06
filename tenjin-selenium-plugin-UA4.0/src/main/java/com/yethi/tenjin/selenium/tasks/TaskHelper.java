package com.yethi.tenjin.selenium.tasks;

import com.yethi.tenjin.ApplicationUnderTest;
import com.yethi.tenjin.Function;
import com.yethi.tenjin.executor.TestStep;
import com.yethi.tenjin.sdk.adapter.Application;

import lombok.Data;

@Data
public class TaskHelper {
	private long taskId;
	private Application application;
	private ApplicationUnderTest aut;
	private Function function;
	private TestStep testStep;
	private String task;
	
	/* For recording elements */
	private long botId;
}
