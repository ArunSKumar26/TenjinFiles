package com.yethi.tenjin.appium.util;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.json.JSONException;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.Point;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;

import com.yethi.tenjin.Action;
import com.yethi.tenjin.ArtifactType;
import com.yethi.tenjin.Condition;
import com.yethi.tenjin.Direction;
import com.yethi.tenjin.Locator;
import com.yethi.tenjin.LocatorType;
import com.yethi.tenjin.appium.sdk.adapter.AppiumApplication;
import com.yethi.tenjin.appium.sdk.adapter.accessor.FindElementByLocatorsImpl;
import com.yethi.tenjin.executor.ExecutorAction;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;
import io.appium.java_client.ios.IOSDriver;
import lombok.extern.slf4j.Slf4j;

/**
 * 
 * @author yethi
 *
 */
@Slf4j
public class TestBotElementActionUtil {

	// private static boolean isIosAut = false;

//	static boolean gatValueForOTP = false;

	/**
	 * To click back in Mobile to go screen
	 * 
	 * @return
	 */
	public boolean deviceBack(AppiumDriver appiumDriver) {

		AndroidDriver driver = (AndroidDriver) appiumDriver;

		((AndroidDriver) driver).pressKey(new KeyEvent(getEnumNameForValue(4)));

		return true;
	}

	/**
	 * To get the android key values for the given key.
	 * 
	 * @param value key name
	 * @return value of AndroidKey
	 */
	public AndroidKey getEnumNameForValue(int value) {

		AndroidKey[] values = AndroidKey.values();

		AndroidKey enumValue = null;

		for (AndroidKey eachValue : values) {

			if (eachValue.getCode() == (value)) {

				enumValue = eachValue;

				return eachValue;
			}

		}

		return enumValue;
	}

	/**
	 * 
	 * Smart wait handling for the explicit wait conditions for the element
	 * 
	 * identification
	 * 
	 * 
	 * 
	 * @param botAction
	 * 
	 * @return
	 * 
	 */

	public boolean smartWait(AppiumApplication application, ExecutorAction botAction) {

		log.info("In the Smart Wait handling and The Condition is : {}", botAction.getData());

		int timeInterval = botAction.getActionTimeout() == 0 ? 2 : botAction.getActionTimeout();

		long timeIntervaltill = (System.currentTimeMillis() / 1000) + timeInterval;

		boolean waitStatus = true;

		boolean actionstatus = false;

		@SuppressWarnings("unused")
		WebElement ele = null;

		/**
		 * 
		 * locating element based on the given
		 * 
		 */

		switch (Condition.valueOf(botAction.getData().toString())) {

		/**
		 * 
		 * Check for the element to be displayed and visible then only we can say its
		 * 
		 * Clickable
		 * 
		 */

		case isElementClickable, IS_ELEMENT_CLICKABLE, isElementEnabled:

			while (waitStatus) {

				WebElement element = null;

				try {

					element = FindElementByLocatorsImpl.getInstance().findElement(application, botAction.getElement())
							.get();

				} catch (Exception e) {

				}

				if ((System.currentTimeMillis() / 1000) > timeIntervaltill) {

					waitStatus = false;

				}

				if (element == null) {

					continue;
				}

				if (element.isEnabled() && element.isDisplayed()) {

					ele = element;

					waitStatus = false;

					actionstatus = true;

				}

			}

			break;

		case isElementNotClickable, IS_ELEMENT_NOT_CLICKABLE, isElementDisabled:

			while (waitStatus) {

				WebElement element = null;

				try {

					element = FindElementByLocatorsImpl.getInstance().findElement(application, botAction.getElement())
							.get();

				} catch (Exception e) {

				}

				if ((System.currentTimeMillis() / 1000) > timeIntervaltill) {

					waitStatus = false;

				}

				if (element == null) {

					continue;
				}

				if (!element.isEnabled() || !element.isDisplayed()) {

					ele = element;

					waitStatus = false;

					actionstatus = true;

				}

			}

			break;

		case isElementSelected, IS_ELEMENT_SELECTED:

			while (waitStatus) {

				WebElement element = null;

				try {

					element = FindElementByLocatorsImpl.getInstance().findElement(application, botAction.getElement())
							.get();

				} catch (Exception e) {

				}

				if ((System.currentTimeMillis() / 1000) > timeIntervaltill) {

					waitStatus = false;

				}

				if (element == null)

					continue;

				if (element.getAttribute("checked").equals("true")) {

					ele = element;

					waitStatus = false;

					actionstatus = true;

				}

			}

			break;

		case isElementNotSelected, IS_ELEMENT_UNSELECTED:

			while (waitStatus) {

				WebElement element = null;

				try {

					element = FindElementByLocatorsImpl.getInstance().findElement(application, botAction.getElement())
							.get();

				} catch (Exception e) {

				}

				if ((System.currentTimeMillis() / 1000) > timeIntervaltill) {

					waitStatus = false;

				}

				if (element == null)

					continue;

				if (element.getAttribute("checked").equals("false")) {

					ele = element;

					waitStatus = false;

					actionstatus = true;

				}

			}

			break;

		case isElementVisible, IS_ELEMENT_VISIBLE, isElementPresent:

			while (waitStatus) {

				WebElement element = null;

				try {

					element = FindElementByLocatorsImpl.getInstance().findElement(application, botAction.getElement())
							.get();

				} catch (Exception e) {
					log.debug("");

				}

				if ((System.currentTimeMillis() / 1000) > timeIntervaltill) {

					waitStatus = false;

				}

				if (element == null)

					continue;

				if (element.isDisplayed()) {

					ele = element;

					actionstatus = true;

					waitStatus = false;

				}

			}

			break;

		case isElementInvisible, IS_ELEMENT_INVISIBLE, isElementNotPresent:

			while (waitStatus) {

				WebElement element = null;

				try {

					element = FindElementByLocatorsImpl.getInstance().findElement(application, botAction.getElement())
							.get();

				} catch (Exception e) {

				}

				if ((System.currentTimeMillis() / 1000) > timeIntervaltill) {

					waitStatus = false;

				}

				if (element == null) {

					actionstatus = true;

					continue;
				}

				if (!element.isDisplayed()) {

					ele = element;

					actionstatus = true;

					waitStatus = false;

				} else {

					actionstatus = false;

				}

			}

			break;

		default:

			break;

		}

		return actionstatus == true ? true : false;

	}

	/**
	 * To hide the keyboard after performing the input.
	 */
	public void hideKeyboard(AppiumDriver appiumDriver) {
		try {
			if (appiumDriver instanceof IOSDriver) {

				AppiumDriver iosDriver = appiumDriver;

				WebElement element = iosDriver.findElement(By.name("Toolbar Done Button"));

				Point source = element.getLocation();

				PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");

				Sequence sequence = new Sequence(finger, 1);

				sequence.addAction(finger.createPointerMove(Duration.ofMillis(0), PointerInput.Origin.viewport(),
						source.x, source.y));

				iosDriver.perform(Collections.singletonList(sequence));

			} else {

				AndroidDriver android = (AndroidDriver) appiumDriver;

				android.hideKeyboard();

			}
		} catch (Exception e) {

			log.debug("Got error in hding keyBoard");

		}
	}

	/**
	 * 
	 * To verify the element status and its availability in the present page
	 * 
	 * 
	 * 
	 * 
	 * 
	 */

	public boolean verifyElement(AppiumApplication application, ExecutorAction botAction) {

		log.info("In the Smart verify element handling and The Condition is : {}", botAction.getData());

		int timeInterval = botAction.getActionTimeout() == 0 ? 2 : botAction.getActionTimeout();

		long timeIntervaltill = (System.currentTimeMillis() / 1000) + timeInterval;

		boolean waitStatus = true, actionstatus = true;

		WebElement ele = null;

		String actualValue = null, expectedValue = null, value;

		/**
		 * 
		 * locating element based on the given
		 * 
		 */

		switch (Condition.valueOf(botAction.getData().toString())) {

		/**
		 * 
		 * Check for the element to be displayed and visible then only we can say its
		 * 
		 * Clickable
		 * 
		 */

		case isElementClickable:

			while (waitStatus) {

				WebElement element = null;

				try {

					element = FindElementByLocatorsImpl.getInstance().findElement(application, botAction.getElement())
							.get();

				} catch (Exception e) {

				}

				if ((System.currentTimeMillis() / 1000) > timeIntervaltill) {

					waitStatus = false;

				}

				if (element == null) {

					actualValue = "Element is not present on the Screen";

					actionstatus = false;

					continue;
				}

				expectedValue = botAction.getElement().getLabel() + " is Clickable?";

				if (element.isEnabled() && element.isDisplayed()) {

					ele = element;

					waitStatus = false;

					actionstatus = true;

					actualValue = "Yes, " + expectedValue.replace("?", "");

				} else {

					actualValue = "No, " + botAction.getElement().getLabel() + " Is Not Clickable. ";

					actionstatus = false;

				}

			}

			break;

		case isElementEnabled:

			while (waitStatus) {

				WebElement element = null;

				try {

					element = FindElementByLocatorsImpl.getInstance().findElement(application, botAction.getElement())
							.get();

				} catch (Exception e) {

				}

				if ((System.currentTimeMillis() / 1000) > timeIntervaltill) {

					waitStatus = false;

				}

				if (element == null) {

					actualValue = "Element is not present on the Screen";

					actionstatus = false;

					continue;
				}

				expectedValue = botAction.getElement().getLabel() + " is Enabled?";

				if (element.isEnabled() && element.isDisplayed()) {

					ele = element;

					waitStatus = false;

					actionstatus = true;

					actualValue = "Yes, " + expectedValue.replace("?", "");

				} else {

					actualValue = "No, " + botAction.getElement().getLabel() + " Is Not Enabled. ";

					actionstatus = false;

				}

			}

			break;

		case isElementNotClickable:

			while (waitStatus) {

				WebElement element = null;

				try {

					element = FindElementByLocatorsImpl.getInstance().findElement(application, botAction.getElement())
							.get();

				} catch (Exception e) {

				}

				if ((System.currentTimeMillis() / 1000) > timeIntervaltill) {

					waitStatus = false;

				}

				if (element == null) {

					actualValue = "Element is not present on the Screen";

					actionstatus = false;

					continue;
				}

				expectedValue = botAction.getElement().getLabel() + " is Clickable?";

				if (!element.isEnabled() || !element.isDisplayed()) {

					ele = element;

					waitStatus = false;

					actionstatus = true;

					actualValue = "Yes, " + expectedValue.replace("?", "");

				} else {

					actualValue = "No, " + botAction.getElement().getLabel() + " Is Not Clickable. ";

					actionstatus = false;

				}

			}

			break;

		case isElementDisabled:

			while (waitStatus) {

				WebElement element = null;

				try {

					element = FindElementByLocatorsImpl.getInstance().findElement(application, botAction.getElement())
							.get();

				} catch (Exception e) {

				}

				if ((System.currentTimeMillis() / 1000) > timeIntervaltill) {

					waitStatus = false;

				}

				if (element == null) {

					actualValue = "Element is not present on the Screen";

					actionstatus = false;

					continue;
				}

				expectedValue = botAction.getElement().getLabel() + " is Disabled?";

				if (!element.isEnabled() || !element.isDisplayed()) {

					ele = element;

					waitStatus = false;

					actionstatus = true;

					actualValue = "Yes, " + expectedValue.replace("?", "");

				} else {

					actualValue = "No, " + botAction.getElement().getLabel() + " Is Not Disabled. ";

					actionstatus = false;

				}

			}

			break;

		case isElementSelected:

			while (waitStatus) {

				WebElement element = null;

				try {

					element = FindElementByLocatorsImpl.getInstance().findElement(application, botAction.getElement())
							.get();

				} catch (Exception e) {
					log.debug("Error occured while locating element." + e.getMessage());

				}

				if ((System.currentTimeMillis() / 1000) > timeIntervaltill) {

					waitStatus = false;

				}

				if (element == null) {

					actionstatus = false;

					actualValue = "Element is not present on the Screen";

					continue;
				}

				expectedValue = botAction.getElement().getLabel() + " is Selected?";

				if (element.getAttribute("checked").equals("true")) {

					ele = element;

					waitStatus = false;

					actionstatus = true;

					actualValue = "Yes, " + expectedValue.replace("?", "");

				} else {
					actionstatus = false;

					actualValue = "No, " + botAction.getElement().getLabel() + " Is Not Selected. ";

					;

				}

			}

			break;

		case isElementNotSelected:

			while (waitStatus) {

				WebElement element = null;

				try {

					element = FindElementByLocatorsImpl.getInstance().findElement(application, botAction.getElement())
							.get();

				} catch (Exception e) {
					log.debug("Error occured while locating element." + e.getMessage());

				}

				if ((System.currentTimeMillis() / 1000) > timeIntervaltill) {

					waitStatus = false;

				}

				if (element == null) {

					actionstatus = false;

					actualValue = "Element is not present on the Screen";

					continue;
				}

				expectedValue = botAction.getElement().getLabel() + " is Selected?";

				if (!element.getAttribute("checked").equals("true")) {

					ele = element;

					waitStatus = false;

					actionstatus = true;

					actualValue = "Yes, " + expectedValue.replace("?", "");

				} else {
					actionstatus = false;

					actualValue = "No, " + botAction.getElement().getLabel() + " Is Not Selected. ";

					;

				}

			}

			break;

		case isElementVisible:

			while (waitStatus) {

				WebElement element = null;

				try {

					element = FindElementByLocatorsImpl.getInstance().findElement(application, botAction.getElement())
							.get();

				} catch (Exception e) {

				}

				if ((System.currentTimeMillis() / 1000) > timeIntervaltill) {

					waitStatus = false;

				}

				if (element == null) {

					actionstatus = false;

					actualValue = "No, " + botAction.getElement().getLabel() + " Is Not Visible. ";

					continue;

				}

				expectedValue = botAction.getElement().getLabel() + " is Visible?";

				if (element.isDisplayed()) {

					ele = element;

					waitStatus = false;

					actionstatus = true;

					actualValue = "Yes, " + expectedValue.replace("?", "");

				} else {
					actionstatus = false;

					actualValue = "No, " + botAction.getElement().getLabel() + " Is Not Visible. ";

				}

			}

			break;

		case isElementInvisible:

			while (waitStatus) {

				WebElement element = null;

				try {

					element = FindElementByLocatorsImpl.getInstance().findElement(application, botAction.getElement())
							.get();

				} catch (Exception e) {

				}

				if ((System.currentTimeMillis() / 1000) > timeIntervaltill) {

					waitStatus = false;

				}

				expectedValue = botAction.getElement().getLabel() + " is Invisible?";

				if (element == null) {

					actionstatus = true;

					actualValue = "Yes, " + expectedValue.replace("?", "");

					continue;
				}

				if (!element.isDisplayed()) {

					ele = element;

					waitStatus = false;

					actionstatus = true;

					actualValue = "Yes, " + expectedValue.replace("?", "");

				} else {

					actionstatus = false;

					actionstatus = false;

					actualValue = "No, " + botAction.getElement().getLabel() + " Is Not Invisible. ";

					;

				}

			}

			break;

		default:

			break;

		}

		if (actionstatus) {

			return true;

		} else {

			return false;

		}

	}

	/**
	 * 
	 * @param waitTime
	 * @return
	 */
	public boolean waits(String waitTime) {

		int time = Integer.valueOf(waitTime) * 1000;

		try {

			Thread.sleep(time);

		} catch (Exception e) {

			log.debug("Exception in Wait ", e.getCause());
		}

		return true;
	}

	/**
	 * 
	 * @param AppiumDriver
	 * @param keyCode
	 * @param i
	 * @param j
	 * @return
	 */
	public boolean keyPress(AppiumDriver AppiumDriver, Integer keyCode, int i, int j) {

		try {
			AndroidDriver driver = (AndroidDriver) AppiumDriver;

			driver.pressKey(new KeyEvent(getEnumNameForValue(keyCode)));

			hideKeyboard(AppiumDriver);

			return true;

		} catch (Exception e) {

			return false;
		}

	}

	/**
	 * 
	 * @param action
	 */
	public boolean scrollScreen(ExecutorAction action, AppiumDriver appiumDriver) {

		try {

			Thread.sleep(2000);

		} catch (InterruptedException e) {

		}

		int varience = 0, widthvarience = 0, heightvarience = 0;

		Dimension dimen = appiumDriver.manage().window().getSize();

		double height = dimen.getHeight(), width = dimen.getWidth(), dataValue = Integer.parseInt(action.getData());

		if (action.getVariance() != null && !action.getVariance().isBlank()) {

			varience = Integer.parseInt(action.getVariance());

			heightvarience = (int) (height / 100) * varience;

			widthvarience = (int) (width / 100) * varience;
		}

		int heightBy2 = dimen.getHeight() / 2;

		int widthBy2 = dimen.getWidth() / 2;

		int x1 = 0, y1 = 0, x2 = 0, y2 = 0;

		if (action.getDirection() == Direction.UP) {

			x1 = widthBy2;

			y1 = (int) (height - 15 - heightvarience);

			x2 = widthBy2;

			y2 = (int) (height - ((height / 100) * dataValue) + 15);

		} else if (action.getDirection() == Direction.DOWN) {

			x1 = widthBy2;

			y1 = 15 + heightvarience;

			x2 = widthBy2;

			y2 = (int) ((height / 100) * dataValue) - 15;

		} else if (action.getDirection() == Direction.LEFT) {

			x1 = (int) width - widthvarience;

			y1 = heightBy2;

			x2 = (int) (width - ((width / 100) * dataValue) + 15);

			y2 = heightBy2;

		} else if (action.getDirection() == Direction.RIGHT) {

			x1 = (int) (widthvarience);

			y1 = heightBy2;

			x2 = (int) ((width / 100) * dataValue) - 15;

			y2 = heightBy2;
		}

		TestBotPointerActionUtil pointerActionUtil = new TestBotPointerActionUtil();

		if (action.getDirection() == Direction.UP || (action.getDirection() == Direction.DOWN)) {
			pointerActionUtil.performVerticalPointerAction(appiumDriver, x1, x2, y1, y2);
		} else {
			pointerActionUtil.performHorizontalPointerAction(appiumDriver, x1, x2, y1, y2);
		}

		return true;
	}

	/**
	 * @param RemoteWebDriver
	 * @param x1
	 * @param x2
	 * @param y1
	 * @param y2
	 */
//	private void performPointerAction(RemoteWebDriver driver, int x1, int y1, int x2, int y2) {
//
//		PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
//		Sequence sequence = new Sequence(finger, 1);
//
//		sequence.addAction(finger.createPointerMove(Duration.ofMillis(0), PointerInput.Origin.viewport(), x1, y1));
//		sequence.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
//		sequence.addAction(finger.createPointerMove(Duration.ofMillis(1000), PointerInput.Origin.viewport(), x2, y2));
//		sequence.addAction(new Pause(finger, Duration.ofMillis(1000)));
//		sequence.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
//
//		driver.perform(Collections.singletonList(sequence));
//	}

	public Optional<WebElement> locateElement(ExecutorAction action, AppiumApplication application) {

		Optional<WebElement> webElement = null;

		if (action.getElement().getLabel() != null && action.getElement().getLabel().equalsIgnoreCase("Generic Element")
				&& action.getElement().getTag() != null
				&& action.getElement().getTag().equalsIgnoreCase("Generic Element")) {

			TestBotElementActionUtil testUtil = new TestBotElementActionUtil();

			WebElement webElementloc = testUtil.getExactEleFromList(action, action.getElementCondition(),
					action.getTextData(), application);

			if (webElementloc.getTagName() != null && webElementloc.getTagName().equalsIgnoreCase("span")) {
				webElementloc = webElementloc.findElement(By.xpath(".."));
			}

			webElement = Optional.ofNullable(webElementloc);

		} else {
			webElement = FindElementByLocatorsImpl.getInstance().findElement(application, action.getElement());
		}

		return webElement;
	}

	public boolean SwipeScreen(ExecutorAction action, AppiumApplication application) {

		Optional<WebElement> webElement = locateElement(action, application);

		/**
		 * To locate the Element to perform the swipe action
		 */

		if (webElement.isPresent()) {

			int dataValue = Integer.parseInt(action.getData());

			Rectangle ret = webElement.get().getRect();

			Dimension dimen = application.getDriver().manage().window().getSize();

			double height = dimen.getHeight();

			double width = dimen.getWidth();

			int eleX1 = ret.x, eleY1 = ret.y, eleWidth = ret.width, eleheight = ret.height;

			int widthBy2ele = eleWidth / 2, heightBy2ele = eleheight / 2, eleXCenter = eleX1 + widthBy2ele,
					eleYCenter = eleY1 + heightBy2ele;

//		// for swip left and right
//		int swipAreaWidtht = width - eleXCenter;
//
//		// for up and down
//		int swipAreaHeight = height - eleYCenter;

			int x1 = 0, y1 = 0, x2 = 0, y2 = 0;

			if (action.getDirection() == Direction.UP) {

				x1 = eleXCenter;

				y1 = eleYCenter;

				x2 = eleXCenter;

				y2 = (int) (height - ((height / 100) * dataValue) + 15);

			} else if (action.getDirection() == Direction.DOWN) {

				x1 = eleXCenter;

				y1 = eleYCenter;

				x2 = eleXCenter;

				y2 = (int) (((height / 100) * dataValue) - 15);

			} else if (action.getDirection() == Direction.LEFT) {

				x1 = eleXCenter;

				y1 = eleYCenter;

				x2 = (int) (width - ((width / 100) * dataValue) + 15);

				y2 = eleYCenter;

			} else if (action.getDirection() == Direction.RIGHT) {

				x1 = eleXCenter;

				y1 = eleYCenter;

				x2 = (int) (((width / 100) * dataValue) - 15);

				y2 = eleYCenter;
			}

			TestBotPointerActionUtil pointerActionUtil = new TestBotPointerActionUtil();

			if (action.getDirection() == Direction.UP || (action.getDirection() == Direction.DOWN)) {
				pointerActionUtil.performVerticalPointerAction(application.getDriver(), x1, x2, y1, y2);
			} else {
				pointerActionUtil.performHorizontalPointerAction(application.getDriver(), x1, x2, y1, y2);
			}

			return true;
		}
		return false;
	}

	/**
	 * 
	 * @param object
	 */
	public String screenshot(AppiumDriver appiumDriver) {

		return appiumDriver.getScreenshotAs(OutputType.BASE64);

	}

	/**
	 * To getting the formatted message for the otp validation.
	 * 
	 * @param msgFormat
	 * @return
	 */
	private LinkedList<String> getFormattedMessage(String msgFormat) {

		LinkedList<String> msglist = new LinkedList<>();

		Pattern pattern = Pattern.compile("(.*)\\$\\{[a-zA-Z]+\\}(.*)");

		Matcher matcher = pattern.matcher(msgFormat);

		if (matcher.matches()) {

			String leftOfmatchtext = matcher.group(1).trim();

			String rightOfmatchtext = matcher.group(2).trim();

			if (leftOfmatchtext != null && !leftOfmatchtext.isEmpty()) {

				msglist.add(leftOfmatchtext);

			}

			if (rightOfmatchtext != null && !rightOfmatchtext.isEmpty()) {

				msglist.add(rightOfmatchtext);

			}
		}

		return msglist;
	}

	/**
	 * 
	 * @param msgFormat
	 * @param appiumDriver
	 * @return
	 */
	public String extractOTP(String msgFormat, AppiumDriver appiumDriver) {

		String otp = null;

		if (appiumDriver instanceof AndroidDriver) {

			long startTime = System.currentTimeMillis();

			LinkedList<String> formattedMessage = getFormattedMessage(msgFormat);

			int size = formattedMessage.size();

			boolean otpFound = false;

			String otpMessage = null;

			String pathval = null;

			WebElement ele = null;

			try {
				while (!otpFound) {

					long currentTime = System.currentTimeMillis();

					OtpExtractionUtil.openNotification(appiumDriver);

					if (size == 1) {

						pathval = "//android.widget.TextView[contains(@text,'" + formattedMessage.get(0) + "')]";

					}
					if (size == 2) {
						pathval = "//android.widget.TextView[contains(@text,'" + formattedMessage.get(0)
								+ "') or contains(@text,'" + formattedMessage.get(1) + "')]";

					}
					List<WebElement> elements = appiumDriver.findElements(By.xpath(pathval));

					if (!elements.isEmpty()) {

//						gatValueForOTP = true;

						if (size == 1) {

							ele = appiumDriver.findElement(By.xpath(
									"//android.widget.TextView[contains(@text,'" + formattedMessage.get(0) + "')]"));

						}

						if (size == 2) {

							ele = appiumDriver.findElement(
									By.xpath("//android.widget.TextView[contains(@text,'" + formattedMessage.get(0)
											+ "') or contains(@text,'" + formattedMessage.get(1) + "')]"));

						}

						otpMessage = ele.getText();

//						gatValueForOTP = false;
					}

					if (otpMessage != null) {

						otp = OtpExtractionUtil.getOtp(otpMessage, formattedMessage);

						otpFound = true;

					} else if (currentTime > startTime + 60000) {

						log.debug("TIME OUT");

						break;
					}
				}
			} catch (Exception e) {
				// response = getOtpNotFoundResponse();
			}

			goBack(appiumDriver);

		} else {

			otp = OtpExtractionUtil.extractOtpForIosApps(msgFormat, appiumDriver);
		}

		return otp;
	}

	/**
	 * To coming back to the previous page.
	 */
	public void goBack(AppiumDriver appiumDriver) {

		AndroidDriver driver = (AndroidDriver) appiumDriver;

		((AndroidDriver) driver).pressKey(new KeyEvent(getEnumNameForValue(4)));

	}

	/**
	 * To get the reference name for the runtime field value storing.
	 * 
	 * @param str
	 * @return
	 */
	public String getReferenceName(String str) {

		String[] val;

		String referenceName = null;

		if (str.contains("${")) {

			val = str.split(" ");

			for (int i = 0; i < val.length; i++) {

				if (val[i].contains("${")) {

					referenceName = val[i].substring(2, val[i].indexOf("}"));

					break;
				}

			}

		} else {

			referenceName = str.substring(str.indexOf("<<") + 2, str.indexOf(">>"));

		}

		return referenceName;
	}

	/**
	 * To extract the file name from the given path
	 * 
	 * @param action
	 * @return
	 */
	private String extractFileName(ExecutorAction action) {

		File file = new File(action.getData());

		return file.getName();

	}

	/**
	 * 
	 * @param action
	 * @param appiumDriver
	 * @return
	 */
	public boolean downloadFile(ExecutorAction action, AppiumDriver appiumDriver) {

		AndroidDriver driver = (AndroidDriver) appiumDriver;

		String localFilePath = null;

		String devicePath = "/sdcard/Download/Artifact/" + action.getData();
		log.info("Expecting the file path in device is : " + devicePath);

		localFilePath = System.getProperty("user.home") + File.separator + "Downloads" + File.separator
				+ action.getData();

		if (action.getData().contains("/")) {
			devicePath = action.getData();
			localFilePath = System.getProperty("user.home") + File.separator + "Downloads" + File.separator
					+ extractFileName(action);
		}

		try (FileOutputStream fos = new FileOutputStream(localFilePath)) {
			byte[] fileBytes = driver.pullFile(devicePath);
			fos.write(fileBytes);
			return true;
		} catch (Exception e) {
			log.error("Error occured while downloading the file. " + e.getMessage());
		}
		return false;
	}

	/**
	 * 
	 * @return
	 */
	public String getAwsDeviceFarm() {
		StringBuilder sb = new StringBuilder();

		// sb.append(environment.getProperty("agent.home"));

		sb.append(File.separator);

		sb.append("AwsDeviceFarm_Project");

		sb.append(File.separator);

		sb.append("AppiumAction");

		sb.append(File.separator);

		sb.append("src");

		sb.append(File.separator);

		sb.append("test");

		sb.append(File.separator);

		sb.append("resources");

		sb.append(File.separator);

		return sb.toString();
	}

	public static String getArtifactdownloadPath() {

		StringBuilder sb = new StringBuilder();

		sb.append(System.getProperty("user.dir"));

		sb.append(File.separator);

		sb.append("FileArtifact");

		return sb.toString();
	}

	/**
	 * 
	 * @param action
	 * @param cloudeDevice
	 * @param appiumDriver
	 * @return
	 */

	public boolean uploadFile(ExecutorAction action, boolean cloudeDevice, AppiumDriver appiumDriver) {

		String downloadDirectory = getArtifactdownloadPath();

		String fileUrl = action.getFileLink();

		String filePath = "";

		try {

			if (action.getArtifactType() == ArtifactType.ARTIFACT_INPUT
					|| action.getArtifactType() == ArtifactType.ARTIFACT || action.getArtifactType() == null) {

				File directory = new File(downloadDirectory);

				if (!directory.exists()) {

					directory.mkdirs();

				}

				filePath = downloadDirectory + File.separator + action.getFileNameWithType();

				URL url = new URL(fileUrl);

				InputStream in = url.openStream();

				FileOutputStream fos = new FileOutputStream(filePath);

				log.info("Downloading from URL...");

				int length;

				byte[] buffer = new byte[1024];

				while ((length = in.read(buffer)) > -1) {

					fos.write(buffer, 0, length);

				}

				fos.close();

				in.close();

			} else if (action.getArtifactType() == ArtifactType.ARTIFACT_LOCAL) {

				filePath = action.getData();

			}

			copyFileToDevicePath(filePath, cloudeDevice, appiumDriver);
			return true;
		} catch (Exception ex) {
			log.error("Error occured while processing action : " + action.getAction(), ex.getMessage());
		}
		return false;
	}

	/**
	 * 
	 * @param filePath
	 * @param cloudedevice
	 * @param appiumDriver
	 * @throws Exception
	 */
	private void copyFileToDevicePath(String filePath, boolean cloudedevice, AppiumDriver appiumDriver)
			throws Exception {

		try {
			AndroidDriver driver = (AndroidDriver) appiumDriver;

			String devicePath = "/sdcard/Download/Artifact/";

			if (cloudedevice) {
				driver.pushFile("/data/local/tmp/" + new File(filePath).getName(),
						new File(filePath).getAbsoluteFile());
			} else {
				driver.pushFile(devicePath + new File(filePath).getName(), new File(filePath).getAbsoluteFile());
			}

			log.info("File downloaded successfully: " + filePath);
		} catch (Exception ex) {
			log.error("Error occured while copying file to path." + ex.getMessage());
			throw new Exception("Error occured while copying file to path." + ex.getMessage());
		}
	}

	/**
	 * 
	 * @param ac
	 * @param ele
	 * @return
	 */
	public Map<String, Integer> getBounds(ExecutorAction ac, WebElement ele) {

		Rectangle rect = ele.getRect();

		Map<String, Integer> bounds = new HashMap<>();

		bounds.put("xx1", rect.getX());

		bounds.put("yy1", rect.getY());

		bounds.put("xx2", rect.getX() + rect.getWidth());

		bounds.put("yy2", rect.getY() + rect.getHeight());

		return bounds;

	}

	/**
	 * 
	 * @param action
	 * @param appiumDriver
	 * @return
	 */
	public boolean slideVertical(AppiumApplication appiumApplication, ExecutorAction action) {

		Optional<WebElement> ele = null;

		try {
			ele = FindElementByLocatorsImpl.getInstance().findElement(appiumApplication, action.getElement());
		} catch (Exception e) {
			e.printStackTrace();
		}

		if (ele.isPresent()) {

			Map<String, Integer> bound = getBounds(action, ele.get());

			String xx1 = bound.get("xx1").toString().trim();
			String xx2 = bound.get("xx2").toString().trim();

			String yy1 = bound.get("yy1").toString().trim();
			String yy2 = bound.get("yy2").toString().trim();

			Rectangle rect = ele.get().getRect();

			int startY = 0;
			int endY = 0;
			int variance = 0;

			if (action.getVariance() != null) {
				variance = Integer.valueOf(action.getVariance());
			}

			double eleHeight = rect.getHeight();
			int data = Integer.parseInt(action.getData());
			int startX = (Integer.parseInt(xx1) + Integer.parseInt(xx2)) / 2;

			int eleHightVarience = (int) ((eleHeight / 100) * variance);
			int sliderValue = (int) ((eleHeight / 100) * data);

			if ((action.getDirection() != null && action.getDirection().equals(Direction.DOWN))
					|| action.getAction().equals(Action.SLIDE_DOWN)) {

				startY = (Integer.valueOf(yy1) + eleHightVarience);
				endY = (Integer.valueOf(yy1) + sliderValue);

			} else if ((action.getDirection() != null && action.getDirection().equals(Direction.UP))
					|| action.getAction().equals(Action.SLIDE_UP)) {

				startY = (Integer.valueOf(yy2) - eleHightVarience);
				endY = (Integer.valueOf(yy2) - sliderValue);
			}

			new TestBotPointerActionUtil().performPointerAction(appiumApplication.getDriver(), startX, startX, startY,
					endY);

			return true;
		}

		return false;
	}

	/**
	 * 
	 * @param action
	 * @param appiumDriver
	 * @return
	 */
	public boolean slideHorizontal(AppiumApplication appiumApplication, ExecutorAction action) {

		Optional<WebElement> ele = null;

		try {
			ele = FindElementByLocatorsImpl.getInstance().findElement(appiumApplication, action.getElement());
		} catch (Exception e) {
			e.printStackTrace();
		}

		if (ele.isPresent()) {

			Map<String, Integer> bound = getBounds(action, ele.get());

			String xx1 = bound.get("xx1").toString().trim();
			String xx2 = bound.get("xx2").toString().trim();

			String yy1 = bound.get("yy1").toString().trim();
			String yy2 = bound.get("yy2").toString().trim();

			Rectangle rect = ele.get().getRect();

			int startX = 0;
			int endX = 0;
			int variance = 0;

			if (action.getVariance() != null) {
				variance = Integer.valueOf(action.getVariance());
			}

			double eleWidth = rect.getWidth();
			int data = Integer.parseInt(action.getData());
			int startY = (Integer.parseInt(yy1) + Integer.parseInt(yy2)) / 2;

			int eleWidthVarience = (int) ((eleWidth / 100) * variance);
			int sliderValue = (int) ((eleWidth / 100) * data);

			if ((action.getDirection() != null && action.getDirection().equals(Direction.RIGHT))
					|| action.getAction().equals(Action.SLIDE_RIGHT)) {

				startX = (Integer.valueOf(xx1) + eleWidthVarience);
				endX = (Integer.valueOf(xx1) + sliderValue);

			} else if ((action.getDirection() != null && action.getDirection().equals(Direction.LEFT))
					|| action.getAction().equals(Action.SLIDE_LEFT)) {

				startX = (Integer.valueOf(xx2) - eleWidthVarience);
				endX = (Integer.valueOf(xx2) - sliderValue);
			}

			new TestBotPointerActionUtil().performHorizontalPointerAction(appiumApplication.getDriver(), startX, endX,
					startY, startY);

			return true;
		}

		return false;
	}

	public WebElement getExactEleFromList(ExecutorAction action, String elementCondition, String textData,
			AppiumApplication appiumApplication) {

		/**
		 * get the exact element from the list
		 * 
		 * @param action
		 * @param elementCondition
		 * @param textData
		 * @return
		 */

		WebElement exactEle = null;
		// Integer textIndex = action.getElementIndex();
		Integer textIndex = action.getIndex();
		List<WebElement> finalList = new ArrayList<>();

		log.info("entering into the finding generic element ..............");
		List<WebElement> allElementsList = null;

		if (appiumApplication.getDriver() instanceof AndroidDriver) {

			AndroidDriver android = (AndroidDriver) appiumApplication.getDriver();

			Set<String> contexts = android.getContextHandles();
			List<String> contextList = new ArrayList<>(contexts);

			if (contextList.size() == 1) {
				try {
					android.context("NATIVE_APP");
					Thread.sleep(3000);
				} catch (InterruptedException e) {
				}

				String xpathExpression = "//*[contains(normalize-space(@text), '" + textData.replace("'", "\\'")
						+ "') or contains(@content-desc, '" + textData.replace("'", "\\'") + "')]";

				log.info("Generated XPath Expression: " + xpathExpression);

				Locator locator = new Locator(LocatorType.xpath, xpathExpression);

				List<Locator> locList = new ArrayList<>();
				locList.add(locator);

				action.getElement().setLocators(locList);

				allElementsList = FindElementByLocatorsImpl.getInstance().findElements(appiumApplication,
						action.getElement());

			} else {
				if (allElementsList == null || allElementsList.isEmpty()) {
					for (String context : contexts) {
						if (context.contains("WEBVIEW")) {
							android.context(context);
							log.info("switching the webview context ..............");
							exactEle = getExactWebViewEleFromList(action, action.getElementCondition(),
									action.getTextData(), null, appiumApplication);
							break;
						}
					}
				}
			}
			if (exactEle != null) {
				return exactEle;
			}
		} else {

			Locator locator = new Locator(LocatorType.xpath, "//*[contains(@name, '" + textData
					+ "') or contains(@label, '" + textData + "') or contains(@value, '" + textData + "')]");

			List<Locator> locList = new ArrayList<>();

			locList.add(locator);

			action.getElement().setLocators(locList);

			allElementsList = FindElementByLocatorsImpl.getInstance().findElements(appiumApplication,
					action.getElement());

		}

		if (allElementsList == null || allElementsList.isEmpty())
			return exactEle;

		for (WebElement wb : allElementsList) {
			String text = null;
			try {
				if (appiumApplication.getDriver() instanceof IOSDriver) {

					if (text == null) {
						text = wb.getAttribute("name");
					}

					if (text == null || !text.contains(textData)) {
						text = wb.getAttribute("label");
					}

					if (text == null || !text.contains(textData)) {
						text = wb.getAttribute("value");
					}

				} else {
					text = wb.getAttribute("text").trim();
					if (text == null) {
						text = wb.getAttribute("content-desc");
					}
				}
				if (elementCondition.equalsIgnoreCase("containsText") && text.contains(textData)) {
					finalList.add(wb);
				} else if (elementCondition.equalsIgnoreCase("exactText") && text.equals(textData)) {
					finalList.add(wb);
				} else if (elementCondition.equalsIgnoreCase("startsWith") && text.startsWith(textData)) {
					finalList.add(wb);
				} else if (elementCondition.equalsIgnoreCase("endsWith") && text.endsWith(textData)) {
					finalList.add(wb);
				}

			} catch (Exception e) {
				System.out.println("Element not found: " + e.getMessage());
			}
		}
		if (!finalList.isEmpty()) {
			try {
				int totalTextIndex = 0, loopIndex = 0;

				for (WebElement we : finalList) {

					String eleText = we.getText();

					eleText = (eleText != null) ? eleText.trim() : null;

					totalTextIndex = StringUtils.countMatches(eleText, textData) + totalTextIndex;
					if (textIndex <= totalTextIndex) {
						break;
					}
					loopIndex++;
				}

				if (!finalList.isEmpty()) {
					exactEle = finalList.get(loopIndex);
				}

			} catch (ArrayIndexOutOfBoundsException e) {
				log.info("Requested index is out of bounds: " + textIndex);
			}
		}

		Dimension dimension = ((AppiumDriver) appiumApplication.getDriver()).manage().window().getSize();
		log.info("Screen full dimension (x,y) ------> " + dimension);
		log.info("Element rect (x,y) ----> (" + exactEle.getRect().getX() + "," + exactEle.getRect().getY() + ")");

		return exactEle;
	}

	private WebElement getExactWebViewEleFromList(ExecutorAction action, String elementCondition, String textData,
			Object object, AppiumApplication appiumApplication) {
		String tagName = null;
		WebElement exactEle = null;
		int textIndex = action.getIndex();
		List<WebElement> filteredList = new ArrayList<WebElement>();
		List<WebElement> finalList = new ArrayList<WebElement>();
		List<WebElement> allElementsList = null;
		WebElement curParentElement = null;
		List<String> notAllowedTagName = new ArrayList<String>(
				Arrays.asList("style", "script", "title", "link", "head", "meta"));

		String xpathExpression = "//*[translate(text(), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz') = '"
				+ textData.toLowerCase().replace("'", "\\'") + "' "
				+ "or translate(@placeholder, 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz') = '"
				+ textData.toLowerCase().replace("'", "\\'") + "' "
				+ "or translate(normalize-space(text()), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz') = '"
				+ textData.toLowerCase().replace("'", "\\'") + "' " + "or normalize-space(text()) = '"
				+ textData.replace("'", "\\'") + "']";

		log.info("Getting the element :" + xpathExpression);

		Locator locator = new Locator(LocatorType.xpath, xpathExpression);

		List<Locator> locList = new ArrayList<>();

		locList.add(locator);

		action.getElement().setLocators(locList);

		allElementsList = FindElementByLocatorsImpl.getInstance().findElements(appiumApplication, action.getElement());

		for (WebElement eachEle : allElementsList) {
			boolean isElementAdded = false;

			try {

				if (eachEle.isDisplayed()) {
					String tagName1 = eachEle.getTagName();
					if (!notAllowedTagName.contains(tagName1)) {
						filteredList.add(eachEle);
						isElementAdded = true;
					}
				}
			} catch (NoSuchElementException e) {
				log.info("Element not found: " + e.getMessage());
			} catch (StaleElementReferenceException e) {
				log.info("Stale element reference: " + e.getMessage());
			}
		}

		for (WebElement wb : filteredList) {
			try {
				String text = wb.getText();
				text = (text != null) ? text.trim() : null;
				if (text.isBlank()) {
					text = wb.getAttribute("placeholder");
				}
				if (elementCondition.equalsIgnoreCase("containsText")) {
					if (text.contains(textData)) {
						finalList.add(wb);
					}
				} else if (elementCondition.equalsIgnoreCase("exactText")) {

					if (text.equals(textData)) {
						finalList.add(wb);
					}
				} else if (elementCondition.equalsIgnoreCase("startsWith")) {

					if (text.startsWith(textData)) {
						finalList.add(wb);
					}
				} else if (elementCondition.equalsIgnoreCase("endsWith")) {
					if (text.endsWith(textData)) {
						finalList.add(wb);
					}
				}

			} catch (Exception e) {
				log.info("Condition  didnot match: " + e.getMessage());
			}
		}

		if (finalList != null) {
			try {
				int totalTextIndex = 0, loopIndex = 0;

				for (WebElement we : finalList) {

					String eleText = we.getText();
					eleText = (eleText != null) ? eleText.trim() : null;
					if (eleText.isBlank()) {
						eleText = we.getAttribute("placeholder");
					}
					totalTextIndex = StringUtils.countMatches(eleText, textData) + totalTextIndex;
					if (textIndex <= totalTextIndex) {
						break;
					}
					loopIndex++;
				}

				exactEle = finalList.get(loopIndex);

			} catch (ArrayIndexOutOfBoundsException e) {
				System.out.println("index number" + textIndex);
			}
		}
		return exactEle;
	}

	public boolean swipeScreenTillElementIsVisible(ExecutorAction action, AppiumApplication appiumApplication) {
		try {
			Thread.sleep(2000);
		} catch (InterruptedException e) {

		}

		WebElement element = null;
		int count = 0;
		Map<String, Object> pageSourceMapValue = new HashMap<>();

		boolean elementIsVisible = false;

		while (true && count < 200) {
			count++;
			try {
				try {
					Thread.sleep(500);
				} catch (InterruptedException e) {
				}

				if (action.getElement().getLabel() != null
						&& action.getElement().getLabel().equalsIgnoreCase("Generic Element")
						&& action.getElement().getTag() != null
						&& action.getElement().getTag().equalsIgnoreCase("Generic Element")) {

					element = getExactEleFromList(action, action.getElementCondition(), action.getTextData(),
							appiumApplication);

					if (element != null) {

						String eleVisibleAttribute = null;
						try {
							if (appiumApplication.getDriver() instanceof IOSDriver) {
								eleVisibleAttribute = element.getAttribute("visible");
							}
						} catch (Exception e) {
							log.debug("Attribute not found for element.");
						}

						if (!StringUtils.isBlank(eleVisibleAttribute) && Boolean.parseBoolean(eleVisibleAttribute)) {
							elementIsVisible = true;

						} else if (element.isDisplayed()) {
							elementIsVisible = true;
						}

						boolean isEleWithinScreenDimension = validateElementWithinScreenDimension(appiumApplication,
								element);

						if (!isEleWithinScreenDimension) {
							elementIsVisible = false;
						}
					}

					if (elementIsVisible) {
						return true;

					} else {

						Map<String, Object> statusVal = comparePageSource(action, pageSourceMapValue, count, appiumApplication);

						if (statusVal.get("status").equals(true)) {
							swipeElementScreenTillElementVisible(action, appiumApplication);
						} else {
							log.info("futher have nothing to scroll ");
							return false;
						}
					}

				} else {
					try {

						Optional<WebElement> ele = FindElementByLocatorsImpl.getInstance()
								.findElement(appiumApplication, action.getElement().getLocators());

						if (ele.isPresent())
							element = ele.get();

						if (element != null) {

							String eleVisibleAttribute = null;
							try {
								if (appiumApplication.getDriver() instanceof IOSDriver) {
									eleVisibleAttribute = element.getAttribute("visible");
								}
							} catch (Exception e) {
								log.debug("Attribute not found for element.");
							}

							if (!StringUtils.isBlank(eleVisibleAttribute)) {
								if (Boolean.parseBoolean(eleVisibleAttribute)) {
									elementIsVisible = true;
								}
							} else if (element.isDisplayed()) {
								elementIsVisible = true;
							}

							boolean isEleWithinScreenDimension = validateElementWithinScreenDimension(appiumApplication,
									element);

							if (!isEleWithinScreenDimension) {
								elementIsVisible = false;
							}

							if (elementIsVisible) {
								return true;
							}
						}

						if (!elementIsVisible) {

							Map<String, Object> statusVal = comparePageSource(action, pageSourceMapValue, count, appiumApplication);
							if (statusVal.get("status").equals(true)) {
								swipeElementScreenTillElementVisible(action, appiumApplication);
							} else {
								log.info("futher have nothing to scroll ");
								return false;
							}
						}

					} catch (Exception e) {
						Map<String, Object> statusVal = comparePageSource(action, pageSourceMapValue, count, appiumApplication);
						if (statusVal.get("status").equals(true)) {
							swipeElementScreenTillElementVisible(action, appiumApplication);
						} else {
							log.info("futher have nothing to scroll ");
							return false;
						}
					}

				}
			} catch (JSONException e) {
				return false;
			}
		}
		return false;
	}

	private Map<String, Object> comparePageSource(ExecutorAction action, Map<String, Object> mapVal, int count,
			AppiumApplication appiumApplication) {

		boolean found = false;
		String currentPage = appiumApplication.getDriver().getPageSource();

		if (count == 1) {
			mapVal.put("previousPage", currentPage);
			found = true;
		} else {

			if (mapVal.containsKey("previousPage")) {
				String prevPage = (String) mapVal.get("previousPage");
				if (!prevPage.equals(currentPage)) {
					found = true;
				}
			}
		}

		mapVal.put("previousPage", currentPage);
		mapVal.put("status", found);
		return mapVal;

	}

	private void swipeElementScreenTillElementVisible(ExecutorAction action, AppiumApplication appiumApplication) {

		int dataValue = Integer.parseInt(action.getData());

		if (dataValue < 0 || dataValue > 100) {
			log.info("Invalid dataValue! It should be between 0 and 100.");
			return;
		}
		double percentage = dataValue / 100.0;

		Dimension screenSize = appiumApplication.getDriver().manage().window().getSize();
		int screenWidth = screenSize.width;
		int screenHeight = screenSize.height;

		int startX = screenWidth / 2;
		int startY = screenHeight / 2;
		int endX = startX;
		int endY = startY;
		
		switch (action.getDirection().toString().toLowerCase()) {
	
		case "up":
			endY = startY - (int) (screenHeight * percentage);
			break;

		case "down":
			endY = startY + (int) (screenHeight * percentage);
			break;


//		case "up":
//			endY = screenHeight - (int) (screenHeight * percentage);
//			break;
//
//		case "down":
//			endY = (int) (screenHeight * percentage);
//			break;
//
//		case "right":
//			startX = (int) (screenWidth * 0.1);
//			endX = (int) (screenWidth * percentage);
//			break;
//
//		case "left":
//			startX = screenWidth - (int) (screenWidth * 0.1);
//			endX = (screenWidth - (int) (screenWidth * percentage));
//			break;

		default:
			log.info("Invalid direction! Use 'up' or 'down'.");
			return;
		}

		new TestBotPointerActionUtil().performVerticalPointerAction(appiumApplication.getDriver(), startX, endX, startY,
				endY);

	}

	public boolean swipeScreenTillElementIsInVisible(ExecutorAction action, AppiumApplication appiumApplication) {

		try {
			Thread.sleep(2000);
		} catch (InterruptedException e) {

		}

		int count = 0;

		Map<String, Object> pageSourceMapValue = new HashMap<>();
		
		while (true && count < 200) {
			count++;

			try {
				Thread.sleep(500);
			} catch (InterruptedException e) {
			}

			WebElement element = null;

			try {
				if (action.getElement().getLabel() != null
						&& action.getElement().getLabel().equalsIgnoreCase("Generic Element")
						&& action.getElement().getTag() != null
						&& action.getElement().getTag().equalsIgnoreCase("Generic Element")) {

					element = getExactEleFromList(action, action.getElementCondition(), action.getTextData(),
							appiumApplication);

					if (element != null) {

						boolean elementIsVisible = false;

						String eleVisibleAttribute = null;
						try {
							if (appiumApplication.getDriver() instanceof IOSDriver) {
								eleVisibleAttribute = element.getAttribute("visible");
							}
						} catch (Exception e) {
							log.debug("Attribute not found for element.");
						}

						if (!StringUtils.isBlank(eleVisibleAttribute) && Boolean.parseBoolean(eleVisibleAttribute)) {
							elementIsVisible = true;

						} else if (element.isDisplayed()) {
							elementIsVisible = true;
						}

						boolean isEleWithinScreenDimension = validateElementWithinScreenDimension(appiumApplication,
								element);

						if (!isEleWithinScreenDimension) {
							elementIsVisible = false;
						}

						if (elementIsVisible) {
							Map<String, Object> statusVal = comparePageSource(action, pageSourceMapValue, count, appiumApplication);
							if (statusVal.get("status").equals(true)) {
								swipeElementScreenTillElementVisible(action, appiumApplication);
							} else {
								log.info("futher have nothing to scroll ");
								return false;
							}
						} else {
							return true;
						}

					} else {
						return true;
					}

				} else {

					try {

						Optional<WebElement> ele = FindElementByLocatorsImpl.getInstance()
								.findElement(appiumApplication, action.getElement().getLocators());

						if (ele.isPresent())
							element = ele.get();

						if (element != null) {

							boolean elementIsVisible = false;

							String eleVisibleAttribute = null;
							try {
								if (appiumApplication.getDriver() instanceof IOSDriver) {
									eleVisibleAttribute = element.getAttribute("visible");
								}
							} catch (Exception e) {
								log.debug("Attribute not found for element.");
							}

							if (!StringUtils.isBlank(eleVisibleAttribute)
									&& Boolean.parseBoolean(eleVisibleAttribute)) {
								elementIsVisible = true;

							} else if (element.isDisplayed()) {
								elementIsVisible = true;
							}

							boolean isEleWithinScreenDimension = validateElementWithinScreenDimension(appiumApplication,
									element);

							if (!isEleWithinScreenDimension) {
								elementIsVisible = false;
							}

							if (elementIsVisible) {

								Map<String, Object> statusVal = comparePageSource(action, pageSourceMapValue, count,
										appiumApplication);
								if (statusVal.get("status").equals(true)) {
									swipeElementScreenTillElementVisible(action, appiumApplication);
								} else {
									log.info("futher have nothing to scroll ");
									return false;
								}
							} else {
								return true;
							}
						} else {
							return true;
						}

					} catch (Exception e) {
						log.error("Error occured while processing for swipe action. " + e.getMessage());
						return false;
					}

				}
			} catch (JSONException e) {
				log.error("Error occured while processing for swipe action. " + e.getMessage());
				return false;
			}
		}

		return false;

	}

	private boolean validateElementWithinScreenDimension(AppiumApplication appiumApplication, WebElement element) {

		Dimension dimension = ((AppiumDriver) appiumApplication.getDriver()).manage().window().getSize();
		log.info("Screen full dimension (x,y) ------> " + dimension);
		log.info("Element rect (x,y) ----> (" + element.getRect().getX() + "," + element.getRect().getY() + ")");

		if (element.getRect().getX() < 0 || element.getRect().getY() < 0 || element.getRect().getX() > dimension.width
				|| element.getRect().getY() > dimension.height) {
			return false;
		}

		return true;
	}

}
