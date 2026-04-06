package com.yethi.tenjin.appium.sdk.adapter.executor;

import com.yethi.tenjin.AgentHost;
import com.yethi.tenjin.executor.TestData;
import com.yethi.tenjin.executor.TestDataResult;

/**
 * This interface defined for a Mobile TestBot execution.
 */
public interface DataExecutor {

	/**
	 * Executes a Mobile TestBot.
	 * 
	 * @param testBot The {@link TestData} to execute
	 * @return {@link TestDataResult} that contains the result of the execution
	 */
	public TestDataResult execute(long taskId, String task, TestData testBot, AgentHost host);

}
