package com.yethi.tenjin.sdk.providers;

import java.util.Optional;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.yethi.tenjin.TestObject;

/**
 * This class contains the two mwthods to get element label and to check the
 * element is mandatory element.
 * <p>
 * 
 * @see #getLabel(WebElement, WebDriver)
 * @see #isMandatory(WebDriver, TestObject, WebElement)
 */
public interface LabelProvider {

	/**
	 * Returns a computed label of the HTML element
	 * 
	 * 1. getAccessibleName 2. Label -- for 3. Title / Placeholder --> Textbox and
	 * list
	 * 
	 * @param element {@code WebElement}
	 * @param driver  {@code WebDriver}
	 *                <p>
	 * @return {@code Optional<String>}
	 */
	public Optional<String> getLabel(WebElement element, WebDriver driver);

	public Optional<String> getLabel(WebElement element, WebDriver driver, String elementType);

	/**
	 * Returns {@code boolean} value true if element is mandatory.
	 * 
	 * @param driver     {@code WebDriver}
	 * @param testObject {@code TestObject}
	 * @param element    {@code WebElement}
	 *                   <p>
	 * @return {@code Optional<String>}
	 */
	public boolean isMandatory(WebDriver driver, TestObject testObject, WebElement element);
}
