package com.yethi.tenjin.appium.sdk.adapter.session;

import com.yethi.tenjin.appium.device.model.MobileDevice;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class LaunchRemoteMobileSession {

	public void launch(MobileDevice device) throws Exception {

		switch (device.getLaunchPlatform()) {

		case BROWSERSTACK:
			new BrowserStackMobileSession().launchDeviceSession(device);
			break;
		case SAUCELABS:
			new SauceLabsMobileSession().launchDeviceSession(device);
			break;
		default:
			log.error("Invalid LaunchPlatform.........");
			break;
		}

	}
}
