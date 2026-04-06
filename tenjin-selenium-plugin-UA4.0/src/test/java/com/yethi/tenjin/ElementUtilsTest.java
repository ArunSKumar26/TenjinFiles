package com.yethi.tenjin;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import com.yethi.tenjin.agent.selenium.utils.ElementLocatorScripts;
import com.yethi.tenjin.agent.selenium.utils.ElementUtils;
import com.yethi.tenjin.agent.selenium.utils.OtherBrowsersElementUtils;

import io.github.bonigarcia.wdm.WebDriverManager;

@TestInstance(Lifecycle.PER_CLASS)
class ElementUtilsTest {

	private ElementUtils elementUtils;

	private WebDriver driver;

	@BeforeAll
	void setup() {
		elementUtils = new OtherBrowsersElementUtils();
		WebDriverManager.chromedriver().setup();

		driver = new ChromeDriver(new ChromeOptions());
		driver.get("https://tenjin-sample-web-app.netlify.app");

		driver.manage().window().maximize();

		((JavascriptExecutor) driver).executeScript(ElementLocatorScripts.LOAD_ABSOLUTE_XPATH_CLASSES, new Object[] {});
	}

	@Test
	void testAbsoluteXpath() {
		WebElement element = driver.findElement(By.id("element-text"));
		String absoluteXpath = elementUtils.getAbsoluteXPath(element, driver);

		WebElement testElement = driver.findElement(By.xpath(absoluteXpath));
		assertEquals("element-text", testElement.getDomAttribute("id"));
	}

	@Test
	void testOptimizedXpath() {
		WebElement element = driver.findElement(By.id("element-password"));
		String optimizedXpath = elementUtils.getOptimizedXpath(element, driver);

		WebElement testElement = driver.findElement(By.xpath(optimizedXpath));
		assertEquals("element-password", testElement.getDomAttribute("id"));
	}

	@AfterAll
	void teardown() {
		driver.close();
		driver.quit();
	}
}
