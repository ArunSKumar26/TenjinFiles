package com.yethi.tenjin.sdk.providers;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.yethi.tenjin.LocatorType;

/**
 * {@code ElementProvider} this will provide methods to locate the element and
 * locate the buttons or links.
 * 
 * @see #findElement(WebDriver, LocatorType, String)
 * @see #findButtonOrLinkElement(WebDriver, String)
 * 
 * @author virupaksha.vt
 *
 */
public interface ElementProvider {

	/**
	 * This method is to locate the element based on locator type. For example:
	 * XPATH,NAME or ID etc.
	 * 
	 * @param driver is the {@link WebDriver} object.
	 * @param type   This is the {@link LocatorType}.
	 * 
	 * @return {@code Optional<WebElement>}
	 * 
	 **/
	public Optional<WebElement> findElement(WebDriver driver, LocatorType type, String value);
	
	
	/**
	 * This method is to locate the elements based on locator type. For example:
	 * XPATH,NAME or ID etc.
	 * 
	 * @param driver is the {@link WebDriver} object.
	 * @param type   This is the {@link LocatorType}.
	 * 
	 * @return {@code List<WebElement>}
	 * 
	 **/
	public LinkedList<WebElement> findElements(WebDriver driver, LocatorType type, String value);

	/**
	 * This method is to locate the element based on value. For example: Button or
	 * Link type element by NAME, Text or value etc.
	 * 
	 * @param driver is the {@link WebDriver}.
	 * @param value  This is the {@link String}.
	 * 
	 * @return {@code Optional<WebElement>}
	 * 
	 **/
	public Optional<WebElement> findButtonOrLinkElement(WebDriver driver, String value);

}
