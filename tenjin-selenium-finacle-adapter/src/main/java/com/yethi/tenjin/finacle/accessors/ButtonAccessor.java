package com.yethi.tenjin.finacle.accessors;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.yethi.tenjin.executor.screenshot.ExecutionScreenshots;
import com.yethi.tenjin.executor.screenshot.ScreenshotType;
import com.yethi.tenjin.finacle.generic.GenericMethods;
import com.yethi.tenjin.sdk.accessors.DefaultElementAccessor;
import lombok.extern.slf4j.Slf4j;

public class ButtonAccessor extends DefaultElementAccessor {
	
	GenericMethods gen = new GenericMethods();
	@Override
	public void click(WebElement element,String data) {
		WebDriverWait wait = new WebDriverWait(driver, Duration.of(20, ChronoUnit.SECONDS));
		try {

			ExecutionScreenshots.captureScreenshot(driver, ScreenshotType.SUCCESS,null);
			wait.until(ExpectedConditions.visibilityOf(element));
			wait.until(ExpectedConditions.elementToBeClickable(element));
			((JavascriptExecutor) getDriver()).executeScript("arguments[0].click();", element);
			gen.ecplicitWait(2);
			try {
				driver.switchTo().alert().accept();
			} catch (Exception e) {

			}
		}catch(Exception e) {



		}
	}
}


