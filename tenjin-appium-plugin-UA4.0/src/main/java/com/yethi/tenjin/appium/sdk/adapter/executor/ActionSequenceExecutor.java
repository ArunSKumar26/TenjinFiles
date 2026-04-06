package com.yethi.tenjin.appium.sdk.adapter.executor;

import com.yethi.tenjin.appium.sdk.adapter.AppiumApplication;
import com.yethi.tenjin.executor.ExecutorBlock;
import com.yethi.tenjin.executor.ExecutorBlockOutput;

/**
 * This provides a sequence of actions  to be executed
 * @author Sriram Sridharan
 *
 */
public interface ActionSequenceExecutor {

	/**
	 * Executes a sequence of actions and returns the output
	 * @param actions List of actions to be executed
	 * @return {@link ExecutorBlockOutput} that contains result of each action and whether to continue with other blocks or abort.
	 */
	public ExecutorBlockOutput executeActionSequence(AppiumApplication application,ExecutorBlock block);
	
}
