package com.yethi.tenjin.selenium.executor;

import java.util.List;

import com.yethi.tenjin.executor.ExecutorBlock;
import com.yethi.tenjin.executor.ExecutorBlockOutput;
import com.yethi.tenjin.sdk.adapter.Application;

public interface MRBBlockExtractor {

	/**
	 * Extracts the data of MRB block. A block can be a group of actions on a particular screen
	 * @param application The Application adapter to be used
	 * @param block The block to be executed
	 * @return {@link List<ExecutorBlockOutput> } with the output of the execution 
	 */
	public List<ExecutorBlockOutput> execute(Application application, ExecutorBlock block);
}
