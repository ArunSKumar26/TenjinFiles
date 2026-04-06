package com.yethi.tenjin.agent.learner;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.yethi.tenjin.sdk.tasks.models.Screen;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class WebWindowSwitcher {

	public static Screen switchToLatestFrame(WebDriver driver) {

		Screen screen = new Screen();

		int size = 0;

		driver.switchTo().defaultContent();

		for (int j = 0; j < 3; j++) {

			try {

				size = driver.findElements(By.tagName("iframe")).size();

			} catch (Exception e) {

			}

			for (int i = 0; i < size; i++) {

				WebElement frameele = null;

				try {

					frameele = driver.findElements(By.tagName("iframe")).get(i);

				} catch (Exception e) {

					log.error("");

				}
				if (frameele != null && frameele.isDisplayed()) {

					try {

						screen.setIdentifier(frameele.getAttribute("id").toString());

						screen.setTitle(frameele.getAttribute("title").toString());

						screen.setUri(frameele.getAttribute("src"));

						screen.setPath(".//iframe[@id='" + screen.getIdentifier() + "']");

						driver.switchTo().frame(i);

					} catch (Exception e) {

						log.error("");

					}
				}
			}
		}

		return screen;
	}

	private static String currentWindow = null;

	public static String switchDriverToLatestWindow(WebDriver driver) {

		String lastWindow = null;

		for (String window : driver.getWindowHandles()) {

			lastWindow = window;
		}

		if (lastWindow != null) {

			if (!(currentWindow != null && currentWindow.equals(lastWindow))) {

				currentWindow = lastWindow;

				driver.switchTo().window(lastWindow);

				try {

					Thread.sleep(1000);

					driver.manage().window().maximize();

				} catch (Exception e) {

				}
			}
		}

		return currentWindow;
	}

}
