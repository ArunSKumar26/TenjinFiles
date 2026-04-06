package com.yethi.tenjin.sdk.accessors;

import java.awt.AWTException;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

import com.yethi.tenjin.utilities.AgentCommonUtils;

/**
 * @author Virupaksha.VT
 *
 */
public abstract class SeleniumElementAccessor implements ElementAccessor {

	protected WebDriver driver;

	public WebDriver getDriver() {
		return driver;
	}

	public void setDriver(WebDriver driver) {
		this.driver = driver;
	}

	public void sendKeys(String data) {

		String[] args = data.split("\\+");

		Actions action = buildActions(getKey(args));

		action.build().perform();

	}

	private Actions buildActions(Object[] keysArray) {

		Actions actions = new Actions(getDriver());

		List<Keys> downKeys = new ArrayList<>(1);

		for (int i = 0; i < keysArray.length; i++) {

			Object val = keysArray[i];

			if (val instanceof Keys key) {

				downKeys.add(key);

				actions.keyDown(key);

				if ((keysArray.length - 1 == i) || !this.isLetter(keysArray[i + 1])) {

					actions.keyUp(key);
				}

			} else {

				actions.sendKeys(String.valueOf(val));
//				for (Object cObj : keysArray) {
//					for (char c : String.valueOf(cObj).toCharArray()) {
//					    actions.sendKeys(String.valueOf(c)); 
//					    actions.pause(10);
//					}
//				}
				

				if (!downKeys.isEmpty()) {

					Keys k = downKeys.get(downKeys.size() - 1);
					if (this.isLetter(val) && k instanceof Keys)
						actions.keyUp(k);
				}

			}

		}

		return actions;
	}

	private boolean isLetter(Object obj) {

		try {

			for (Keys key : Keys.values()) {

				if (key.name().equals(String.valueOf(obj))) {
					return false;
				}
			}
		} catch (Exception e) {
		}

		return true;

	}

	private Object[] getKey(String... values) {

		Object[] dataKeys = new Object[values.length];

		Keys[] keys = Keys.values();

		for (int i = 0; i < values.length; i++) {

			Keys key = null;

			for (Keys k : keys) {

				if (k.name().equalsIgnoreCase(values[i])) {
					key = k;
					break;
				}
			}

			if (key == null) {
				dataKeys[i] = values[i];
			} else {
				dataKeys[i] = key;
			}
		}

		return dataKeys;
	}

	public void uploadFile(WebElement element, String data) throws AWTException, InterruptedException {

		String type = element.getAttribute("type");

		if (type != null && type.equalsIgnoreCase("file")) {
			element.sendKeys(data);
		} else {

			WebElement fileElement = null;

			try {

				fileElement = element.findElement(By.xpath(
						".//*[@type='file']|.//following::input[@type='file']|.//preceding::input[@type='file']"));

			} catch (Exception e) {
			}

			if (fileElement != null) {
				fileElement.sendKeys(data);
			} else {
				Actions action = new Actions(this.driver);
				action.moveToElement(element).click().perform();
				AgentCommonUtils.robotFileUploadForWebApp(data);
			}

		}
	}

	public void clearContent(WebElement element) {
		JavascriptExecutor executor = (JavascriptExecutor) this.driver;
		try {

			element.sendKeys(Keys.CONTROL + "a");
			element.sendKeys(Keys.CONTROL + "a");
			element.sendKeys(Keys.DELETE);

		} catch (Exception e) {
			try {
				executor.executeScript("arguments[0].value = '';", element);

			} catch (Exception e1) {

				element.click();
				element.clear();
				
			}
		}
	}

}