package com.yethi.tenjin.appium.sdk.adapter.executor;

import org.openqa.selenium.WebElement;

import com.yethi.tenjin.appium.sdk.adapter.accessor.ElementAccessor;
import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.executor.ExecutorActionOutput;


/**
 * This interface defined to provide executeAction to perform bot action.
 * @author Virupaksha.VT
 *
 */
public interface ExecuteAction {

	public ExecutorActionOutput executeAction(ExecutorAction elementAction, ElementAccessor accessor,
			WebElement webElement);

}
