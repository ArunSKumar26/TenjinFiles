package com.yethi.tenjin.sdk.accessors;

import java.util.Optional;

import org.openqa.selenium.WebElement;

import com.yethi.tenjin.TestObject;

/**
 * @author Virupaksha.VT
 *
 */
public interface MRBElementAccessor {

	/**
	 * Query the target row row for action.
	 * 
	 * @param tableElement,testObject,queryData
	 * @return {@link WebElement}
	 */
	public Optional<WebElement> queryTargetRow(WebElement tableElement, TestObject testObject, String queryData);

	/**
	 * Find the target element for performing the action.
	 * 
	 * @param targetRow,testObject
	 * @return {@link WebElement}
	 */
	public Optional<WebElement> findTargetElement(WebElement targetRow, TestObject testObject);

	/**
	 * Clicks an element
	 * 
	 * @param element
	 */
	public void click(WebElement element);

	/**
	 * Performs a Double-Click action on an element
	 * 
	 * @param element
	 */
	public void doubleClick(WebElement element);

	/**
	 * Performs input on an element
	 * 
	 * @param element,data
	 * 
	 */
	public void input(WebElement element, String data);

	/**
	 * Gets the value / text contained in an element
	 * 
	 * @param element
	 * @return {@link String}
	 */
	public Optional<String> getValue(String elementType, WebElement element);

	/**
	 * Add row to enter data
	 * 
	 * @param tableElement
	 * @return {@link WebElement} (targetRow)
	 * 
	 */
	public Optional<WebElement> addRow(WebElement tableElement);

	/**
	 * Delete the row
	 * 
	 * @param tableElement
	 * 
	 */
	public void deleteRow(WebElement tableElement);

}
