package com.yethi.tenjin.finacle.providers;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.yethi.tenjin.LocatorType;
import com.yethi.tenjin.finacle.CustomElementTypes;
import com.yethi.tenjin.finacle.generic.GenericMethods;
import com.yethi.tenjin.sdk.providers.impl.DefaultElementProvider;
import com.yethi.tenjin.selenium.executor.impl.LocateButtonsByPrediction;

public class CustomLocateElementProvider extends DefaultElementProvider {
	
	GenericMethods genericMethods=new GenericMethods();
	@Override
	public Optional<WebElement> findElement(WebDriver driver, LocatorType type, String value) {
		WebDriverWait wait=new WebDriverWait(driver,Duration.ofSeconds(10));
		
		
	     
		/*
		 * if(type.equals(LocatorType.NAME)) { List<WebElement> elements =
		 * driver.findElements(By.xpath(".//label[text()='"+value+"']")); for
		 * (WebElement element : elements) { if(element.isDisplayed()) { WebElement
		 * labELement =
		 * element.findElement(By.xpath("following::*[@id='"+element.getAttribute("for")
		 * +"']")); if(labELement.isDisplayed()) return Optional.ofNullable(labELement);
		 * else continue; } }}
		 */
		
		genericMethods.switchToFinwFrame(driver);
		if(type.equals(LocatorType.XPATH)){
			
			By by = By.xpath(value.trim());
			WebElement element=null;
			try {
				element = visibilityOfElement(driver, by);
			} catch (Exception e) {
				try {
					wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(value)));
				} catch (Exception e1) {
					e.printStackTrace();
				}
			}	
			return Optional.ofNullable(element);
		}
		else {
			//if((type.equals(LocatorType.XPATH) || type.equals(LocatorType.CSSSELECTOR)) && (value.contains("name")||value.contains("@") || value.endsWith("table") || value.endsWith("button"))) {
			Optional<WebElement> ele = super.findElement(driver, type, value);

			if (ele.isPresent())
				return ele;
		}

		return Optional.empty();
	}
	
	private static WebElement visibilityOfElement(WebDriver driver, By by) {
		WebDriverWait w = new WebDriverWait(driver, Duration.ofSeconds(7));
		w.pollingEvery(Duration.ZERO);
		return w.until(ExpectedConditions.presenceOfElementLocated(by));
//		return w.until(ExpectedConditions.visibilityOfElementLocated(by));
	}
	
	@Override
	public Optional<WebElement> findButtonOrLinkElement(WebDriver driver, String value) {

		WebElement webElement = this.findButtonOrLinkWebElement(driver, value);

		if (webElement == null) {
			LocateButtonsByPrediction locate = new LocateButtonsByPrediction(driver);
			webElement = locate.findButton(value);
		}

//		this.moveElementToCenterOfScreen(driver, webElement);

		return Optional.of(webElement);
	}
	
	private WebElement findButtonOrLinkWebElement(WebDriver driver, String value) {

		driver.manage().timeouts().implicitlyWait(Duration.of(0, ChronoUnit.SECONDS));

		WebElement webElement = null;

		List<WebElement> buttonElements = null;
		String buttonText = value;
		
		if (value.toLowerCase().startsWith("@@newpage")) {
			GenericMethods.tabToLearn = "@@newpage";
			return driver.findElement(By.xpath(".//input"));
		}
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
		if (value.equalsIgnoreCase("go")) {
			if (buttonElements.size() > 1) {
				return buttonElements.get(1);
			}
		}
		if (!buttonElements.isEmpty()) {
			for (WebElement buttonElement : buttonElements) {
//				this.moveElementToCenterOfScreen(driver, buttonElement);
				if (buttonElement.isDisplayed()) {
					return buttonElement;
				}
			}
		}

		return webElement;

	}

}
