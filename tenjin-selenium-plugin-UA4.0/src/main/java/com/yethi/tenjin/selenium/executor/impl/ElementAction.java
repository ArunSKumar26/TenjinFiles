	package com.yethi.tenjin.selenium.executor.impl;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.ScriptException;

import org.apache.commons.lang3.StringUtils;
import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.json.JSONObject;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import com.yethi.tenjin.Action;
import com.yethi.tenjin.Condition;
import com.yethi.tenjin.agent.learner.ElementType;
import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.executor.ExecutorActionOutput;
import com.yethi.tenjin.sdk.accessors.DefaultElementAccessor;
import com.yethi.tenjin.sdk.accessors.ElementAccessor;
import com.yethi.tenjin.sdk.accessors.SeleniumElementAccessor;
import com.yethi.tenjin.sdk.adapter.Application;
import com.yethi.tenjin.selenium.utils.ActionExecutorImpl_util;
import com.yethi.tenjin.selenium.utils.ElementActionUtil;
import com.yethi.tenjin.selenium.utils.ElementVerifyUtil;
import com.yethi.tenjin.selenium.utils.FrameSwitchingUtility;
import com.yethi.tenjin.selenium.utils.ScrollUtil;
import com.yethi.tenjin.selenium.utils.SeleniumLernerUtil;
import com.yethi.tenjin.selenium.utils.SelfHealUtil;
import com.yethi.tenjin.selenium.utils.StepRuntimeValues;
import com.yethi.tenjin.utilities.AgentCommonUtils;
import com.yethi.tenjin.utilities.AgentProperties;
import com.yethi.tenjin.utilities.AgentSingletonUtill;

import lombok.extern.slf4j.Slf4j;

/**
 * @author Virupaksha.VT
 *
 */
@Slf4j
public class ElementAction {

	/**
	 * 
	 * @param application
	 * @param action
	 * @return
	 */
	public ExecutorActionOutput executeAction(Application application, ExecutorAction action) {

		try {

			application.handleAlerts(application.getDriver());

		} catch (Exception e) {

			ExecutorActionOutput actionOutput = new ExecutorActionOutput();

			action.setTerminateOnError(true);

			actionOutput.setAction(action);

			actionOutput.setRemarks(e.getMessage());

			actionOutput.setResult(ActionResult.E);

			return actionOutput;
		}

		List<ElementType> elementTypes = application.getElementTypes();

		String type = action.getElement().getType();

		SeleniumElementAccessor accessor = this.getAccessor(application.getDriver(), elementTypes, type);

		return this.elementActionHandler(application.getDriver(), action, accessor);

	}

	/**
	 * 
	 * @param driver
	 * @param elementAction
	 * @param accessor
	 * @return
	 */

	private ExecutorActionOutput elementActionHandler(WebDriver driver, ExecutorAction elementAction,
			SeleniumElementAccessor accessor) {

		ExecutorActionOutput actionOutput = new ExecutorActionOutput();

		Optional<WebElement> webElement = null;

		try {

			if (elementAction.getAction().equals(Action.SMART_WAIT)) {
				return this.performSmartWait(driver, elementAction, actionOutput);

			} else if (elementAction.getAction().equals(Action.CLICK_BY_TEXT)
					|| elementAction.getAction().equals(Action.clickText)) {

				webElement = FindElementByLocatorsImpl.getInstance().findButtonOrLinkElement(driver,
						elementAction.getData());

			}

			else if (elementAction.getElement().getLabel() != null
					&& elementAction.getElement().getLabel().equalsIgnoreCase("Generic Element")
					&& elementAction.getElement().getTag() != null
					&& elementAction.getElement().getTag().equalsIgnoreCase("Generic Element")
					&& elementAction.getElement().getElementClass() != null
					&& elementAction.getElement().getElementClass().equalsIgnoreCase("Generic Element")) {

				SeleniumLernerUtil testloca = new SeleniumLernerUtil();

				webElement = testloca.getGenericElement(elementAction, elementAction.getElement(), driver);

			} else if (elementAction.getAction() == Action.verifyElement
					|| elementAction.getAction() == Action.VERIFYELEMENT) {

				if (ElementVerifyUtil.verifyElement(elementAction, driver, actionOutput)) {

					actionOutput.setResult(ActionResult.S);

				} else {

					actionOutput.setResult(ActionResult.F);

					actionOutput.setRemarks("Assertion is failed due to absence of the element.");
				}

				actionOutput.setAction(elementAction);

				return actionOutput;

			} else if (elementAction.getAction() == Action.smartWait) {

				if (ElementVerifyUtil.performSmartWait(elementAction, driver)) {

					actionOutput.setResult(ActionResult.S);

				} else {

					actionOutput.setResult(ActionResult.F);

					actionOutput.setRemarks("Assertion is failed due to absence of the element.");

				}

				actionOutput.setAction(elementAction);

				return actionOutput;
			}

			else {

				// check for the parent element
				String instanceId = StringUtils.trim(AgentProperties.getProperty("tenjin.instanceid"));

				if (!StringUtils.isBlank(instanceId)) {

					webElement = new FrameSwitchingUtility().switchDriverToTheIframe(elementAction.getElement(),
							driver);

				}

				if (webElement == null || webElement.isEmpty()) {

					webElement = FindElementByLocatorsImpl.getInstance().findElement(driver,
							elementAction.getElement());

				}
				// call the self heal api to get the webelemnet
				if ((!StringUtils.isBlank(instanceId) && (webElement == null || webElement.isEmpty()))
						&& (AgentSingletonUtill.getInstance().getSelfHealMap()
								.get(Thread.currentThread().getName()) != null
								&& AgentSingletonUtill.getInstance().getSelfHealMap()
										.get(Thread.currentThread().getName()))) {
					log.info("In the AI selfHealing process");
					webElement = SelfHealUtil.selfHealingCall(elementAction.getElement(), driver, elementAction);

				}

			}

			log.info("Performing {} action on element {}", elementAction.getAction().name(),
					elementAction.getElement().getLabel());

			switch (elementAction.getAction()) {

			case IS_PRESENT:

				if (webElement.isPresent()) {

					actionOutput.setResult(ActionResult.S);

				} else {

					actionOutput.setResult(ActionResult.F);

					actionOutput.setRemarks("Assertion is failed due to absence of the element.");

				}

				actionOutput.setAction(elementAction);

				break;

			case IS_NOT_PRESENT:

				if (!webElement.isPresent()) {

					actionOutput.setResult(ActionResult.S);

				} else {

					actionOutput.setResult(ActionResult.F);

					actionOutput.setRemarks("Assertion is failed due to presence of the element.");
				}

				actionOutput.setAction(elementAction);

				break;

			case KEYPRESS, keyPress:

				if (!ElementActionUtil.keyPress(elementAction.getData(), elementAction, driver, webElement.get())) {

					actionOutput = new ExecutorActionOutput(elementAction, null, ActionResult.F,
							"KeyPress Failed for the Key " + elementAction.getData());

				} else {
					actionOutput = new ExecutorActionOutput(elementAction, null, ActionResult.S, null);

				}

				break;
			case VERIFYELEMENT, verifyElement:

				if (ElementVerifyUtil.verifyElement(elementAction, driver, actionOutput)) {

					actionOutput.setResult(ActionResult.S);

				} else {

					actionOutput.setResult(ActionResult.F);

					actionOutput.setRemarks("Assertion is failed due to absence of the element.");
				}

				actionOutput.setAction(elementAction);

				break;

			case smartWait:

				if (ElementVerifyUtil.performSmartWait(elementAction, driver)) {

					actionOutput.setResult(ActionResult.S);

				} else {

					actionOutput.setResult(ActionResult.F);

					actionOutput.setRemarks("Assertion is failed due to absence of the element.");

				}

				actionOutput.setAction(elementAction);
				break;

			default:

				if (webElement.isPresent()) {

					actionOutput = this.performAction(elementAction, accessor, webElement, actionOutput);

				} else if (elementAction.getElement().getType() != null
						&& (elementAction.getElement().getType().equalsIgnoreCase("button")
								|| elementAction.getElement().getType().equalsIgnoreCase("navigator"))) {

					return this.navigationAndButtonActionHandler(driver, elementAction, accessor);

				} else {

					elementAction.setTerminateOnError(true);

					actionOutput.setAction(elementAction);

					actionOutput.setRemarks("Action failed because the element " + elementAction.getElement().getLabel()
							+ " was not found.");

					actionOutput.setResult(ActionResult.F);

				}

				break;

			}

		} catch (Exception e) {

			log.error(e.getMessage());

			actionOutput = this.buildResult("unable to locate the element " + elementAction.getElement().getLabel(),
					ActionResult.E, elementAction);

			elementAction.setTerminateOnError(true);

			actionOutput.setAction(elementAction);

		}

		return actionOutput;
	}

	/**
	 * 
	 * @param driver
	 * @param elementTypes
	 * @param elementType
	 * @return
	 */

	private SeleniumElementAccessor getAccessor(WebDriver driver, List<ElementType> elementTypes, String elementType) {

		Optional<ElementType> eleType = elementTypes.stream().filter(t -> t.getType().equalsIgnoreCase(elementType))
				.findFirst();

		if (eleType.isPresent() && (eleType.get().getAccessor()) != null) {

			SeleniumElementAccessor accessor = eleType.get().getAccessor();

			accessor.setDriver(driver);

			return accessor;
		}

		SeleniumElementAccessor accessor = new DefaultElementAccessor();

		accessor.setDriver(driver);

		return accessor;
	}

	/**
	 * 
	 * @param elementAction
	 * @param accessor
	 * @param webElement
	 * @param actionOutput
	 * @return
	 */
	private ExecutorActionOutput performAction(ExecutorAction elementAction, SeleniumElementAccessor accessor,
			Optional<WebElement> webElement, ExecutorActionOutput actionOutput) {

		try {
			/* Modified by Vishnu for T40ALT-19 starts */
			ActionExecutorImpl_util actionExecutorImpl_util = new ActionExecutorImpl_util();

			String inputDataValue = null;

			switch (elementAction.getAction()) {

			case INPUT, SETVALUE, setValue:

				inputDataValue = actionExecutorImpl_util.getDataValueProcessed(elementAction.getData());

				elementAction.setData(inputDataValue);

				if (elementAction.getData() == null) {
					actionOutput.setResult(ActionResult.F);
					actionOutput.setRemarks("Input value is missing. Please provide a valid input to proceed in "
							+ elementAction.getElement().getLabel() + "");

					break;
				}

				if (elementAction.getData() != null) {
					accessor.input(webElement.get(), elementAction.getData());
					actionOutput.setOutput(elementAction.getData());
					actionOutput.setResult(ActionResult.S);

				}
				break;

			case SENDKEYS, sendKeys:

				inputDataValue = actionExecutorImpl_util.getDataValueProcessed(elementAction.getData());

				elementAction.setData(inputDataValue);

				if (elementAction.getData() != null) {
					accessor.click(webElement.get(), inputDataValue);
					accessor.sendKeys(elementAction.getData());

					actionOutput.setOutput(elementAction.getData());
					actionOutput.setResult(ActionResult.S);

				} else {

					actionOutput.setResult(ActionResult.F);
					actionOutput.setRemarks("Failed to input in field  " + elementAction.getElement().getLabel() + "");
				}

				break;

			case CLICK, click, CLICK_BY_TEXT, clickText:

				String type = elementAction.getElement().getType();

				if (type != null && type.equalsIgnoreCase("checkbox")) {
					accessor.checkboxClick(webElement.get(), elementAction.getData());

				} else {

					WebElement element = webElement.get();

					accessor.click(element, elementAction.getData());
				}

				actionOutput.setResult(ActionResult.S);
				break;

			case DOUBLECLICK, dblclick:

				if (webElement.get() != null) {

					accessor.doubleClick(webElement.get());

					actionOutput.setResult(ActionResult.S);
				} else {
					actionOutput.setResult(ActionResult.F);

					actionOutput.setRemarks("Failed to click on" + elementAction.getElement().getLabel() + "");
				}

				break;

			case RIGHTCLICK:
				if (webElement.get() != null) {

					accessor.rightClick(webElement.get());

					actionOutput.setResult(ActionResult.S);
				} else {
					actionOutput.setResult(ActionResult.F);
					actionOutput.setRemarks("Failed to click on" + elementAction.getElement().getLabel() + "");
				}

				break;

			case OUTPUT, GET_TEXT, getValue:

				this.getActionOutput(elementAction, accessor, webElement.get(), actionOutput);

				break;

			case GET_INDEX_SUB_TEXT:

				String valueFromApplication = accessor.getValue(elementAction, webElement.get()).get();

				String[] indexes = elementAction.getData().split(",");

				String subString = valueFromApplication.substring(Integer.parseInt(indexes[0]),
						Integer.parseInt(indexes[1]));

				actionOutput.setOutput(subString);

				String uniqueName = actionExecutorImpl_util.getDataValueProcessed(elementAction.getUniqueName());

				if (uniqueName != null)
					elementAction.getElement().setLabel(uniqueName);

				StepRuntimeValues.setRunTimeValue(elementAction.getElement().getLabel(), subString);

				actionOutput.setResult(ActionResult.S);

				break;

			case GET_ANNOTATED_SUB_TEXT:

				String textFromApplication = accessor.getValue(elementAction, webElement.get()).get();

				String subText = AgentCommonUtils.getAnnotedSubText(textFromApplication, elementAction.getData());

				actionOutput.setOutput(subText);

				String uniqueName1 = actionExecutorImpl_util.getDataValueProcessed(elementAction.getUniqueName());
				
				if (uniqueName1 != null)
					elementAction.getElement().setLabel(uniqueName1);

				StepRuntimeValues.setRunTimeValue(elementAction.getElement().getLabel(), subText);

				actionOutput.setResult(ActionResult.S);

				break;

			case VALIDATE, COMPARE:

				inputDataValue = actionExecutorImpl_util.getDataValueProcessed(elementAction.getData());
				elementAction.setData(inputDataValue);

				this.getValidateActionOutput(elementAction, accessor, webElement.get(), actionOutput);
				break;

			/* Modified by Vishnu for T40ALT-19 ends */

			case compare, Compare:

				inputDataValue = actionExecutorImpl_util.getDataValueProcessed(elementAction.getData());
				elementAction.setData(inputDataValue);

				this.getValueCompare(elementAction, accessor, webElement.get(), actionOutput);
				break;

//				Added by Vishnu starts
			case CUSTOM:
				accessor.input(webElement.get(), elementAction.getData());

				actionOutput.setResult(ActionResult.S);

				break;
//				Added by Vishnu ends

			case IS_ENABLED:

				if (webElement.get().isEnabled()) {

					actionOutput.setResult(ActionResult.S);

				} else {

					actionOutput.setResult(ActionResult.F);

					actionOutput.setRemarks("Assertion is failed due to element is not enabled.");

				}

				break;

			case IS_NOT_ENABLED:

				if (!webElement.get().isEnabled()) {

					actionOutput.setResult(ActionResult.S);

				} else {

					actionOutput.setResult(ActionResult.F);

					actionOutput.setRemarks("Assertion is failed due to element is enabled.");

				}

				break;

			case CLEAR, clear:
				try {

					accessor.clearContent(webElement.get());
					actionOutput.setResult(ActionResult.S);
				} catch (Exception e) {
					actionOutput.setResult(ActionResult.F);
					actionOutput.setRemarks("Failed to Clear the content " + elementAction.getElement().getName() + "");
				}

				break;

			case FILE_UPLOAD:

				accessor.uploadFile(webElement.get(), elementAction.getData());

				actionOutput.setResult(ActionResult.S);

				break;

			case MOUSEHOVER, mouseHover, MOUSE_HOVER:

				accessor.mouseHover(webElement.get());

				actionOutput.setResult(ActionResult.S);

				break;

			case DRAGANDDROP, dragAndDrop:

				WebElement targetElement = FindElementByLocatorsImpl.getInstance()
						.findElement(accessor.getDriver(), elementAction.getTargetResolvedElement().getLocators())
						.get();

				accessor.dragAndDrop(webElement.get(), targetElement);

				actionOutput.setResult(ActionResult.S);

				break;

			case ATTACH, attach:

				if (elementAction.getData() != null
						&& ElementActionUtil.attachFile(webElement.get(), elementAction.getData(), elementAction)) {

					actionOutput.setResult(ActionResult.S);

				} else {

					actionOutput.setResult(ActionResult.F);

					actionOutput.setRemarks("Unable to upload the File");
				}

				break;

			case REGEXCOMPARE, regexCompare:

				if (ElementActionUtil.regexCompare(webElement.get(), elementAction, actionOutput)) {

					actionOutput.setResult(ActionResult.S);

				} else {

					actionOutput.setResult(ActionResult.F);

				}

				break;
			case getsubstring:

				if (ElementActionUtil.getsubstring(webElement.get(), elementAction.getData(), elementAction,
						actionOutput) != null) {

					actionOutput.setRemarks("Success");

					actionOutput.setResult(ActionResult.S);

				} else {

					actionOutput.setResult(ActionResult.F);

				}

				break;

			case getValueFromOCR:

				getValueFromOCR(webElement.get(), elementAction, actionOutput);

				break;

			case elementScroll:
				if (new ScrollUtil(accessor.getDriver()).smartScroll(webElement.get(),
						elementAction.getDirection().name().toLowerCase(), Integer.parseInt(elementAction.getData()))) {

					actionOutput.setRemarks("Success");

					actionOutput.setResult(ActionResult.S);

				} else {

					actionOutput.setResult(ActionResult.F);

				}

				break;

			default:

				break;
			}

		} catch (

		Exception e) {

			log.error("Failed to perform action on element {} because {}", elementAction.getElement().getLabel(),
					e.getMessage());

			elementAction.setTerminateOnError(true);
			if (elementAction.getAction() != null && (elementAction.getElement().getLabel() != null
					|| !(elementAction.getElement().getLabel().isEmpty()))) {

				actionOutput.setRemarks("Failed to perform " + elementAction.getAction() + " action on "
						+ elementAction.getElement().getLabel() + " : " + e.getMessage());
			} else {

				actionOutput.setRemarks("Failed to perform action on element " + elementAction.getElement().getLabel());

			}
			actionOutput.setResult(ActionResult.F);

		}

		actionOutput.setAction(elementAction);

		return actionOutput;
	}

	private String stepRuntimeValueSubstitutor(String expression) {

////		Pattern pattern = Pattern.compile("<<(.*?)>>");
//		Pattern pattern = Pattern.compile("<<([^<>]*)>>");
//		Matcher matcher = pattern.matcher(expression);
//
//		List<String> values = new ArrayList<>();
//
//		while (matcher.find()) {
//			values.add(matcher.group(1));
//		}
//
//		if (!values.isEmpty()) {
//			for (String value : values) {
//
//				String referencevalue = StepRuntimeValues.getRunTimeValue(value);
//
//				if (!StringUtils.isEmpty(referencevalue)) {
//					expression = expression.replaceFirst(value, referencevalue);
//				}
//			}
//
//			expression = expression.replaceAll("<<([^<>]*)>>", "$1");
//		}
//
//		return expression;

		if (expression == null || expression.isEmpty()) {
			return expression;
		}

		Pattern pattern = Pattern.compile("<<([^<>]*)>>");
		Matcher matcher = pattern.matcher(expression);
		StringBuffer result = new StringBuffer();

		while (matcher.find()) {
			String key = matcher.group(1);
			String runtimeValue = StepRuntimeValues.getRunTimeValue(key);

			if (runtimeValue != null) {
				matcher.appendReplacement(result, Matcher.quoteReplacement(runtimeValue));
			}
		}

		matcher.appendTail(result);

		Matcher matcher01 = pattern.matcher(result.toString());

		if (matcher01.find()) {
			return null;
		}

		return result.toString();

	}

	/**
	 * 
	 * @param botAction
	 * @return
	 */
	public void close(ExecutorAction botAction, WebDriver driver) {
		log.info("Performing the Close Window Action.");
		try {

			Set<String> windows = driver.getWindowHandles();
			if (windows.size() > 1) {
				// seleniumGenericExecutor.switchDriverToLatestWindow(driver);
				driver.close();
				// seleniumGenericExecutor.switchDriverToLatestWindow(driver);

			} else {
				for (String window : windows) {
					driver.switchTo().window(window);
					driver.close();
				}
			}

		} catch (Exception e) {

		}

	}

	/**
	 * 
	 * @param elementAction
	 * @param accessor
	 * @param webElement
	 * @param actionOutput
	 */
	private void getActionOutput(ExecutorAction elementAction, ElementAccessor accessor, WebElement webElement,
			ExecutorActionOutput actionOutput) {

		try {

			Optional<String> value = accessor.getValue(elementAction, webElement);

			if (value.isPresent()) {

				String v = value.get();

				if (!StringUtils.isBlank(AgentProperties.getProperty("tenjin.instanceid"))
						&& !StringUtils.isBlank(elementAction.getVariable())) {

					StepRuntimeValues.setRunTimeValue(elementAction.getVariable(), v);

				} else {

					StepRuntimeValues.setRunTimeValue(elementAction.getElement().getLabel(), v);

				}

				actionOutput.setResult(ActionResult.S);

				actionOutput.setOutput(v);

			} else {

				actionOutput.setResult(ActionResult.F);

			}

		} catch (Exception e) {

			log.warn("Couldn't capture output from {} beacuse--> {}", elementAction.getElement().getLabel(),
					e.getMessage());

			actionOutput.setResult(ActionResult.F);

			actionOutput.setRemarks("Failed to capture the data.");

		}

		actionOutput.setAction(elementAction);

	}

	/**
	 * 
	 * @param elementAction
	 * @param accessor
	 * @param webElement
	 * @param actionOutput
	 */

	/* Added by Vishnu for T40ALT-19 starts */
	private void getValidateActionOutput(ExecutorAction elementAction, ElementAccessor accessor, WebElement webElement,
			ExecutorActionOutput actionOutput) {

		try {

			if (elementAction.getData() != null) {

				Optional<String> val = accessor.getValue(elementAction, webElement);

				if (AgentCommonUtils.validateForStringOrNumericallyEqual(elementAction.getData(), val.get())) {
					actionOutput.setResult(ActionResult.S);

				} else {

					actionOutput.setResult(ActionResult.F);
					actionOutput.setRemarks("Validation failed due to actual value is not matched.");
				}

				actionOutput.setOutput(val.get());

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
	/* Added by Vishnu for T40ALT-19 ends */

	private void getValueCompare(ExecutorAction elementAction, ElementAccessor accessor, WebElement webElement,
			ExecutorActionOutput actionOutput) {

		try {

			if (elementAction.getData() != null) {

				Optional<String> val = accessor.getValue(elementAction, webElement);

				if (AgentCommonUtils.dataValueComparision(val.get(), elementAction.getData(),
						elementAction.getCondition(), elementAction.getIsCaseSensitive())) {
					actionOutput.setResult(ActionResult.S);

				} else {

					actionOutput.setResult(ActionResult.F);
					actionOutput.setRemarks("Validation failed due to actual value is not matched.");
				}

				actionOutput.setOutput(val.get());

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

	/**
	 * 
	 * @param driver
	 * @param elementAction
	 * @param accessor
	 * @return
	 */
	private ExecutorActionOutput navigationAndButtonActionHandler(WebDriver driver, ExecutorAction elementAction,
			SeleniumElementAccessor accessor) {

		ExecutorActionOutput actionOutput = new ExecutorActionOutput();

		Optional<WebElement> webElement = FindElementByLocatorsImpl.getInstance().findButtonOrLinkElement(driver,
				elementAction.getData());

		if (webElement.isPresent()) {

			actionOutput = this.performAction(elementAction, accessor, webElement, actionOutput);

		} else {

			actionOutput = new ExecutorActionOutput();

			elementAction.setTerminateOnError(true);

			actionOutput.setAction(elementAction);

			actionOutput.setResult(ActionResult.F);

			actionOutput.setRemarks("Unable to locate the specified element " + elementAction.getData()
					+ ". Please check if the element exists and try again.");
		}

		actionOutput.getAction().getElement().setLabel(elementAction.getData());

		return actionOutput;
	}

	/**
	 * 
	 * @param remarks
	 * @param s
	 * @return
	 */
	private ExecutorActionOutput buildResult(String remarks, ActionResult s, ExecutorAction action) {

		ExecutorActionOutput actionOutput = new ExecutorActionOutput();

		actionOutput.setRemarks(remarks);

		actionOutput.setResult(s);

		return actionOutput;
	}

	/**
	 * Method to evaluate the mathematical expression.
	 * 
	 * @param expression
	 * @return
	 */
	public String mathExpressionEvaluator(String expression) {
		log.info("In The Math Expression Evaluation Method And Expresssion is : {}", expression);
		// check for the same bot runtime field values to pass <<([^;>]+)>>
		String pattReg = "<<(.*?)>>";
		Pattern pattern = Pattern.compile(pattReg);

		if (expression.contains("<<DATASET_DELETED") || expression.contains("<<TESTBOT_DELETED(")) {
			return expression;
		}

		Matcher match = pattern.matcher(expression);
		if (expression.contains("<<")) {
			while (match.find()) {
				String value = StepRuntimeValues.getRunTimeValue(match.group(1));
				if (value == null || StringUtils.isEmpty(value))
					return "<<SAME_BOT_DATA_NOT_CAPTURED";
				expression = expression.replace(match.group(), value);
			}
		}

		ScriptEngineManager manager = new ScriptEngineManager();
		ScriptEngine engine = manager.getEngineByName("js");
		String result = null;
		try {
			expression = expression.replace("^", "**");
			result = String.valueOf(engine.eval(expression.trim()));
		} catch (ScriptException e) {
			result = expression;
			log.error(" Error in evaluating the math expression{}", e.getCause());
		}
		return result;

	}

	private ExecutorActionOutput performSmartWait(WebDriver driver, ExecutorAction elementAction,
			ExecutorActionOutput output) {

		Optional<WebElement> webElement = Optional.empty();

		boolean isEleCondition = false;

		try {
			long startTime = System.currentTimeMillis();
			int maxWaitDuration = elementAction.getActionTimeout() == 0 ? 2 : elementAction.getActionTimeout();

			while ((((System.currentTimeMillis() - startTime) / 1000) < maxWaitDuration) && !isEleCondition) {

				webElement = FindElementByLocatorsImpl.getInstance().findElement(driver, elementAction.getElement());

				if (webElement.isPresent()) {

					try {
						switch (Condition.valueOf(elementAction.getData())) {

						case IS_ELEMENT_VISIBLE:
							isEleCondition = webElement.get().isDisplayed();
							break;
						case IS_ELEMENT_INVISIBLE:
							isEleCondition = !webElement.get().isDisplayed();
							break;
						case IS_ELEMENT_SELECTED:
							isEleCondition = webElement.get().isSelected();
							break;
						case IS_ELEMENT_UNSELECTED:
							isEleCondition = !webElement.get().isSelected();
							break;
						case IS_ELEMENT_ENABLED:
							isEleCondition = webElement.get().isEnabled();
							break;
						case IS_ELEMENT_DISABLED:
							isEleCondition = !webElement.get().isEnabled();
							break;
						case IS_ELEMENT_CLICKABLE:
							isEleCondition = (webElement.get().isEnabled() && webElement.get().isDisplayed());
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
		return output;
	}

	/**
	 * 
	 * @param webElement
	 * @param data
	 * @param botAction
	 * @param actionOutput
	 * @param elementClass
	 * @param label
	 * @param whileactionId
	 * @return
	 */
	public boolean getValueFromOCR(WebElement webElement, ExecutorAction botAction, ExecutorActionOutput actionOutput) {

		JSONObject responsres = new JSONObject();

		String cpatchaText = null;

		try {

			String serverHostName = AgentProperties.getProperty("tenjin.host");

			// calling the Captcha api for getting image text

			String eleImage = webElement.getScreenshotAs(OutputType.BASE64);

			String url = serverHostName + "/api/ai/captcha";

			log.info("Calling the Self Ai Healing Service for text.......");

			responsres = callingAIServiceForOCRText(url, eleImage, botAction.getAction());

			cpatchaText = responsres.getString("captcha_text");

			if (!StringUtils.isEmpty(cpatchaText.trim())) {

				StepRuntimeValues.setRunTimeValue(botAction.getVariable(), cpatchaText.trim());

			}
			actionOutput.setResult(ActionResult.S);
			actionOutput.setOutput(cpatchaText.trim());
			return true;

		} catch (Exception e) {

			actionOutput.setResult(ActionResult.F);

			actionOutput.setRemarks("unable to capture the value");

			return false;

		}

	}

	/**
	 * 
	 * @param url
	 * @param requestBody
	 * @param action
	 * @return
	 */
	private JSONObject callingAIServiceForOCRText(String url, String requestBody, Action action) {

		JSONObject json = null;
		try {
			RestTemplate restTemplate = AgentCommonUtils.getRestTemplate();

			HttpHeaders headers = new HttpHeaders();

			headers.setContentType(MediaType.MULTIPART_FORM_DATA);

			MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

			body.add("client", "OpenAI");

			body.add("image_base64", requestBody);

			HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(body, headers);

			log.info("Calling the AI for getting text from OCR...");

			ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, request, String.class);

			json = new JSONObject(response.getBody());

		} catch (HttpServerErrorException e) {

			log.error("Error {}: {}", e.getStatusCode(), e.getResponseBodyAsString());

		} catch (Exception e) {

			log.error("Unexpected error occurred: {}", e.getMessage());

		}

		return json;
	}

}
