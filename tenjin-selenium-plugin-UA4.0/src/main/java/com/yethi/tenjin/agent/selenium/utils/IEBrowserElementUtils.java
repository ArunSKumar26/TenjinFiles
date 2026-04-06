/**
 * 
 */
package com.yethi.tenjin.agent.selenium.utils;

import java.util.List;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import lombok.extern.slf4j.Slf4j;

/**
 * @author Virupaksha.VT
 *
 */
@Slf4j
public class IEBrowserElementUtils implements ElementUtils {

	@Override
	public String getAbsoluteXPath(WebElement element, WebDriver driver) {

		if (element == null || driver == null) {
			log.error("error getting absolute xpath. Driver and element should not be null");
			return null;
		}

		return (String) ((JavascriptExecutor) driver)
				.executeScript(ElementLocatorScripts.ELEMENT_GET_ABSOLUTE_XPATH_FOR_IE, element);

	}

	@Override
	public String getMinAbsoluteXPath(String absXapth, WebDriver driver) {

		if (absXapth == null || driver == null) {
			log.error("error getting min absolute xpath. Driver and element should not be null");
			return null;
		}

		return (String) ((JavascriptExecutor) driver)
				.executeScript(ElementLocatorScripts.ELEMENT_GET_MIN_ABSOLUTE_XPATH_FOR_IE, absXapth);

	}

	@Override
	public String getCssSelector(WebElement element, WebDriver driver) {

		if (element == null || driver == null) {
			log.error("error getting cssselector. Driver and element should not be null");
			return null;
		}

		return (String) ((JavascriptExecutor) driver)
				.executeScript(ElementLocatorScripts.ELEMENT_GET_CSSSELECTOR_FOR_IE, element);

	}

	@Override
	public String getOptimizedXpath(WebElement element, WebDriver driver) {

		if (element == null || driver == null) {
			log.error("error getting absolute xpath. Driver and element should not be null");
			return null;
		}
		return (String) ((JavascriptExecutor) driver).executeScript(ElementLocatorScripts.ELEMENT_GET_XPATH, element,
				true);

	}

	@Override
	public List<String> getSmartLocators(WebElement element, WebDriver driver) {

		if (element == null || driver == null) {
			log.error("error getting absolute xpath. Driver and element should not be null");
			return null;
		}
		return (List<String>) ((JavascriptExecutor) driver)
				.executeScript(ElementLocatorScripts.GET_NEAREST_SMART_LOCATORS, element, true);

	}

}
