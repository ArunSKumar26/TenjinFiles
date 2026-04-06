package com.yethi.tenjin.appium.sdk.adapter.provider.impl;

import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.remote.RemoteWebDriver;

import com.yethi.tenjin.Locator;
import com.yethi.tenjin.LocatorType;
import com.yethi.tenjin.appium.sdk.adapter.learner.MobileElementObject;
import com.yethi.tenjin.appium.sdk.adapter.provider.LocatorProvider;

/**
 * This class is to provide the possible locator types like exa. RESOURCEID, XPATH.
 * */

public class DefaultLocatorProvider implements LocatorProvider {

	public List<Locator> getLocators(MobileElementObject element, RemoteWebDriver driver) {

		List<Locator> locators = new ArrayList<>(2);

		if (element.getAccessibilityId() != null)
			locators.add(new Locator(LocatorType.ACCESSIBILITYID, element.getAccessibilityId(), false));

		if (element.getResourceId() != null)
			locators.add(new Locator(LocatorType.RESOURCEID, element.getResourceId(), false));

		if (element.getAbsoluteXpath() != null)
			locators.add(new Locator(LocatorType.XPATH, element.getAbsoluteXpath(), false));

		return locators;
	}

}
