package com.yethi.tenjin.appium.sdk.adapter.executor.impl;

import org.openqa.selenium.remote.RemoteWebDriver;

import com.yethi.tenjin.Action;
import com.yethi.tenjin.appium.sdk.adapter.AppiumApplication;
import com.yethi.tenjin.appium.sdk.adapter.exception.CustomMethodException;
import com.yethi.tenjin.appium.sdk.adapter.executor.ActionExecutor;
import com.yethi.tenjin.appium.sdk.adapter.executor.ElementAction;
import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.executor.ExecutorActionOutput;
import com.yethi.tenjin.executor.screenshot.ExecutionScreenshots;
import com.yethi.tenjin.executor.screenshot.ScreenshotType;

import lombok.extern.slf4j.Slf4j;

/**
 * This class is defined to provide execution action. This action can be
 * <ul>
 * <li>Action on an element (click, input, get value, etc.)</li>
 * <li>Generic action (capture screenshot, wait, etc.)</li>
 * <li>A custom function</li>
 * </ul>
 * 
 * @author yethi
 *
 */

@Slf4j
public class ActionExecutorImpl implements ActionExecutor {

	@Override
	public ExecutorActionOutput executeAction(AppiumApplication application, ExecutorAction action) {

		if (action == null) {

			log.error("Error executing action --> action is null");

			return new ExecutorActionOutput(action, null, ActionResult.E, "Action is null");

		}

		switch (action.getActionType()) {

		case GENERIC:

			return executeGlobalAction(application.getDriver(), action);

		case ELEMENT:

			return executeElementAction(application, action);

		case CUSTOM:

			return executeCustomMethod(application, action);

		default:

			action.setAction(Action.UNKNOWN);

			action.setTerminateOnError(true);

			return new ExecutorActionOutput(action, null, ActionResult.F, "Unknown action type.");
		}

	}

	/**
	 * 
	 * @param driver
	 * @param action
	 * @return
	 */
	
	private ExecutorActionOutput executeGlobalAction(RemoteWebDriver driver, ExecutorAction action) {

		if (action.getAction().equals(Action.SCREENSHOT)) {

			action.getElement().setLabel(Action.SCREENSHOT.name());

			ExecutionScreenshots.captureScreenshot(driver, ScreenshotType.SUCCESS, null);

			return new ExecutorActionOutput(action, null, ActionResult.S, null);

		} else if (action.getAction().equals(Action.WAIT)) {

			action.getElement().setLabel(Action.WAIT.name());

			try {

				int wait = (Integer.parseInt(action.getData()) * 1000);

				Thread.sleep(wait);

				return new ExecutorActionOutput(action, null, ActionResult.S, null);

			} catch (NumberFormatException | InterruptedException e) {

				Thread.currentThread().interrupt();

				log.warn("Error for wait action {}", e.getMessage());

				return new ExecutorActionOutput(action, null, ActionResult.F, e.getMessage());

			}
		}

		return new ExecutorActionOutput(action, null, ActionResult.E, "Unknown action.");

	}

	/**
	 * 
	 * @param appplication
	 * @param action
	 * @return
	 */
	
	private ExecutorActionOutput executeElementAction(AppiumApplication appplication, ExecutorAction action) {

		if (action.getAction().equals(Action.SKIPPED)) {

			ExecutorActionOutput actionOutput = new ExecutorActionOutput();

			actionOutput.setAction(action);

			actionOutput.setResult(ActionResult.F);

			actionOutput.setRemarks("Element has empty data to perform action.");

			return actionOutput;

		}

		ElementAction executeAction = new ElementActionImpl();

		return executeAction.executeAction(appplication, action);
	}

	/**
	 * 
	 * @param application
	 * @param action
	 * @return
	 */
	
	private ExecutorActionOutput executeCustomMethod(AppiumApplication application, ExecutorAction action) {

		try {

			CustomMethodAction custom = new CustomMethodAction();

			ExecutorActionOutput output = custom.executeCustomMethod(application, action);

			output.setAction(action);

			return output;

		} catch (NullPointerException | ClassCastException n) {

			log.error("Error while executing custom method, method should return ExecutorActionOutput object.");

			action.setTerminateOnError(true);

			return new ExecutorActionOutput(action, null, ActionResult.F,
					"Error while executing custom method, method should return ExecutorActionOutput object.");

		} catch (CustomMethodException e) {

			log.error("Error while executing custom method --> {}", e.getMessage());

			action.setTerminateOnError(true);

			return new ExecutorActionOutput(action, null, ActionResult.F, e.getMessage());

		}

	}

}
