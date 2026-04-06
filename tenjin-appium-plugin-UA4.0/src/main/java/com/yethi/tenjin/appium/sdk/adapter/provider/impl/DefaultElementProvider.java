package com.yethi.tenjin.appium.sdk.adapter.provider.impl;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.Stack;

import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.By.ByXPath;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.FluentWait;

import com.yethi.tenjin.ConditionType;
import com.yethi.tenjin.LocatorType;
import com.yethi.tenjin.appium.sdk.adapter.provider.ElementProvider;
import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.utilities.AgentProperties;
import com.yethi.tenjin.utilities.AgentSingletonUtill;

/**
 * This class is to locate the element based on locator type and returns the
 * element.
 * 
 * @author yethi
 *
 */
public class DefaultElementProvider implements ElementProvider {

	@Override
	public Optional<WebElement> findElement(WebDriver driver, LocatorType type, String value) {

		if (value.isEmpty())
			return Optional.empty();

		WebElement element = null;

		By by = null;

		switch (type) {

		case ID:

			by = By.id(value);

			element = presenceOfElement(driver, by);

			break;

		case NAME, name:

			by = By.name(value);

			element = presenceOfElement(driver, by);

			break;

		case CSSSELECTOR:

			by = By.cssSelector(value);

			element = presenceOfElement(driver, by);

			break;

		case XPATH, xpath, absoluteXpath, ABSOLUTEXPATH:

			by = By.xpath(value);

			element = presenceOfElement(driver, by);

			break;

		case CLASSNAME:

			by = By.className(value);

			element = presenceOfElement(driver, by);

			break;

		case LINKTEXT:

			by = By.linkText(value);

			element = presenceOfElement(driver, by);

			break;

		case PARTIALLINKTEXT:

			by = By.partialLinkText(value);

			element = presenceOfElement(driver, by);

			break;

		case TAGNAME:

			by = By.tagName(value);

			element = presenceOfElement(driver, by);

			break;

		case RESOURCEID, resourceid:

			by = By.xpath(".//*[@resource-id = '" + value + "']");

			element = presenceOfElement(driver, by);

			break;

		case TEXT:

			by = By.xpath(".//*[@text = '" + value + "']");

			element = presenceOfElement(driver, by);

			break;

		case BOUNDS:
			String instanceId = StringUtils.trim(AgentProperties.getProperty("tenjin.instanceid"));
			if (!StringUtils.isBlank(instanceId))
				return Optional.empty();
			by = By.xpath(".//*[@bounds='" + value + "']");

			element = presenceOfElement(driver, by);

			break;

		default:

			break;

		}

		return Optional.ofNullable(element);
	}

	@Override
	public List<WebElement> findElements(WebDriver driver, LocatorType type, String value) {

		if (value.isEmpty())
			return new LinkedList<>();

		List<WebElement> element = null;

		By by = null;

		switch (type) {

		case ID:

			by = By.id(value);

			element = presenceOfElements(driver, by);

			break;

		case NAME:

			by = By.name(value);

			element = presenceOfElements(driver, by);

			break;

		case CSSSELECTOR:

			by = By.cssSelector(value);

			element = presenceOfElements(driver, by);

			break;

		case XPATH, xpath, ABSOLUTEXPATH:

			by = By.xpath(value);

			element = presenceOfElements(driver, by);

			break;

		case CLASSNAME:

			by = By.className(value);

			element = presenceOfElements(driver, by);

			break;

		case LINKTEXT:

			by = By.linkText(value);

			element = presenceOfElements(driver, by);

			break;

		case PARTIALLINKTEXT:

			by = By.partialLinkText(value);

			element = presenceOfElements(driver, by);

			break;

		case TAGNAME:

			by = By.tagName(value);

			element = presenceOfElements(driver, by);

			break;

		case RESOURCEID:

			by = By.xpath(".//*[@resource-id = '" + value + "']");

			element = presenceOfElements(driver, by);

			break;

		case TEXT:

			by = By.xpath(".//*[@text = '" + value + "']");

			element = presenceOfElements(driver, by);

			break;

		case BOUNDS:

			by = By.xpath(".//*[@bounds='" + value + "']");

			element = presenceOfElements(driver, by);

			break;

		default:

			break;

		}

		return element;
	}

	/**
	 * 
	 */
	public Optional<WebElement> findButtonOrLinkElement(WebDriver driver, String value) {

		WebElement webElement = null;

		List<WebElement> buttonElements = null;

		String buttonText = value;

		buttonElements = driver.findElements(
				By.xpath(".//android.widget.ImageButton[@title='" + buttonText + "'] |.//android.widget.Button[text()='"
						+ buttonText + "'] |.//android.widget.Button[normalize-space(.)='" + buttonText + "']"));

		if (buttonElements.isEmpty()) {

			buttonElements = driver.findElements(By.linkText(value));

		}

		if (buttonElements.isEmpty()) {

			buttonElements = driver.findElements(By.xpath(".//*[normalize-space(text())='" + buttonText
					+ "']|.//*[@title='" + buttonText + "']|.//*[@id='" + buttonText + "']"));

		}

		if (!buttonElements.isEmpty()) {

			for (WebElement buttonElement : buttonElements) {

				if (buttonElement.isDisplayed()) {

					return Optional.of(buttonElement);

				}
			}
		}

		return Optional.ofNullable(webElement);

	}

	/**
	 * 
	 * @param driver
	 * @param by
	 * @return
	 */

	private WebElement presenceOfElement(WebDriver driver, By by) {

		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));

		FluentWait<WebDriver> w = new FluentWait<WebDriver>(driver).withTimeout(Duration.ofSeconds(7L))
				.pollingEvery(Duration.ofSeconds(5L)).ignoring(StaleElementReferenceException.class);

		/**
		 * Check for the every element conditional action handling
		 */

		boolean isParentEleReference = false;

		Stack<ExecutorAction> actionsStack = AgentSingletonUtill.getInstance().getActions()
				.get(Thread.currentThread().getName());

		if (actionsStack != null && !actionsStack.isEmpty()) {
			isParentEleReference = actionsStack.peek().isParentElementReference();
		}

		if (isParentEleReference) {

			LinkedList<WebElement> elements = null;
			List<WebElement> elementsa = new ArrayList<>();

			/**
			 * Getting the parent element which we are using as a wrapper to locate element
			 */

			WebElement ele = getParentElement();

			String xpath = by.toString().replaceAll("By.xpath: ", "");
			ByXPath bylocal = new ByXPath("." + xpath.trim());

			try {

				elementsa = ele.findElements(bylocal);
				elements = new LinkedList<>(elementsa);

			} catch (StaleElementReferenceException e) {
				elements = new LinkedList<>();
			}

			return (!elements.isEmpty() && elements.size() >= 1) ? elements.get(0) : null;

		} else {
			List<WebElement> elements = null;

			try {
				return w.until(driver1 -> {

					List<WebElement> elementsLoc = driver1.findElements(by);

					return (!elementsLoc.isEmpty() && elementsLoc.size() == 1) ? elementsLoc.get(0) : null;

				});
			} catch (Exception e) {
				elements = driver.findElements(by);
				return (!elements.isEmpty()) ? elements.get(0) : null;
			}
		}
	}

	/**
	 * To check weather the action is inside the every element condition block
	 * 
	 * @return
	 */
	private static boolean checkEveryElementAction() {
		try {
			if (!AgentSingletonUtill.getInstance().getParent().isEmpty()
					&& AgentSingletonUtill.getInstance().getActions().get(Thread.currentThread().getName()).peek()
							.getParentTestStepRunActionId() != null
					&& AgentSingletonUtill
							.getInstance().getParent().get(AgentSingletonUtill.getInstance().getActions()
									.get(Thread.currentThread().getName()).peek().getParentTestStepRunActionId())
							.size() > 0) {

				return true;

			}
		} catch (Exception e) {
			// TODO: handle exception
		}
		return false;
	}

	/**
	 * To get the parent element for locating the elements inside the every element
	 * 
	 * @return
	 */
	private static WebElement getParentElement() {
		/*
		 * return AgentSingletonUtill.getInstance().getParent().get(AgentSingletonUtill.
		 * getInstance().getActions()
		 * .get(Thread.currentThread().getName()).peek().getParentTestStepRunActionId())
		 * .get(0);
		 */
		try {
			return AgentSingletonUtill.getInstance().getParent().get(AgentSingletonUtill.getInstance().getActions()
					.get(Thread.currentThread().getName()).peek().getParentTestStepRunActionId()).get(0);
		} catch (Exception e) {

			Stack<ExecutorAction> actionsStack = AgentSingletonUtill.getInstance().getActions()
					.get(Thread.currentThread().getName());

			if (actionsStack != null && !actionsStack.isEmpty()) {

				boolean isParentEleReference = actionsStack.peek().isParentElementReference();
				if (isParentEleReference) {

					String parentId = actionsStack.stream()
							.filter(a -> a.getConditionType().equals(ConditionType.EVERY_ELEMENT)).findFirst().get()
							.getTestStepRunActionId();

					return AgentSingletonUtill.getInstance().getParent().get(parentId).get(0);
				}
			}

			return null;

			// TODO: handle exception
		}

	}

	/**
	 * 
	 * @param driver
	 * @param by
	 * @return
	 */
	private List<WebElement> presenceOfElements(WebDriver driver, By by) {

		FluentWait<WebDriver> w = new FluentWait<WebDriver>(driver).withTimeout(Duration.ofSeconds(7L))
				.pollingEvery(Duration.ofSeconds(5L)).ignoring(StaleElementReferenceException.class);
		/**
		 * Check for the every element conditional action handling
		 */
		boolean isParentEleReference = false;

		Stack<ExecutorAction> actionsStack = AgentSingletonUtill.getInstance().getActions()
				.get(Thread.currentThread().getName());

		if (actionsStack != null && !actionsStack.isEmpty()) {
			isParentEleReference = actionsStack.peek().isParentElementReference();
		}

		if (isParentEleReference) {

			/**
			 * Getting the parent element which we are using as a wrapper to locate element
			 */

			String xpath = by.toString().replaceAll("By.xpath: ", "");

			ByXPath bylocal = new ByXPath("." + xpath.trim());

			WebElement ele = getParentElement();

			List<WebElement> elementsa = new ArrayList<>();

			LinkedList<WebElement> elements = null;

			try {

				elementsa = ele.findElements(bylocal);

				elements = new LinkedList<>(elementsa);

			} catch (StaleElementReferenceException e) {

				elements = new LinkedList<>();

			}
			/**
			 * If unable to locate element inside parent then we will go for driver level
			 */

			if (elements.isEmpty()) {

				elementsa = driver.findElements(by);

				if (elementsa.contains(ele)) {

					int index = elementsa.indexOf(ele);

					elements.add(elementsa.get(index));

				} else {

					elements = new LinkedList<>(elementsa);
				}

			}

			return (!elements.isEmpty() && elements.size() >= 1) ? elements : null;
		}
		return w.until(driver1 -> {

			List<WebElement> elements = driver1.findElements(by);

			/**
			 * If unable to locate element inside parent then we will go for driver level
			 */

			if (elements.isEmpty()) {
				elements = driver1.findElements(by);
			}

			return !elements.isEmpty() ? elements : null;

		});

	}
}
