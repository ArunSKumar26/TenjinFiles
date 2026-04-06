package com.yethi.tenjin.appium.sdk.adapter.accessor;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.interactions.Pause;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.PointerInput.Origin;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.remote.RemoteWebDriver;

import com.yethi.tenjin.Action;
import com.yethi.tenjin.appium.sdk.adapter.Application;
import com.yethi.tenjin.appium.util.TestBotElementActionUtil;
import com.yethi.tenjin.appium.util.TestBotPointerActionUtil;
import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.sdk.exceptions.ExecutorException;

import io.appium.java_client.AppiumDriver;
import lombok.Getter;
import lombok.Setter;

/**
 * @author Virupaksha.VT
 *
 */

public abstract class MobileElementAccessor implements ElementAccessor {

	@Setter
	@Getter
	private RemoteWebDriver driver;

	@Override
	public void swipe(ExecutorAction elementAction, WebElement targetElement) {

		TestBotPointerActionUtil pointerActionUtil = new TestBotPointerActionUtil();

		Dimension dimension = ((AppiumDriver) this.driver).manage().window().getSize();

		int height = dimension.getHeight();
		int width = dimension.getWidth();

		int eleXCenter = targetElement.getLocation().getX() + (targetElement.getSize().getWidth() / 2);
		int eleYCenter = targetElement.getLocation().getY() + (targetElement.getSize().getHeight() / 2);

		int dataValue = 0;

		if (!elementAction.getAction().equals(Action.SWIPE_ELEMENT_TO_CENTER))
			dataValue = Integer.parseInt(elementAction.getData());

		switch (elementAction.getAction()) {

		case SWIPE_ELEMENT_LEFT:

			pointerActionUtil.performHorizontalPointerAction(this.driver, eleXCenter,
					(eleXCenter - ((width / 100) * dataValue)), eleYCenter, eleYCenter);
			break;

		case SWIPE_ELEMENT_RIGHT:

			pointerActionUtil.performHorizontalPointerAction(this.driver, eleXCenter,
					(eleXCenter + ((width / 100) * dataValue)), eleYCenter, eleYCenter);

			break;

		case SWIPE_ELEMENT_DOWN:

			pointerActionUtil.performVerticalPointerAction(this.driver, eleXCenter, eleXCenter, eleYCenter,
					eleYCenter + ((height / 100) * dataValue));

			break;

		case SWIPE_ELEMENT_UP:

			pointerActionUtil.performVerticalPointerAction(this.driver, eleXCenter, eleXCenter, eleYCenter,
					eleYCenter - (height / 100) * dataValue);

			break;

		case SWIPE_ELEMENT_TO_CENTER:
			this.swipeElementToCenter(targetElement, elementAction.getData());
			break;

		default:
			throw new ExecutorException("Unknown action type.");
		}

	}

	@Override
	public boolean swipeTillTextVisible(ExecutorAction elementAction, WebElement targetElement) {

		switch (elementAction.getAction()) {

		case SWIPE_UP_TEXT_VISIBLE:

			return this.swipeUpTillElementVisible(targetElement, elementAction.getData());

		case SWIPE_DOWN_TEXT_VISIBLE:

			return this.swipeDownTillElementVisible(targetElement, elementAction.getData());

		case SWIPE_LEFT_TEXT_VISIBLE:

			return this.swipeLeftTillElementVisible(targetElement, elementAction.getData());

		case SWIPE_RIGHT_TEXT_VISIBLE:

			return this.swipeRightTillElementVisible(targetElement, elementAction.getData());

		default:
			throw new ExecutorException("Unknown action type.");

		}
	}

	private boolean swipeUpTillElementVisible(WebElement parentElement, String text) {

		boolean isElementFound = false;

		int count = 46;

		while (!isElementFound && count > 0 && !Application.abortRun.get()) {
			count--;

			try {
				WebElement element = this.driver.findElement(
						By.xpath("//*[@text='" + text + "'] | //*[@name='" + text + "'] | //*[@label='" + text + "']"));
				if(element.isDisplayed()) {
					return true;
				}
			} catch (NoSuchElementException e) {

			}
			
			int startX = parentElement.getLocation().getX() + parentElement.getSize().getWidth() / 2;
			int startY = parentElement.getLocation().getY() + parentElement.getSize().getHeight() / 2;
			int endY = parentElement.getLocation().getY();
			
			new TestBotPointerActionUtil().performVerticalPointerAction(this.driver, startX, startX, startY, endY);

		}

		return isElementFound;
	}

	private boolean swipeDownTillElementVisible(WebElement parentElement, String text) {

		boolean isElementFound = false;
		int count = 46;

		while (!isElementFound && count > 0 && !Application.abortRun.get()) {
			count--;

			try {
				WebElement element = this.driver.findElement(
						By.xpath("//*[@text='" + text + "'] | //*[@name='" + text + "'] | //*[@label='" + text + "']"));
				if(element.isDisplayed()) {
					return true;
				}
			} catch (NoSuchElementException e) {

			}
			
			int startX = parentElement.getLocation().getX() + parentElement.getSize().getWidth() / 2;
			int startY = parentElement.getLocation().getY() + parentElement.getSize().getHeight() / 2;
			int endY = parentElement.getLocation().getY() + parentElement.getSize().getHeight();
			
			new TestBotPointerActionUtil().performVerticalPointerAction(this.driver, startX, startX, startY, endY);

		}

		return isElementFound;
	}

	private boolean swipeLeftTillElementVisible(WebElement parentElement, String text) {

		boolean isElementFound = false;
		int count = 46;

		while (!isElementFound && count > 0 && !Application.abortRun.get()) {
			count--;

			try {

				WebElement element = this.driver.findElement(
						By.xpath("//*[@text='" + text + "'] | //*[@name='" + text + "'] | //*[@label='" + text + "']"));
				if(element.isDisplayed()) {
					return true;
				}

			} catch (NoSuchElementException e) {
				
			}

			int startX = parentElement.getLocation().getX() + parentElement.getSize().getWidth() - 15;
			int endX = parentElement.getLocation().getX() + 15;
			int startY = parentElement.getLocation().getY() + (parentElement.getSize().getHeight() / 2);
			
			new TestBotPointerActionUtil().performHorizontalPointerAction(this.driver, startX, endX, startY,
					startY);
			
		}

		return isElementFound;
	}

	private boolean swipeRightTillElementVisible(WebElement parentElement, String text) {

		boolean isElementFound = false;
		int count = 46;

		while (!isElementFound && count > 0 && !Application.abortRun.get()) {
			count--;

			try {
				WebElement element = this.driver.findElement(
						By.xpath("//*[@text='" + text + "'] | //*[@name='" + text + "'] | //*[@label='" + text + "']"));
				if(element.isDisplayed()) {
					return true;
				}
			} catch (NoSuchElementException e) {
				
			}
			
			int startX = parentElement.getLocation().getX() + 15;
			int endX = parentElement.getLocation().getX() + (int) (parentElement.getSize().getWidth()) - 15;
			int startY = parentElement.getLocation().getY() + parentElement.getSize().getHeight() / 2;
			
			new TestBotPointerActionUtil().performHorizontalPointerAction(this.driver, startX, endX, startY,
					startY);
			
		}

		return isElementFound;
	}

	@Override
	public void scroll(ExecutorAction elementAction) {

		int widthvarience = 0;
		int heightvarience = 0;

		TestBotPointerActionUtil pointerActionUtil = new TestBotPointerActionUtil();

		Dimension dimen = ((AppiumDriver) getDriver()).manage().window().getSize();
		int height = dimen.getHeight();
		int width = dimen.getWidth();

		int dataValue = Integer.parseInt(elementAction.getData());

		int varience = (elementAction.getVariance() == null || elementAction.getVariance().isEmpty()) ? 0
				: Integer.valueOf(elementAction.getVariance());

		int varienHeight = height / 100;
		heightvarience = varience * varienHeight;

		int varienWidth = width / 100;
		widthvarience = varience * varienWidth;

		int heightBy2 = dimen.getHeight() / 2;
		int widthBy2 = dimen.getWidth() / 2;

		switch (elementAction.getAction()) {

		case SCROLL_UP:
			pointerActionUtil.performVerticalPointerAction(this.driver, widthBy2, widthBy2,
					(height - 15 - heightvarience), (height - ((height / 100) * dataValue)) + 15);
			break;

		case SCROLL_DOWN:
			pointerActionUtil.performVerticalPointerAction(this.driver, widthBy2, widthBy2, (15 + heightvarience),
					((height / 100) * dataValue) - 15);
			break;

		case SCROLL_LEFT:
			pointerActionUtil.performHorizontalPointerAction(this.driver, (width - 15 - widthvarience),
					(width - ((width / 100) * dataValue) + 15), heightBy2, heightBy2);
			break;

		case SCROLL_RIGHT:
			pointerActionUtil.performHorizontalPointerAction(this.driver, (15 + widthvarience),
					(width - ((width / 100) * dataValue) - 15), heightBy2, heightBy2);

			break;

		default:
			throw new ExecutorException("Unknown action type.");
		}

	}

	@Override
	public void sendKeys(String data) {

		String[] args = data.split("\\+");
		Actions action = buildActions(getKey(args));
		action.build().perform();

	}

	@Override
	public void tap(ExecutorAction elementAction) {

		String[] data = elementAction.getData().split(",");

		int x = Integer.parseInt(data[0].trim());
		int y = Integer.parseInt(data[1].trim());

		PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");

		Sequence tap = new Sequence(finger, 1);
		tap.addAction(finger.createPointerMove(Duration.ofMillis(0), PointerInput.Origin.viewport(), x, y));
		tap.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
		tap.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

		driver.perform(Arrays.asList(tap));

	}

	@Override
	public void elementLongPress(ExecutorAction elementAction, WebElement element) {

		int x = element.getLocation().getX() + element.getSize().getWidth() / 2;
		int y = element.getLocation().getY() + element.getSize().getHeight() / 2;
		int pressDuration = Integer.parseInt(elementAction.getData());

		longPressOnCoordinates(x, y, pressDuration);

	}

	public void longPressOnCoordinates(int x, int y, int pressDuration) {

		PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");

		Sequence longPressSequence = new Sequence(finger, 1)
				.addAction(finger.createPointerMove(Duration.ofMillis(0), Origin.viewport(), x, y))
				.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
				.addAction(finger.createPointerMove(Duration.ofMillis(pressDuration), Origin.viewport(), x, y))
				.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

		driver.perform(Arrays.asList(longPressSequence));

	}

	public void swipeElementToCenter(WebElement element, String axis) {

		Dimension size = getDriver().manage().window().getSize();
		int screenWidth = size.width;
		int screenHeight = size.height;

		int elementCenterX = element.getLocation().getX() + (element.getSize().getWidth() / 2);
		int elementCenterY = element.getLocation().getY() + (element.getSize().getHeight() / 2);

		int screenCenterX = screenWidth / 2;
		int screenCenterY = screenHeight / 2;

		int offsetX = screenCenterX - elementCenterX;
		int offsetY = screenCenterY - elementCenterY;

		int endX = elementCenterX + offsetX;
		int endY = elementCenterY + offsetY;

		if (axis != null) {
			if (axis.equalsIgnoreCase("x"))
				endY = elementCenterY;
			else if (axis.equalsIgnoreCase("y"))
				endX = elementCenterX;
		}

		if (!(elementCenterX == endX && elementCenterY == endY))
			new TestBotPointerActionUtil().performVerticalPointerAction(this.driver, elementCenterX, endX,
					elementCenterY, endY);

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

//	private void performVerticalAction(int x1, int x2, int y1, int y2) {
//
//		PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
//		Sequence sequence = new Sequence(finger, 1);
//		sequence.addAction(finger.createPointerMove(Duration.ofMillis(0), PointerInput.Origin.viewport(), x1, y1));
//		sequence.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
//		sequence.addAction(new Pause(finger, Duration.ofMillis(600)));
//		sequence.addAction(finger.createPointerMove(Duration.ofMillis(600), PointerInput.Origin.viewport(), x2, y2));
//		sequence.addAction(new Pause(finger, Duration.ofMillis(1000)));
////	sequence.addAction(finger.createPointerUp(PointerInput.MouseButton.MIDDLE.asArg()));
//
//		this.driver.perform(Collections.singletonList(sequence));
//
//		Sequence sequence1 = new Sequence(finger, 1);
//
//		sequence1.addAction(finger.createPointerMove(Duration.ofMillis(0), PointerInput.Origin.viewport(), -1, -1));
//		sequence1.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
//		sequence1.addAction(new Pause(finger, Duration.ofMillis(60)));
//		sequence1.addAction(finger.createPointerMove(Duration.ofMillis(20), PointerInput.Origin.viewport(), -1, -1));
//		sequence.addAction(new Pause(finger, Duration.ofMillis(1000)));
//		sequence1.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
//
//		this.driver.perform(Collections.singletonList(sequence1));
//
//	}
//
//	private void performHorizontalAction(int x1, int x2, int y1, int y2) {
//
//		PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
//
//		Sequence sequence = new Sequence(finger, 1);
//
//		sequence.addAction(finger.createPointerMove(Duration.ofMillis(0), PointerInput.Origin.viewport(), x1, y1));
//		sequence.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
//		sequence.addAction(new Pause(finger, Duration.ofMillis(600)));
//		sequence.addAction(finger.createPointerMove(Duration.ofMillis(600), PointerInput.Origin.viewport(), x2, y2));
//		sequence.addAction(new Pause(finger, Duration.ofMillis(1000)));
//		sequence.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
//
//		this.driver.perform(Collections.singletonList(sequence));
//
//	}

}
