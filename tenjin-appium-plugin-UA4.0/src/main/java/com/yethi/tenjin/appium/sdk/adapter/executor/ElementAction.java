package com.yethi.tenjin.appium.sdk.adapter.executor;

import com.yethi.tenjin.appium.sdk.adapter.AppiumApplication;
import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.executor.ExecutorActionOutput;

/**
 * This interface defined for execution action for each elements based on accessor and action type.
 * @author Virupaksha.VT
 *
 */
public interface ElementAction {

	/**
	 * Defined for execution action for each elements based on accessor and action type.
	 */
	public ExecutorActionOutput executeAction(AppiumApplication application, ExecutorAction action);
	
}
