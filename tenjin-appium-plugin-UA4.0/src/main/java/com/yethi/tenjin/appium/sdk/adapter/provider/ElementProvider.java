package com.yethi.tenjin.appium.sdk.adapter.provider;

import java.util.List;
import java.util.Optional;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.yethi.tenjin.LocatorType;

/**
 * This interface is to find the element by locating through automation.
 * @author Virupaksha.VT
 *
 */
public interface ElementProvider {

	public Optional<WebElement> findElement(WebDriver driver, LocatorType type, String value);
	
	public List<WebElement> findElements(WebDriver driver, LocatorType type, String value);
	
	public Optional<WebElement> findButtonOrLinkElement(WebDriver driver, String value);

}
