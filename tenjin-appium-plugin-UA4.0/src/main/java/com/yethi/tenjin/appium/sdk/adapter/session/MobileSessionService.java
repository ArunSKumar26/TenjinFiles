package com.yethi.tenjin.appium.sdk.adapter.session;

import java.io.BufferedReader;
import java.io.InputStreamReader;

import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.ImmutableCapabilities;
import org.openqa.selenium.Platform;
import org.openqa.selenium.remote.DesiredCapabilities;

import com.yethi.tenjin.LaunchPlatform;
import com.yethi.tenjin.appium.config.AppiumServer;
import com.yethi.tenjin.appium.device.model.MobileDevice;
import com.yethi.tenjin.appium.sdk.adapter.exception.DriverException;
import com.yethi.tenjin.appium.util.ToolsPathUtil;
import com.yethi.tenjin.executor.DeviceContext;
import com.yethi.tenjin.sdk.exceptions.AutException;
import com.yethi.tenjin.utilities.AgentProperties;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.InteractsWithApps;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.appmanagement.ApplicationState;
import io.appium.java_client.ios.IOSDriver;
import lombok.extern.slf4j.Slf4j;

/**
 * @author yethi
 * 
 *         This class provides initializing Appium GUI server, setting the
 *         capabilities, return the driver and provides the active session for
 *         automation.
 */

@Slf4j
public class MobileSessionService {

	public void createSession(MobileDevice mobileDevice) {

		Capabilities caps = new ImmutableCapabilities();

		createSession(mobileDevice, caps);

	}

	/***
	 * 
	 * @param mobileDevice
	 * @param capabilities
	 */
	public void createSession(MobileDevice mobileDevice, Capabilities capabilities) {

		try {
			if (mobileDevice.getLaunchPlatform() != null
					&& (mobileDevice.getLaunchPlatform().equals(LaunchPlatform.BROWSERSTACK)
							|| mobileDevice.getLaunchPlatform().equals(LaunchPlatform.SAUCELABS))) {

				new LaunchRemoteMobileSession().launch(mobileDevice);

			} else {
				this.launchLocalDevice(mobileDevice, capabilities);
			}
		} catch (Exception e) {

			log.error(e.getMessage());

			throw new DriverException(e.getMessage());

		}
	}

	/* Added/Modified by Vishnu for TAS3-373 starts */
	/**
	 * 
	 * @param mobileDevice
	 * @param capabilities
	 */
	private void launchLocalDevice(MobileDevice mobileDevice, Capabilities capabilities) {

		log.info("Initaited launching application-----------------------");

		try {
			if (AppiumServer.getInstance().startAppium(mobileDevice.isWebView())) {

				AppiumDriver driver = null;

				if (!isApkInstalled(mobileDevice)) {
					this.installApk(mobileDevice);
				}

				DesiredCapabilities caps = this.setCapabilities(mobileDevice, capabilities);
				caps.setCapability("appium:enforceXPath1", true);

				ApplicationState state = null;

				if (mobileDevice.getPlatform().equals(Platform.ANDROID)) {

					driver = new AndroidDriver(AppiumServer.getInstance().getAppiumDriverLocalService(), caps);

					String appPackage = (String) driver.getCapabilities().getCapability("appPackage");

					if (!StringUtils.isBlank(appPackage)) {
						state = ((InteractsWithApps) driver).queryAppState(appPackage);
						if (state != ApplicationState.RUNNING_IN_FOREGROUND) {
							((InteractsWithApps) driver).activateApp(appPackage);
						}
					}

				} else if (mobileDevice.getPlatform().equals(Platform.IOS)) {

					driver = new IOSDriver(AppiumServer.getInstance().getAppiumDriverLocalService(), caps);

					String bundleId = (String) driver.getCapabilities().getCapability("bundleId");

					if (!StringUtils.isBlank(bundleId)) {
						state = ((InteractsWithApps) driver).queryAppState(bundleId);
						if (state != ApplicationState.RUNNING_IN_FOREGROUND) {
							((InteractsWithApps) driver).activateApp(bundleId);
						}
					}
				}

				if (driver == null)
					throw new DriverException("Couldn't initailize automation driver.");

				log.info("Initailized appium driver--------------------");

				String url = (String) ((Capabilities) caps).getCapability("url");

				if (!mobileDevice.getPlatform().equals(Platform.IOS) && !StringUtils.isBlank(url)) {
					driver.get(url);
					AppiumDriverConfigUtils.getInstance().switchContext(driver, DeviceContext.NATIVE_VIEW);
				}

				mobileDevice.setDriver(driver);
			}

		} catch (Exception e) {

			log.info(e.getMessage());
			throw new DriverException(
					"Could not launch application. Please do check your automation configurations." + e.getMessage());
		}
	}

	/**
	 * 
	 * @param mobileDevice
	 * @param capabilities
	 * @return
	 */
	private DesiredCapabilities setCapabilities(MobileDevice mobileDevice, Capabilities capabilities) {

		DesiredCapabilities caps = new DesiredCapabilities(capabilities);

		if (Platform.ANDROID.equals(mobileDevice.getPlatform())) {

			caps = setAndroidCapabilities(mobileDevice, caps);

		} else if (Platform.IOS.equals(mobileDevice.getPlatform())) {

			caps = setIOSCapabilities(mobileDevice, caps);
		}

		return caps;
	}

	private DesiredCapabilities setAndroidCapabilities(MobileDevice mobileDevice, DesiredCapabilities caps) {

		caps.setCapability("platformName", mobileDevice.getPlatform().name());
		caps.setCapability("newCommandTimeout", 600000);
		caps.setCapability("automationName", "UIAutomator2");
		caps.setCapability("adbExecTimeout", 180000);

		if (!StringUtils.isBlank(mobileDevice.getPackageName())) {
			caps.setCapability("appPackage", mobileDevice.getPackageName());
		}
		if (!StringUtils.isBlank(mobileDevice.getApplicationActivity())) {
			caps.setCapability("appActivity", mobileDevice.getApplicationActivity());
		}

		if (!StringUtils.isBlank(mobileDevice.getUdid())) {
			caps.setCapability("udid", mobileDevice.getUdid());
		}

		if (caps.getCapability("noReset") == null) {
			caps.setCapability("noReset", true);
		}


		if (mobileDevice.getMobileAppType() != null && mobileDevice.getMobileAppType().equalsIgnoreCase("BROWSER")
				&& mobileDevice.getBrowser() != null) {

			if (!StringUtils.isBlank(mobileDevice.getUrl())) {
				caps.setCapability("url", mobileDevice.getUrl());
			}

			caps = new MobileSessionUtil().setBrowserReferenceCapability(caps, mobileDevice.getPlatform().toString(),
					mobileDevice.getBrowser());
		}

		if (Boolean.parseBoolean(AgentProperties.getProperty("mobile.browserdriver.manage"))) {
			caps.setCapability("chromedriverExecutable", ToolsPathUtil.getInstance().getMobileChromeDriverPath());

		}

		return caps;
	}

	private DesiredCapabilities setIOSCapabilities(MobileDevice mobileDevice, DesiredCapabilities caps) {

		caps.setCapability("platformName", mobileDevice.getPlatform().name());
		caps.setCapability("automationName", "XCUITest");
		caps.setCapability("newCommandTimeout", 600000);
//		caps.setCapability("useNewWDA", true);
		caps.setCapability("usePrebuiltWDA", true);

		if (!StringUtils.isBlank(mobileDevice.getBundleId())) {
			caps.setCapability("bundleId", mobileDevice.getBundleId());
		}

		if (!StringUtils.isBlank(mobileDevice.getUdid())) {
			caps.setCapability("udid", mobileDevice.getUdid());

		} else if (caps.getCapability("udid") == null) {
			caps.setCapability("udid", "auto");
		}

		if (mobileDevice.getMobileAppType() != null && mobileDevice.getMobileAppType().equalsIgnoreCase("BROWSER")
				&& mobileDevice.getBrowser() != null) {

			if (!StringUtils.isBlank(mobileDevice.getUrl())) {
				caps.setCapability("url", mobileDevice.getUrl());
			}

			caps = new MobileSessionUtil().setBrowserReferenceCapability(caps, mobileDevice.getPlatform().toString(),
					mobileDevice.getBrowser());
		}

		return caps;
	}

	/**
	 * 
	 * @param mobileDevice
	 * @return
	 */
	private boolean isApkInstalled(MobileDevice mobileDevice) {

		try {

			if (System.getProperty("os.name").toLowerCase().contains("win")) {

				if (!StringUtils.isAllBlank(mobileDevice.getPackageName())) {
					Process process = Runtime.getRuntime().exec(ToolsPathUtil.getInstance().getWindowsAdbDirectory()
							+ " shell pm list packages " + mobileDevice.getPackageName());

					process.waitFor();

					BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));

					String line;

					while ((line = reader.readLine()) != null) {

						if (line.contains(mobileDevice.getPackageName())) {

							return true;

						}
					}

					reader.close();
				} else {
					return true;
				}

			} else {
				/* Need to be implemented */
			}

		} catch (Exception e) {

			log.error(e.getMessage());

			throw new AutException("Please install apk on device or place apk file in agent->runtime->apk folder.");

		}

		return false;

	}

	/**
	 * 
	 * @param mobileDevice
	 */
	private void installApk(MobileDevice mobileDevice) {

		try {
			if (System.getProperty("os.name").toLowerCase().contains("win")) {

				Process process = Runtime.getRuntime().exec(ToolsPathUtil.getInstance().getWindowsAdbDirectory()
						+ " install " + ToolsPathUtil.getInstance().getApkfilePath());
				process.waitFor();

			} else {
				/* Need to implement */
			}

		} catch (Exception e) {

			log.error(e.getMessage());

			throw new AutException("Please install apk on device or place apk file in agent->runtime->apk folder.");

		}
	}

	/* Added/Modified by Vishnu for TAS3-373 ends */
}
