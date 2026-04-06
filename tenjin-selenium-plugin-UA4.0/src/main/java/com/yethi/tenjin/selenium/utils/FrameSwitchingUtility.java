package com.yethi.tenjin.selenium.utils;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.yethi.tenjin.Locator;
import com.yethi.tenjin.TestObject;
import com.yethi.tenjin.selenium.executor.impl.FindElementByLocatorsImpl;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class FrameSwitchingUtility {

	/**
	 * 
	 * @param element
	 * @param driver
	 * @return
	 */
	public Optional<WebElement> switchDriverToTheIframe(TestObject element, WebDriver driver) {
		Map<String, Object> iframeMap = new HashMap<String, Object>();

		int size = 0;

		boolean isIframe = false;

		/*
		 * List<Locator> locators = new ArrayList<>();
		 * 
		 * locators.addAll(element.getLocators());
		 */
		Optional<WebElement> elements = FindElementByLocatorsImpl.getInstance().findElement(driver, element);

		if (elements.isPresent())
			return elements;

		// application with three iframe
		driver.switchTo().defaultContent();

		for (int j = 0; j < 3; j++) {
			
			try {

				size = driver.findElements(By.tagName("iframe")).size();

				if (size == 0) {
					size = driver.findElements(By.tagName("frame")).size();
				}
				
				if (size == 0) {

					iframeMap.put("size", 0);

					break;
				}

				isIframe = true;

			} catch (Exception e) {

			}

			iframeMap = iframeOperation(false, element, driver);

			Optional<WebElement> elel = (Optional<WebElement>) iframeMap.get("elements");

			if ((Boolean) iframeMap.get("isIframe")) {
				return elel;
			}
		}

		iframeMap.put("isIframe", isIframe);

		Optional<WebElement> elel = (Optional<WebElement>) iframeMap.get("elements");

		return elel;

	}

	/**
	 * 
	 * @param searchInEachIframe
	 * @param locators
	 * @param driver
	 * @return
	 */
	private Map<String, Object> iframeOperation(boolean searchInEachIframe, TestObject locators, WebDriver driver) {

		int size = 0;

		Map<String, Object> iframeMap = new HashMap<>();

		boolean isIframe = false;

		try {

			try {
				switchDriverToLatestWindow(driver);
				size = driver.findElements(By.tagName("iframe")).size();
				if (size == 0) {
					size = driver.findElements(By.tagName("frame")).size();
				}
			} catch (Exception e) {
				log.error("Unable to get the iframe");
			}
			for (int i = 0; i < size; i++) {
				try {
					if (searchInEachIframe) {
						driver.switchTo().defaultContent();
						switchDriverToLatestWindow(driver);
					}
				} catch (Exception e) {
					log.error("issue in switching to default");
				}
				WebElement frameele = null;
				try {
					frameele = driver.findElements(By.tagName("iframe")).get(i);
					if(frameele==null) {
					frameele = driver.findElements(By.tagName("frame")).get(i);}
				} catch (Exception e) {
					log.info("iframe is not present in application checking for frame");
					try {
						frameele = driver.findElements(By.tagName("frame")).get(i);
					} catch (Exception e1) {
						log.info("No frames available to switch");
					}
				}
				if (frameele != null && frameele.isDisplayed()) {
					try {
						frameele.getAttribute("id").toString();
						frameele.getAttribute("title").toString();
						frameele.getAttribute("src");
						driver.switchTo().frame(i);
						Optional<WebElement> elelist = null;
						if (locators != null) {
							for (Locator locator : locators.getLocators()) {
								elelist = driver.findElements(By.xpath(locator.getValue())).stream()
										.filter(a -> a.isDisplayed()).findAny();
								if (!elelist.isPresent()) {
									continue;
								} else {
									isIframe = true;
									break;
								}
								
							}
							if (!elelist.isPresent()) {
								driver.switchTo().defaultContent();
							}
						} else {
							
							elelist = driver.findElements(By.xpath(".//input|.//button")).stream()
									.filter(a -> a.isDisplayed()).findAny();
						}
						if (!elelist.isPresent()) {
							driver.switchTo().defaultContent();
							continue;
						}
						if (elelist.isPresent()) {
							break;
						}
						if (searchInEachIframe && locators != null) {
							Optional<WebElement> elements = FindElementByLocatorsImpl.getInstance().findElement(driver,
									locators);

							iframeMap.put("elements", elements);

							if (elements.isPresent()) {
								break;
							}
						} else {
							isIframe = true;
						}

					} catch (Exception e) {
						driver.switchTo().defaultContent();
						log.error("Unable to switch to this particular frame");
					}
				}

			}
		} catch (Exception e) {
			log.error("Error in switching the iframe");
		}
		iframeMap.put("isIframe", isIframe);
		iframeMap.put("size", size);
		return iframeMap;
	}

	/**
	 * 
	 * @param driver
	 */
	private void switchDriverToLatestWindow(WebDriver driver) {
		String lastWindow = null;
		String currentWindow = null;

		for (String window : driver.getWindowHandles()) {

			log.info("window hanldes looping through =={}", window);

			lastWindow = window;
		}
		if (lastWindow != null) {

			if (!(currentWindow != null && currentWindow.equals(lastWindow))) {

				log.info("switching the window inside if condition=={}");

				currentWindow = lastWindow;

				log.info("switching the window inside if condition latest window =={}", lastWindow);

				driver.switchTo().window(lastWindow);

				log.info("actual switching the window inside if condition =={}");

				try {

					Thread.sleep(10);

					driver.manage().window().maximize();
				} catch (Exception e) {

					log.info("executing switch driver method in catch statement =={}", e.toString());

				}
			}
		}

	}

}
