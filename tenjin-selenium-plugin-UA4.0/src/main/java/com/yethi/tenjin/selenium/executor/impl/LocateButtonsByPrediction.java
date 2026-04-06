package com.yethi.tenjin.selenium.executor.impl;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import lombok.extern.slf4j.Slf4j;


@Slf4j
public class LocateButtonsByPrediction {

	private String buttonText;
	private WebDriver driver;
	private WebDriverWait wait;

	public LocateButtonsByPrediction(WebDriver driver) {
		this.driver = driver;
	}

	public WebElement findButton(String value) {

		log.info("Identifying button by prediction...");
		
		try {
			this.buttonText = value;
			this.wait = new WebDriverWait(this.driver, Duration.ofMillis(100));
			this.wait.pollingEvery(Duration.ZERO);
			return this.locateChildElement(driver.findElements(By.xpath(".//button|.//a")));
		} catch (Exception e) {
		}
		return null;
	}

	private WebElement locateChildElement(List<WebElement> elemList) {

		return elemList.stream().filter(e -> {
			try {
				return this.locateChildElementAndValidate(e).isDisplayed();
			} catch (Exception e1) {
			}
			return false;
		}).findFirst().get();
	}

	private WebElement locateChildElementAndValidate(WebElement parent) {

		try {

			WebElement child = this.wait.until(ExpectedConditions.presenceOfNestedElementLocatedBy(parent,
					By.xpath(".//*[normalize-space(text())='" + buttonText + "']|.//*[@title='" + buttonText
							+ "']|.//*[@id='" + buttonText + "']|.//*[normalize-space(.)='" + buttonText + "']")));

			this.wait.until(ExpectedConditions.elementToBeClickable(child));

			return child;

		} catch (Exception e) {
			log.error("Button child element not clickable because {}", e.getMessage());
		}

		this.wait.until(ExpectedConditions.elementToBeClickable(parent));

		return parent;
	}

}
