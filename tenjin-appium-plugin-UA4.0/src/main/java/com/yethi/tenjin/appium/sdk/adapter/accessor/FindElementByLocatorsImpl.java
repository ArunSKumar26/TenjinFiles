package com.yethi.tenjin.appium.sdk.adapter.accessor;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.locators.RelativeLocator;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yethi.tenjin.Locator;
import com.yethi.tenjin.LocatorType;
import com.yethi.tenjin.TestObject;
import com.yethi.tenjin.appium.sdk.adapter.AppiumApplication;
import com.yethi.tenjin.appium.sdk.adapter.Application;
import com.yethi.tenjin.appium.sdk.adapter.session.AppiumDriverConfigUtils;
import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.sdk.exceptions.ExecutorException;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import lombok.extern.slf4j.Slf4j;

/**
 * Locate and provide the element by respective locators.
 * 
 * @author yethi
 *
 */
@Slf4j
public class FindElementByLocatorsImpl {

	private Locator identifiedLocator;

	private static FindElementByLocatorsImpl instance;

	private FindElementByLocatorsImpl() {

	}

	public static FindElementByLocatorsImpl getInstance() {

		if (instance == null)
			instance = new FindElementByLocatorsImpl();

		return instance;
	}

	public Locator getIdentifiedLocator() {

		return identifiedLocator;

	}

	public Optional<WebElement> findElement(AppiumApplication application, TestObject elementObj) {

		Optional<WebElement> element = Optional.empty();
		String locatorPath = null;
		try {

			List<Locator> locators = elementObj.getLocators();

			// code added for the handling of the relative locators

			if (elementObj.getIsRelativeLocator() != null && elementObj.getIsRelativeLocator()) {

				processLocatorsInfo(elementObj);

				locators = elementObj.getSourceElement().getLocators();
			}

			element = Optional.empty();

			boolean failed = false;

			LinkedList<Locator> locatorList = new LinkedList<>(locators);

			log.info("Locating ' {} ' element.", elementObj.getLabel());
			
			
			AppiumDriverConfigUtils.getInstance().switchContext(application.getDriver(), elementObj.getDeviceContext());
			
			
			for (Locator locator : locatorList) {

				if (Application.abortRun.get())
					throw new ExecutorException("Execution aborted by user.");

				try {

					element = application.getElementProvider().findElement(application.getDriver(), locator.getType(),
							locator.getValue());

				} catch (Exception e) {

					log.error("' {} ' element not found.", elementObj.getLabel());

					failed = true;
				}

				if (element.isPresent()) {

					identifiedLocator = locator;

					if (locator.getType() == LocatorType.resourceid || locator.getType() == LocatorType.RESOURCEID) {

						locatorPath = "//*[@resource-id=\"" + locator.getValue() + "\"]";

					} else if (locator.getType() == LocatorType.TEXT || locator.getType() == LocatorType.text) {

						locatorPath = "//*[@text = '" + locator.getValue() + "']";

					} else {
						locatorPath = locator.getValue();
					}

					log.info("Element located Using Locator {}", locatorPath);

					if (failed) {

						locatorList.remove(locator);

						locator.setAltered(true);

						locatorList.push(locator);

						locators = new ArrayList<>(locatorList);

						elementObj.setLocators(locators);

					}

					break;

				} else {

					failed = true;

				}
			}

		} catch (Exception e) {

			log.error(e.getMessage());

		}
		// added code to locate the relative locator

		if (element.isPresent() && (elementObj.getIsRelativeLocator() != null && elementObj.getIsRelativeLocator())) {

			element = getRelativeElement(element.get(), elementObj, application.getDriver(), locatorPath);

		}

		return element;
	}

	/**
	 * 
	 * @param action
	 * @return
	 * @throws Exception
	 */
	private void processLocatorsInfo(TestObject element) throws Exception {

		try {
			if (element.getSourceElement() != null && element.getSourceElement().getLocatorsInfo() != null) {

				ObjectMapper objectMapper = new ObjectMapper();

				List<Locator> locators = objectMapper.readValue(element.getSourceElement().getLocatorsInfo(),
						new TypeReference<List<Locator>>() {
						});

				element.getSourceElement().setLocators(locators);

			}

		} catch (Exception e) {

			log.error("Error occured while processing locators for element." + e.getMessage());

			e.printStackTrace();

		}

	}

	/**
	 * to locate the relative web element using the relative locator action
	 * 
	 * @param webElement
	 * @param elementObj
	 * @param driver
	 * @return
	 */
	private Optional<WebElement> getRelativeElement(WebElement reference, TestObject elementObj, WebDriver driver,
			String locatorPath) {

		String locatorValue = elementObj.getRelativeLocator().get(0).getValue();

		List<WebElement> element = new ArrayList<>();

		String locatorText = null;

		try {
			switch (elementObj.getRelativeLocator().get(0).getType()) {

			case ID, id:
				locatorText = "*[@resource-id=\"" + locatorValue.trim() + "\"]";

				break;

			case XPATH, xpath:

				if (locatorValue.startsWith("//")) {
					locatorValue = locatorValue.substring(2, locatorValue.length());

					locatorText = locatorValue;
				} else if (locatorValue.startsWith("/")) {
					locatorValue = locatorValue.substring(1, locatorValue.length());
					locatorText = locatorValue;
				}

				break;

			case TEXT, text:
				if (driver instanceof AndroidDriver) {

					locatorText = "*[contains(normalize-space(@text), '" + locatorValue.replace("'", "\\'")
							+ "') or contains(@content-desc, '" + locatorValue.replace("'", "\\'") + "')]";
				} else {
					locatorText = "*[contains(@name, '" + locatorValue + "') or contains(@label, '" + locatorValue
							+ "') or contains(@value, '" + locatorValue + "')]";
				}

				break;

			case TAGNAME, tagname:
				locatorText = locatorValue;

				break;

			default:
				break;
			}

			// to get the relative element

			switch (elementObj.getDirection()) {

			case NEAR:

				break;

			case BELOW:

				element = driver.findElements(By.xpath(locatorPath + "/following-sibling::" + locatorText));

				if (element.isEmpty()) {
					try {
						element = driver.findElements(By.xpath(locatorPath + "//following::" + locatorText));

					} catch (Exception e) {
						log.info("Elements not found by the above locators value", locatorText);
					}
				}
				if (element.isEmpty()) {
					if(elementObj.getRelativeLocator().get(0).getType()==LocatorType.xpath||elementObj.getRelativeLocator().get(0).getType()==LocatorType.XPATH) {
						locatorText = elementObj.getRelativeLocator().get(0).getValue();
					}
					element = driver.findElements(By.xpath(locatorText));

				}
				break;

			case ABOVE:

				element = driver.findElements(By.xpath(locatorPath + "/preceding-sibling::" + locatorText));

				if (element.isEmpty()) {
					element = driver.findElements(By.xpath(locatorPath + "//preceding::" + locatorText));

				}
				
				if (element.isEmpty()) {
					if(elementObj.getRelativeLocator().get(0).getType()==LocatorType.xpath||elementObj.getRelativeLocator().get(0).getType()==LocatorType.XPATH) {
						locatorText = elementObj.getRelativeLocator().get(0).getValue();
					}
					element = driver.findElements(By.xpath(locatorText));

				}
				
				break;

			case LEFT:

				element = driver.findElements(By.xpath(locatorPath + "/preceding-sibling::" + locatorText));// driver.findElements(RelativeLocator.with(locator).above(reference));

				if (element.isEmpty()) {
					element = driver.findElements(By.xpath(locatorPath + "//preceding::" + locatorText));

				}
				if (element.isEmpty()) {
					if(elementObj.getRelativeLocator().get(0).getType()==LocatorType.xpath||elementObj.getRelativeLocator().get(0).getType()==LocatorType.XPATH) {
						locatorText = elementObj.getRelativeLocator().get(0).getValue();
					}
					element = driver.findElements(By.xpath(locatorText));

				}
				break;

			case RIGHT:

				element = driver.findElements(By.xpath(locatorPath + "/following-sibling::" + locatorText));// findElements(RelativeLocator.with(locator).below(reference));

				if (element.isEmpty()) {
					try {
						element = driver.findElements(By.xpath(locatorPath + "//following::" + locatorText));

					} catch (Exception e) {
						log.info("Elements not found by the above locators value", locatorText);
					}
				}
				if (element.isEmpty()) {
					if(elementObj.getRelativeLocator().get(0).getType()==LocatorType.xpath||elementObj.getRelativeLocator().get(0).getType()==LocatorType.XPATH) {
						locatorText = elementObj.getRelativeLocator().get(0).getValue();
					}
					element = driver.findElements(By.xpath(locatorText));

				}
				break;

			default:
				log.info("type is not implemented");
				break;
			}
		} catch (Exception e) {
			log.error("exception in the relative locator finding");
		}
		if (!element.isEmpty()) {
			return Optional.of(elementObj.getOccurance() != 0 ? element.get(elementObj.getOccurance() - 1)
					: element.get(elementObj.getOccurance()));
		}
		return Optional.of(null);
	}

	/**
	 * added for getting the list of elements
	 * 
	 * @param application
	 * @param elementObj
	 * @return
	 */
	public List<WebElement> findElements(AppiumApplication application, TestObject elementObj) {

		List<WebElement> element = new LinkedList<>();
		String locatorPath = null;
		try {

			List<Locator> locators = elementObj.getLocators();

			// code added for the handling of the relative locators
			
			if (elementObj.getIsRelativeLocator() != null && elementObj.getIsRelativeLocator()) {

				locators = elementObj.getSourceElement().getLocators();
			}

			element = new LinkedList<>();

			boolean failed = false;

			LinkedList<Locator> locatorList = new LinkedList<>(locators);

			log.info("Locating ' {} ' element.", elementObj.getLabel());

			for (Locator locator : locatorList) {

				if (Application.abortRun.get())
					throw new ExecutorException("Execution aborted by user.");

				try {

					element = application.getElementProvider().findElements(application.getDriver(), locator.getType(),
							locator.getValue());

				} catch (Exception e) {

					log.error("' {} ' element not found.", elementObj.getLabel());

					failed = true;
				}

				if (!element.isEmpty()) {

					identifiedLocator = locator;
					locatorPath = locator.getValue();
					if (failed) {

						locatorList.remove(locator);

						locator.setAltered(true);

						locatorList.push(locator);

						locators = new ArrayList<>(locatorList);

						elementObj.setLocators(locators);

					}

					break;

				} else {

					failed = true;

				}

			}

		} catch (Exception e) {

			log.error(e.getMessage());

		}
		// added code to locate the relative locator

		if (!element.isEmpty() && elementObj.getIsRelativeLocator() != null && elementObj.getIsRelativeLocator()) {

			element = new LinkedList<WebElement>(
					getRelativeElement(element.getFirst(), elementObj, application.getDriver(), locatorPath).stream()
							.toList());

		}
		return element;
	}

	public Optional<WebElement> findElement(AppiumApplication application, List<Locator> locators) {

		Optional<WebElement> element = Optional.empty();

		try {

			boolean failed = false;

			LinkedList<Locator> locatorList = new LinkedList<>(locators);

			for (Locator locator : locatorList) {

				log.info("Locating element by {}", locator.getValue());

				if (Application.abortRun.get())
					throw new ExecutorException("Execution aborted by user.");

				try {

					element = application.getElementProvider().findElement(application.getDriver(), locator.getType(),
							locator.getValue());

				} catch (Exception e) {

					log.error("Element not found by {} : {}", locator.getType().name(), locator.getValue());

					failed = true;
				}

				if (element.isPresent()) {

					identifiedLocator = locator;

					if (failed) {

						locatorList.remove(locator);

						locator.setAltered(true);

						locatorList.push(locator);

						locators.clear();

						locators.addAll(locatorList);

					}

					break;

				} else {

					failed = true;

				}
			}

		} catch (Exception e) {

			log.error(e.getMessage());

		}

		return element;
	}

	/* Implemented for T40ALT-216 starts */
	/**
	 * @deprecated this method was the hot fix for story T40ALT-216.
	 *             https://tenjin-automation.atlassian.net/browse/T40ALT-216
	 * 
	 * @param action
	 * @param driver
	 * @return
	 */
	@Deprecated
	public Optional<WebElement> findElementByText(ExecutorAction action, WebDriver driver) {

		String textData = action.getData();

		Optional<WebElement> textElement = null;

		if (driver instanceof AndroidDriver)
			textElement = this.findElementByTextDataForAndroid(driver, textData);

		else if (driver instanceof IOSDriver)
			textElement = this.findElementByTextDataForIOS(driver, textData);

		return textElement;
	}

	/**
	 * 
	 * @param driver
	 * @param value
	 * @return
	 */
	private Optional<WebElement> findElementByTextDataForAndroid(WebDriver driver, String value) {

		WebElement webElement = null;

		List<WebElement> textElements = null;

		textElements = driver.findElements(By.xpath(".//*[@text='" + value + "']"));

		if (textElements.isEmpty()) {

			textElements = driver.findElements(By.xpath(".//*[@resource-id='" + value + "']"));

		}

		if (!textElements.isEmpty()) {

			for (WebElement element : textElements) {

				if (element.isDisplayed()) {

					return Optional.of(element);

				}
			}
		}

		return Optional.ofNullable(webElement);

	}

	/**
	 * 
	 * @param driver
	 * @param value
	 * @return
	 */
	private Optional<WebElement> findElementByTextDataForIOS(WebDriver driver, String value) {

		WebElement webElement = null;

		List<WebElement> textElements = null;

		String textData = value;

		textElements = driver
				.findElements(By.xpath(".//*[@name='" + textData + "'] | .//*[@label='" + textData + "']"));

		if (textElements.isEmpty()) {

			textElements = driver.findElements(By.xpath(".//*[@value='" + textData + "']"));

		}

		if (!textElements.isEmpty()) {

			for (WebElement element : textElements) {

				if (element.isDisplayed()) {

					return Optional.of(element);

				}
			}
		}

		return Optional.ofNullable(webElement);

	}

}
