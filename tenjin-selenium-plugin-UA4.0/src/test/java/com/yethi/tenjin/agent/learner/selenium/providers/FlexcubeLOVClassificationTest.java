package com.yethi.tenjin.agent.learner.selenium.providers;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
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
public class FlexcubeLOVClassificationTest {
	
	private WebDriver driver;
	private DefaultClassificationProvider classifer = new DefaultClassificationProvider();
	
	@BeforeAll
	void setup() {
		WebDriverManager.chromedriver().setup();
		driver = new ChromeDriver(new ChromeOptions());
		
		driver.get("http://ycsflex:7001/FCJNeoWeb/LoginServlet");
		driver.manage().window().maximize();
		driver.manage().timeouts().implicitlyWait(Duration.of(10, ChronoUnit.SECONDS));
		
		login();
		switchToLatestFrame(driver);
		navigateToModule();
	
	}
	
	
	void switchToLatestFrame(WebDriver driver){
		try {
			
			driver.switchTo().defaultContent();
			List<WebElement> frameSize = driver.findElements(By.tagName("iframe"));
			while(frameSize.size()>0) {
				driver.switchTo().frame(driver.findElements(By.tagName("iframe")).get(frameSize.size()-1));
				frameSize.clear();
				frameSize = driver.findElements(By.tagName("iframe"));
			}
			
		} catch (Exception e) {
		}
	}
	
	void login() {
		driver.findElement(By.id("USERID")).sendKeys("SRIRAM02");
		driver.findElement(By.id("user_pwd")).sendKeys("Oracle@1");
		driver.findElement(By.id("fc_sbmit")).click();
		
		driver.findElement(By.xpath("//div[@id='Div_AlertWin']"));
	}
	
	void navigateToModule() {
		driver.switchTo().defaultContent();
		driver.findElement(By.name("fastpath")).sendKeys("STDCIF");
		switchToLatestFrame(driver);
	}
	
	void logout() {
		driver.switchTo().defaultContent();
	}
	
	@AfterAll
	void tearDown() {
		driver.quit();
	}
	
	@Test
	void testLovClassification() {
		
		List<ElementType> elementTypes = ElementTypesTest.getNativeTypes();
		
		ElementType lovInput = new ElementType();
		lovInput.setType("LovInput");
		lovInput.setClassifiers(Collections.singletonList(new Classification("input", Collections.singletonMap("onclick", new String[] {"disp_auto_lov"}))));
		
		
		List<ElementType> finalElementTypes = new ArrayList<>();
		finalElementTypes.add(lovInput);
		finalElementTypes.addAll(elementTypes);
		
		WebElement element = driver.findElement(By.id("BLK_CUSTOMER__COUNTRY"));
		
		ElementUtils utils = new OtherBrowsersElementUtils();
		Map<String, String> attributes = utils.getHTMLAttributesOfElement(driver, element);
		
		String classification = classifer.classify(element, attributes, finalElementTypes).get();
		Assertions.assertEquals("LovInput", classification);
	}
	
}
