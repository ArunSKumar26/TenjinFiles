package com.yethi.tenjin.appium.sdk.adapter.executor;

import com.yethi.tenjin.appium.sdk.adapter.AppiumApplication;
import com.yethi.tenjin.executor.ExecutorBlock;
import com.yethi.tenjin.executor.ExecutorBlockOutput;

/**
 * This provide for executing block of actions A block can be a group of actions on a particular screen.
 * @author Virupaksha.VT
 *
 */
public interface BlockExecutor {

	/**
	 * Executes a block of actions. A block can be a group of actions on a
	 * particular screen
	 * 
	 * @param application The Application adapter to be used
	 * @param block       The block to be executed
	 * @return {@link ExecutorBlockOutput} with the output of the execution
	 */
	public ExecutorBlockOutput execute(AppiumApplication application, ExecutorBlock block);

}
