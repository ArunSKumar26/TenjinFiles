package com.yethi.tenjin.appium.sdk.adapter.executor;

import com.yethi.tenjin.appium.sdk.adapter.AppiumApplication;
import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.executor.ExecutorActionOutput;

/**
 * Executes a single action. This action can be <ul><li>Action on an element (click, input, get value, etc.)</li><li>Generic action (capture screenshot, wait, etc.) </li><li>A custom function</li></ul>
 * @author Sriram Sridharan
 *
 */
public interface ActionExecutor {

	/**
	 * Executes a single action. This action can be <ul><li>Action on an element (click, input, get value, etc.)</li><li>Generic action (capture screenshot, wait, etc.) </li><li>A custom function</li></ul>
	 * @param action The action to be performed
	 * @return The output of the action
	 */
	public ExecutorActionOutput executeAction(AppiumApplication application, ExecutorAction action);
	
}
