package com.yethi.tenjin.testadapter;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.yethi.tenjin.appium.sdk.adapter.AppiumApplication;
import com.yethi.tenjin.appium.sdk.adapter.model.ElementType;
import com.yethi.tenjin.sdk.adapter.CommonAttributes;
import com.yethi.tenjin.sdk.adapter.GenericArguments;
import com.yethi.tenjin.sdk.tasks.TaskType;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;

/**
 * @author Virupaksha.VT
 *
 */
public class TestAdapter extends AppiumApplication {

	@Override
	public void init() {

		if (getTask().equalsIgnoreCase(TaskType.AUTO_LEARN.task))
			learnerTaskAbstract = new LearnerTestClass();

		for (ElementType elementType : getElementTypes()) {

			if (elementType.getType().equals("list"))
				elementType.setAccessor(new CustomListAccessor());
		}

	}

	@Override
	public void login(String username, String password) {

		WebElement login = driver.findElement(
				By.xpath(".//android.widget.EditText[@resource-id='com.example.vinayak.loan:id/button12']"));

		login.click();

		WebElement userName = driver.findElement(
				By.xpath(".//android.widget.EditText[@resource-id='com.example.vinayak.loan:id/etxName']"));

		userName.sendKeys(username);

		WebElement pwd = driver.findElement(
				By.xpath(".//android.widget.EditText[@resource-id='com.example.vinayak.loan:id/etxPass']"));

		pwd.sendKeys(password);

		WebElement login2 = driver
				.findElement(By.xpath(".//android.widget.Button[@resource-id='com.example.vinayak.loan:id/LogInBtn']"));

		login2.click();

	}

	@Override
	public void navigateToFunction(GenericArguments args) {

		String menu = args.get(CommonAttributes.MENU_PATH).toString();

		WebElement menuElement = null;

		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5000));

		if (menu.equalsIgnoreCase("Personal Loan")) {

			menuElement = wait.until(ExpectedConditions.elementToBeClickable(
					By.xpath(".//android.widget.ImageButton[@resource-id='com.example.vinayak.loan:id/PLbtn']")));

		}

		menuElement.click();

	}

	@Override
	public void recover() {

		WebElement ele = null;
		try {
			ele = driver.findElement(
					By.xpath(".//android.widget.ImageButton[@resource-id='com.example.vinayak.loan:id/logoutBtn']"));
		} catch (Exception e) {
		}

		while (ele == null) {
			((AndroidDriver) driver).pressKey(new KeyEvent(AndroidKey.BACK));
			try {
				ele = driver.findElement(By
						.xpath(".//android.widget.ImageButton[@resource-id='com.example.vinayak.loan:id/logoutBtn']"));
			} catch (Exception e) {
			}
		}

	}

	@Override
	public void logout() {

		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(1000));

		wait.until(ExpectedConditions.elementToBeClickable(
				By.xpath(".//android.widget.ImageButton[@resource-id='com.example.vinayak.loan:id/logoutBtn']")))
				.click();

		((AndroidDriver) driver).pressKey(new KeyEvent(AndroidKey.BACK));
	}

	public boolean validateElement(WebElement remoteWebElement) {
		// TODO Auto-generated method stub
		return true;
	}

}
