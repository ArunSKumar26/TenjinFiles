package com.yethi.tenjin.selenium.executor;

import com.yethi.tenjin.executor.TestData;
import com.yethi.tenjin.executor.TestDataResult;
import com.yethi.tenjin.sdk.adapter.Application;

public interface Executor {
	
	/**
	 * Executes a Selenium TestBot.
	 * @param testBot The {@link TestData} to execute
	 * @return {@link TestDataResult} that contains the result of the execution
	 */
	//public TestDataResult execute(TestData testData,Application application,String AesKey);
	
	public TestDataResult execute(TestData testData,Application application);
	
}
