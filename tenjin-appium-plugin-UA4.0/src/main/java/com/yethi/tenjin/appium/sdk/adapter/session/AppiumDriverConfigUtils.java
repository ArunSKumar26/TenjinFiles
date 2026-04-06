package com.yethi.tenjin.appium.sdk.adapter.session;

import java.util.Iterator;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;
import org.json.JSONException;
import org.json.JSONObject;
import org.openqa.selenium.Platform;
import org.openqa.selenium.remote.RemoteWebDriver;

import com.yethi.tenjin.appium.util.RequestBuilder;
import com.yethi.tenjin.executor.DeviceContext;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.remote.SupportsContextSwitching;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class AppiumDriverConfigUtils {

	private static AppiumDriverConfigUtils instance;
	private RequestBuilder requestBuilder;

	public AppiumDriverConfigUtils() {
		this.requestBuilder = new RequestBuilder();
	}

	public static AppiumDriverConfigUtils getInstance() {

		if (instance == null) {
			instance = new AppiumDriverConfigUtils();
			return instance;
		}
		return instance;

	}

	public String switchContext(RemoteWebDriver driver, DeviceContext deviceContext) throws Exception {

		try {
			if (driver.getCapabilities().getPlatformName().compareTo(Platform.IOS) == 0)
				return null;
			AndroidDriver android = (AndroidDriver) driver;

			Set<String> contexts = android.getContextHandles();
			String currentContext = android.getContext();

			if (deviceContext == DeviceContext.WEB_VIEW && !currentContext.toUpperCase().startsWith("WEBVIEW")) {

				for (Iterator<String> iterator = contexts.iterator(); iterator.hasNext();) {

					String copntext = (String) iterator.next();

					if (copntext.startsWith("WEBVIEW")) {
						android.context(copntext);
						break;
					}
				}

			} else if (deviceContext == DeviceContext.NATIVE_VIEW
					&& !currentContext.toUpperCase().startsWith("NATIVE")) {

				for (Iterator<String> iterator = contexts.iterator(); iterator.hasNext();) {

					String context = (String) iterator.next();

					if (context.toUpperCase().startsWith("NATIVE")) {
						android.context(context);
						break;
					}
				}
			}

		} catch (Exception e) {
			log.error("Error occure while switching driver context ----> " + e.getMessage());
			e.printStackTrace();
//			 throw new Exception("Error occured while switching driver context---->"+e.getMessage());

		}

		return ((SupportsContextSwitching) driver).getContext();

	}

	public void executeToConfigForWebViewPageSource(RemoteWebDriver driver, String appiumServerUrl) throws Exception {

		JSONObject jsonResponse;

		try {
			String currentContext = switchContext(driver, DeviceContext.WEB_VIEW);

			if (currentContext != null && currentContext.startsWith("WEBVIEW")) {

				String seconContext = "{\"script\":\"mobile:getContexts\",\"args\":[]}";

				jsonResponse = requestBuilder.postSource(
						appiumServerUrl + "/session/" + driver.getSessionId() + "/execute/sync", seconContext);

				String jsonString = null;
				try {
					jsonString = (jsonResponse.getJSONArray("value")).getJSONObject(0).getJSONArray("pages")
							.getJSONObject(0).getString("description");
				} catch (Exception e) {
					jsonString = (jsonResponse.getJSONArray("value")).getJSONObject(1).getJSONArray("pages")
							.getJSONObject(0).getString("description");
				}

				int value = 0;
				try {
					value = new JSONObject(jsonString).getInt("screenY");

				} catch (Exception e) {
					
					if (!StringUtils.isBlank(currentContext) && currentContext.equalsIgnoreCase("webview_chrome")) {
//						value = 270;
						
						String fullScreenDimensions = driver.getCapabilities().getCapability("deviceScreenSize")
								.toString();
						
						int height = Integer.valueOf(fullScreenDimensions.split("x")[1]);
						
						value = (int) (height * (11.5/100));
					}
				}

//				int value = new JSONObject(jsonString).getInt("screenY");

				String scriptToExecuteToDriverSession = "{\"script\":\"return (function i(t){const{platformName:e,webviewStatusAddressBarHeight:r}=t,"
						+ "i=document.body.getElementsByTagName(\\\"*\\\")"
						+ ",o=\\\"android\\\"===e.toLowerCase()?window.devicePixelRatio:1;"
						+ "Array.from(i).forEach(t=>{const e=t.getBoundingClientRect();"
						+ "t.setAttribute(\\\"data-appium-inspector-width\\\",Math.round(e.width*o)),"
						+ "t.setAttribute(\\\"data-appium-inspector-height\\\",Math.round(e.height*o)),"
						+ "t.setAttribute(\\\"data-appium-inspector-x\\\",Math.round(e.left*o)),"
						+ "t.setAttribute(\\\"data-appium-inspector-y\\\","
						+ "Math.round(r+e.top*o))})}).apply(null, arguments)\","
						+ "\"args\":[{\"platformName\":\"Android\"," + "\"webviewStatusAddressBarHeight\":" + value
						+ "}]}";

				jsonResponse = requestBuilder.postSource(
						appiumServerUrl + "/session/" + driver.getSessionId() + "/execute/sync",
						scriptToExecuteToDriverSession);

			}
		} catch (Exception e) {
			log.error("Error while processing for driver context switch." + e.getMessage());
			e.printStackTrace();
		}

	}

}
