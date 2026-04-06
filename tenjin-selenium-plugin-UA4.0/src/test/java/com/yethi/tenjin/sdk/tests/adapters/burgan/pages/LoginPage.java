package com.yethi.tenjin.sdk.tests.adapters.burgan.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.yethi.tenjin.sdk.exceptions.AutException;

public class LoginPage {
	
	private static final Logger logger = LoggerFactory.getLogger(LoginPage.class);
	
	private WebDriver driver;
	
	public LoginPage(WebDriver driver) {
		this.driver = driver;
	}
	
	By userName = By.cssSelector("#userLogin");
	By preLoginButton = By.cssSelector("#preloginintermediate");
	By securityQuestion = By.xpath("//*[@id=\"passwordscreenph\"]/div[1]/div/div/label");
	By securityAnswer = By.cssSelector("#userSecretAnswer");
	By imageVerificationCheckbox = By.cssSelector("#passwordscreenph > div.personal_secure > div > div.media-body.media-middle > div > label > div > div");
	By validateSecurityQuesion = By.cssSelector("#validatesecurequestion");
	By passwordInput = By.cssSelector("#pwd");
	By loginButton = By.cssSelector("button#userlogin");
	
	
	public UserLandingPage login(String username, String password) throws AutException {
		
		try {
			driver.findElement(userName).sendKeys(username);
			driver.findElement(preLoginButton).click();
			
			logger.info("Filled in user name");
			
			String question = driver.findElement(securityQuestion).getText();
			String[] questionSplit = question.split(" ");
			String answer = questionSplit[questionSplit.length -1].replace("?", "");
			
			driver.findElement(securityAnswer).sendKeys(answer);
			driver.findElement(imageVerificationCheckbox).click();
			driver.findElement(validateSecurityQuesion).click();
			
			logger.info("Secret answer and image verification done");
			
			driver.findElement(passwordInput).sendKeys(password);
			driver.findElement(loginButton).click();
			
			logger.info("Entered password and clicked login");
			
			return new UserLandingPage(driver);
			
		} catch(Exception e) {
			logger.error("Error filling up login form", e);
			throw new AutException("Could not login to the application");
		}
		
	}
}
