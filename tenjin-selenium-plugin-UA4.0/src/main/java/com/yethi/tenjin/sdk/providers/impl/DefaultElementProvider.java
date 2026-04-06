package com.yethi.tenjin.sdk.providers.impl;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.Stack;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.By.ByXPath;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.FluentWait;

import com.yethi.tenjin.ConditionType;
import com.yethi.tenjin.LocatorType;
import com.yethi.tenjin.agent.selenium.utils.ElementScripts;
import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.sdk.providers.ElementProvider;
import com.yethi.tenjin.utilities.AgentSingletonUtill;

import lombok.extern.slf4j.Slf4j;

/**
 * {@code DefaultElementProvider} is default generic implementation of
 * elementProvider. In this implemented the generic logic to identify element
 * like TextBox, Select, button etc.
 * 
 * @see {@link ElementProvider}
 * 
 * @author Virupaksha.VT
 *
 */

@Slf4j
public class DefaultElementProvider implements ElementProvider {

	@Override
	public Optional<WebElement> findElement(WebDriver driver, LocatorType type, String value) {

		log.info("Identifying element by {}", value);

		if (value.isEmpty())
			return Optional.empty();

		WebElement element = null;
		By by = null;

		switch (type) {

		case ID, id:
			by = By.id(value);
			element = presenceOfElementLocated(driver, by);
			break;
		case NAME, name:
			by = By.name(value);
			element = presenceOfElementLocated(driver, by);
			break;
		case CSSSELECTOR:

			by = By.cssSelector(value);

			if (value != null && value.contains("shadow-root")) {
				element = locateElementByPath(driver, value, null);

			} else {
				element = presenceOfElementLocated(driver, by);
			}
			break;
		case XPATH, xpath:
			by = By.xpath(value);
			element = presenceOfElementLocated(driver, by);
			break;
		case CLASSNAME:
			by = By.className(value);
			element = presenceOfElementLocated(driver, by);
			break;
		case LINKTEXT:
			by = By.linkText(value);
			element = presenceOfElementLocated(driver, by);
			break;
		case PARTIALLINKTEXT:
			by = By.partialLinkText(value);
			element = presenceOfElementLocated(driver, by);
			break;
		case TAGNAME:
			by = By.tagName(value);
			element = presenceOfElementLocated(driver, by);
			break;
		case SHADOW_ELEMENT:
			element = locateElementByPath(driver, value, null);
			break;
		default:
			break;

		}

		if (element != null)
			this.moveElementToCenterOfScreen(driver, element);

		return Optional.of(element);
	}

	@Override
	public LinkedList<WebElement> findElements(WebDriver driver, LocatorType type, String value) {

		log.info("Identifying element by {}", value);

		if (value.isEmpty())
			return new LinkedList<WebElement>();

		LinkedList<WebElement> element = null;
		By by = null;

		switch (type) {

		case ID:
			by = By.id(value);
			element = presenceOfElementsLocated(driver, by);
			break;
		case NAME:
			by = By.name(value);
			element = presenceOfElementsLocated(driver, by);
			break;
		case CSSSELECTOR:
			by = By.cssSelector(value);
			element = presenceOfElementsLocated(driver, by);
			break;
		case XPATH, xpath:
			by = By.xpath(value);
			element = presenceOfElementsLocated(driver, by);
			break;
		case CLASSNAME:
			by = By.className(value);
			element = presenceOfElementsLocated(driver, by);
			break;
		case LINKTEXT:
			by = By.linkText(value);
			element = presenceOfElementsLocated(driver, by);
			break;
		case PARTIALLINKTEXT:
			by = By.partialLinkText(value);
			element = presenceOfElementsLocated(driver, by);
			break;
		case TAGNAME:
			by = By.tagName(value);
			element = presenceOfElementsLocated(driver, by);
			break;
		default:
			break;

		}

		if (element != null)
			this.moveElementToCenterOfScreen(driver, element.get(0));

		return element;
	}

	@Override
	public Optional<WebElement> findButtonOrLinkElement(WebDriver driver, String value) {

		WebElement webElement = this.findButtonOrLinkWebElement(driver, value);

//		if (webElement == null) {
//			LocateButtonsByPrediction locate = new LocateButtonsByPrediction(driver);
//			webElement = locate.findButton(value);
//		}

		if (webElement != null)
			this.moveElementToCenterOfScreen(driver, webElement);

		return Optional.ofNullable(webElement);
	}

	private WebElement findButtonOrLinkWebElement(WebDriver driver, String value) {

		driver.manage().timeouts().implicitlyWait(Duration.of(0, ChronoUnit.SECONDS));

		WebElement webElement = null;

		List<WebElement> buttonElements = null;
		String buttonText = value;
		buttonElements = driver.findElements(By.xpath(".//*[@id='" + buttonText + "'] | .//img[@title='" + buttonText
				+ "'] | .//input[@type='button' and @value='" + buttonText + "'] |.//button/span[text()='" + buttonText
				+ "'] | .//button[text()='" + buttonText + "'] |.//button[normalize-space(.)='" + buttonText + "']"));

		if (buttonElements.isEmpty()) {
			buttonElements = driver.findElements(By.xpath(".//a[text()='" + buttonText + "']|.//a[@title='" + buttonText
					+ "']|.//a/img[@title='" + buttonText + "']"));
		}

		if (buttonElements.isEmpty()) {
			buttonElements = driver.findElements(By.linkText(value));
		}

		if (buttonElements.isEmpty()) {
			buttonElements = driver.findElements(
					By.xpath(".//*[normalize-space(text())='" + buttonText + "']|.//*[@title='" + buttonText + "']"));
		}

		if (!buttonElements.isEmpty()) {
			for (WebElement buttonElement : buttonElements) {
				this.moveElementToCenterOfScreen(driver, buttonElement);
				if (buttonElement.isDisplayed()) {
					return buttonElement;
				}
			}
		}

		return webElement;

	}

	private void moveElementToCenterOfScreen(WebDriver driver, WebElement element) {

		try {

			((JavascriptExecutor) driver).executeScript(ElementScripts.SCROLL_IN_TO_VIEW, element);

			Object result = ((JavascriptExecutor) driver)
					.executeScript(ElementScripts.IS_ELEMENT_HAS_VIEWABLEDIMENSIONS, element);

			if (result instanceof Boolean && Boolean.TRUE.equals(result)) {

				((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoViewIfNeeded();", element);

			}

		} catch (Exception e) {
			log.error(e.getMessage());
		}
	}

	private static WebElement presenceOfElementLocated(WebDriver driver, By by) {

		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));

		FluentWait<WebDriver> w = new FluentWait<WebDriver>(driver).withTimeout(Duration.ofSeconds(1L))
				.pollingEvery(Duration.ofSeconds(1L)).ignoring(StaleElementReferenceException.class);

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

			try {

				if (by != null && by.toString().contains("By.cssSelector: ")) {

					String cssSelectorPath = by.toString().replaceAll("By.cssSelector: ", "");

					WebElement cssLocatedEle = locateElementByPath(driver, cssSelectorPath, ele);

					if (cssLocatedEle != null)
						elementsa.add(cssLocatedEle);

				} else {

					String xpath = by.toString().replaceAll("By.xpath: ", "");
					ByXPath bylocal = new ByXPath("." + xpath.trim());

					elementsa = ele.findElements(bylocal);

				}

				elements = new LinkedList<>(elementsa);

			} catch (StaleElementReferenceException e) {
				elements = new LinkedList<>();
			}

			return (!elements.isEmpty() && elements.size() >= 1) ? elements.get(0) : null;

		} else {

			return w.until(driver1 -> {

				List<WebElement> elements = driver1.findElements(by);

				return (!elements.isEmpty() && elements.size() == 1) ? elements.get(0) : null;

			});
		}
	}

	/**
	 * To get the parent element for locating the elements inside the every element
	 * 
	 * @return
	 */
	private static WebElement getParentElement() {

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
			try {
				Stack<ExecutorAction> actionsStack = AgentSingletonUtill.getInstance().getActions()
						.get(Thread.currentThread().getName());
				if (actionsStack != null && !actionsStack.isEmpty()) {
					boolean isParentEleReference = actionsStack.peek().isParentElementReference();
				}
				String parentId = actionsStack.stream().filter(a -> a.isParentElementReference()).findFirst().get()
						.getParentTestStepRunActionId();
				String localParent = actionsStack.stream().filter(b -> b.getTestStepRunActionId().equals(parentId))
						.findFirst().get().getParentTestStepRunActionId();
				if (AgentSingletonUtill.getInstance().getParent().get(localParent).size() > 0) {
					return true;
				}
			} catch (Exception ex) {
				// TODO: handle exception
			}
		}
		return false;
	}

	/**
	 * To get the list of elements
	 * 
	 * @param driver
	 * @param by
	 * @return
	 */
	private static LinkedList<WebElement> presenceOfElementsLocated(WebDriver driver, By by) {

		FluentWait<WebDriver> w = new FluentWait<WebDriver>(driver).withTimeout(Duration.ofSeconds(7L))
				.pollingEvery(Duration.ofSeconds(5L)).ignoring(StaleElementReferenceException.class);

		boolean isParentEleReference = false;

		Stack<ExecutorAction> actionsStack = AgentSingletonUtill.getInstance().getActions()
				.get(Thread.currentThread().getName());

		if (actionsStack != null && !actionsStack.isEmpty()) {
			isParentEleReference = actionsStack.peek().isParentElementReference();
		}

		/**
		 * Check for the every element conditional action handling
		 */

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

				elements = new LinkedList<>(elementsa);
			}

			return (!elements.isEmpty() && elements.size() >= 1) ? elements : null;

		} else {

			return w.until(driver1 -> {

				List<WebElement> elementsa = driver1.findElements(by);

				LinkedList<WebElement> elements = new LinkedList<>(elementsa);

				return !elements.isEmpty() ? elements : null;

			});
		}
	}

	/**
	 * 
	 * @param driver
	 * @param path
	 * @param parentelement is the parent reference element which is used specially
	 *                      while action every element if not needed null value can
	 *                      exceptable in param.
	 * @return
	 */
	public static WebElement locateElementByPath(WebDriver driver, String path, WebElement parentelement) {

//		modified for nested shadow root in iframe starts
		WebElement currentElement = parentelement;

		String[] pathSegments = path.split(" >> ");

		SearchContext shadowHost = null;

		Pattern idxPattern = Pattern.compile("<<<\\s*(\\d+)");

		for (String segment : pathSegments) {

			segment = segment.trim();
			segment = segment.replaceAll("^>+|>+$", "").trim();

			if (segment.isEmpty())
				continue;

			if (segment.toLowerCase().startsWith("iframe")) {
				List<WebElement> frameElems = driver.findElements(By.cssSelector(segment));
				if (!frameElems.isEmpty()) {
					driver.switchTo().frame(frameElems.get(0));
				}
				continue;
			}

			else if (segment.equals("shadow-root")) {
				shadowHost = currentElement.getShadowRoot();
				continue;
			}

			String selector = segment;
			int index = -1;
			Matcher m = idxPattern.matcher(segment);
			if (m.find()) {
				index = Integer.parseInt(m.group(1));
				selector = segment.substring(0, m.start()).trim();
			}

			if (shadowHost != null) {
				currentElement = (index >= 0) ? shadowHost.findElements(By.cssSelector(selector)).get(index)
						: shadowHost.findElement(By.cssSelector(selector));
				shadowHost = null;
			} else if (currentElement != null) {
				currentElement = (index >= 0) ? currentElement.findElements(By.cssSelector(selector)).get(index)
						: currentElement.findElement(By.cssSelector(selector));
			} else {
				currentElement = (index >= 0) ? driver.findElements(By.cssSelector(selector)).get(index)
						: driver.findElement(By.cssSelector(selector));
			}
		}

//		modified for nested shadow root in iframe ends

		return currentElement;
	}

//	added to find an element inside nested frames starts

	public WebElement findElementInAllFrames(RemoteWebDriver driver, String locator) {
		try {
			return driver.findElement(By.xpath(locator));
		} catch (NoSuchElementException e) {
		}

		List<WebElement> iframes = driver.findElements(By.tagName("iframe"));

		for (int i = 0; i < iframes.size(); i++) {
			log.info("Switching to " + iframes.get(i).getAttribute("name"));

			driver.switchTo().frame(i);

			WebElement element = findElementInAllFrames(driver, locator);
			if (element != null) {
				return element;
			}

			driver.switchTo().parentFrame();
		}

		return null;
	}

//	added to find an element inside nested frames ends

}
