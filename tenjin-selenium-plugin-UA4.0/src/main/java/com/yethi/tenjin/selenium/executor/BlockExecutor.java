package com.yethi.tenjin.selenium.executor;

import com.yethi.tenjin.executor.ExecutorBlock;
import com.yethi.tenjin.executor.ExecutorBlockOutput;
import com.yethi.tenjin.sdk.adapter.Application;

public interface BlockExecutor {
	
	
	/**
	 * Executes a block of actions. A block can be a group of actions on a particular screen
	 * @param application The Application adapter to be used
	 * @param block The block to be executed
	 * @return {@link ExecutorBlockOutput} with the output of the execution 
	 */
	//public ExecutorBlockOutput execute(Application application, ExecutorBlock block,String aesKey);
	public ExecutorBlockOutput execute(Application application, ExecutorBlock block);
}
