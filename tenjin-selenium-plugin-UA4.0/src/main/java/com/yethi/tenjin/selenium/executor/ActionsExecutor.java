package com.yethi.tenjin.selenium.executor;

import com.yethi.tenjin.executor.ExecutorBlock;
import com.yethi.tenjin.executor.ExecutorBlockOutput;
import com.yethi.tenjin.sdk.adapter.Application;

/**
 * @author Sriram Sridharan
 *
 */
public interface ActionsExecutor {

	/**
	 * Executes a sequence of actions and returns the output
	 * 
	 * @param actions List of actions to be executed
	 * @return {@link ExecutorBlockOutput} that contains result of each action and
	 *         whether to continue with other blocks or abort.
	 */
	//public ExecutorBlockOutput executeActionSequence(Application application, ExecutorBlock block, String aesKey);

	public ExecutorBlockOutput executeActionSequence(Application application, ExecutorBlock block);

}
