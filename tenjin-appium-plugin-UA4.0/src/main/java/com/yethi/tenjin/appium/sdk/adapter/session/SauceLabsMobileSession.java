package com.yethi.tenjin.appium.sdk.adapter.session;

import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.Platform;
import org.openqa.selenium.remote.DesiredCapabilities;

import com.yethi.tenjin.appium.device.model.MobileDevice;
import com.yethi.tenjin.appium.sdk.adapter.exception.DriverException;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class SauceLabsMobileSession {

	public void launchDeviceSession(MobileDevice mobileDevice) {

		try {
			DesiredCapabilities capabilities = setCapabilities(mobileDevice);

			String userName = URLEncoder.encode(mobileDevice.getCloudPlatform().getUserName(), StandardCharsets.UTF_8);
			String accessKey = URLEncoder.encode(mobileDevice.getCloudPlatform().getAccesskey(),
					StandardCharsets.UTF_8);

			String region = mobileDevice.getCloudPlatform().getRegion();

			if (StringUtils.isBlank(region)) {
				region = "us-west-1";
			}

			URL sauceLabsUrl = new URL("https://" + userName + ":" + accessKey + "@ondemand." + region + ".saucelabs.com:443/wd/hub");
//			URL sauceLabsUrl = new URL("https://" + userName + ":" + accessKey + "@ondemand.saucelabs.com:443/wd/hub");

			AppiumDriver driver = null;

			if (mobileDevice.getPlatform().equals(Platform.ANDROID)) {
				driver = new AndroidDriver(sauceLabsUrl, capabilities);
			
			} else {
				driver = new IOSDriver(sauceLabsUrl, capabilities);
			}

			mobileDevice.setDriver(driver);

		} catch (Exception e) {
			log.info(e.getMessage());
			throw new DriverException(
					"Could not launch application. Please do check your automation configurations or contact Tenjin support.");
		}

	}

	private DesiredCapabilities setCapabilities(MobileDevice device) {

		DesiredCapabilities caps = new DesiredCapabilities();

		caps.setCapability("platformName", device.getPlatform());
		caps.setCapability("appium:deviceName", device.getDeviceName());
		caps.setCapability("appium:platformVersion", device.getOsVersion());

		caps.setCapability("app", device.getBrowserStackAppUrl());
		caps.setCapability("noReset", true);

//		MutableCapabilities sauceOptions = new MutableCapabilities();
//		sauceOptions.setCapability("username", mobileDevice.getCloudPlatform().getUserName());
//		sauceOptions.setCapability("accessKey", mobileDevice.getCloudPlatform().getAccesskey());
//		caps.setCapability("sauce:options", sauceOptions);

		if (device.getPlatform().equals(Platform.ANDROID)) {
//			if (mobileDevice.isWebApp()) {
//				caps.setCapability("automationName", "UiAutomator1");
//			} else {
			caps.setCapability("automationName", "UiAutomator2");
//			}
		} else {
			caps.setCapability("automationName", "XCUITest");
		}

		return caps;
	}

	/*
	 * private void uploadAppToSauceLabs(String userName, String accessKey, String
	 * region, String filePath, String fileName, String packageName) {
	 * 
	 * String apiUrl = getApiUrl(region) + "/upload"; String listApiUrl =
	 * getApiUrl(region) + "/files"; String encodedAuth =
	 * Credentials.basic(userName, accessKey);
	 * 
	 * OkHttpClient client = new OkHttpClient();
	 * 
	 * if (isAppAlreadyUploaded(client, listApiUrl, packageName, encodedAuth,
	 * fileName)) { log.info("AUT {} is already installed.", packageName); return; }
	 * 
	 * RequestBody requestBody = new
	 * MultipartBody.Builder().setType(MultipartBody.FORM)
	 * .addFormDataPart("payload", fileName, RequestBody.create(new File(filePath),
	 * MediaType.get("application/octet-stream"))) .addFormDataPart("name",
	 * fileName).build();
	 * 
	 * Request request = new
	 * Request.Builder().url(apiUrl).post(requestBody).addHeader("Authorization",
	 * encodedAuth) .build();
	 * 
	 * try (Response response = client.newCall(request).execute()) { if
	 * (response.isSuccessful()) { log.info("APK uploaded successfully: {}",
	 * fileName); } else { log.error("Failed to upload APK. HTTP Code: {}",
	 * response.code()); }
	 * 
	 * } catch (IOException e) { log.error("Error during APK upload: {}",
	 * e.getMessage()); } }
	 * 
	 * private boolean isAppAlreadyUploaded(OkHttpClient client, String listApiUrl,
	 * String packageName, String encodedAuth, String fileName) {
	 * 
	 * Request request = new
	 * Request.Builder().url(listApiUrl).addHeader("Authorization",
	 * encodedAuth).build();
	 * 
	 * try (Response response = client.newCall(request).execute()) { if
	 * (response.isSuccessful()) {
	 * 
	 * String responseBody = response.body().string();
	 * 
	 * JSONArray applications = new JSONObject(responseBody).getJSONArray("items");
	 * for (int i = 0; i < applications.length(); i++) { String identifier =
	 * applications.getJSONObject(i).getJSONObject("metadata").getString(
	 * "identifier"); if (identifier.equals(packageName)) { return true; } }
	 * 
	 * } else { log.error("Failed to retrieve uploaded apps. HTTP Code: {}",
	 * response.code()); }
	 * 
	 * } catch (IOException e) { log.error("Error checking app existence: {}",
	 * e.getMessage()); } return false; }
	 * 
	 * private String getApiUrl(String region) { return "https://api." + region +
	 * ".saucelabs.com/v1/storage"; }
	 */
}