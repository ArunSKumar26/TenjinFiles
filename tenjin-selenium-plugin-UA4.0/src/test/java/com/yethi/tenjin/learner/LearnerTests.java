package com.yethi.tenjin.learner;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.print.PrintOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

import com.yethi.tenjin.agent.selenium.utils.ElementLocatorScripts;

import io.github.bonigarcia.wdm.WebDriverManager;

@TestInstance(Lifecycle.PER_CLASS)
public class LearnerTests {
	
	RemoteWebDriver driver;
	
	@BeforeAll
	void setup() {
		WebDriverManager.chromedriver().setup();
		driver = new ChromeDriver(new ChromeOptions());
		
		driver.get("http://www.cs.toronto.edu/km/tropos/conallen.pdf");
		driver.manage().window().maximize();
		driver.manage().timeouts().implicitlyWait(Duration.of(10, ChronoUnit.SECONDS));
		((JavascriptExecutor) driver).executeScript(ElementLocatorScripts.LOAD_ABSOLUTE_XPATH_CLASSES, new Object[] {});
		
	}
	
//	@Test
//	void testLearnerWithOneElementType() {
//		ElementType type = new ElementType();
//		type.setType("Textbox");
//		type.setClassifiers(Collections.singletonList(new Classification("input", Collections.singletonMap("type", new String[] {"text"}))));
//		Learner learner = new Learner(driver);
//		List<TestObject> testObjects = learner.learn(driver.findElement(By.cssSelector("#root")), Collections.singletonList(type));
//		assertEquals(1, testObjects.size());
//	}
	
//	@Test
//	void testLearnerWithMultipleElementTypes() {
//		List<ElementType> elementTypes = ElementTypes.getNativeTypes();
//		
//		Learner learner = new Learner(driver);
//		List<TestObject> testObjects = learner.learn(driver.findElement(By.cssSelector("#root")), elementTypes);
//		assertEquals(27, testObjects.size());
//	}
	
	@Test
	public void Test() {
		driver.print(new PrintOptions());
	}
	
	@AfterAll
	void teardown() {
		driver.close();
		driver.quit();
	}
}
