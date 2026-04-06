package com.yethi.tenjin.appium.sdk.adapter.provider;

import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.remote.RemoteWebElement;

import com.yethi.tenjin.appium.sdk.adapter.learner.MobileElementObject;

/**
 * This interface is to provide the label for element.
 */

public interface LabelProvider {

	public String getLabel(RemoteWebDriver driver, RemoteWebElement element, MobileElementObject eleObject);

	public boolean isMandatory(RemoteWebDriver driver, RemoteWebElement element, MobileElementObject eleObject);
}
