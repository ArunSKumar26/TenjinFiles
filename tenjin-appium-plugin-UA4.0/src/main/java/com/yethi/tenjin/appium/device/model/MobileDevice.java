package com.yethi.tenjin.appium.device.model;

import org.openqa.selenium.Platform;
import org.openqa.selenium.remote.RemoteWebDriver;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.yethi.tenjin.CloudPlatform;
import com.yethi.tenjin.LaunchPlatform;

import lombok.AccessLevel;
import lombok.Data;
import lombok.Setter;

/**
 * In this class mobile device details are defined.
 * 
 * @author yethi
 *
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MobileDevice {

	private RemoteWebDriver driver;

	@Setter(value = AccessLevel.NONE)
	private Platform platform;

	private String serialNumber;
	private String udid;
	private String deviceName;
    private String osVersion;
	private String applicationName;
	private String packageName;
	private String applicationActivity;
	private String apk;
	private String bundleId;

	private String mobileAppType;
	private String browser;
	private String url;
	
	private LaunchPlatform launchPlatform;
	private CloudPlatform cloudPlatform;
	private String browserStackAppUrl;

	private boolean isWebView;

	public void setPlatform(String platform) {

		if (platform == null)
			return;

		if (platform.equalsIgnoreCase("Android")) {
			this.platform = Platform.ANDROID;

		} else {
			this.platform = Platform.IOS;

		}

	}
}
