/**
 * 
 */
package com.yethi.tenjin.selenium.executor.impl;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.locators.RelativeLocator;

import com.yethi.tenjin.Locator;
import com.yethi.tenjin.LocatorType;
import com.yethi.tenjin.TestObject;
import com.yethi.tenjin.automation.sessions.SessionRegistry;
import com.yethi.tenjin.sdk.adapter.Application;
import com.yethi.tenjin.sdk.exceptions.ExecutorException;
import com.yethi.tenjin.selenium.tasks.TaskHelper;

import lombok.extern.slf4j.Slf4j;

/**
 * @author Virupaksha.VT
 *
 */
@Slf4j
public class FindElementByLocatorsImpl {

	private static FindElementByLocatorsImpl _instance;

	private FindElementByLocatorsImpl() {
	}

	public static FindElementByLocatorsImpl getInstance() {

		if (_instance == null)
			_instance = new FindElementByLocatorsImpl();

		return _instance;
	}

	public Optional<WebElement> findElement(WebDriver driver, TestObject elementObj) {

		TaskHelper helper = (TaskHelper) SessionRegistry.getRegisteredObject();

		List<Locator> locators = elementObj.getLocators();

		// code added for the handling of the relative locators

		if (elementObj.getIsRelativeLocator() != null && elementObj.getIsRelativeLocator()) {

			locators = elementObj.getSourceElement().getLocators();
		}

		if (locators == null)
			return Optional.empty();

		Optional<WebElement> element = Optional.empty();

		boolean failed = false;

		LinkedList<Locator> locatorList = new LinkedList<>(locators);

		for (Locator locator : locatorList) {

			log.info("Locating ' {} ' element by {}", elementObj.getLabel(), locator.getValue());

			if (Application.abortRun.get())
				throw new ExecutorException("Execution aborted by user.");

			try {
				element = helper.getApplication().getElementProvider().findElement(driver, locator.getType(),
						locator.getValue());
			} catch (Exception e) {
				log.error("' {} ' element not found by {} : {}", elementObj.getLabel());
				failed = true;
			}

			if (element.isPresent()) {

				if (failed) {
					locatorList.remove(locator);
					locator.setAltered(true);
					locatorList.push(locator);
					locators = new ArrayList<>(locatorList);
					elementObj.setLocators(locators);
				}

				break;
			} else {

				locator.setAltered(false);

			}
		}

		// added code to locate the relative locator

		if (element.isPresent() && (elementObj.getIsRelativeLocator() != null && elementObj.getIsRelativeLocator())) {

			element = getRelativeElement(element.get(), elementObj, driver);

		}
		
		return element;
	}

	/**
	 * to locate the relative web element using the relative locator action
	 * 
	 * @param webElement
	 * @param elementObj
	 * @param driver
	 * @return
	 */
	private Optional<WebElement> getRelativeElement(WebElement reference, TestObject elementObj, WebDriver driver) {

		String value = elementObj.getRelativeLocator().get(0).getValue();// + "[ " + elementObj.getOccurance() + "]";

		String targetxpathExpression = "//*[normalize-space(text())='"
				+ elementObj.getRelativeLocator().get(0).getValue() + "']";// + elementObj.getOccurance() + "]";

		List<WebElement> element = new ArrayList<>();

		By locator = null;
		try {
			switch (elementObj.getRelativeLocator().get(0).getType()) {

			case ID, id:
				locator = By.id(value);
				break;

			case XPATH, xpath:
				locator = By.xpath(value);
				break;

			case TEXT, text:
				locator = By.xpath(targetxpathExpression);
				break;

			case TAGNAME, tagname:

				locator = By.tagName(value);
				break;

			default:
				break;
			}

			// to get the relative element

			switch (elementObj.getDirection()) {

			case NEAR:
				element = driver.findElements(RelativeLocator.with(locator).near(reference));
				break;

			case BELOW, DOWN:

				element = driver.findElements(RelativeLocator.with(locator).below(reference));
				break;

			case ABOVE, UP:

				element = driver.findElements(RelativeLocator.with(locator).above(reference));

				break;

			case LEFT:
				element = driver.findElements(RelativeLocator.with(locator).toLeftOf(reference));
				break;

			case RIGHT:
				if (elementObj.getRelativeLocator().get(0).getType() == LocatorType.TAGNAME
						|| elementObj.getRelativeLocator().get(0).getType() == LocatorType.tagname) {
					element = reference.findElements(By.xpath("ancestor-or-self::*/following-sibling::*//" + value));
					if (element.isEmpty()) {
						element = driver.findElements(RelativeLocator.with(locator).toRightOf(reference));

					}
				} else {
					element = driver.findElements(RelativeLocator.with(locator).toRightOf(reference));
				}
				break;

			default:
				log.info("type is not implemented");
				break;
			}
		} catch (Exception e) {
			log.error("exception in the Relative action locators");
		}
		if (!element.isEmpty()) {
			return Optional.of(elementObj.getOccurance() != 0 ? element.get(elementObj.getOccurance() - 1)
					: element.get(elementObj.getOccurance()));
		}
		return Optional.of(null);
	}

	/**
	 * Added for the condition looping handling
	 * 
	 * @param driver
	 * @param elementObj
	 * @return
	 */
	public LinkedList<WebElement> findElements(WebDriver driver, TestObject elementObj) {

		TaskHelper helper = (TaskHelper) SessionRegistry.getRegisteredObject();

		List<Locator> locators = elementObj.getLocators();
		// code added for the handling of the relative locators

		if (elementObj.getIsRelativeLocator() != null && elementObj.getIsRelativeLocator()) {

			locators = elementObj.getSourceElement().getLocators();
		}

		if (locators == null)
			return new LinkedList<WebElement>();

		LinkedList<WebElement> element = new LinkedList<WebElement>();
		boolean failed = false;
		LinkedList<Locator> locatorList = new LinkedList<>(locators);

		for (Locator locator : locatorList) {

			log.info("Locating ' {} ' element by {}", elementObj.getLabel(), locator.getValue());

			if (Application.abortRun.get())
				throw new ExecutorException("Execution aborted by user.");

			try {
				element = (LinkedList<WebElement>) helper.getApplication().getElementProvider().findElements(driver,
						locator.getType(), locator.getValue());
			} catch (Exception e) {
				log.error("' {} ' element not found by {} : {}", elementObj.getLabel());
				failed = true;
			}

			if (element != null && !element.isEmpty()) {

				if (failed) {
					locatorList.remove(locator);
					locator.setAltered(true);
					locatorList.push(locator);
					locators = new ArrayList<>(locatorList);
					elementObj.setLocators(locators);
				}

				break;
			} else {

				locator.setAltered(false);

			}
		}

		// added code to locate the relative locator

		if (element != null && !element.isEmpty()
				&& (elementObj.getIsRelativeLocator() != null && elementObj.getIsRelativeLocator())) {

			element = new LinkedList<WebElement>(
					getRelativeElement(element.getFirst(), elementObj, driver).stream().toList());

		}
		return element;
	}

	public Optional<WebElement> findElement(WebDriver driver, List<Locator> locators) {

		TaskHelper helper = (TaskHelper) SessionRegistry.getRegisteredObject();

		Optional<WebElement> element = Optional.empty();
		boolean failed = false;
		LinkedList<Locator> locatorList = new LinkedList<>(locators);

		for (Locator locator : locatorList) {

			log.info("Locating element by {}", locator.getValue());

			if (Application.abortRun.get())
				throw new ExecutorException("Execution aborted by user.");

			try {
				element = helper.getApplication().getElementProvider().findElement(driver, locator.getType(),
						locator.getValue());
			} catch (Exception e) {
				log.error("Element not found by {} : {}", locator.getType().name(), locator.getValue());
				failed = true;
			}

			if (element.isPresent()) {

				if (failed) {
					locatorList.remove(locator);
					locator.setAltered(true);
					locatorList.push(locator);
					locators = new ArrayList<>(locatorList);
				}

				break;
			} else {

				locator.setAltered(false);

			}
		}

		return element;
	}

	public Optional<WebElement> findButtonOrLinkElement(WebDriver driver, String value) {

		TaskHelper helper = (TaskHelper) SessionRegistry.getRegisteredObject();

		return helper.getApplication().getElementProvider().findButtonOrLinkElement(driver, value);

	}

}
