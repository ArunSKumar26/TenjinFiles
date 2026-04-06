package com.yethi.tenjin.sdk.accessors;

import java.util.List;
import java.util.Optional;

import org.openqa.selenium.WebElement;

import com.yethi.tenjin.executor.ExecutorAction;

/**
 * Accesses an element. Performs native operations such as click, input, output,
 * etc.
 * 
 * @author s.sriram
 *
 */
public interface ElementAccessor {

	/**
	 * Clicks an element
	 * 
	 * @param element
	 */
	public void click(WebElement element, String data);

	public void checkboxClick(WebElement element, String data);

	/**
	 * Performs a Double-Click action on an element
	 * 
	 * @param element
	 */
	public void doubleClick(WebElement element);

	/**
	 * Performs a Right-Click action on an element
	 * 
	 * @param element
	 */
	public void rightClick(WebElement element);

	/**
	 * Performs input on an element
	 * 
	 * @param element
	 * @param data
	 */
	public void input(WebElement element, String data);

	/**
	 * Gets the value / text contained in an element
	 * 
	 * @param element
	 * @return
	 */
	public Optional<String> getValue(ExecutorAction elementAction, WebElement element);

	/**
	 * Get the values that are allowed to be input into the specified element
	 * 
	 * @param element
	 * @return
	 */
	
	public List<String> getAllowedValues(WebElement element);

	/**
	 * Performs a mousehover action on an element
	 * 
	 * @param element
	 */
	
	public void mouseHover(WebElement element);

	/**
	 * Performs a drag and drop action on an element
	 * 
	 * @param element
	 */
	
	public void dragAndDrop(WebElement sourceElement, WebElement targetElement);

}
