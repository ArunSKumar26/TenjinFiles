package com.yethi.tenjin.agent.learner.selenium.providers;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import com.yethi.tenjin.Locator;
import com.yethi.tenjin.agent.selenium.utils.ElementLocatorScripts;
import com.yethi.tenjin.sdk.providers.impl.DefaultLocatorProvider;
import com.yethi.tenjin.sessions.BrowserType;

import io.github.bonigarcia.wdm.WebDriverManager;

@TestInstance(Lifecycle.PER_CLASS)
@TestMethodOrder(value = OrderAnnotation.class)
class DefaultLocatorProviderTests {

	private DefaultLocatorProvider locatorProvider;

	private WebDriver driver;

	@BeforeAll
	void setup() {

		locatorProvider = new DefaultLocatorProvider(BrowserType.CHROME);

		WebDriverManager.chromedriver().setup();

		driver = new ChromeDriver(new ChromeOptions());
		driver.get("https://tenjin-sample-web-app.netlify.app");

		driver.manage().window().maximize();

		((JavascriptExecutor) driver).executeScript(ElementLocatorScripts.LOAD_ABSOLUTE_XPATH_CLASSES, new Object[] {});
	}

	@Test
	@Order(1)
	void testGetLocatorsForElementsWithName() {
		WebElement element = driver.findElement(By.id("element-number"));

		List<Locator> locators = locatorProvider.getLocators(element, driver, null);
		Assertions.assertEquals(4, locators.size());
		List<String> locatorStrings = new ArrayList<>();
		for (Locator locator : locators) {
			StringBuilder locatorString = new StringBuilder();
			locatorString.append(locator.getType().toString());
			locatorString.append("=");
			locatorString.append(locator.getValue());

			locatorStrings.add(locatorString.toString());
		}

		Assertions.assertTrue(locatorStrings.contains("CSSSELECTOR=#element-number"));
		Assertions.assertTrue(locatorStrings.contains("XPATH=//*[@name='element-5']"));
		Assertions.assertTrue(locatorStrings.contains("XPATH=//*[@id=\"element-number\"]"));
		Assertions.assertTrue(locatorStrings.contains("XPATH=/html/body/div/div/div/div/div/div/div[1]/div[6]/input"));
	}

	@Test
	@Order(2)
	void testGetLocatorsForElementsWithoutName() {
		WebElement element = driver.findElement(By.id("element-reset"));

		List<Locator> locators = locatorProvider.getLocators(element, driver, null);
		Assertions.assertEquals(3, locators.size());
		List<String> locatorStrings = new ArrayList<>();
		for (Locator locator : locators) {
			StringBuilder locatorString = new StringBuilder();
			locatorString.append(locator.getType().toString());
			locatorString.append("=");
			locatorString.append(locator.getValue());

			locatorStrings.add(locatorString.toString());
		}

		Assertions.assertTrue(locatorStrings.contains("CSSSELECTOR=#element-reset"));
		Assertions.assertTrue(locatorStrings.contains("XPATH=//*[@id=\"element-reset\"]"));
		Assertions.assertTrue(locatorStrings.contains("XPATH=/html/body/div/div/div/div/div/div/div[2]/div[2]/input"));
	}

	@Test
	@Order(3)
	void testGetLocatorsForElementWithNoId() {
		driver.get("https://yethi-test.tenjinonline.com");
		((JavascriptExecutor) driver).executeScript(ElementLocatorScripts.LOAD_ABSOLUTE_XPATH_CLASSES, new Object[] {});
		WebElement element = driver.findElement(By.name("username"));
		List<Locator> locators = locatorProvider.getLocators(element, driver, null);
		Assertions.assertEquals(3, locators.size());
		List<String> locatorStrings = new ArrayList<>();
		for (Locator locator : locators) {
			StringBuilder locatorString = new StringBuilder();
			locatorString.append(locator.getType().toString());
			locatorString.append("=");
			locatorString.append(locator.getValue());

			locatorStrings.add(locatorString.toString());
		}

		Assertions.assertTrue(locatorStrings.contains("XPATH=//*[@name='username']"));
		Assertions.assertTrue(locatorStrings.contains(
				"XPATH=//*[@id=\"root\"]/div/div[1]/div/div[2]/div/div/div[3]/form/div/div[1]/div/div/input"));

	}

	@AfterAll
	void tearDown() {
		driver.close();
		driver.quit();
	}
}
