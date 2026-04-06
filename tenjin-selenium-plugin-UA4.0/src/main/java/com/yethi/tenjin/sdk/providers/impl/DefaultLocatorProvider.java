package com.yethi.tenjin.sdk.providers.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.yethi.tenjin.Locator;
import com.yethi.tenjin.LocatorType;
import com.yethi.tenjin.agent.learner.ElementType;
import com.yethi.tenjin.agent.selenium.utils.ElementLocatorScripts;
import com.yethi.tenjin.agent.selenium.utils.ElementUtils;
import com.yethi.tenjin.agent.selenium.utils.IEBrowserElementUtils;
import com.yethi.tenjin.agent.selenium.utils.OtherBrowsersElementUtils;
import com.yethi.tenjin.sdk.providers.LocatorProvider;
import com.yethi.tenjin.sessions.BrowserType;

import lombok.extern.slf4j.Slf4j;

/**
 * @author Virupaksha.VT
 *
 */
@Slf4j
public class DefaultLocatorProvider implements LocatorProvider {

	private ElementUtils elementUtils;

	public DefaultLocatorProvider(BrowserType browser) {

		if (browser != null && browser.equals(BrowserType.IE)) {
			elementUtils = new IEBrowserElementUtils();
		} else {
			elementUtils = new OtherBrowsersElementUtils();
		}

	}

	@Override
	public List<Locator> getLocators(WebElement element, WebDriver driver, ElementType elementType) {

		List<Locator> locators = new ArrayList<>();

		Map<String, String> attributes = elementUtils.getHTMLAttributesOfElement(driver, element);

		String cssSelector = elementUtils.getCssSelector(element, driver);

		if (cssSelector != null && !cssSelector.isEmpty())
			locators.add(new Locator(LocatorType.CSSSELECTOR, cssSelector, false));

		if (attributes.containsKey("id")) {
			locators.add(new Locator(LocatorType.CSSSELECTOR, "#" + attributes.get("id"), false));
		}

		if (attributes.containsKey("name")) {
			locators.add(new Locator(LocatorType.XPATH, "//*[@name='" + attributes.get("name") + "']", false));
		}

		try {
			List<String> smartLocators = elementUtils.getSmartLocators(element, driver);

			for (String s : smartLocators) {
				locators.add(new Locator(LocatorType.XPATH, s, false));
			}
		} catch (Exception e) {
		}

		String coordinates = element.getLocation().toString().replaceAll("[() ]", "");
		locators.add(new Locator(LocatorType.COORDINATES, coordinates, false));

		try {

			String simplifiedXpath = elementUtils.getOptimizedXpath(element, driver);

			if (simplifiedXpath != null)
				locators.add(new Locator(LocatorType.XPATH, simplifiedXpath, false));

		} catch (Exception e) {
			log.debug(e.getMessage());
		}

		String absXpathValue = elementUtils.getAbsoluteXPath(element, driver);

		try {

			String minAbsoluteXPath = elementUtils.getMinAbsoluteXPath(absXpathValue, driver);

			if (minAbsoluteXPath != null)
				locators.add(new Locator(LocatorType.XPATH, minAbsoluteXPath, false));

		} catch (Exception e) {
			log.debug(e.getMessage());
		}

		locators.add(new Locator(LocatorType.XPATH, absXpathValue, false));

		return locators;
	}

	@Override
	public List<Locator> getLocators(String absXpath, WebElement element, WebDriver driver) {

		List<Locator> locators = new ArrayList<>();

		// added code for the shadow root handling

		if (absXpath.contains("shadow-root")) {

			for (String locat : absXpath.split("@")) {

				locators.add(new Locator(LocatorType.CSSSELECTOR, locat, false));

			}
			return locators;
		}

		Map<String, String> attributes = elementUtils.getHTMLAttributesOfElement(driver, element);

		if (attributes.containsKey("id")) {
			locators.add(new Locator(LocatorType.CSSSELECTOR, "#" + attributes.get("id"), false));
		}

		if (attributes.containsKey("name")) {
			locators.add(new Locator(LocatorType.XPATH, "//*[@name='" + attributes.get("name") + "']", false));
		}

		try {
			List<String> smartLocators = elementUtils.getSmartLocators(element, driver);

			for (String s : smartLocators) {
				locators.add(new Locator(LocatorType.XPATH, s, false));
			}
		} catch (Exception e) {
		}

//		String coordinates = element.getLocation().toString().replaceAll("[() ]", "");
//		locators.add(new Locator(LocatorType.COORDINATES, coordinates, false));

		try {

			String simplifiedXpath = elementUtils.getOptimizedXpath(element, driver);

			if (simplifiedXpath != null)
				locators.add(new Locator(LocatorType.XPATH, simplifiedXpath, false));

		} catch (Exception e) {
			log.debug(e.getMessage());
		}

		try {

			String minAbsoluteXPath = elementUtils.getMinAbsoluteXPath(absXpath, driver);

			if (minAbsoluteXPath != null)
				locators.add(new Locator(LocatorType.XPATH, minAbsoluteXPath, false));

		} catch (Exception e) {
			log.debug(e.getMessage());
		}

		locators.add(new Locator(LocatorType.XPATH, absXpath, false));

		return locators;
	}

}
