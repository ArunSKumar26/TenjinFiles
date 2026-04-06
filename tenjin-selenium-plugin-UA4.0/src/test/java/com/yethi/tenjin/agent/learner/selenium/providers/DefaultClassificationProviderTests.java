package com.yethi.tenjin.agent.learner.selenium.providers;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import com.yethi.tenjin.agent.learner.Classification;
import com.yethi.tenjin.agent.learner.ElementType;
import com.yethi.tenjin.agent.learner.selenium.ElementTypesTest;
import com.yethi.tenjin.agent.selenium.utils.ElementUtils;
import com.yethi.tenjin.agent.selenium.utils.OtherBrowsersElementUtils;
import com.yethi.tenjin.sdk.providers.impl.DefaultClassificationProvider;

import io.github.bonigarcia.wdm.WebDriverManager;

@TestInstance(Lifecycle.PER_CLASS)
class DefaultClassificationProviderTests {
	
	private WebDriver driver;
	private DefaultClassificationProvider classifer = new DefaultClassificationProvider();
	
	@BeforeAll
	void setup() {
		WebDriverManager.chromedriver().setup();
		driver = new ChromeDriver(new ChromeOptions());
		
		driver.get("https://tenjin-sample-web-app.netlify.app/");
		driver.manage().window().maximize();
		driver.manage().timeouts().implicitlyWait(Duration.of(10, ChronoUnit.SECONDS));
		
		driver.findElement(By.linkText("Material UI")).click();
	}
	
	@AfterAll
	void tearDown() {
		driver.quit();
	}
	
	@Test
	void testMaterialSelectClassification() {
		
		List<ElementType> elementTypes = ElementTypesTest.getNativeTypes();
		
		ElementType materialSelect = new ElementType();
		materialSelect.setType("List");
		materialSelect.setClassifiers(Collections.singletonList(new Classification("div", Collections.singletonMap("class", new String[] {"*muiselect-select*"}))));
		
		elementTypes.add(materialSelect);
		
		WebElement element = driver.findElement(By.id("selectCurrency"));
		
		ElementUtils utils = new OtherBrowsersElementUtils();
		Map<String, String> attributes = utils.getHTMLAttributesOfElement(driver, element);
		
		String classification = classifer.classify(element, attributes, elementTypes).get();
		Assertions.assertEquals("List", classification);
	}
	
}
