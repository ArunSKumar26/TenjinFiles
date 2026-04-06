package com.yethi.tenjin.appium.sdk.adapter.session;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.openqa.selenium.Platform;
import org.openqa.selenium.remote.DesiredCapabilities;

import com.yethi.tenjin.appium.device.model.MobileDevice;
import com.yethi.tenjin.appium.sdk.adapter.exception.DriverException;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class BrowserStackMobileSession {

	public void launchDeviceSession(MobileDevice mobileDevice) throws Exception {

		DesiredCapabilities capabilities = setCapabilities(mobileDevice);

		String encodedUsername = URLEncoder.encode(mobileDevice.getCloudPlatform().getUserName(), StandardCharsets.UTF_8);
		String encodedAccessKey = URLEncoder.encode(mobileDevice.getCloudPlatform().getAccesskey(), StandardCharsets.UTF_8);

		try {
			URL browserStackURL = new URL("https://" + encodedUsername + ":" + encodedAccessKey + "@hub.browserstack.com/wd/hub");
			
			AppiumDriver driver =null;
			
			if (mobileDevice.getPlatform().equals(Platform.ANDROID)) {
				 driver = new AndroidDriver(browserStackURL, capabilities);
			}else {
				 driver = new IOSDriver(browserStackURL, capabilities);
			}
			
			mobileDevice.setDriver(driver);
			log.info("Application launched successfully...");

		} catch (Exception e) {
			log.error(e.getMessage());
			throw new DriverException(
					"Could not launch application. Please do check your automation configurations or contact Tenjin support.");
		}
	}

	private DesiredCapabilities setCapabilities(MobileDevice mobileDevice) {

		DesiredCapabilities capabilities = new DesiredCapabilities();

		capabilities.setCapability("browserstack.user", mobileDevice.getCloudPlatform().getUserName());
		capabilities.setCapability("browserstack.key", mobileDevice.getCloudPlatform().getAccesskey());

		capabilities.setCapability("deviceName", mobileDevice.getDeviceName());
		capabilities.setCapability("os_version", mobileDevice.getOsVersion());
		capabilities.setCapability("newCommandTimeout", 60000);

		capabilities.setCapability("browserstack.debug", "true");
		capabilities.setCapability("interactiveDebugging", "true");
//      capabilities.setCapability("browserstack.networkLogs", "true");

		if (mobileDevice.getMobileAppType() != null && mobileDevice.getMobileAppType().equals("BROWSER")) {
			capabilities.setCapability("browserName", "chrome");
			capabilities.setCapability("realMobile", "true");

		} else {
			capabilities.setCapability("app", mobileDevice.getBrowserStackAppUrl());
			capabilities.setCapability("noReset", true);
		}

		if (mobileDevice.getPlatform().equals(Platform.ANDROID)) {
//			if (device.isWebApp()) {
//				capabilities.setCapability("automationName", "UiAutomator1");
//			} else {
			capabilities.setCapability("automationName", "UiAutomator2");
//			}
		} else {
			capabilities.setCapability("automationName", "XCUITest");
		}

		return capabilities;
	}

	private String uploadAPKWithCurl(String username, String accessKey, String apkPath) throws Exception {

		String responseString;

		String curlCommand = String.format(
				"curl -u %s:%s -X POST https://api-cloud.browserstack.com/app-automate/upload " + "-F \"file=@%s\"",
				username, accessKey, apkPath);

		ProcessBuilder processBuilder = new ProcessBuilder("cmd.exe", "/c", curlCommand);
		processBuilder.redirectErrorStream(true);

		Process process = processBuilder.start();
		process.waitFor();

		BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
		StringBuilder response = new StringBuilder();

		String line;
		while ((line = reader.readLine()) != null) {
			response.append(line);
		}

		responseString = response.toString();

		int indexStart = responseString.indexOf("\"app_url\":\"") + 11;
		int indexEnd = responseString.indexOf("\"", indexStart);

		return responseString.substring(indexStart, indexEnd);
	}

}
