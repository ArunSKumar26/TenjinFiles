package com.yethi.tenjin.agent.learner.selenium.providers;

import java.util.Map;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import com.yethi.tenjin.agent.learner.selenium.ElementTypesTest;
import com.yethi.tenjin.agent.selenium.utils.ElementUtils;
import com.yethi.tenjin.agent.selenium.utils.OtherBrowsersElementUtils;
import com.yethi.tenjin.sdk.providers.impl.DefaultClassificationProvider;

import io.github.bonigarcia.wdm.WebDriverManager;

@TestInstance(Lifecycle.PER_CLASS)
public class NativeHTMLElementClassificationTests {

	WebDriver driver;

	DefaultClassificationProvider classifier = new DefaultClassificationProvider();

	@BeforeAll
	void setup() {
		WebDriverManager.chromedriver().setup();

		driver = new ChromeDriver(new ChromeOptions());
		driver.get("https://tenjin-sample-web-app.netlify.app");

		driver.manage().window().maximize();
	}
	
	/**************
	 * Textbox Classification Tests
	 */

	@ParameterizedTest
	@ValueSource(strings = {"text",
			"date",
			"datetime-local",
			"email",
			"month",
			"number",
			"password",
			"range",
			"search",
			"tel",
			"time",
			"url",
			"week",
			"color",
			"file"})
	void testForTextboxClassification(String type) {
		WebElement element = driver.findElement(By.id("element-" + type));

		ElementUtils utils = new OtherBrowsersElementUtils();
		Map<String, String> attributes = utils.getHTMLAttributesOfElement(driver, element);

		String classification = classifier.classify(element, attributes, ElementTypesTest.getNativeTypes()).get();

		Assertions.assertEquals("Textbox", classification);
	}
	
	/**************
	 * Button Classification Tests
	 */
	
	@Test
	void testForButtonClassificationByTagName() {
		WebElement button = driver.findElement(By.id("button-by-tag"));
		ElementUtils utils = new OtherBrowsersElementUtils();
		Map<String, String> attributes = utils.getHTMLAttributesOfElement(driver, button);
		
		String classification = classifier.classify(button, attributes, ElementTypesTest.getNativeTypes()).get();
		Assertions.assertEquals("Button", classification);
	}
	
	@Test
	void testForButtonClassificationByTypeSubmit() {
		WebElement button = driver.findElement(By.id("element-submit"));
		ElementUtils utils = new OtherBrowsersElementUtils();
		Map<String, String> attributes = utils.getHTMLAttributesOfElement(driver, button);
		
		String classification = classifier.classify(button, attributes, ElementTypesTest.getNativeTypes()).get();
		Assertions.assertEquals("Button", classification);
	}
	
	@Test
	void testForButtonClassificationByTypeReset() {
		WebElement button = driver.findElement(By.id("element-reset"));
		ElementUtils utils = new OtherBrowsersElementUtils();
		Map<String, String> attributes = utils.getHTMLAttributesOfElement(driver, button);
		
		String classification = classifier.classify(button, attributes, ElementTypesTest.getNativeTypes()).get();
		Assertions.assertEquals("Button", classification);
	}
	
	@Test
	void testForButtonClassificationByTypeImage() {
		WebElement button = driver.findElement(By.id("element-image"));
		ElementUtils utils = new OtherBrowsersElementUtils();
		Map<String, String> attributes = utils.getHTMLAttributesOfElement(driver, button);
		
		String classification = classifier.classify(button, attributes, ElementTypesTest.getNativeTypes()).get();
		Assertions.assertEquals("Button", classification);
	}
	
	@Test
	void testForButtonClassificationByTypeButton() {
		WebElement button = driver.findElement(By.id("element-button"));
		ElementUtils utils = new OtherBrowsersElementUtils();
		Map<String, String> attributes = utils.getHTMLAttributesOfElement(driver, button);
		
		String classification = classifier.classify(button, attributes, ElementTypesTest.getNativeTypes()).get();
		Assertions.assertEquals("Button", classification);
	}
	
	/**************
	 * Checkbox Classification Tests
	 */
	
	@Test
	void testForCheckboxClassification() {
		WebElement element = driver.findElement(By.id("element-checkbox"));
		ElementUtils utils = new OtherBrowsersElementUtils();
		
		Map<String, String> attributes = utils.getHTMLAttributesOfElement(driver, element);
		String classification = classifier.classify(element, attributes, ElementTypesTest.getNativeTypes()).get();
		
		Assertions.assertEquals("Checkbox", classification);
	}
	
	/**************
	 * Radio Button Classification Tests
	 */
	
	@Test
	void testForRadioClassification() {
		WebElement element = driver.findElement(By.id("option-1"));
		ElementUtils utils = new OtherBrowsersElementUtils();
		
		Map<String, String> attributes = utils.getHTMLAttributesOfElement(driver, element);
		String classification = classifier.classify(element, attributes, ElementTypesTest.getNativeTypes()).get();
		
		Assertions.assertEquals("Radio", classification);
	}
	
	/**************
	 * Textarea Classification Tests
	 */
	
	@Test
	void testForTextareaClassification() {
		WebElement element = driver.findElement(By.id("text-area"));
		ElementUtils utils = new OtherBrowsersElementUtils();
		
		Map<String, String> attributes = utils.getHTMLAttributesOfElement(driver, element);
		String classification = classifier.classify(element, attributes, ElementTypesTest.getNativeTypes()).get();
		
		Assertions.assertEquals("Textarea", classification);
	}
	
	/**************
	 * List Classification Tests
	 */
	
	@Test
	void testForListClassification() {
		WebElement element = driver.findElement(By.id("element-select"));
		ElementUtils utils = new OtherBrowsersElementUtils();
		
		Map<String, String> attributes = utils.getHTMLAttributesOfElement(driver, element);
		String classification = classifier.classify(element, attributes, ElementTypesTest.getNativeTypes()).get();
		
		Assertions.assertEquals("List", classification);
	}
	
	@Test
	void testForMultiselectListClassification() {
		WebElement element = driver.findElement(By.id("element-multi-select"));
		ElementUtils utils = new OtherBrowsersElementUtils();
		
		Map<String, String> attributes = utils.getHTMLAttributesOfElement(driver, element);
		String classification = classifier.classify(element, attributes, ElementTypesTest.getNativeTypes()).get();
		
		Assertions.assertEquals("List", classification);
	}
	
	

	@AfterAll
	void cleanup() {
		driver.quit();
	}

}
