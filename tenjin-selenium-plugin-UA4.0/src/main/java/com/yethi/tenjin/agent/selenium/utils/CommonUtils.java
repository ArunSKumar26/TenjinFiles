package com.yethi.tenjin.agent.selenium.utils;

import java.util.Optional;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

/**
 * @author virupaksha.vt
 *
 */
public class CommonUtils {

	private CommonUtils() {
	}

	public static Optional<String> getOptionalValue(String value) {

		if (value != null && !value.isEmpty()) {
			return Optional.of(value);
		}

		return Optional.empty();

	}

	public static String generateTranslatedXpath(String tagName, String identifiedBy, String value) {

		return ("//" + tagName + "[translate(@" + identifiedBy
				+ ",'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz')='" + value.toLowerCase() + "']");

	}

	public static String generateTranslatedXpathForContains(String tagName, String identifiedBy, String value) {

		return ("//" + tagName + "[contains(translate(@" + identifiedBy
				+ ",'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'" + value.toLowerCase() + "')]");

	}

	public static boolean hasLength(String str) {
		return (str != null && !str.isEmpty());
	}

	public static String simpleDataEncryption(String data) {

		char[] arr = data.toCharArray();

		StringBuilder str = new StringBuilder();

		for (char c : arr) {

			c += 7;

			str.append(c);
		}

		return str.toString();

	}

	/**
	 * <p>
	 * This method is used for the Scrolling Up and Down
	 * </p>
	 * 
	 * @param variance pass the value from 1-100.</Br>
	 * 
	 *                 For scrolling Down side pass the negative value.</Br>
	 * 
	 *                 For the scrolling Up side pass the positive value.
	 * 
	 * @param driver   pass the Driver
	 */
	public static void scrollUpAndDown(int variance, WebDriver driver) {
		int windowHeight = driver.manage().window().getSize().getHeight();
		int x = (windowHeight * variance) / 100;
		JavascriptExecutor js = (JavascriptExecutor) driver;
		js.executeScript("window.scrollBy(0," + x + ")");

	}

	/**
	 * <p>
	 * This method is used for the Scrolling Right and Left
	 * </p>
	 * 
	 * @param variance pass the value from 1-100.</Br>
	 * 
	 *                 For scrolling left side pass the negative value.</Br>
	 * 
	 *                 For the scrolling right side pass the positive value.
	 * 
	 * @param driver   Pass the Driver
	 */
	public static void scrollRightAndLeft(int variance, WebDriver driver) {
		int windowHeight = driver.manage().window().getSize().getWidth();
		int y = (windowHeight * variance) / 100;
		JavascriptExecutor js = (JavascriptExecutor) driver;
		js.executeScript("window.scrollBy(" + y + ",0)");

	}

	
}
