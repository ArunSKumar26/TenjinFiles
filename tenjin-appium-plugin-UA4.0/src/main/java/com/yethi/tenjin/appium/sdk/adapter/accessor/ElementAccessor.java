package com.yethi.tenjin.appium.sdk.adapter.accessor;

import java.util.List;

import org.openqa.selenium.WebElement;

import com.yethi.tenjin.appium.sdk.adapter.learner.MobileElementObject;
import com.yethi.tenjin.executor.ExecutorAction;

/**
 * Accesses an element. Performs native operations such as click, input, output,
 * etc.
 *
 * @author yethi
 *
 */
public interface ElementAccessor {

	/**
	 * Clicks an element
	 * 
	 * @param element
	 */
	public void click(ExecutorAction elementAction, WebElement element);

	/**
	 * Performs a Double-Click action on an element
	 * 
	 * @param element
	 */
	public void doubleClick(ExecutorAction elementAction, WebElement element);

	/**
	 * Performs input on an element
	 * 
	 * @param element
	 * @param data
	 */
	public void input(ExecutorAction elementAction, WebElement element, String data);

	/**
	 * Gets the value / text contained in an element
	 * 
	 * @param element
	 * @return
	 */
	public String getValue(ExecutorAction elementAction, String elementType, WebElement element);

	/**
	 * Get the values that are allowed to be input into the specified element
	 * 
	 * @param element
	 * @return
	 */
	public List<String> getAllowedValues(MobileElementObject eleObj, WebElement element);

	/**
	 * Scrolls to the of the screen
	 * 
	 * @param element
	 * @return
	 */
	public void scroll(ExecutorAction elementAction);

	/**
	 * Swipe's the screen until the text is visible
	 * 
	 * @param elementAction
	 * @param targetElement
	 * @return 
	 */
	public boolean swipeTillTextVisible(ExecutorAction elementAction, WebElement targetElement);

	/**
	 * To perform the Swipe action
	 * 
	 * @param elementAction
	 * @param ele
	 */
	public void swipe(ExecutorAction elementAction, WebElement ele);

	/**
	 * Validation for the element is enabled on the screen
	 * 
	 * @param element
	 * @return boolean
	 */
	public boolean elementIsEnabled(WebElement element);

	/**
	 * Validation for the element is not enabled on the screen
	 * 
	 * @param element
	 * @return boolean
	 */
	public boolean elementIsNotEnabled(WebElement element);

	/**
	 * Performs sendkeys on an element
	 * 
	 * @param element
	 * @param data
	 */
	public void sendKeys(String data);

	/**
	 * Tap on the screen based on the coordinates
	 * 
	 * @param elementAction
	 */
	public void tap(ExecutorAction elementAction);

	/**
	 * To perform the long press action
	 * 
	 * @param elementAction
	 * @param element
	 */
	public void elementLongPress(ExecutorAction elementAction, WebElement element);

}
