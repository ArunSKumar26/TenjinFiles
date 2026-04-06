package com.yethi.tenjin.sdk.drivers;

import org.openqa.selenium.Capabilities;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.ie.InternetExplorerOptions;
import org.openqa.selenium.safari.SafariOptions;

import com.yethi.tenjin.sessions.BrowserType;

public class DefaultCapabilities {
	
	private DefaultCapabilities() {}

	public static Capabilities create(BrowserType browser) {
		switch (browser) {
		case CHROME:
			return new ChromeOptions();
		case FIREFOX:
			return new FirefoxOptions();
		case EDGE:
			return new EdgeOptions();
		case IE:
			return new InternetExplorerOptions();
		case SAFARI:
			return new SafariOptions();
		default:
			return new MutableCapabilities();
		}
	}
}
