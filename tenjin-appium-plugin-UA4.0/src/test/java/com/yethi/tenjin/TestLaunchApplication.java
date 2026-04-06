package com.yethi.tenjin;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import org.junit.jupiter.api.Test;

import com.yethi.tenjin.appium.config.AppiumServer;
import com.yethi.tenjin.appium.device.model.MobileDevice;
import com.yethi.tenjin.appium.sdk.adapter.session.MobileSessionService;

class TestLaunchApplication {

	@Test
	void testLaunchApp() {

		MobileDevice mDevice = new MobileDevice();
		mDevice.setApplicationName("YCS");
		mDevice.setPackageName("com.example.vinayak.loan");
		mDevice.setApplicationActivity("com.example.vinayak.loan.LauncherActivity");

		MobileSessionService service = new MobileSessionService();

		assertDoesNotThrow(() -> service.createSession(mDevice));

		AppiumServer.getInstance().stopAppium();

	}

}
