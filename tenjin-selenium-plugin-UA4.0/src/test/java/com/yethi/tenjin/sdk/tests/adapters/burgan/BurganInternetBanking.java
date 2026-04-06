package com.yethi.tenjin.sdk.tests.adapters.burgan;

import java.time.Duration;
import java.time.temporal.ChronoUnit;

import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.yethi.tenjin.agent.executor.ExecutionStatus;
import com.yethi.tenjin.sdk.adapter.Application;
import com.yethi.tenjin.sdk.adapter.GenericArguments;
import com.yethi.tenjin.sdk.providers.LabelProvider;
import com.yethi.tenjin.sdk.selenium.SeleniumApplication;
//import com.yethi.tenjin.sdk.tests.adapters.burgan.pages.LoginPage;
//import com.yethi.tenjin.sdk.tests.adapters.burgan.providers.BurganLabelProvider;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class BurganInternetBanking extends SeleniumApplication implements Application {
	
	
	@Override
	public void init() {
		// TODO Auto-generated method stub
		
	}

	
	@Override
	public void login(String username, String password, GenericArguments args) {
		//LoginPage loginPage = new LoginPage(driver);
		//loginPage.login(username, password);
	}

	@Override
	public void logout(GenericArguments args) {
		driver.switchTo().defaultContent();

		driver.findElement(By.cssSelector("#logout")).click();

		WebDriverWait wait = new WebDriverWait(driver, Duration.of(DEFAULT_IMPLICIT_WAIT_TIMEOUT, ChronoUnit.SECONDS));
		wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("#loading.ajax-loader")));
		WebElement logoutConfirmationForm = wait
				.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("#logoutconfirm")));

		try {
			logoutConfirmationForm.findElement(By.xpath("//button[@type='submit']")).click();
		} catch (NoSuchElementException e) {
			log.warn("Logout confirm button was not found. Checking for feedback modal");
			try {
				logoutConfirmationForm.findElement(By.cssSelector("#skip")).click();
			} catch (NoSuchElementException e2) {
				log.error("error performing logout. Both logout confirmation and feedback dialogs were absent");
			}
		}

		wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(".text-success")));

		log.info("Logout successful!");
	}

	@Override
	public void recover(GenericArguments args) {

	}

	@Override
	public void navigateToFunction(GenericArguments args) {

	}

	@Override
	protected void registerCustomElementTypes() {
	
	}
	
	@Override
	public LabelProvider getLabelProvider() {
		//return new BurganLabelProvider();
		return null;
	}

	@Override
	public ExecutionStatus postExecution() {
		// TODO Auto-generated method stub
		return null;
	}
	
}
