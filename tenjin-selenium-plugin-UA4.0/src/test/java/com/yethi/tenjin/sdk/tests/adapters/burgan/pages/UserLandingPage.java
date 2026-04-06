package com.yethi.tenjin.sdk.tests.adapters.burgan.pages;

import java.time.Duration;
import java.time.temporal.ChronoUnit;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.yethi.tenjin.sdk.exceptions.AutException;

public class UserLandingPage {
	
	private static final Logger logger = LoggerFactory.getLogger(UserLandingPage.class);
	
	private static final int DEFAULT_PAGE_LOAD_TIMEOUT = 20;
	private WebDriverWait wait;
	
	public UserLandingPage(WebDriver driver) throws AutException {
		this.wait = new WebDriverWait(driver, Duration.of(DEFAULT_PAGE_LOAD_TIMEOUT, ChronoUnit.SECONDS));
		verifyPageLoad();
	}
	
	By navMenu = By.cssSelector("#navsection");
	
	public void verifyPageLoad() throws AutException {
		try {
			wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("#loading.ajax-loader")));
			wait.until(ExpectedConditions.presenceOfElementLocated(navMenu));
		} catch(Exception e) {
			logger.error("Error - Landing page did not load after {} seconds", DEFAULT_PAGE_LOAD_TIMEOUT, e);
			throw new AutException("Home page did not load after timeout of " + DEFAULT_PAGE_LOAD_TIMEOUT + " seconds");
		}
	}
}
