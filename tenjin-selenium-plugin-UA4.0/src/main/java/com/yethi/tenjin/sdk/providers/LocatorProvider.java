package com.yethi.tenjin.sdk.providers;

import java.util.List;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.yethi.tenjin.Locator;
import com.yethi.tenjin.agent.learner.ElementType;
/**
 * @author Virupaksha.VT
 *
 */
public interface LocatorProvider {
	public List<Locator> getLocators(WebElement element, WebDriver driver, ElementType elementType);
	public List<Locator> getLocators(String absXpath, WebElement element, WebDriver driver);
}
