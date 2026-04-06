package com.yethi.tenjin.appium.sdk.adapter.session;

import org.openqa.selenium.Platform;
import org.openqa.selenium.remote.DesiredCapabilities;

public class MobileSessionUtil {

	public DesiredCapabilities setBrowserReferenceCapability(DesiredCapabilities caps ,String mobilePlatform, String browser) {

				caps.setCapability("disableIdLocatorAutocompletion", true);

				if (mobilePlatform.toUpperCase().equals(Platform.ANDROID.toString())) {

					switch (browser.toUpperCase()) {

					case "CHROME", "GOOGLE CHROME":
						caps.setCapability("appPackage", "com.android.chrome");
						caps.setCapability("appActivity", "com.google.android.apps.chrome.Main");
						break;

					case "FIREFOX":
						caps.setCapability("appPackage", "org.mozilla.firefox");
						caps.setCapability("appActivity", ".App");
						break;

					case "EDGE", "MICROSOFT EDGE":
						caps.setCapability("appPackage", "com.microsoft.emmx");
						caps.setCapability("appActivity", "com.microsoft.ruby.Main");
						break;

//					case "SAFARI":
//						caps.setCapability("browserName", browser.toLowerCase());
//						break;

					}

				} else if (mobilePlatform.toUpperCase().equals(Platform.IOS.toString())) {

					switch (browser.toUpperCase()) {

					case "CHROME", "GOOGLE CHROME":
						caps.setCapability("bundleId", "com.google.chrome.ios");
						break;

					case "FIREFOX":
						caps.setCapability("bundleId", "org.mozilla.ios.Firefox");
						break;

					case "EDGE", "MICROSOFT EDGE":
						caps.setCapability("bundleId", "com.microsoft.msedge");
						break;

//					case "SAFARI":
//						caps.setCapability("browserName", browser.toLowerCase());
//						break;

					}
				}

		return caps;
	}
}
