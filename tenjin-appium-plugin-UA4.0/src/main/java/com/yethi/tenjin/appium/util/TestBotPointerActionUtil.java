package com.yethi.tenjin.appium.util;

import java.time.Duration;
import java.util.Arrays;
import java.util.Collections;

import org.openqa.selenium.interactions.Pause;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.remote.RemoteWebDriver;

public class TestBotPointerActionUtil {

	/* Handled for iOS device screen scroll starts */
	public void performVerticalPointerAction(RemoteWebDriver driver, int x1, int x2, int y1, int y2) {

//		PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
//		Sequence sequence = new Sequence(finger, 1);
//		sequence.addAction(finger.createPointerMove(Duration.ofMillis(0), PointerInput.Origin.viewport(), x1, y1));
//		sequence.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
//		//sequence.addAction(new Pause(finger, Duration.ofMillis(60)));
//		sequence.addAction(finger.createPointerMove(Duration.ofMillis(2000), PointerInput.Origin.viewport(), x2, y2));
//		sequence.addAction(new Pause(finger, Duration.ofMillis(1000)));
////		sequence.addAction(finger.createPointerUp(PointerInput.MouseButton.MIDDLE.asArg()));
//
//		driver.perform(Collections.singletonList(sequence));
//		
//		PointerInput finger1 = new PointerInput(PointerInput.Kind.TOUCH, "finger");
//		Sequence sequence1 = new Sequence(finger1, 1);
//
//		sequence1.addAction(finger.createPointerMove(Duration.ofMillis(0), PointerInput.Origin.viewport(), 2, 2));
//		sequence1.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
////		sequence1.addAction(new Pause(finger, Duration.ofMillis(60)));
//		sequence1.addAction(finger.createPointerMove(Duration.ofMillis(0), PointerInput.Origin.viewport(), 5, 5));
//		sequence.addAction(new Pause(finger1, Duration.ofMillis(0)));
//		sequence1.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
//
//		driver.perform(Collections.singletonList(sequence1));
		
		PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
		Sequence sequence = new Sequence(finger, 1);
 
		sequence.addAction(finger.createPointerMove(Duration.ofMillis(0),
		        PointerInput.Origin.viewport(), x1, y1));
 
		sequence.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
 
		sequence.addAction(finger.createPointerMove(Duration.ofMillis(2000),
		        PointerInput.Origin.viewport(), x2, y2));
 
		sequence.addAction(new Pause(finger, Duration.ofMillis(300)));
 
		sequence.addAction(finger.createPointerMove(Duration.ofMillis(100),
		        PointerInput.Origin.viewport(), x2, y2));
		sequence.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
		
		driver.perform(Collections.singletonList(sequence));
		
	}
	/* Handled for iOS device screen scroll ends*/
	
//	public void performVerticalSwipeTillElementVisibleAction(RemoteWebDriver driver, int x1, int x2, int y1, int y2) {
//
//		PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
//		Sequence sequence = new Sequence(finger, 1);
//		sequence.addAction(finger.createPointerMove(Duration.ofMillis(0), PointerInput.Origin.viewport(), x1, y1));
//		sequence.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
//		//sequence.addAction(new Pause(finger, Duration.ofMillis(60)));
//		sequence.addAction(finger.createPointerMove(Duration.ofMillis(2000), PointerInput.Origin.viewport(), x2, y2));
//		sequence.addAction(new Pause(finger, Duration.ofMillis(1000)));
//		sequence.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
//
//		driver.perform(Collections.singletonList(sequence));
//
//	}

	public void performHorizontalPointerAction(RemoteWebDriver driver, int x1, int x2, int y1, int y2) {

		PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");

		Sequence sequence = new Sequence(finger, 1);

		sequence.addAction(finger.createPointerMove(Duration.ofMillis(0), PointerInput.Origin.viewport(), x1, y1));
		sequence.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
//		sequence.addAction(new Pause(finger, Duration.ofMillis(60)));
		sequence.addAction(finger.createPointerMove(Duration.ofMillis(1000), PointerInput.Origin.viewport(), x2, y2));
		sequence.addAction(new Pause(finger, Duration.ofMillis(1000)));
		sequence.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

		driver.perform(Collections.singletonList(sequence));

	}

	public void performPointerAction(RemoteWebDriver driver, int x1, int x2, int y1, int y2) {

		PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");

		Sequence sequence = new Sequence(finger, 1);

		sequence.addAction(finger.createPointerMove(Duration.ofMillis(0), PointerInput.Origin.viewport(), x1, y1));
		sequence.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
//		sequence.addAction(new Pause(finger, Duration.ofMillis(60)));
		sequence.addAction(finger.createPointerMove(Duration.ofMillis(1000), PointerInput.Origin.viewport(), x2, y2));
		sequence.addAction(new Pause(finger, Duration.ofMillis(1000)));
		sequence.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

		driver.perform(Collections.singletonList(sequence));

	}

	public void performDoubleTap(RemoteWebDriver driver, int x, int y) {
		
		PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
		Sequence doubleTap = new Sequence(finger, 1);

		// First tap
		doubleTap.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, y));
		doubleTap.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
		doubleTap.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

		doubleTap.addAction(new org.openqa.selenium.interactions.Pause(finger, Duration.ofMillis(100)));

		// Second tap
		doubleTap.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
		doubleTap.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

		driver.perform(Arrays.asList(doubleTap));
	}
}
