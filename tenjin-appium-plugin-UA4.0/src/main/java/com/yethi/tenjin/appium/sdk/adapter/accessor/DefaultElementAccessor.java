package com.yethi.tenjin.appium.sdk.adapter.accessor;

import java.util.Collections;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.WebElement;

import com.yethi.tenjin.appium.sdk.adapter.learner.MobileElementObject;
import com.yethi.tenjin.appium.util.TestBotPointerActionUtil;
import com.yethi.tenjin.executor.ExecutorAction;

import io.appium.java_client.android.AndroidDriver;
import lombok.extern.slf4j.Slf4j;

/**
 * This class provides default implementations for performing native operations
 * such as click, input, output, etc.
 * 
 * @author yethi
 *
 */

@Slf4j
public class DefaultElementAccessor extends MobileElementAccessor {

	@Override
	public void click(ExecutorAction elementAction, WebElement element) {

		element.click();

	}

	@Override
	public void doubleClick(ExecutorAction elementAction, WebElement element) {

		int x = element.getLocation().getX() + (element.getSize().width / 2);
		int y = element.getLocation().getY() + (element.getSize().height / 2);

		new TestBotPointerActionUtil().performDoubleTap(getDriver(), x, y);

	}

	@Override
	public void input(ExecutorAction elementAction, WebElement element, String data) {

		element.sendKeys(data);

	}

	@Override
	public String getValue(ExecutorAction elementAction, String elementType, WebElement element) {

		String value = null;
		try {
			value = element.getText();

			if (StringUtils.isBlank(value) && this.getDriver() instanceof AndroidDriver) {
				value = element.getAttribute("content-desc");
			}

		} catch (Exception e) {
			log.debug("Couldn't get the text from element.");
		}

		try {
			if (StringUtils.isBlank(value)) {
				value = element.getAttribute("value");
			}
		} catch (Exception e) {
			log.debug("Couldn't get the text from element.");
		}

		return StringUtils.trim(value);

	}

	@Override
	public List<String> getAllowedValues(MobileElementObject eleObj, WebElement element) {

		return Collections.emptyList();

	}

	@Override
	public boolean elementIsEnabled(WebElement element) {

		return element.isEnabled();

	}

	@Override
	public boolean elementIsNotEnabled(WebElement element) {

		return element.isEnabled();

	}

}
