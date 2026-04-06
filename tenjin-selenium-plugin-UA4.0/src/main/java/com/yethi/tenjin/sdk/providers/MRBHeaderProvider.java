package com.yethi.tenjin.sdk.providers;

import java.util.List;
import java.util.Optional;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * {@code MRBHeaderProvider} is to provide list of MRB header elements, header
 * label and method for mandatory element.
 * <p>
 * 
 * @author Virupaksha.VT
 * 
 * @see #getHeaderElements(WebDriver, WebElement)
 * @see #getHeaderLabel(WebDriver, WebElement)
 * @see #isMandatory(WebDriver, WebElement)
 *
 */
public interface MRBHeaderProvider {

	/**
	 * This is to get the MRB header elements.
	 * 
	 * @param driver  {@link WebDriver} object.
	 * @param element MRB {@link WebElement} to identify header elements.
	 * 
	 * @return {@code List<WebElement>} header elements.
	 * 
	 **/
	public List<WebElement> getHeaderElements(WebDriver driver, WebElement element);

	/**
	 * This is to get the header element label.
	 * 
	 * @param driver  {@link WebDriver} object.
	 * @param element MRB {@link WebElement} object.
	 * 
	 * @return {@code Optional<String>} label.
	 * 
	 **/
	public Optional<String> getHeaderLabel(WebDriver driver, WebElement element);

	/**
	 * This is to check is element mandatory or not.
	 * 
	 * @param driver  {@link WebDriver} object.
	 * @param element MRB {@link WebElement} object.
	 * 
	 * @return {@code boolean}
	 * 
	 **/
	public boolean isMandatory(WebDriver driver, WebElement element);

}
