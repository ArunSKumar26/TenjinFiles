package com.yethi.tenjin.appium.sdk.adapter.session;

import com.yethi.tenjin.AgentHost;
import com.yethi.tenjin.ApplicationUnderTest;
import com.yethi.tenjin.Function;
import com.yethi.tenjin.appium.sdk.adapter.Application;
import com.yethi.tenjin.executor.TestStep;

import lombok.Data;

/**
 * This class provides Java Bean properties for automation Task.
 */

@Data
public class TaskHelper {
	
	private long taskId;
	
	private Application application;
	
	private ApplicationUnderTest aut;
	
	private Function function;
	
	private AgentHost host;
	
	private TestStep testStep;
	
	private String task;

}
