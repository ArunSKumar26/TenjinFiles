package com.yethi.tenjin.appium.sdk.adapter.provider;

import java.util.List;

import org.openqa.selenium.remote.RemoteWebDriver;

import com.yethi.tenjin.Locator;
import com.yethi.tenjin.appium.sdk.adapter.learner.MobileElementObject;

/**
 * This interface is to define the locators for elements for possible locating factors like exa. Id, Name, Xpath.
 */
public interface LocatorProvider {

	public List<Locator> getLocators(MobileElementObject element,RemoteWebDriver driver);
	
}
