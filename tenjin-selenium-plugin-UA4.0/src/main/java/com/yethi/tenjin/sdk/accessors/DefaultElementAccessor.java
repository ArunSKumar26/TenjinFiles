package com.yethi.tenjin.sdk.accessors;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

import com.yethi.tenjin.executor.ExecutorAction;

/**
 * This class handles the default element actions.
 * 
 * {@link ElementAccessor}
 *
 */
public class DefaultElementAccessor extends SeleniumElementAccessor {

	@Override
	public void click(WebElement element, String data) {
//		element.click();

		/* Handling for animated moving element starts */
		int count = 0;
		boolean flag = true;

		while (count < 10 && flag) {

			try {

				if (element.getTagName().contains("svg")) {

					JavascriptExecutor js = (JavascriptExecutor) driver;
					element = (WebElement) js.executeScript("var event = new MouseEvent('click', {" + "bubbles: true,"
							+ "cancelable: true," + "view: window" + "});" + "arguments[0].dispatchEvent(event);",
							element);
			
				}else {
					element.click();
				}

				flag = false;
			} catch (Exception e) {
				count++;
				// added to handle the exception for the hidden element
				if (count == 10) {
					throw e;
				}

			}

		}
		/* Handling for animated moving element ends */
	}

	@Override
	public void checkboxClick(WebElement element, String data) {

		if ((data.equalsIgnoreCase("check") && !element.isSelected())
				|| (data.equalsIgnoreCase("uncheck") && element.isSelected()))
			element.click();
	}

	@Override
	public void doubleClick(WebElement element) {
		Actions actions = new Actions(driver);
		actions.doubleClick(element).perform();
	}

	@Override
	public void rightClick(WebElement element) {
		Actions action = new Actions(driver);
		action.contextClick(element).perform();
	}

	@Override
	public void input(WebElement element, String data) {
		element.sendKeys(data);
	}

	@Override
	public Optional<String> getValue(ExecutorAction elementAction, WebElement element) {
		String returnValue = null;
		String elementType = elementAction.getElement().getType();

		if (elementType != null
				&& (elementType.equalsIgnoreCase("checkbox") || elementType.equalsIgnoreCase("radio"))) {

			if (element.isSelected())
				return Optional.of("Yes");

			return Optional.of("No");

		}

		returnValue = element.getAttribute("value");

		if (StringUtils.isBlank(returnValue)) {
			returnValue = element.getText();
		}

		return Optional.ofNullable(StringUtils.trim(returnValue));
	}

	@Override
	public List<String> getAllowedValues(WebElement element) {
		return Collections.emptyList();
	}

	@Override
	public void mouseHover(WebElement element) {

		Actions action = new Actions(driver);

		action.moveToElement(element).build().perform();
	}

	@Override
	public void dragAndDrop(WebElement sourceElement, WebElement targetElement) {

		Actions action = new Actions(driver);

		action.dragAndDrop(sourceElement, targetElement).build().perform();

	}

}
