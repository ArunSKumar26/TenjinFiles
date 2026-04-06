package com.yethi.tenjin.testadapter;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

import com.google.common.collect.Multimap;
import com.yethi.tenjin.AppCredentials;
import com.yethi.tenjin.ApplicationUnderTest;
import com.yethi.tenjin.Device;
import com.yethi.tenjin.Function;
import com.yethi.tenjin.TestObject;
import com.yethi.tenjin.appium.config.AppiumServer;
import com.yethi.tenjin.appium.sdk.adapter.learner.AutoLearn;
import com.yethi.tenjin.appium.sdk.adapter.model.AutoLearnRequest;
import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskResponse;

/**
 * @author Virupaksha.VT
 *
 */
@TestInstance(Lifecycle.PER_CLASS)
public class TestLoginAndLogoutInAdapter {

	@Test
	public void testLoginAndLogout() {

		AutoLearnRequest request = new AutoLearnRequest();

		ApplicationUnderTest application = new ApplicationUnderTest();
		application.setAdapter("testadapter");
		application.setName("YCS");
		application.setAppPackage("com.example.vinayak.loan");
		application.setAppActivity("com.example.vinayak.loan.LauncherActivity");
		request.setApplication(application);

		Function function = new Function();
		function.setCode("");
		function.setLoginRequired(true);
		function.setMenuPath("Personal Loan");
		function.setName("");
		request.setFunction(function);

		Device device = new Device();
		device.setDeviceId("emulator-5554");
		device.setName("sdk_gphone64_x86_64");
		device.setDeviceType("Emulator");
//		device.setDeviceId("5e114d4");
//		device.setDeviceName("Redmi Note 6 Pro");
//		device.setDeviceType("Physical");
		device.setPlatform("Android");
		device.setOsVersion("12");

		request.setDevice(device);

		AppCredentials credentails = new AppCredentials();
		credentails.setUserName("admin");
		credentails.setPassword("admin");
		request.setCredentials(credentails);

		AutoLearn learn = new AutoLearn();
		ExecuteTaskResponse resp = learn.start(25346, "autolearn", request);
		Assertions.assertTrue(resp.getResult().equals(ActionResult.S));
	}

	private Multimap<String, ExecutorAction> getAssistedLeanerData() {

		TestObject testObj = new TestObject();
		testObj.setType("button");
		testObj.setLabel("");

		return null;
	}

	@AfterAll
	public void stopAppium() {

		AppiumServer.getInstance().stopAppium();
	}

}
