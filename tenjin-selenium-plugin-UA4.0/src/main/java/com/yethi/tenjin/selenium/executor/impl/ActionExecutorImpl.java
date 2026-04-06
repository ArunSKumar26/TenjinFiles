package com.yethi.tenjin.selenium.executor.impl;

import java.util.Iterator;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;
import org.openqa.selenium.Alert;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import com.yethi.tenjin.Action;
import com.yethi.tenjin.Condition;
import com.yethi.tenjin.agent.selenium.exception.CustomMethodException;
import com.yethi.tenjin.agent.selenium.utils.CommonUtils;
import com.yethi.tenjin.automation.sessions.SessionRegistry;
import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.executor.ExecutorActionOutput;
import com.yethi.tenjin.executor.screenshot.ExecutionScreenshots;
import com.yethi.tenjin.executor.screenshot.ScreenshotType;
import com.yethi.tenjin.sdk.adapter.Application;
import com.yethi.tenjin.selenium.executor.ActionExecutor;
import com.yethi.tenjin.selenium.tasks.TaskHelper;
import com.yethi.tenjin.selenium.utils.ActionExecutorImpl_util;
import com.yethi.tenjin.selenium.utils.ElementActionUtil;
import com.yethi.tenjin.selenium.utils.SeleniumLernerUtil;
import com.yethi.tenjin.selenium.utils.StepRuntimeValues;
import com.yethi.tenjin.selenium.utils.SwitchToLatestWindow;
import com.yethi.tenjin.selenium.utils.SwitchToTargetContext;
import com.yethi.tenjin.selenium.utils.WindowHandlingUtility;
import com.yethi.tenjin.utilities.AgentCommonUtils;
import com.yethi.tenjin.utilities.AgentSingletonUtill;
import com.yethi.tenjin.utilities.MathOperationActions;
import com.yethi.tenjin.utilities.StringActions;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ActionExecutorImpl implements ActionExecutor {

	@Override
	public ExecutorActionOutput executeAction(Application application, ExecutorAction action) {

		if (action == null) {
			log.error("Error executing action --> action is null");
			return new ExecutorActionOutput(action, null, ActionResult.E, "Action is null");
		}
		/**
		 * added to handle the implicit wait
		 */

		if (action.getImplicitWait() != null) {
			try {
				Thread.sleep(action.getImplicitWait() * 1000);
			} catch (InterruptedException e) {
				log.error("Error occured while implicit wait.." + e.getMessage());
				e.printStackTrace();
			}
		}

		switch (action.getActionType()) {
		case GENERIC:
			return executeGenericAction(application.getDriver(), action);
		case ELEMENT:
			return executeElementAction(application, action);
		case CUSTOM:
			return executeCustomMethod(application, action);
		default:
			action.setAction(Action.UNKNOWN);
			action.setTerminateOnError(true);
			return new ExecutorActionOutput(action, null, ActionResult.E,
					"Unknown action type " + action.getActionType());
		}
	}

	private ExecutorActionOutput executeGenericAction(WebDriver driver, ExecutorAction action) {

		ExecutorActionOutput executorActionOutput;

		ActionExecutorImpl_util actionExecutorImpl_util = new ActionExecutorImpl_util();

		try {
			switch (action.getAction()) {

			case MAXIMIZE:

				action.getElement().setLabel(Action.MAXIMIZE.name());
				driver.manage().window().maximize();
				executorActionOutput = new ExecutorActionOutput(action, null, ActionResult.S, null);
				break;

			case MINIMIZE:

				action.getElement().setLabel(Action.MINIMIZE.name());
				driver.manage().window().minimize();
				executorActionOutput = new ExecutorActionOutput(action, null, ActionResult.S, null);
				break;

			case REFRESH:

				action.getElement().setLabel(Action.REFRESH.name());
				driver.navigate().refresh();
				executorActionOutput = new ExecutorActionOutput(action, null, ActionResult.S, null);
				break;

			case SWITCH_TO_WINDOW:

				action.getElement().setLabel(Action.SWITCH_TO_WINDOW.name());

				SwitchToLatestWindow.process(driver);
				/* Added by Vishnu for TE-2550 to switch target index window starts */
				if (action.getData() != null && !action.getData().trim().isEmpty()) {
					SwitchToLatestWindow.switchToTargetIndexWindow(driver, action.getData());
				}
				/* Added by Vishnu for TE-2550 to switch target index window ends */

				executorActionOutput = new ExecutorActionOutput(action, null, ActionResult.S, null);
				break;

			case CLOSE_LATEST_WINDOW:

				action.getElement().setLabel(Action.CLOSE_LATEST_WINDOW.name());

				SwitchToLatestWindow.closeLatestWindow(driver);

				executorActionOutput = new ExecutorActionOutput(action, null, ActionResult.S, null);
				break;

			case SWITCH_TO_FRAME:

				action.getElement().setLabel(Action.SWITCH_TO_FRAME.name());
				SwitchToTargetContext contextSwitcher = new SwitchToTargetContext();

				String iFrame = action.getElement().getParentFrame();

				iFrame = ((iFrame == null || iFrame.isEmpty()) && !action.getData().isEmpty()) ? action.getData()
						: iFrame;

				if (iFrame == null || iFrame.isEmpty()) {

					action.setTerminateOnError(true);

					executorActionOutput = new ExecutorActionOutput(action, null, ActionResult.F,
							"Failed to switch frame because the iframe or frame data is missing or empty.");

				} else {
					contextSwitcher.switchToContext(driver, iFrame);
					executorActionOutput = new ExecutorActionOutput(action, null, ActionResult.S, null);
				}

				break;

			case SCREENSHOT, screenshot:

				action.getElement().setLabel(Action.SCREENSHOT.name());
				try {

					String screenShot = ExecutionScreenshots.captureScreenshot(driver, ScreenshotType.SUCCESS, null);

					screenShot = screenShot != null ? screenShot
							: ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);

					executorActionOutput = new ExecutorActionOutput(action, null, ActionResult.S, null, screenShot);
				} catch (Exception e) {
					executorActionOutput = new ExecutorActionOutput(action, null, ActionResult.F,
							"Failed to cature screenshot. Please check the automation session accessibility.");
				}
				break;
			case WAIT, wait:

				action.getElement().setLabel(Action.WAIT.name());

				try {
					int wait = (Integer.parseInt(action.getData()) * 1000);
					Thread.sleep(wait);
					executorActionOutput = new ExecutorActionOutput(action, null, ActionResult.S, null);
				} catch (NumberFormatException | InterruptedException e) {
					log.error("Error for wait action {}", e.getMessage());
					executorActionOutput = new ExecutorActionOutput(action, null, ActionResult.F, e.getMessage());
				}

				break;

			case alert:
				try {
					executorActionOutput = new ExecutorActionOutput(action, null, ActionResult.S, null);

					performHandleAlert(driver, action, executorActionOutput);

				} catch (Exception e) {
					log.error("No such alert found in the application", e.getMessage());
					executorActionOutput = new ExecutorActionOutput(action, null, ActionResult.F, null);

				}
				break;

			case HANDLE_ALERT_ACCEPT:
				action.getElement().setLabel(Action.HANDLE_ALERT_ACCEPT.name());
				try {
					driver.switchTo().alert().accept();
					executorActionOutput = new ExecutorActionOutput(action, null, ActionResult.S, null);

				} catch (Exception e) {
					log.error("No such alert found in the application", e.getMessage());
					executorActionOutput = new ExecutorActionOutput(action, null, ActionResult.F, null);

				}
				break;

			case HANDLE_ALERT_DISMISS:
				action.getElement().setLabel(Action.HANDLE_ALERT_DISMISS.name());
				try {
					driver.switchTo().alert().dismiss();
					executorActionOutput = new ExecutorActionOutput(action, null, ActionResult.S, null);

				} catch (Exception e) {
					log.error("No such alert found in the application", e.getMessage());
					executorActionOutput = new ExecutorActionOutput(action, null, ActionResult.F, null);

				}
				break;

			case HANDLE_ALERT_GET_TEXT:
				action.getElement().setLabel(Action.HANDLE_ALERT_GET_TEXT.name());
				try {
					String data = driver.switchTo().alert().getText();
					action.setData(data);
					executorActionOutput = new ExecutorActionOutput(action, null, ActionResult.S, null);

				} catch (Exception e) {
					log.error("No such alert found in the application", e.getMessage());
					executorActionOutput = new ExecutorActionOutput(action, null, ActionResult.F, null);

				}
				break;

			case SCROLL_UP:
				CommonUtils.scrollUpAndDown(Integer.valueOf(action.getData()), driver);
				executorActionOutput = new ExecutorActionOutput(action, null, ActionResult.S, null);
				break;

			case SCROLL_DOWN:

				CommonUtils.scrollUpAndDown(-(Integer.valueOf(action.getData())), driver);
				executorActionOutput = new ExecutorActionOutput(action, null, ActionResult.S, null);
				break;

			case SCROLL_LEFT:
				CommonUtils.scrollRightAndLeft(-(Integer.valueOf(action.getData())), driver);
				executorActionOutput = new ExecutorActionOutput(action, null, ActionResult.S, null);
				break;

			case SCROLL_RIGHT:
				CommonUtils.scrollRightAndLeft((Integer.valueOf(action.getData())), driver);
				executorActionOutput = new ExecutorActionOutput(action, null, ActionResult.S, null);
				break;

			// add for the tenjinonline integration
			case FORWARD:
				action.getElement().setLabel(Action.FORWARD.name());
				driver.navigate().forward();
				executorActionOutput = new ExecutorActionOutput(action, null, ActionResult.S, null);
				break;

			case BROWSERACTION, browserAction:

				executorActionOutput = new ExecutorActionOutput(action, null, null, null);

				performBrowserActionCondition(action, driver, executorActionOutput);

				if (executorActionOutput.getResult() == null) {
					PerformBrowserAction(action, driver, executorActionOutput);
				}

				break;

			case BACKWARD:

				action.getElement().setLabel(Action.BACKWARD.name());

				driver.navigate().back();

				executorActionOutput = new ExecutorActionOutput(action, null, ActionResult.S, null);

				break;

			case pageAction:

				try {

					ElementActionUtil.keyPress(action.getData(), action, driver, null);

					executorActionOutput = new ExecutorActionOutput(action, null, ActionResult.S, null);

				} catch (Exception e) {

					executorActionOutput = new ExecutorActionOutput(action, null, ActionResult.F, e.getMessage());

				}

				break;

			case KEYPRESS, keyPress:

				try {

					ElementActionUtil.keyPress(action.getData(), action, driver, null);

					executorActionOutput = new ExecutorActionOutput(action, null, ActionResult.S, null);

				} catch (Exception e) {

					executorActionOutput = new ExecutorActionOutput(action, null, ActionResult.F, e.getMessage());
				}

				break;

			case learn:

				SeleniumLernerUtil.learn(action, AgentSingletonUtill.getInstance().getBotId(),
						AgentSingletonUtill.getInstance().getBotName(),
						AgentSingletonUtill.getInstance().getFunctionName());

				executorActionOutput = new ExecutorActionOutput(action, null, ActionResult.S, null);

				break;

			case download:

				SeleniumLernerUtil.downloadPdf();
				executorActionOutput = new ExecutorActionOutput(action, null, ActionResult.S, null);
				break;
//end online actions
			case setUserValue:

				executorActionOutput = new ExecutorActionOutput(action, null, null, null);

				setUserValue(action, executorActionOutput);

				break;

			case dataAssert:

				executorActionOutput = new ExecutorActionOutput(action, null, null, null);

				getCompareValue(action, executorActionOutput);
				executorActionOutput.setOutput(action.getAssertActual());
				break;

			case convertText, base64, textLength, reverseText, split, countOccurrence, trim, join, concatText,
					getSubStr, findText, replaceText, retrieveText, GET_SUB_STR, CONCAT_TEXT, REPLACE_TEXT,
					CONVERT_TEXT, TRIM, JOIN, SPLIT, BASE64, FIND_TEXT, TEXT_LENGTH, REVERSE_TEXT, COUNT_OCCURENCE,
					checkNullOrEmpty, CHECK_NULL_OR_EMPTY, RETRIEVE_TEXT:
//calling the method to update the runtime field values
				updatedataFromRuntimeValue(action);

				executorActionOutput = StringActions.processStringAction(action);

				StepRuntimeValues.setRunTimeValue(action.getVariable(), executorActionOutput.getOutput());

				break;

			case minimum, maximum, truncate, absolute, roundNumber, root, raiseToPower, increment, decrement,
					evaluateExpression, sum, average, modulus, multiple:

				String data = actionExecutorImpl_util.getDataValueProcessed(action.getData());
				String variance = actionExecutorImpl_util.getDataValueProcessed(action.getVariance());

				action.setData(data);
				action.setVariance(variance);

				executorActionOutput = new MathOperationActions().performMathOperationAction(action);

				StepRuntimeValues.setRunTimeValue(action.getVariable(), executorActionOutput.getOutput());

				break;

			default:

				if (action.getAction().equals(Action.CLICK_BY_TEXT)) {
					executorActionOutput = performClickByText(driver, action);
				} else {

					executorActionOutput = new ExecutorActionOutput(action, null, ActionResult.E,
							"Action not implemented");
					break;
				}

			}
		} catch (Exception e) {
			executorActionOutput = new ExecutorActionOutput(action, null, ActionResult.F,
					e.getMessage() != null ? e.getMessage() : "Error while performing the action");
		}

		return executorActionOutput;
	}

	/**
	 * To update the data for the runtime field value processing
	 * 
	 * @param action
	 * @throws Exception
	 */
	private void updatedataFromRuntimeValue(ExecutorAction action) throws Exception {

		ActionExecutorImpl_util actionexeimp = new ActionExecutorImpl_util();

		// to handle the datat from mathematical expression and runtime field value

		if (action.getData() != null) {

			String inputDataValue = actionexeimp.getDataValueProcessed(action.getData());

			action.setData(inputDataValue);
		}

		// to replace the find text and replace test findText value with runtime filed
		// values

		if (action.getAction().equals(Action.findText) || action.getAction().equals(Action.replaceText)
				|| action.getAction().equals(Action.FIND_TEXT) || action.getAction().equals(Action.REPLACE_TEXT)) {

			if (action.getFindText() != null) {

				String inputDataValue = new ActionExecutorImpl_util().getDataValueProcessed(action.getFindText());

				action.setFindText(inputDataValue);
			}
		} else if (action.getAction().equals(Action.join) || action.getAction().equals(Action.concatText)
				|| action.getAction().equals(Action.JOIN) || action.getAction().equals(Action.CONCAT_TEXT)) {

			JSONObject jsonObject = new JSONObject(action.getData());
			JSONObject jsonObjectOut = new JSONObject(action.getData());

			Iterator<String> keys = jsonObject.keys();

			while (keys.hasNext()) {

				String key = keys.next();

				Object value = jsonObject.get(key);
				if (!value.toString().startsWith("==")) {
					jsonObjectOut.put(key, actionexeimp.getDataValueProcessed(value.toString()));
				}
			}

			action.setData(jsonObjectOut.toString());
		}

		actionexeimp = null;
	}

	/**
	 * 
	 * @param action
	 * @param executorActionOutput
	 * @throws Exception
	 */
	private void setUserValue(ExecutorAction action, ExecutorActionOutput executorActionOutput) throws Exception {

		ActionExecutorImpl_util actionExecutorImpl_util = new ActionExecutorImpl_util();

		String keyTobeStored = actionExecutorImpl_util.getDataValueProcessed(action.getVariable());
		String valueTobeStored = actionExecutorImpl_util.getDataValueProcessed(action.getData());

		if (!StringUtils.isBlank(keyTobeStored) && !StringUtils.isBlank(valueTobeStored)) {

			action.setData(valueTobeStored);

			StepRuntimeValues.setRunTimeValue(keyTobeStored, valueTobeStored);
			executorActionOutput.setOutput(valueTobeStored);
			executorActionOutput.setResult(ActionResult.S);
		} else {
			executorActionOutput.setResult(ActionResult.F);
			executorActionOutput.setRemarks("Required data not found to set user defined value.");
		}

	}

	private void getCompareValue(ExecutorAction action, ExecutorActionOutput executorActionOutput) throws Exception {

		ActionExecutorImpl_util actionExecutorImpl_util = new ActionExecutorImpl_util();

		String actualValue = actionExecutorImpl_util.getDataValueProcessed(action.getAssertActual());
		String expectedValue = actionExecutorImpl_util.getDataValueProcessed(action.getData());

		action.setAssertActual(actualValue);
		action.setData(expectedValue);

		try {

			if (action.getData() != null && action.getAssertActual() != null) {

				if (AgentCommonUtils.dataValueComparision(action.getAssertActual(), action.getData(),
						action.getCondition(), action.getIsCaseSensitive())) {
					executorActionOutput.setResult(ActionResult.S);

				} else {

					executorActionOutput.setResult(ActionResult.F);
					executorActionOutput.setRemarks("Validation failed due to actual value is not matched.");
				}

			} else {

				executorActionOutput.setResult(ActionResult.F);
				executorActionOutput.setRemarks("Expected or Actual data is empty or data is not captured.");
			}

		} catch (Exception e) {

			log.warn("Couldn't validate expected value beacuse--> {}", action.getElement().getLabel(), e.getMessage());
			executorActionOutput.setResult(ActionResult.F);
			executorActionOutput.setRemarks("Failed to validate data due to " + e.getMessage());

		}

		executorActionOutput.setAction(action);

	}

	/**
	 * 
	 * @param action
	 * @param driver
	 * @param executorActionOutput
	 * 
	 *                             This method is deprecated for browser action with
	 *                             respect to data handling
	 */
	@Deprecated
	private void PerformBrowserAction(ExecutorAction action, WebDriver driver,
			ExecutorActionOutput executorActionOutput) {

		switch (action.getData().toLowerCase()) {

		case "backward": {

			action.getElement().setLabel(Action.FORWARD.name());

			driver.navigate().back();

			executorActionOutput.setResult(ActionResult.S);

			break;
		}
		case "forward": {

			action.getElement().setLabel(Action.FORWARD.name());

			driver.navigate().forward();

			executorActionOutput.setResult(ActionResult.S);

			break;
		}
		case "refresh": {

			action.getElement().setLabel(Action.FORWARD.name());

			driver.navigate().refresh();

			executorActionOutput.setResult(ActionResult.S);

			break;
		}
		case "switchwindow":

			WindowHandlingUtility.switchWindow(action, driver, executorActionOutput);

			executorActionOutput.setResult(ActionResult.S);
			break;

		case "closewindow":

			WindowHandlingUtility.closeWindow(action, driver, executorActionOutput);

			executorActionOutput.setResult(ActionResult.S);

			break;

		default:

		}

	}

	private void performBrowserActionCondition(ExecutorAction executorAction, WebDriver driver,
			ExecutorActionOutput executorActionOutput) throws Exception {

		ActionExecutorImpl_util actionExecutorImpl_util = new ActionExecutorImpl_util();

		String data = actionExecutorImpl_util.getDataValueProcessed(executorAction.getData());

		if (executorAction.getCondition() != null) {

			switch (executorAction.getCondition()) {

			case loadUrl: {

				try {
					driver.get(data);
					executorActionOutput.setResult(ActionResult.S);
				} catch (Exception e) {
					executorActionOutput.setResult(ActionResult.F);
					executorActionOutput.setRemarks("Error occured while loading " + data + " as url.");
				}

				break;
			}

			case getUrl: {

				try {
					String currentUrl = driver.getCurrentUrl();

					StepRuntimeValues.setRunTimeValue(executorAction.getVariable(), currentUrl);
					executorActionOutput.setOutput(currentUrl);

					executorActionOutput.setResult(ActionResult.S);
				} catch (Exception e) {
					executorActionOutput.setResult(ActionResult.F);
					executorActionOutput.setRemarks("Error occured while capturing the url.");
				}

				break;
			}

			case zoom: {

				try {
					JavascriptExecutor js = (JavascriptExecutor) driver;
					js.executeScript("document.body.style.zoom = '" + executorAction.getData() + "%" + "'");

					executorActionOutput.setResult(ActionResult.S);
				} catch (Exception e) {
					executorActionOutput.setResult(ActionResult.F);
					executorActionOutput
							.setRemarks("Error occured while performing browser zoom set action : " + e.getMessage());
				}

				break;
			}

			case refresh: {

				try {
					executorAction.getElement().setLabel(Action.REFRESH.name());
					driver.navigate().refresh();
					executorActionOutput.setResult(ActionResult.S);
				} catch (Exception e) {
					executorActionOutput.setResult(ActionResult.F);
					executorActionOutput.setRemarks("Failled to refresh browser : " + e.getMessage());
				}

				break;
			}

			case forward: {

				try {
					executorAction.getElement().setLabel(Action.FORWARD.name());
					driver.navigate().forward();
					executorActionOutput.setResult(ActionResult.S);
				} catch (Exception e) {
					executorActionOutput.setResult(ActionResult.F);
					executorActionOutput.setRemarks("Failled to forward in browser : " + e.getMessage());
				}

				break;
			}

			case backward: {

				try {
					executorAction.getElement().setLabel(Action.BACKWARD.name());
					driver.navigate().back();
					executorActionOutput.setResult(ActionResult.S);
				} catch (Exception e) {
					executorActionOutput.setResult(ActionResult.F);
					executorActionOutput.setRemarks("Failled to backward in browser : " + e.getMessage());

				}

				break;
			}

			case switchWindow:

				try {
					WindowHandlingUtility.switchWindow02(executorAction, driver, executorActionOutput);
					executorActionOutput.setResult(ActionResult.S);
				} catch (Exception e) {
					executorActionOutput.setResult(ActionResult.F);
					executorActionOutput
							.setRemarks("Error occured while performing swithWindow action : " + e.getMessage());

				}

				break;

			case closeWindow:

				try {
					WindowHandlingUtility.closeWindow02(executorAction, driver, executorActionOutput);
					executorActionOutput.setResult(ActionResult.S);
				} catch (Exception e) {
					executorActionOutput.setResult(ActionResult.F);
					executorActionOutput
							.setRemarks("Error occured while performing closeWindow action : " + e.getMessage());

				}

				break;

			default:

			}
		}

	}

	private ExecutorActionOutput executeCustomMethod(Application application, ExecutorAction action) {

		try {
			ExecutorActionOutput output = CustomMethodAction.getInstance().executeCustomMethod(application, action);
			output.setAction(action);
			return output;
		} catch (NullPointerException | ClassCastException n) {
			log.error("Error while executing custom method, method should return ExecutorActionOutput object.");
			action.setTerminateOnError(true);
			return new ExecutorActionOutput(action, null, ActionResult.E,
					"Error while executing custom method, method should return ExecutorActionOutput object.");
		} catch (CustomMethodException e) {
			log.error("Error while executing custom method --> {}", e.getMessage());
			action.setTerminateOnError(true);
			return new ExecutorActionOutput(action, null, ActionResult.E, e.getMessage());
		}

	}

	private ExecutorActionOutput executeElementAction(Application appplication, ExecutorAction action) {

		if (action.getAction().equals(Action.SKIPPED)) {
			ExecutorActionOutput actionOutput = new ExecutorActionOutput();
			actionOutput.setAction(action);
			actionOutput.setResult(ActionResult.N);
			actionOutput.setRemarks("This action skipped beacuse element has empty data.");
			return actionOutput;
		}

		ElementAction executeAction = new ElementAction();
		return executeAction.executeAction(appplication, action);
	}

	/**
	 * @deprecated this method was the hot fix for story T40ALT-216.
	 *             https://tenjin-automation.atlassian.net/browse/T40ALT-216
	 * 
	 * @param action
	 * @param driver
	 * @return
	 *
	 */
	private ExecutorActionOutput performClickByText(WebDriver driver, ExecutorAction action) {

		Optional<String> isRunTimeKey = AgentCommonUtils.isRunTimeKey(action.getData());

		if (isRunTimeKey.isPresent()) {
			action.setData(StepRuntimeValues.getRunTimeValue(isRunTimeKey.get()));
		}

		TaskHelper helper = (TaskHelper) SessionRegistry.getRegisteredObject();
		return this.executeElementAction(helper.getApplication(), action);
	}

	private ExecutorActionOutput performHandleAlert(WebDriver driver, ExecutorAction action,
			ExecutorActionOutput actionOutput) {

		switch (action.getCondition()) {

		case accept:

//			action.getElement().setLabel(Action.HANDLE_ALERT_ACCEPT.name());
			try {
				driver.switchTo().alert().accept();
				actionOutput.setResult(ActionResult.S);

			} catch (Exception e) {
				log.error("No such alert found in the application", e.getMessage());
				actionOutput.setResult(ActionResult.F);
				actionOutput.setRemarks("No such alert found in the application");

			}
			break;
		case dismiss:

//			action.getElement().setLabel(Action.HANDLE_ALERT_DISMISS.name());
			try {
				driver.switchTo().alert().dismiss();
				actionOutput.setResult(ActionResult.S);

			} catch (Exception e) {
				log.error("No such alert found in the application", e.getMessage());
				actionOutput.setResult(ActionResult.F);
				actionOutput.setRemarks("No such alert found in the application");

			}
			break;

		case getText:

//			action.getElement().setLabel(Action.HANDLE_ALERT_GET_TEXT.name());
			try {
				String alertText = driver.switchTo().alert().getText();

				StepRuntimeValues.setRunTimeValue(action.getVariable(), alertText);

				actionOutput.setOutput(alertText);
				actionOutput.setResult(ActionResult.S);
			} catch (Exception e) {
				log.error("No such alert found in the application", e.getMessage());
				actionOutput.setResult(ActionResult.F);
				actionOutput.setRemarks("No such alert found in the application");
			}
			break;

		case setText:

//			action.getElement().setLabel(Action.HANDLE_ALERT_GET_TEXT.name());
			try {
				ActionExecutorImpl_util actionExecutorImpl_util = new ActionExecutorImpl_util();

				String data = actionExecutorImpl_util.getDataValueProcessed(action.getData());

				Alert alert = driver.switchTo().alert();
				alert.sendKeys(data);

				actionOutput.setResult(ActionResult.S);
			} catch (Exception e) {
				log.error("no such alert found in the application", e.getMessage());
				actionOutput.setResult(ActionResult.F);
				actionOutput.setRemarks("No such alert found in the application");
			}
			break;

		}
		return actionOutput;

	}

}
