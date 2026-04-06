package com.yethi.tenjin.appium.sdk.adapter.executor.impl;

import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebDriver;

import com.yethi.tenjin.appium.sdk.adapter.AppiumApplication;
import com.yethi.tenjin.appium.sdk.adapter.accessor.DefaultElementAccessor;
import com.yethi.tenjin.appium.sdk.adapter.accessor.ElementAccessor;
import com.yethi.tenjin.appium.sdk.adapter.accessor.FindElementByLocatorsImpl;
import com.yethi.tenjin.appium.sdk.adapter.accessor.MobileElementAccessor;
import com.yethi.tenjin.appium.sdk.adapter.executor.ElementAction;
import com.yethi.tenjin.appium.sdk.adapter.model.ElementType;
import com.yethi.tenjin.appium.util.StepRuntimeValues;
import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.executor.ExecutorActionOutput;
import com.yethi.tenjin.executor.RunTimeValues;

import lombok.extern.slf4j.Slf4j;

/**
 * This class provides implementation for execution like providing the executor
 * accessor for element type and locating element and performing Bot actions.
 * 
 * @author yethi
 *
 */

@Slf4j
public class ElementActionImpl implements ElementAction {

	@Override
	public ExecutorActionOutput executeAction(AppiumApplication application, ExecutorAction action) {

		List<ElementType> elementTypes = null;

		elementTypes = application.getElementTypes();

		String type = action.getElement().getType();

		ElementAccessor accessor = this.getAccessor(application.getDriver(), elementTypes, type);

		return this.elementActionHandler(application, action, accessor);

	}

	/**
	 * 
	 * @param application
	 * @param elementAction
	 * @param accessor
	 * @return
	 */
	private ExecutorActionOutput elementActionHandler(AppiumApplication application, ExecutorAction elementAction,
			ElementAccessor accessor) {

		ExecutorActionOutput actionOutput = null;

		try {

			Optional<WebElement> webElement = Optional.empty();

			try {

				webElement = FindElementByLocatorsImpl.getInstance().findElement(application,
						elementAction.getElement());

			} catch (Exception e) {
			
				log.debug(e.getMessage());
			
			}

			if (webElement.isPresent()) {
			
				log.info("Performing {} action on element {}", elementAction.getAction().name(),
						elementAction.getElement().getLabel());
				
				return this.performAction(elementAction, accessor, webElement.get());
			
			} else if (elementAction.getElement().getType().equalsIgnoreCase("button")
					|| elementAction.getElement().getType().equalsIgnoreCase("navigator")) {
			
				log.info("Performing {} action on element {}", elementAction.getAction().name(),
						elementAction.getData());
				
				return this.navigationAndButtonActionHandler(application, elementAction, accessor);
			
			} else {
				
				actionOutput = this.getActionOutPut(true, elementAction, ActionResult.F,
						"Not found " + elementAction.getElement().getLabel() + " element");
			}

		} catch (Exception e) {
			
			log.error(e.getMessage());
			
			actionOutput = this.getActionOutPut(true, elementAction, ActionResult.F,
					elementAction.getAction() + " action not performed on element because of " + e.getMessage());
		}

		return actionOutput;
	}

	/**
	 * 
	 * @param application
	 * @param elementAction
	 * @param accessor
	 * @return
	 */
	private ExecutorActionOutput navigationAndButtonActionHandler(AppiumApplication application,
			ExecutorAction elementAction, ElementAccessor accessor) {

		ExecutorActionOutput actionOutput = null;
		
		Optional<WebElement> webElement = application.getElementProvider()
				.findButtonOrLinkElement(application.getDriver(), elementAction.getData());

		if (webElement.isPresent()) {
			
			actionOutput = this.performAction(elementAction, accessor, webElement.get());
		
		} else {
		
			actionOutput = this.getActionOutPut(true, elementAction, ActionResult.F,
					"Not able to identify element " + elementAction.getData());
		}

		actionOutput.getAction().getElement().setLabel(elementAction.getData());

		return actionOutput;
	}

	/**
	 * 
	 * @param driver
	 * @param elementTypes
	 * @param elementType
	 * @return
	 */
	private ElementAccessor getAccessor(RemoteWebDriver driver, List<ElementType> elementTypes, String elementType) {

		Optional<ElementType> eleType = elementTypes.stream().filter(t -> t.getType().equalsIgnoreCase(elementType))
				.findFirst();

		if (eleType.isPresent() && (eleType.get().getAccessor()) != null) {
			
			MobileElementAccessor accessor = eleType.get().getAccessor();
			
			accessor.setDriver(driver);
			
			return accessor;
		
		}

		MobileElementAccessor accessor = new DefaultElementAccessor();
		
		accessor.setDriver(driver);
		
		return accessor;
	
	}

	/**
	 * 
	 * @param terminate
	 * @param elementAction
	 * @param aResult
	 * @param remarks
	 * @return
	 */
	private ExecutorActionOutput getActionOutPut(boolean terminate, ExecutorAction elementAction, ActionResult aResult,
			String remarks) {

		ExecutorActionOutput actionOutput = new ExecutorActionOutput();
		
		elementAction.setTerminateOnError(terminate);
		
		actionOutput.setAction(elementAction);
		
		actionOutput.setResult(aResult);
		
		actionOutput.setRemarks(remarks);

		return actionOutput;
	}

	/**
	 * Top perform the action
	 */
	private ExecutorActionOutput performAction(ExecutorAction elementAction, ElementAccessor accessor,
			WebElement webElement) {

		ExecutorActionOutput actionOutput = new ExecutorActionOutput();

		switch (elementAction.getAction()) {

		case INPUT:
			
			accessor.input(elementAction, webElement, elementAction.getData());
			
			actionOutput.setResult(ActionResult.S);
			
			actionOutput.setAction(elementAction);
			
			break;

		case CLICK:
			
			accessor.click(elementAction, webElement);
			
			actionOutput.setResult(ActionResult.S);
			
			actionOutput.setAction(elementAction);
			
			break;

		case DOUBLECLICK:
			
			accessor.doubleClick(elementAction, webElement);
			
			actionOutput.setResult(ActionResult.S);
			
			actionOutput.setAction(elementAction);
			
			break;

		case OUTPUT:

			String value = null;
			
			try {
			
				value = accessor.getValue(elementAction, elementAction.getElement().getType(), webElement);
				
				actionOutput.setResult(ActionResult.S);
				
				actionOutput.setOutput(value);
				
				RunTimeValues.setRunTimeValue(elementAction.getElement().getLabel(), value);
			
			} catch (Exception e) {
				
				log.warn("Couldn't capture output from {} beacuse--> {}", elementAction.getElement().getLabel(),
						e.getMessage());
				
				actionOutput.setResult(ActionResult.F);
				
				actionOutput.setRemarks("Failed to capture data");
			
			}

			actionOutput.setAction(elementAction);
			
			break;

		case VALIDATE, COMPARE:

			String data = isRunTimeData(elementAction.getData());
			
		elementAction.setData(data);

			String val = accessor.getValue(elementAction, elementAction.getElement().getType(), webElement);

			if (elementAction.getData().equals(val)) {
				
				actionOutput.setResult(ActionResult.S);
			
			} else {
			
				actionOutput.setResult(ActionResult.F);
				
				actionOutput.setRemarks("Expected value not matched with actual value");
			
			}

			actionOutput.setOutput(val);
			
			actionOutput.setAction(elementAction);
			
			break;

		case SENDKEYS:

			accessor.click(elementAction, webElement);
			
			accessor.sendKeys(isRunTimeData(elementAction.getData()));
			
			actionOutput.setResult(ActionResult.S);
			
			break;

		case TAP:

			accessor.tap(elementAction);
			
			actionOutput.setResult(ActionResult.S);
			
			break;

//			Added by Vishnu starts
		case CUSTOM:
			
			accessor.input(elementAction, webElement, elementAction.getData());
			
			actionOutput.setResult(ActionResult.S);
			
			actionOutput.setAction(elementAction);
			
			break;
//			Added by Vishnu ends

		default:
			
			break;
		
		}

		return actionOutput;
	}

	/**
	 * 
	 * @param data
	 * @return
	 */
	private String isRunTimeData(String data) {

		Pattern pattern = Pattern.compile("<<([^>]*)>>");

		Matcher matcher = pattern.matcher(data);

		if (matcher.find()) {

			String val = matcher.group(1);

			if (!val.contains(";;")) {

			}

			return StepRuntimeValues.getRunTimeValue(val);
		}

		return data;
	}

}
