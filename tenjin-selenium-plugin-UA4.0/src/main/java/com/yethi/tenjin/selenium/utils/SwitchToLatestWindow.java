package com.yethi.tenjin.selenium.utils;

import java.util.EmptyStackException;
import java.util.Iterator;
import java.util.Set;
import java.util.Stack;

import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchWindowException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import lombok.extern.slf4j.Slf4j;

/**
 * SwitchToLatestWindow object handles the switching to browser latest windows
 * and has the windows stack.
 * 
 * @author Virupaksha.VT
 * 
 */
@Slf4j
public class SwitchToLatestWindow {

	private Stack<String> windowsStack = new Stack<>();

	private SwitchToLatestWindow() {
	}

	private static class SwitchToLatestWindowHelper {

		private static final SwitchToLatestWindow INSTANCE = new SwitchToLatestWindow();
	}

	/**
	 * This method will switch to latest window of browser.
	 * 
	 * @param WebDriver
	 **/
	public static void process(WebDriver driver) {

		SwitchToLatestWindowHelper.INSTANCE.switchToWindow(driver);

	}

	private void switchToWindow(WebDriver driver) {

		String currentWindow = null;

		try {

			Set<String> windows = driver.getWindowHandles();

			if (windows.size() < SwitchToLatestWindowHelper.INSTANCE.windowsStack.size()) {
				this.switchToParentWindow(driver);
			}

			for (String str : windows) {

				if (!SwitchToLatestWindowHelper.INSTANCE.windowsStack.contains(str)) {

					SwitchToLatestWindowHelper.INSTANCE.windowsStack.add(str);

					if (windows.size() > 1) {

						driver.switchTo().window(str);

						try {
							Thread.sleep(1000);
						} catch (Exception e) {
							log.error(e.getMessage());
							Thread.currentThread().interrupt();
						}

						driver.manage().window().maximize();
					}
				}
			}

		} catch (Exception e) {

			boolean flag = true;

			while (flag && !windowsStack.isEmpty()) {

				try {

					currentWindow = windowsStack.pop();

					driver.switchTo().window(currentWindow);

					windowsStack.add(currentWindow);

					Thread.sleep(1000);

					driver.manage().window().maximize();
					flag = false;
				} catch (Exception e1) {
					flag = false;
					log.debug("Switching to latest window...");
				}
			}
		}
	}

	private void switchToParentWindow(WebDriver driver) {

		SwitchToLatestWindowHelper.INSTANCE.windowsStack.pop();
		String topMostWindow = SwitchToLatestWindowHelper.INSTANCE.windowsStack.peek();
		driver.switchTo().window(topMostWindow);

		try {
			Thread.sleep(1000);
		} catch (InterruptedException e) {
			log.warn(e.getMessage());
			Thread.currentThread().interrupt();
		}

		driver.manage().window().maximize();

	}

	/**
	 * This method will close the latest opened window
	 *
	 * @param WebDriver
	 **/
	public static void closeLatestWindow(WebDriver driver) {

		if (!SwitchToLatestWindowHelper.INSTANCE.windowsStack.isEmpty())
			driver.switchTo().window(SwitchToLatestWindowHelper.INSTANCE.windowsStack.pop()).close();

		if (!SwitchToLatestWindowHelper.INSTANCE.windowsStack.isEmpty()) {

			String topMostWindow = SwitchToLatestWindowHelper.INSTANCE.windowsStack.peek();
			driver.switchTo().window(topMostWindow);

			try {
				Thread.sleep(1000);
			} catch (InterruptedException e) {
				log.warn(e.getMessage());
				Thread.currentThread().interrupt();
			}

			driver.manage().window().maximize();
		}
	}

	/**
	 * This method will closes the all opened windows
	 *
	 * @param WebDriver
	 **/
	public static void closeAllWindows(WebDriver driver) {
		String window = null;

		while (SwitchToLatestWindowHelper.INSTANCE.windowsStack.size() > 1) {
			try {
				window = SwitchToLatestWindowHelper.INSTANCE.windowsStack.pop();
				driver.switchTo().window(window);
				driver.close();
			} catch (NoSuchWindowException e) {
				log.debug(e.getMessage());
			}
		}

		try {
			window = SwitchToLatestWindowHelper.INSTANCE.windowsStack.peek();
			driver.switchTo().window(window);
		} catch (EmptyStackException e) {
		}
	}

	/**
	 * This method clears the trace of windows from the stack
	 *
	 **/
	public static void clearWindowStack() {

		if (!SwitchToLatestWindowHelper.INSTANCE.windowsStack.isEmpty()) {
			SwitchToLatestWindowHelper.INSTANCE.windowsStack.clear();
		}

	}

	/**
	 * This method is used to switch window alternative windows when latest window
	 * closed or failed to identify element on screen.
	 *
	 * @param WebDriver
	 * @param String    (Exp: XPath of target screen element)
	 *
	 **/
	public static WebElement switchToAlternateWindowToFindElement(WebDriver driver, String xpath) {

		WebElement ele = null;
		Iterator<String> it = SwitchToLatestWindowHelper.INSTANCE.windowsStack.iterator();

		while (it.hasNext()) {
			try {

				driver.switchTo().window(it.next());

				try {
					Thread.sleep(1000);
				} catch (InterruptedException e) {
					log.warn(e.getMessage());
				}

				ele = driver.findElement(By.xpath(xpath));
				driver.manage().window().maximize();
				break;

			} catch (Exception e) {
			}
		}

		return ele;
	}

	/* Added by Vishnu for for TE-2550 to swicth target index window starts */
	public static void switchToTargetIndexWindow(WebDriver driver, String targetWindow) {
		try {
			int targetWindowIndex = Integer.parseInt(targetWindow) - 1;

			if (targetWindowIndex < 0 || targetWindowIndex >= SwitchToLatestWindowHelper.INSTANCE.windowsStack.size()) {
				log.error("Invalid index of target window to switch.");
				return;
			}

			for (int i = 0; i < SwitchToLatestWindowHelper.INSTANCE.windowsStack.size(); i++) {
				if (targetWindowIndex == i) {
					driver.switchTo().window(SwitchToLatestWindowHelper.INSTANCE.windowsStack.get(i));
					log.info("ScreenTitle {}", driver.getTitle());
					driver.manage().window().maximize();
					break;
				}
			}
		} catch (NumberFormatException e) {
			log.error("Error occured while switching to target window-------->" + e.getMessage());
		}
	}
	/* Added by Vishnu for for TE-2550 to switch target index window ends */

}
