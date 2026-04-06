/**
 * 
 */
package com.yethi.tenjin.appium.sdk.bot.action.executor.impl;

import java.time.Duration;
import java.util.Collections;
import java.util.Iterator;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;
import org.openqa.selenium.By;
import org.openqa.selenium.Platform;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Pause;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.yethi.tenjin.Action;
import com.yethi.tenjin.Condition;
import com.yethi.tenjin.Direction;
import com.yethi.tenjin.Locator;
import com.yethi.tenjin.appium.sdk.adapter.AppiumApplication;
import com.yethi.tenjin.appium.sdk.adapter.accessor.DefaultElementAccessor;
import com.yethi.tenjin.appium.sdk.adapter.accessor.FindElementByLocatorsImpl;
import com.yethi.tenjin.appium.sdk.bot.actions.models.TestBotActionOutPut;
import com.yethi.tenjin.appium.util.ActionExecutorImpl_util;
import com.yethi.tenjin.appium.util.SelfHealUtil;
import com.yethi.tenjin.appium.util.StepRuntimeValues;
import com.yethi.tenjin.appium.util.TestBotElementActionUtil;
import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.executor.ExecutorActionOutput;
import com.yethi.tenjin.executor.screenshot.ExecutionScreenshots;
import com.yethi.tenjin.executor.screenshot.ScreenshotType;
import com.yethi.tenjin.utilities.AgentCommonUtils;
import com.yethi.tenjin.utilities.AgentProperties;
import com.yethi.tenjin.utilities.AgentSingletonUtill;
import com.yethi.tenjin.utilities.MathOperationActions;
import com.yethi.tenjin.utilities.StringActions;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

/**
 * @author yethi
 *
 */

@Slf4j
public class TestBotElementAction extends DefaultElementAccessor {

	@Setter
	private AppiumApplication appiumApplication;

	boolean cloudeDevice = false;

	public TestBotActionOutPut perform(ExecutorAction action) {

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

		TestBotActionOutPut actionOutput = new TestBotActionOutPut();
		TestBotElementActionUtil botActionUtil = new TestBotElementActionUtil();

		ActionExecutorImpl_util actionExecutorImpl_util = new ActionExecutorImpl_util();

		if (action.getAction().equals(Action.SKIPPED)) {
			actionOutput = new TestBotActionOutPut();
			actionOutput.setAction(action);
			actionOutput.setResult(ActionResult.F);
			actionOutput.setRemarks("Action has been skipped.");
			return actionOutput;
		}

		try {

			this.setDriver(this.appiumApplication.getDriver());

			AppiumDriver appiumDriver = (AppiumDriver) appiumApplication.getDriver();

			switch (action.getAction()) {

			case GO_BACK, deviceBack:

				((AppiumDriver) getDriver()).navigate().back();

				actionOutput.setResult(ActionResult.S);
				break;

			case SCREENSHOT:

				ExecutionScreenshots.captureScreenshot(getDriver(), ScreenshotType.SUCCESS, null);

				actionOutput.setResult(ActionResult.S);
				break;

			case WAIT, wait:

				int wait = (Integer.parseInt(action.getData()) * 1000);

				Thread.sleep(wait);

				actionOutput.setResult(ActionResult.S);
				break;

			case HIDE_KEYBOARD:

				this.hideKeyBoard();

				actionOutput.setResult(ActionResult.S);
				break;

			case TAP:

				this.tap(action);

				actionOutput.setResult(ActionResult.S);
				break;

			/* Handling for TenjinOnline existing functionality starts */
			case tap:

				String coordinates = null;

				if (action.getElement() != null && action.getElement().getLocators() != null) {
					for (Locator locator : action.getElement().getLocators()) {
						if (locator.getType().toString().toString().toLowerCase().startsWith("coordinate")) {
							coordinates = locator.getValue();
							break;
						}
					}

					if (!StringUtils.isBlank(coordinates)) {
						coordinates = coordinates.replace("[", "");
						coordinates = coordinates.replace("]", "");

						action.setData(coordinates);
					}
				}

				this.tap(action);

				actionOutput.setResult(ActionResult.S);
				break;
			/* Handling for TenjinOnline existing functionality ends */

			case LONG_PRESS_AT_COORDINATES:

				String[] data = action.getCoordinates().split(",");

				int x = Integer.parseInt(data[0]);

				int y = Integer.parseInt(data[1]);

				int pressDuration = Integer.parseInt(action.getData());

				this.longPressOnCoordinates(x, y, pressDuration);

				actionOutput.setResult(ActionResult.S);
				break;

			case smartWait:

				boolean actionStatus = botActionUtil.smartWait(appiumApplication, action);

				if (actionStatus) {
					actionOutput.setResult(ActionResult.S);
				} else {
					actionOutput.setResult(ActionResult.F);
					actionOutput.setRemarks("Expected condition not met for the action : " + action.getAction());
				}

				break;

			case verifyElement:

				if (botActionUtil.verifyElement(appiumApplication, action)) {
					actionOutput.setResult(ActionResult.S);
					actionOutput.setOutput("True");
				} else {
					actionOutput.setResult(ActionResult.F);
					actionOutput.setOutput("False");
					actionOutput.setRemarks("Expected condition not met for the action : " + action.getAction());
				}

				break;

			case keyPress:

				if (botActionUtil.keyPress(appiumDriver, Integer.valueOf(action.getData()), 0, 0)) {
					actionOutput.setResult(ActionResult.S);
				} else {
					actionOutput.setResult(ActionResult.F);
					actionOutput.setRemarks("Failed to perform action : " + action.getAction());
				}

				break;

			case scroll:

				botActionUtil.scrollScreen(action, appiumDriver);

				actionOutput.setResult(ActionResult.S);
				break;

			case swipe:

				switch (action.getCondition()) {

				case AfterElementLocated, afterElementLocated:

					if (botActionUtil.SwipeScreen(action, this.appiumApplication)) {
						actionOutput.setResult(ActionResult.S);

					} else {
						actionOutput.setResult(ActionResult.F);
						actionOutput.setRemarks("Failed to perform action : " + action.getAction());
					}
					break;
				case IsElementVisible, isElementVisible:

					if (botActionUtil.swipeScreenTillElementIsVisible(action, this.appiumApplication)) {
						actionOutput.setResult(ActionResult.S);
					} else {
						actionOutput.setResult(ActionResult.F);
						actionOutput.setRemarks("Failed to perform action : " + action.getAction());
					}
					break;
				case IsElementInvisible, isElementInvisible:

					if (botActionUtil.swipeScreenTillElementIsInVisible(action, this.appiumApplication)) {
						actionOutput.setResult(ActionResult.S);
					} else {
						actionOutput.setResult(ActionResult.F);
						actionOutput.setRemarks("Failed to perform action : " + action.getAction());
					}
					break;
				default:
					break;
				}

				actionOutput.setAction(action);

				return actionOutput;

			case elementScroll:

				if (botActionUtil.SwipeScreen(action, this.appiumApplication)) {
					actionOutput.setResult(ActionResult.S);

				} else {
					actionOutput.setRemarks("Failed to perform action : " + action.getAction());
				}

				break;

			case SLIDE_RIGHT, SLIDE_LEFT, SLIDE_UP, SLIDE_DOWN, slide:

				if ((action.getDirection() != null
						&& (action.getDirection() == Direction.UP || action.getDirection() == Direction.DOWN))
						|| action.getAction().equals(Action.SLIDE_UP) || action.getAction().equals(Action.SLIDE_DOWN)) {

					if (botActionUtil.slideVertical(this.appiumApplication, action)) {
						actionOutput.setResult(ActionResult.S);
					} else {
						actionOutput.setResult(ActionResult.F);
						actionOutput.setRemarks("Failed to perform action : " + action.getAction());
					}

				} else if ((action.getDirection() != null
						&& (action.getDirection() == Direction.RIGHT || action.getDirection() == Direction.LEFT))
						|| action.getAction().equals(Action.SLIDE_RIGHT)
						|| action.getAction().equals(Action.SLIDE_LEFT)) {

					if (botActionUtil.slideHorizontal(this.appiumApplication, action)) {
						actionOutput.setResult(ActionResult.S);
					} else {
						actionOutput.setResult(ActionResult.F);
						actionOutput.setRemarks("Failed to perform action : " + action.getAction());
					}

				}

				break;

			case screenshot:

				String screenshot = botActionUtil.screenshot(appiumDriver);

				actionOutput.setResult(ActionResult.S);
				actionOutput.setScreenshot(screenshot);
				break;

			case extractOTP:
				/*
				 * Added of the end space removal.
				 */
				String otp = botActionUtil.extractOTP(action.getData().trim(), appiumDriver);

				if (!StringUtils.isBlank(otp)) {

					StepRuntimeValues.setRunTimeValue(botActionUtil.getReferenceName(action.getData().trim()), otp);

					actionOutput.setResult(ActionResult.S);
					actionOutput.setOutput(otp);
				} else {
					actionOutput.setResult(ActionResult.F);
					actionOutput.setRemarks("Failed to perform action : " + action.getAction());
				}

				break;

			case uploadFile:

				if (botActionUtil.uploadFile(action, cloudeDevice, appiumDriver)) {
					actionOutput.setResult(ActionResult.S);
				} else {
					actionOutput.setResult(ActionResult.F);
					actionOutput.setRemarks("Failed to perform action : " + action.getAction());
				}

				break;

			case downloadFile:

				if (botActionUtil.downloadFile(action, appiumDriver)) {
					actionOutput.setResult(ActionResult.S);
				} else {
					actionOutput.setResult(ActionResult.F);
					actionOutput.setRemarks("Failed to perform action : " + action.getAction());
				}

				break;

			case setUserValue:

				setUserValue(action, actionOutput);

				break;

			case alert:
				try {
					performHandleAlert(appiumDriver, action, actionOutput);

				} catch (Exception e) {
					log.error("No such alert found in the application", e.getMessage());

				}
				break;

			case dataAssert:

				getCompareValue(action, actionOutput);
				actionOutput.setOutput(action.getAssertActual());

				break;

			case convertText, base64, textLength, reverseText, split, countOccurrence, trim, join, concatText,
					getSubStr, findText, replaceText, retrieveText, GET_SUB_STR, CONCAT_TEXT, REPLACE_TEXT,
					CONVERT_TEXT, TRIM, JOIN, SPLIT, BASE64, FIND_TEXT, TEXT_LENGTH, REVERSE_TEXT, COUNT_OCCURENCE,
					checkNullOrEmpty, CHECK_NULL_OR_EMPTY:
				// to update the data with the runtime field values
				updatedataFromRuntimeValue(action);

				ExecutorActionOutput executorActionOutput = StringActions.processStringAction(action);

				actionOutput = new TestBotActionOutPut(null, action, executorActionOutput.getOutput(),
						executorActionOutput.getResult(), executorActionOutput.getRemarks(), null);

				StepRuntimeValues.setRunTimeValue(action.getVariable(), executorActionOutput.getOutput());

				break;

			case minimum, maximum, truncate, absolute, roundNumber, root, raiseToPower, increment, decrement,
					evaluateExpression, sum, average, modulus, multiple:

				String inputData = actionExecutorImpl_util.getDataValueProcessed(action.getData());
				String variance = actionExecutorImpl_util.getDataValueProcessed(action.getVariance());

				action.setData(inputData);
				action.setVariance(variance);

				executorActionOutput = new MathOperationActions().performMathOperationAction(action);

				actionOutput.setAction(executorActionOutput.getAction());
				actionOutput.setResult(executorActionOutput.getResult());
				actionOutput.setRemarks(executorActionOutput.getRemarks());
				actionOutput.setOutput(executorActionOutput.getOutput());

				StepRuntimeValues.setRunTimeValue(action.getVariable(), actionOutput.getOutput());

				break;

			default:
				if (action.getAction().name().startsWith("SCROLL_")
						&& (!action.getAction().name().endsWith("TEXT_VISIBLE"))) {
					this.scroll(action);
					actionOutput.setResult(ActionResult.S);
				} else {

					actionOutput = this.executeElementAction(action);
				}

			}
		} catch (Exception e) {

			log.error(e.getMessage());

			TestBotActionOutPut output = new TestBotActionOutPut();

			output.setRemarks(e.getMessage());

			output.setResult(ActionResult.F);

			output.setAction(action);

			output.setGuiId(action.getGuiId());

			return output;
		}

		actionOutput.setAction(action);
		actionOutput.setGuiId(action.getGuiId());

		return actionOutput;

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

	private void setUserValue(ExecutorAction action, TestBotActionOutPut actionOutput) throws Exception {

		ActionExecutorImpl_util actionExecutorImpl_util = new ActionExecutorImpl_util();

		String keyTobeStored = actionExecutorImpl_util.getDataValueProcessed(action.getVariable());
		String valueTobeStored = actionExecutorImpl_util.getDataValueProcessed(action.getData());

		if (!StringUtils.isBlank(keyTobeStored) && !StringUtils.isBlank(valueTobeStored)) {

			action.setData(valueTobeStored);

			StepRuntimeValues.setRunTimeValue(keyTobeStored, valueTobeStored);
			actionOutput.setOutput(valueTobeStored);
			actionOutput.setResult(ActionResult.S);
		} else {
			actionOutput.setResult(ActionResult.F);
			actionOutput.setRemarks("Required data not found to set user defined value.");
		}

	}

	private void getCompareValue(ExecutorAction action, TestBotActionOutPut actionOutput) throws Exception {

		ActionExecutorImpl_util actionExecutorImpl_util = new ActionExecutorImpl_util();

		String actualValue = actionExecutorImpl_util.getDataValueProcessed(action.getAssertActual());
		String expectedValue = actionExecutorImpl_util.getDataValueProcessed(action.getData());

		action.setAssertActual(actualValue);
		action.setData(expectedValue);

		try {

			if (action.getData() != null && action.getAssertActual() != null) {

				if (AgentCommonUtils.dataValueComparision(action.getAssertActual(), action.getData(),
						action.getCondition(), action.getIsCaseSensitive())) {
					actionOutput.setResult(ActionResult.S);

				} else {

					actionOutput.setResult(ActionResult.F);
					actionOutput.setRemarks("Validation failed due to actual value is not matched.");
				}

			} else {

				actionOutput.setResult(ActionResult.F);
				actionOutput.setRemarks("Expected or Actual data is empty or data is not captured.");
			}

		} catch (Exception e) {

			log.warn("Couldn't validate expected value beacuse--> {}", action.getElement().getLabel(), e.getMessage());
			actionOutput.setResult(ActionResult.F);
			actionOutput.setRemarks("Failed to validate data due to " + e.getMessage());

		}

		actionOutput.setAction(action);

	}

	/* Implemented for T40ALT-216 starts */
	/**
	 * @deprecated this method was the hot fix for story T40ALT-216.
	 *             https://tenjin-automation.atlassian.net/browse/T40ALT-216
	 * 
	 * @param action
	 * @param driver
	 * @return
	 */
	@Deprecated
	private Optional<WebElement> findElementByTextData(ExecutorAction elementAction) {

		Optional<String> isRunTimeKey = AgentCommonUtils.isRunTimeKey(elementAction.getData());

		if (isRunTimeKey.isPresent()) {
			elementAction.setData(StepRuntimeValues.getRunTimeValue(isRunTimeKey.get()));
		}
		return FindElementByLocatorsImpl.getInstance().findElementByText(elementAction, getDriver());
	}

	/**
	 * @param driver
	 * @param action
	 * @return
	 */
	private TestBotActionOutPut executeElementAction(ExecutorAction elementAction) {

		TestBotActionOutPut output = new TestBotActionOutPut();
		Optional<WebElement> webElement = java.util.Optional.empty();

		if (elementAction.getAction().equals(Action.SMART_WAIT)) {
			return this.performSmartWaitAction(appiumApplication, elementAction, output);

		} else if (elementAction.getAction().equals(Action.CLICK_BY_TEXT)) {
			webElement = findElementByTextData(elementAction);

		} else if (elementAction.getElement().getLabel() != null
				&& elementAction.getElement().getLabel().equalsIgnoreCase("Generic Element")
				&& elementAction.getElement().getTag() != null
				&& elementAction.getElement().getTag().equalsIgnoreCase("Generic Element")) {

			TestBotElementActionUtil testUtil = new TestBotElementActionUtil();
			WebElement webElementloc = testUtil.getExactEleFromList(elementAction, elementAction.getElementCondition(),
					elementAction.getTextData(), this.appiumApplication);

			if (webElementloc.getTagName() != null && webElementloc.getTagName().equalsIgnoreCase("span")) {
				webElementloc = webElementloc.findElement(By.xpath(".."));
			}

			webElement = Optional.ofNullable(webElementloc);

		}

		else {

			webElement = FindElementByLocatorsImpl.getInstance().findElement(this.appiumApplication,
					elementAction.getElement());

			String instanceId = StringUtils.trim(AgentProperties.getProperty("tenjin.instanceid"));
			// webElement=null;
			// call the self heal api to get the webelemnet
			if ((!StringUtils.isBlank(instanceId) && (webElement == null || webElement.isEmpty()))
					&& (AgentSingletonUtill.getInstance().getSelfHealMap().get(Thread.currentThread().getName()) != null
							&& AgentSingletonUtill.getInstance().getSelfHealMap()
									.get(Thread.currentThread().getName()))) {
				log.info("In the AI selfHealing process");
				webElement = SelfHealUtil.selfHealingCall(elementAction.getElement(),
						(AppiumDriver) this.appiumApplication.getDriver(), elementAction);

			}

		}

		return this.performElementAction(elementAction, webElement, output);

	}

	public TestBotActionOutPut performElementAction(ExecutorAction elementAction, Optional<WebElement> webElement,
			TestBotActionOutPut output) {

		if (webElement.isPresent()) {

			try {

				ActionExecutorImpl_util actionExecutorImpl_util = new ActionExecutorImpl_util();

				String inputDataValue = null;

				switch (elementAction.getAction()) {

				case SETVALUE, setValue:

					inputDataValue = actionExecutorImpl_util.getDataValueProcessed(elementAction.getData());

					elementAction.setData(inputDataValue);

					if (elementAction.getData() == null) {
						output.setResult(ActionResult.F);
						output.setRemarks("Input value is missing. Please provide a valid input to proceed in "
								+ elementAction.getElement().getLabel() + "");
						break;
					}

					this.input(elementAction, webElement.get(), elementAction.getData());

					output.setOutput(elementAction.getData());
					output.setResult(ActionResult.S);

					break;

				case SENDKEYS, sendKeys, Input:

					inputDataValue = actionExecutorImpl_util.getDataValueProcessed(elementAction.getData());

					elementAction.setData(inputDataValue);

					this.click(elementAction, webElement.get());
					sendKeys(inputDataValue);

					output.setOutput(inputDataValue);
					output.setResult(ActionResult.S);

					break;

				case CLICK, CLICK_BY_TEXT, Click, click:

					this.click(elementAction, webElement.get());

					output.setResult(ActionResult.S);

					break;

				case DOUBLECLICK, Doubleclick, dblclick:

					this.doubleClick(elementAction, webElement.get());

					output.setResult(ActionResult.S);

					break;

				case GET_TEXT, getValue:

					String value = this.getValue(elementAction, elementAction.getElement().getType(), webElement.get());

					output.setOutput(value);

					if (!StringUtils.isBlank(AgentProperties.getProperty("tenjin.instanceid"))
							&& !StringUtils.isBlank(elementAction.getVariable())) {

						StepRuntimeValues.setRunTimeValue(elementAction.getVariable(), value);

					} else {

						StepRuntimeValues.setRunTimeValue(elementAction.getElement().getLabel(), value);
					}

					output.setResult(ActionResult.S);

					break;

				case GET_INDEX_SUB_TEXT:

					String valueFromApplication = this.getValue(elementAction, elementAction.getElement().getType(),
							webElement.get());

					String[] indexes = elementAction.getData().split(",");

					String subString = (valueFromApplication).substring(Integer.parseInt(indexes[0]),
							Integer.parseInt(indexes[1]));

					output.setOutput(subString);

					String uniqueName = elementAction.getUniqueName();

					if (uniqueName != null)
						elementAction.getElement().setLabel(uniqueName);

					StepRuntimeValues.setRunTimeValue(elementAction.getElement().getLabel(), subString);

					output.setResult(ActionResult.S);

					break;

				case GET_ANNOTATED_SUB_TEXT:

					String messageFromApplication = this.getValue(elementAction, elementAction.getElement().getType(),
							webElement.get());

					String subText = AgentCommonUtils.getAnnotedSubText(messageFromApplication,
							elementAction.getData());

					output.setOutput(subText);

					String uniqueName1 = elementAction.getUniqueName();

					if (uniqueName1 != null)
						elementAction.getElement().setLabel(uniqueName1);

					output.setResult(ActionResult.S);

					break;

				case CLEAR, clear:

					webElement.get().clear();

					output.setResult(ActionResult.S);

					break;

				case COMPARE, VALIDATE:

					this.getValidateActionOutput(elementAction, webElement.get(), output);

					break;

				case compare, Compare:

					inputDataValue = actionExecutorImpl_util.getDataValueProcessed(elementAction.getData());
					elementAction.setData(inputDataValue);

					this.getValueCompare(elementAction, webElement.get(), output);
					break;

				case IS_PRESENT:

					output.setResult(ActionResult.S);

					break;

				case IS_ENABLED:

					if (webElement.get().isEnabled()) {

						output.setResult(ActionResult.S);

					} else {

						output.setResult(ActionResult.F);

						output.setRemarks("Assertion is failed due to element is not enabled.");

					}

					break;

				case IS_NOT_ENABLED:

					if (!webElement.get().isEnabled()) {

						output.setResult(ActionResult.S);

					} else {

						output.setResult(ActionResult.F);

					}

					break;

				case LONG_PRESS_ON_ELEMENT:

					this.elementLongPress(elementAction, webElement.get());

					output.setResult(ActionResult.S);

					break;

				/* action added for TenjinOnline started */
				case getsubstring:

					String valueFromApp = this.getValue(elementAction, elementAction.getElement().getType(),
							webElement.get());

					Integer startIndex = elementAction.getIndex() - 1;
					Integer endIndex = elementAction.getEndIndex();

					if (startIndex < 0 || (endIndex != null && endIndex > valueFromApp.length())) {

						log.info("Invalid substring indexes: " + elementAction.getIndex() + ", " + endIndex);
						output.setResult(ActionResult.F);
						output.setRemarks("Invalid substring indexes: " + elementAction.getIndex() + ", " + endIndex);

					} else {

						if (endIndex == null)
							endIndex = valueFromApp.length();

						String subStringValue = valueFromApp.substring(startIndex, endIndex);

						StepRuntimeValues.setRunTimeValue(elementAction.getVariable(), subStringValue);

						output.setOutput(subStringValue);
						output.setResult(ActionResult.S);
					}

					break;

				case regexCompare:

					String regexValueFromApplicaton = this.getValue(elementAction, elementAction.getElement().getType(),
							webElement.get());

					Pattern pattern = Pattern.compile(elementAction.getData());
					Matcher matcher = pattern.matcher(regexValueFromApplicaton);

					if (matcher.matches()) {
						output.setResult(ActionResult.S);
					} else {
						output.setResult(ActionResult.F);
						output.setRemarks("Actual pattern doesn't matches with value from application.");
					}

					output.setOutput(regexValueFromApplicaton);

					break;

				/* action added for TenjinOnline ends */

				default:

					if (elementAction.getAction().name().startsWith("SWIPE_")
							&& elementAction.getAction().name().endsWith("TEXT_VISIBLE")) {

						if (this.swipeTillTextVisible(elementAction, webElement.get())) {
							output.setResult(ActionResult.S);
						} else {
							output.setResult(ActionResult.F);
						}

					} else if (elementAction.getAction().name().startsWith("SWIPE_")) {

						this.swipe(elementAction, webElement.get());

						output.setResult(ActionResult.S);

					} else {

						output.setRemarks("Unknown action type.");

						output.setResult(ActionResult.F);
					}
				}

			} catch (Exception e) {

				log.error(e.getMessage());

				output.setRemarks("Error occured while performing action for field '"
						+ elementAction.getElement().getLabel() + "'");

				output.setResult(ActionResult.F);
			}
		} else {

			if (elementAction.getAction().equals(Action.IS_NOT_PRESENT)) {
				output.setResult(ActionResult.S);

			} else if (elementAction.getAction().equals(Action.IS_PRESENT)) {
				output.setResult(ActionResult.F);
				output.setRemarks("Assertion is failed due to absence of the element.");

			} else {
				output.setResult(ActionResult.F);

				if (elementAction.getElement() != null) {
					output.setRemarks("Not found " + elementAction.getElement().getLabel() + " element.");
				} else {
					output.setRemarks("Element not found.");
				}
			}
		}

//		output.setAction(elementAction);
//		output.setGuiId(elementAction.getGuiId());

		return output;

	}

	private void getValueCompare(ExecutorAction elementAction, WebElement webElement,
			TestBotActionOutPut actionOutput) {

		try {

			if (elementAction.getData() != null) {

				String val = this.getValue(elementAction, elementAction.getElement().getType(), webElement);

				if (AgentCommonUtils.dataValueComparision(val, elementAction.getData(), elementAction.getCondition(),
						elementAction.getIsCaseSensitive())) {

					actionOutput.setResult(ActionResult.S);

				} else {

					actionOutput.setResult(ActionResult.F);
					actionOutput.setRemarks("Validation failed due to actual value is not matched.");
				}

				actionOutput.setOutput(val);

			} else {

				actionOutput.setResult(ActionResult.F);
				actionOutput.setRemarks("Expected or Actual data is empty or data is not captured.");
			}

		} catch (Exception e) {

			log.warn("Couldn't validate expected value beacuse--> {}", elementAction.getElement().getLabel(),
					e.getMessage());
			actionOutput.setResult(ActionResult.F);
			actionOutput.setRemarks("Failed to validate data due to " + e.getMessage());

		}

		actionOutput.setAction(elementAction);

	}

	private JSONObject getSubstringByReferenceText(Optional<WebElement> webElement, String data,
			ExecutorAction botAction, TestBotActionOutPut output) {
		JSONObject executeBotResponse = new JSONObject();
		int refTextCount = botAction.getIndex();
		String referenceText = botAction.getVariable();
		String text = "";
		try {
			if (webElement.get().getTagName().equals("li")) {
				text = webElement.get().getText();
			} else {
				text = webElement.get().getAttribute("value");
			}
			if (text == null || text.isBlank()) {
				text = webElement.get().getText();
			}

			// added logic for the substring referenceName[startindex-endindex]
			String referenceName = data.substring(data.indexOf("[") + 1, data.indexOf("]"));
			executeBotResponse.put("value", text);
			String responseLoc = null;
			if (referenceText != null && !referenceText.isBlank() && refTextCount != -1) {
				int startIndex = getStartIndexBasedOnWord(text, refTextCount, referenceText);
				executeBotResponse.put("startIndex", startIndex);
				responseLoc = getSubStringIndex(data, referenceName, output, executeBotResponse);

			}
			if (responseLoc != null) {
				executeBotResponse.put("message", "Value fetched successfully");
				executeBotResponse.put("value", responseLoc);
				// saveRuntimeValue(data.substring(0, data.indexOf("[")), responseLoc);
				// added for the reference name
				botAction.setData(data.substring(0, data.indexOf("[")));
			} else {

			}

			executeBotResponse.put("value", responseLoc);

		} catch (Exception e) {
			return null;
		}
		return executeBotResponse;
	}

	private int getStartIndexBasedOnWord(String text, int count, String word) {

		int currIndex = -1;
		int endIndex = 0;
		for (int i = 0; i < count; i++) {
			currIndex = text.indexOf(word, currIndex + 1);
		}
		if (currIndex != -1) {
			endIndex = currIndex + word.length();
			return endIndex;
		}
		return currIndex;
	}

	private void hideKeyBoard() {

		if (appiumApplication.getMobileDevice().getPlatform().equals(Platform.ANDROID)) {

			((AndroidDriver) getDriver()).hideKeyboard();

		} else {

			((IOSDriver) getDriver()).hideKeyboard();

		}
	}

	/**
	 * 
	 * @param stringValue
	 * @param indexReference
	 * @param output
	 * @param responseObj
	 * @return
	 */
	public String getSubStringIndex(String stringValue, String indexReference, TestBotActionOutPut output,
			JSONObject responseObj) {
		if (responseObj != null) {
			int startIndex1 = -1;
			if (responseObj.has("startIndex")) {
				startIndex1 = (int) responseObj.get("startIndex");
			}

			if (startIndex1 != -1) {
				String[] strLOck = indexReference.replaceAll("[^0-9-]+", "").split("-");
				int startIndex = startIndex1 + Integer.parseInt(strLOck[0]);
				int endIndex = startIndex1 + Integer.parseInt(strLOck[1]) + 1;
				if (startIndex > endIndex || endIndex > stringValue.length()) {

					responseObj.put("message", "Invalid Index for the Substring");

					output.setRemarks("Invalid Index for the Substring");

					return null;

				}
				return stringValue.substring(startIndex, endIndex);
			}
		}
		String[] subStrIndexes = indexReference.replaceAll("[^0-9-]+", "").split("-");
		int startIndex = Integer.parseInt(subStrIndexes[0]);
		int endIndex = Integer.parseInt(subStrIndexes[1]) + 1;

		if (startIndex > endIndex || stringValue.length() < startIndex || stringValue.length() < endIndex) {
			output.setResult(ActionResult.F);
			output.setRemarks(
					"Please provide valid index pair for substring. Actual value from application is : " + stringValue);
			return null;
		}

		String subStringValue = stringValue.substring(startIndex, endIndex);
		output.setResult(ActionResult.S);

		return subStringValue;
	}

	/**
	 * 
	 * @param sourceElement
	 * @param destinationElement
	 * @return
	 */
	public boolean dragAndDrop(String action1, ExecutorAction source, ExecutorAction destination,
			AppiumApplication application) {

		WebElement element = FindElementByLocatorsImpl.getInstance().findElement(application, source.getElement())
				.get();

		WebElement destElement = FindElementByLocatorsImpl.getInstance()
				.findElement(application, destination.getElement()).get();

		try {

			Rectangle eleRect = element.getRect();

			int startX = eleRect.getX();

			int startY = eleRect.getY();

			int sourceEleHeight = eleRect.getHeight() / 2;

			int sourceEleWidth = eleRect.getWidth() / 2;

			// destination element

			Rectangle destEleRect = destElement.getRect();

			int endX = destEleRect.getX();

			int endY = destEleRect.getY();

			int destEleHeight = destEleRect.getHeight() / 2;

			int destEleWidth = destEleRect.getWidth() / 2;

			PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");

			Sequence seq = new Sequence(finger, 1);

			seq.addAction(finger.createPointerMove(Duration.ofMillis(0), PointerInput.Origin.viewport(),
					startX + sourceEleWidth, startY + sourceEleHeight));

			seq.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));

			seq.addAction(new Pause(finger, Duration.ofSeconds(5)));

			seq.addAction(finger.createPointerMove(Duration.ofMillis(0), PointerInput.Origin.viewport(),
					endX + destEleWidth, endY + destEleHeight));

			seq.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

			application.getDriver().perform(Collections.singletonList(seq));

			log.info("message", "Successfully perform drag and drop action ");

		} catch (Exception e) {

			log.debug("message", "Error while performing drag and drop action");

		}

		return true;
	}

	/**
	 * 
	 * @param elementAction
	 * @param webElement
	 * @param actionOutput
	 * @return
	 */
	private TestBotActionOutPut getValidateActionOutput(ExecutorAction elementAction, WebElement webElement,
			TestBotActionOutPut actionOutput) {

		try {

			ActionExecutorImpl_util actionExecutorImpl_util = new ActionExecutorImpl_util();

			String val = this.getValue(elementAction, elementAction.getElement().getType(), webElement);

			String inputDataValue = actionExecutorImpl_util.getDataValueProcessed(elementAction.getData());

			if (inputDataValue != null) {

				if (AgentCommonUtils.validateForStringOrNumericallyEqual(inputDataValue, val)) {

					actionOutput.setResult(ActionResult.S);

				} else {
					actionOutput.setResult(ActionResult.F);
					actionOutput.setRemarks("Validation failed due to actual value is not matched.");
				}
				actionOutput.setOutput(val);

			} else {
				actionOutput.setResult(ActionResult.F);
				actionOutput.setRemarks("Expected or Actual data is empty or data is not captured.");
			}

		} catch (Exception e) {

			log.warn("Couldn't validate expected value beacuse--> {}", elementAction.getElement().getLabel(),
					e.getMessage());

			actionOutput.setResult(ActionResult.F);
			actionOutput.setRemarks("Failed to validate data due to " + e.getMessage());

		}

		actionOutput.setAction(elementAction);

		return actionOutput;

	}

	/**
	 * 
	 * @param appiumApplication
	 * @param elementAction
	 * @param output
	 * @return
	 */
	public TestBotActionOutPut performSmartWaitAction(AppiumApplication appiumApplication, ExecutorAction elementAction,
			TestBotActionOutPut output) {

		Optional<WebElement> webElement = Optional.empty();

		boolean isEleCondition = false;

		try {
			long startTime = System.currentTimeMillis();
			int maxWaitDuration = elementAction.getActionTimeout() == 0 ? 2 : elementAction.getActionTimeout();

			while ((((System.currentTimeMillis() - startTime) / 1000) < maxWaitDuration) && !isEleCondition) {

				webElement = FindElementByLocatorsImpl.getInstance().findElement(appiumApplication,
						elementAction.getElement());

				if (webElement.isPresent()) {

					try {

						String elementAttribute = null;

						switch (Condition.valueOf(elementAction.getData())) {

						case IS_ELEMENT_VISIBLE:
							isEleCondition = webElement.get().isDisplayed();
							break;

						case IS_ELEMENT_INVISIBLE:
							isEleCondition = !webElement.get().isDisplayed();
							break;

						case IS_ELEMENT_ENABLED:

							try {
								elementAttribute = webElement.get().getAttribute("enabled");
							} catch (Exception e) {
								log.debug("Error while get element attribute.");
							}

							if (elementAttribute != null && elementAttribute.equalsIgnoreCase("true")) {
								isEleCondition = true;
							}

							break;

						case IS_ELEMENT_DISABLED:

							try {
								elementAttribute = webElement.get().getAttribute("enabled");
							} catch (Exception e) {
								log.debug("Error while get element attribute.");
							}

							if (elementAttribute != null && elementAttribute.equalsIgnoreCase("false")) {
								isEleCondition = true;
							}

							break;

						case IS_ELEMENT_SELECTED:

							try {
								elementAttribute = webElement.get().getAttribute("checked");
							} catch (Exception e) {
								log.debug("Error while get element attribute.");
							}

							if (elementAttribute != null && elementAttribute.equalsIgnoreCase("true")) {
								isEleCondition = true;
							}

							break;

						case IS_ELEMENT_UNSELECTED:

							try {
								elementAttribute = webElement.get().getAttribute("checked");
							} catch (Exception e) {
								log.debug("Error while get element attribute.");
							}

							if (elementAttribute != null && elementAttribute.equalsIgnoreCase("false")) {
								isEleCondition = true;
							}

							break;

						case IS_ELEMENT_CLICKABLE:

							try {
								elementAttribute = webElement.get().getAttribute("clickable");
							} catch (Exception e) {
								log.debug("Error while get element attribute.");
							}

							if (elementAttribute != null && !elementAttribute.trim().equals("")) {
								if (elementAttribute.equalsIgnoreCase("true")) {
									isEleCondition = true;
								}
							} else if ((webElement.get().isEnabled() && webElement.get().isDisplayed())) {
								isEleCondition = true;
							}

							break;

						}

					} catch (Exception e) {
						isEleCondition = false;
						log.error("Error occured while performing smart wait action.");
					}
				} else if (Condition.valueOf(elementAction.getData()).equals(Condition.IS_ELEMENT_INVISIBLE)) {
					isEleCondition = true;
				}
			}
		} catch (Exception e) {
			output.setRemarks(
					"Error occured while performing action for field '" + elementAction.getElement().getLabel() + "'");
			output.setResult(ActionResult.F);
		}

		if (isEleCondition) {
			output.setResult(ActionResult.S);
		} else {
			output.setResult(ActionResult.F);
			output.setRemarks("Element is not available with the exepected condition.");
		}

		output.setAction(elementAction);
		output.setGuiId(elementAction.getGuiId());
		return output;
	}

	private TestBotActionOutPut performHandleAlert(AppiumDriver appiumDriver, ExecutorAction action,
			TestBotActionOutPut actionOutput) {

		switch (action.getCondition()) {

		case accept:

//			action.getElement().setLabel(Action.HANDLE_ALERT_ACCEPT.name());
			try {
				appiumDriver.switchTo().alert().accept();
				actionOutput.setResult(ActionResult.S);

			} catch (Exception e) {

				try {
					WebDriverWait wait = new WebDriverWait(appiumDriver, Duration.ofSeconds(1));
					WebElement okButton = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(
							".//*[translate(@text, 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz') = 'accept'"
									+ " or translate(@text, 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz') = 'yes'"
									+ " or translate(@text, 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz') = 'allow'"
									+ " or translate(@text, 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz') = 'ok'"
									+ "or @resource-id='android:id/button1']")));
					okButton.click();
					actionOutput.setResult(ActionResult.S);

				} catch (Exception inner) {
					log.error("No such alert found in the application", e.getMessage());
					actionOutput.setResult(ActionResult.F);
					actionOutput.setRemarks("No such alert found in the application" + e.getMessage());
				}

			}
			break;
		case dismiss:

//			action.getElement().setLabel(Action.HANDLE_ALERT_DISMISS.name());
			try {

				appiumDriver.switchTo().alert().dismiss();
				actionOutput.setResult(ActionResult.S);

			} catch (Exception e) {
				try {
					WebDriverWait wait = new WebDriverWait(appiumDriver, Duration.ofSeconds(1));
					WebElement cancelButton = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(
							".//*[translate(@text, 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz') = 'dismiss'"
									+ " or translate(@text, 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz') = 'cancel'"
									+ " or translate(@text, 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz') = 'no'"
									+ " or @resource-id='android:id/button2']")));
					cancelButton.click();
					actionOutput.setResult(ActionResult.S);

				} catch (Exception ex) {
					log.error("No such alert found in the application", e.getMessage());
					actionOutput.setResult(ActionResult.F);
					actionOutput.setRemarks("No such alert found in the application" + e.getMessage());
				}

			}
			break;

		case getText:

//			action.getElement().setLabel(Action.HANDLE_ALERT_GET_TEXT.name());
			try {
				String alertText = appiumDriver.switchTo().alert().getText();

				StepRuntimeValues.setRunTimeValue(action.getVariable(), alertText);

				actionOutput.setOutput(alertText);
				actionOutput.setResult(ActionResult.S);

			} catch (Exception e) {
				try {
					WebDriverWait wait = new WebDriverWait(appiumDriver, Duration.ofSeconds(1));
					WebElement messageElement = wait
							.until(ExpectedConditions.presenceOfElementLocated(By.id("android:id/message")));
					String alertText = messageElement.getText();
					actionOutput.setOutput(alertText);
					actionOutput.setResult(ActionResult.S);

				} catch (TimeoutException ignored) {
					log.error("No such alert found in the application", e.getMessage());
					actionOutput.setResult(ActionResult.F);
					actionOutput.setRemarks("No such alert found in the application" + e.getMessage());

				}

			}
			break;

		case setText:

//			action.getElement().setLabel(Action.HANDLE_ALERT_GET_TEXT.name());
			try {
				appiumDriver.switchTo().alert().sendKeys(action.getData());
				actionOutput.setResult(ActionResult.S);

			} catch (Exception e) {
				log.error("no such alert found in the application", e.getMessage());
				actionOutput.setResult(ActionResult.F);
				actionOutput.setRemarks("No such alert found in the application" + e.getMessage());

			}
			break;

		}
		return actionOutput;

	}
}
