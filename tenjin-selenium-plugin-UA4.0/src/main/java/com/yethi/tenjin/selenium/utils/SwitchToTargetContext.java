package com.yethi.tenjin.selenium.utils;

import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.NoSuchFrameException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.yethi.tenjin.sdk.exceptions.ExecutorException;
import com.yethi.tenjin.sdk.providers.impl.DefaultElementProvider;

import lombok.extern.slf4j.Slf4j;

/**
 * @author Virupaksha.VT
 * 
 */
@Slf4j
public class SwitchToTargetContext {

	public void switchToContext(WebDriver driver, String pagePath) {

		SwitchToLatestWindow.process(driver);

		if (!StringUtils.isEmpty(pagePath)) {
			this.swtichToFrame(pagePath, driver);
		}

	}

	private void swtichToFrame(String pagePath, WebDriver driver) {

		try {

			driver.switchTo().defaultContent();
			
			if(pagePath.trim().equalsIgnoreCase("DEFAULT")) {
				return;
			}
			
			String[] frames = StringUtils.trim(pagePath).split("\\|");

			for (String frame : frames) {
				
				WebElement ele = null;
				try {
					if(pagePath.contains(">")) {
						ele = new DefaultElementProvider().locateElementByPath(driver, pagePath, null);
					} else {
						ele = driver.findElement(By.xpath(frame));
					}
				} catch (NoSuchElementException e) {
					ele = SwitchToLatestWindow.switchToAlternateWindowToFindElement(driver, frame);
				}

				driver.switchTo().frame(ele);
				log.info("Switched to frame -> {}",frame);

			}

		} catch (NoSuchFrameException e) {
			throw new ExecutorException("Not able to switch to frame.");
		}
	}

}
