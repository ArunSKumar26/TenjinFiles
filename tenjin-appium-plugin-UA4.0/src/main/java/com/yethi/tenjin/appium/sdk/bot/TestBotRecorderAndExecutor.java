/**
 * 
 */
package com.yethi.tenjin.appium.sdk.bot;

import java.time.Instant;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.Platform;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yethi.tenjin.appium.config.AppiumServer;
import com.yethi.tenjin.appium.device.model.MobileDevice;
import com.yethi.tenjin.appium.sdk.adapter.AppiumApplication;
import com.yethi.tenjin.appium.sdk.adapter.Application;
import com.yethi.tenjin.appium.sdk.adapter.DefaultAdapterImpl;
import com.yethi.tenjin.appium.sdk.adapter.session.AppiumDriverConfigUtils;
import com.yethi.tenjin.appium.sdk.adapter.session.MobileSessionUtil;
import com.yethi.tenjin.appium.sdk.adapter.session.TaskHelper;
import com.yethi.tenjin.appium.sdk.adapter.session.models.Capability;
import com.yethi.tenjin.appium.sdk.adapter.session.models.MobileSessionModel;
import com.yethi.tenjin.appium.sdk.bot.action.executor.impl.TestBotActionsExecutorImpl;
import com.yethi.tenjin.appium.sdk.bot.actions.models.DataSetUpdateRequest;
import com.yethi.tenjin.appium.sdk.bot.actions.models.DeviceDimensions;
import com.yethi.tenjin.appium.sdk.bot.actions.models.ScanScreenResponse;
import com.yethi.tenjin.appium.sdk.bot.actions.models.StartSessionResponse;
import com.yethi.tenjin.appium.sdk.bot.actions.models.TestBotActions;
import com.yethi.tenjin.appium.sdk.bot.actions.models.TestBotActionsOutPut;
import com.yethi.tenjin.appium.util.CloudPlatformRequestBuildUtil;
import com.yethi.tenjin.appium.util.RequestBuilder;
import com.yethi.tenjin.automation.sessions.SessionRegistry;
import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.executor.DeviceContext;
import com.yethi.tenjin.sdk.plugin.common.models.CloudDevice;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskRequest;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskResponse;
import com.yethi.tenjin.utilities.AgentProperties;
import com.yethi.tenjin.utilities.JsonUtils;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.remote.SupportsContextSwitching;
import lombok.extern.slf4j.Slf4j;

/**
 * @author yethi
 *
 */

@Slf4j
public class TestBotRecorderAndExecutor {

	private RequestBuilder requestBuilder;

	public TestBotRecorderAndExecutor() {
		this.requestBuilder = new RequestBuilder();
	}

	public ExecuteTaskResponse launch(ExecuteTaskRequest request) {

		ExecuteTaskResponse response = new ExecuteTaskResponse();
		MobileDevice device = null;
		DesiredCapabilities caps = new DesiredCapabilities();

		/* Implemented for agent unification starts */

		MobileSessionModel mobileSessionRequest = null;

		try {
			mobileSessionRequest = JsonUtils.fromJson(request.getData(), MobileSessionModel.class);
		} catch (Exception e) {
			log.debug("Couldn't map request data to target class, request may not from tenjin online.");
		}

		if (mobileSessionRequest != null && mobileSessionRequest.getApp() != null) {

			device = this.getMobileDeviceForSession(mobileSessionRequest);

//			if (mobileSessionRequest.getCap() != null) {
//				for (Capability cap : mobileSessionRequest.getCap()) {
//					caps.setCapability(cap.getCapabilityName(), cap.getCapabilityValue());
//				}
//
//			}

			caps = getDesiredCapabilities(mobileSessionRequest);

		} else {
			/* Implemented for agent unification ends */

			@SuppressWarnings("unchecked")
			Map<String, String> capsMap = JsonUtils.fromJson(request.getData(), Map.class);

			device = this.getMobileDevice(capsMap);

			capsMap.forEach(caps::setCapability);
		}

		TaskHelper helper = new TaskHelper();

		Application application = new DefaultAdapterImpl();

		AppiumApplication appiumApp = (AppiumApplication) application;

		try {

			appiumApp.launch(device, caps);

			helper.setApplication(application);

			SessionRegistry.registerObject(helper);

			String fullScreenDimensions;

			Dimension dimension = appiumApp.getDriver().manage().window().getSize();

			String viewPortRect = null;

			String left = null;
			String top = null;

			if (appiumApp.getDriver() instanceof AndroidDriver) {

				fullScreenDimensions = appiumApp.getDriver().getCapabilities().getCapability("deviceScreenSize")
						.toString();

				viewPortRect = appiumApp.getDriver().getCapabilities().getCapability("viewportRect").toString();

				left = StringUtils.trim(viewPortRect.split(",")[0].split("=")[1]);
				top = StringUtils.trim(viewPortRect.split(",")[1].split("=")[1]);

			} else {

				fullScreenDimensions = dimension.getWidth() + "x" + dimension.getHeight();
			}

			StartSessionResponse data = new StartSessionResponse(appiumApp.getDriver().getSessionId().toString(),
					new DeviceDimensions(dimension.getWidth(), dimension.getHeight(), left, top, fullScreenDimensions));

			response.setData(JsonUtils.toJson(data));

			response.setResult(ActionResult.S);

		} catch (Exception e) {

			log.error(e.getMessage());

			application.destroy();

			response.setResult(ActionResult.F);

			response.setRemarks(e.getMessage());
		}

		return response;
	}

	private DesiredCapabilities getDesiredCapabilities(MobileSessionModel mobileSessionRequest) {

		DesiredCapabilities caps = new DesiredCapabilities();

		Platform mobilePlatform = mobileSessionRequest.getApp().getPlatform();

		caps.setCapability("url", mobileSessionRequest.getApp().getUrl());

		for (Capability cap : mobileSessionRequest.getCap()) {
			if (!cap.getCapabilityName().equals("noReset")) {

				if (mobileSessionRequest.getApp().getMobileAppType() != null
						&& mobileSessionRequest.getApp().getMobileAppType().equals("BROWSER")
						&& cap.getCapabilityName().equals("deviceBrowser")) {

					caps = new MobileSessionUtil().setBrowserReferenceCapability(caps, mobilePlatform.toString(),
							cap.getCapabilityValue());

				} else {
					caps.setCapability(cap.getCapabilityName(), cap.getCapabilityValue());
				}

			}
		}

		return caps;
	}

	public DesiredCapabilities setBrowserReferenceCapability(Platform mobilePlatform, DesiredCapabilities caps,
			Capability cap) {

		if (mobilePlatform != null && mobilePlatform.equals(Platform.ANDROID)) {

			if (cap.getCapabilityValue().equalsIgnoreCase("chrome")) {
//				caps.setCapability("browserName", cap.getCapabilityValue().toLowerCase());
				caps.setCapability("appPackage", "com.android.chrome");
				caps.setCapability("appActivity", "com.google.android.apps.chrome.Main");

			} else if (cap.getCapabilityValue().equalsIgnoreCase("firefox")) {
				caps.setCapability("appPackage", "org.mozilla.firefox");
				caps.setCapability("appActivity", ".App");

			} else if (cap.getCapabilityValue().equalsIgnoreCase("Edge")) {
				caps.setCapability("appPackage", "com.microsoft.emmx");
				caps.setCapability("appActivity", "com.microsoft.ruby.Main");

			} else if (cap.getCapabilityValue().equalsIgnoreCase("Safari")) {
				caps.setCapability("browserName", cap.getCapabilityValue().toLowerCase());
			}

		} else if (mobilePlatform != null && mobilePlatform.equals(Platform.IOS)) {

			if (cap.getCapabilityValue().equalsIgnoreCase("chrome")) {
//				caps.setCapability("browserName", mobileDevice.getBrowser().toLowerCase());
				caps.setCapability("bundleId", "com.google.chrome.ios");

			} else if (cap.getCapabilityValue().equalsIgnoreCase("firefox")) {
				caps.setCapability("bundleId", "org.mozilla.ios.Firefox");

			} else if (cap.getCapabilityValue().equalsIgnoreCase("Edge")) {
				caps.setCapability("bundleId", "com.microsoft.msedge");

			} else if (cap.getCapabilityValue().equalsIgnoreCase("Safari")) {
				caps.setCapability("browserName", cap.getCapabilityValue().toLowerCase());
			}
		}

		return caps;
	}

	/**
	 * 
	 * @param request
	 * @return
	 */
	public ExecuteTaskResponse execute(ExecuteTaskRequest request) {

		ExecuteTaskResponse response = new ExecuteTaskResponse();

		Instant startTime = Instant.now();

		TestBotActions actions = null;
		try {

			TestBotActionsExecutorImpl executor = new TestBotActionsExecutorImpl();

			actions = JsonUtils.fromJson(request.getData(), TestBotActions.class);

			/* Added to hadled cloudplatform request build from TenjinOnline starts */
			if (this.checkForCloudPlatform(request.getData())) {
				CloudPlatformRequestBuildUtil cloudPlatformUtil = new CloudPlatformRequestBuildUtil();
				actions.getApplication().setCloudPlatform(cloudPlatformUtil.buildCloudplatform(request.getData()));
				actions.getApplication().setLaunchPlatform(cloudPlatformUtil.getLaunchplatform());

			}
			/* Added to hadled cloudplatform request build from TenjinOnline ends */

			TestBotActionsOutPut output = executor.execute(actions, request.getType(), request.getHost());

			response.setData(JsonUtils.toJson(output));

			response.setResult(output.getResult());

			response.setRemarks(output.getRemarks());

		} catch (Exception e) {

			log.error(e.getMessage());

			response.setResult(ActionResult.F);

			response.setRemarks(e.getMessage());
		}

		try {
			String instanceId = StringUtils.trim(AgentProperties.getProperty("tenjin.instanceid"));

			if (!StringUtils.isBlank(instanceId)) {

				Instant endTime = Instant.now();

				DataSetUpdateRequest datasetrequest = new DataSetUpdateRequest(
						actions != null ? actions.getActions().getLast().getTestStepRunActionId() : null,
						startTime.toString(), endTime.toString());

				// response.setData(JsonUtils.toJson(output));

				response.setData(JsonUtils.toJson(datasetrequest));

				response.setDataSetId(request.getDataSetId());

			}

		} catch (Exception e) {
			// TODO: handle exception
		}
		return response;

	}

	private boolean checkForCloudPlatform(String data) {

		JSONObject json = new JSONObject(data);
		CloudDevice device = null;
		try {
			if (json.get("device") != null) {
				log.info("checking for the cloud browser property");
				ObjectMapper maper = new ObjectMapper();
				maper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				device = maper.readValue(json.get("device").toString(), CloudDevice.class);

			}
		} catch (Exception e) {

			return false;
		}
		return device.isCloudDevice();
	}

	/**
	 * 
	 * @param request
	 * @return
	 */
	public ExecuteTaskResponse scanDevice(ExecuteTaskRequest request) {

		ExecuteTaskResponse response = new ExecuteTaskResponse();

		try {

			MobileSessionModel mobileSessionRequest = null;

			try {
				mobileSessionRequest = JsonUtils.fromJson(request.getData(), MobileSessionModel.class);
			} catch (Exception e) {
				log.debug("Couldn't map request data to target class, request may not from tenjin online.");
			}

			TaskHelper helper = (TaskHelper) SessionRegistry.getRegisteredObject();

			/* Added to switch to native context to get the full screenshot */
			AppiumDriverConfigUtils.getInstance().switchContext(helper.getApplication().getDriver(), DeviceContext.NATIVE_VIEW);
			String screenshot = helper.getApplication().getDriver().getScreenshotAs(OutputType.BASE64);

			String pageSource = getPageSource(helper.getApplication().getDriver(), mobileSessionRequest);

			boolean isWebView = isWebView(helper.getApplication().getDriver());

			String currentActivity = this.getCurrentPageName((AppiumDriver) helper.getApplication().getDriver());

			ScanScreenResponse scandetails = new ScanScreenResponse(pageSource, screenshot, currentActivity, isWebView);

			response.setData(JsonUtils.toJson(scandetails));

			response.setResult(ActionResult.S);

		} catch (Exception e) {

			log.error(e.getMessage());

			response.setResult(ActionResult.F);

			response.setRemarks(e.getMessage());
		}

		return response;
	}

	private boolean isWebView(RemoteWebDriver driver) {

		String driverContext = ((SupportsContextSwitching) driver).getContext();

		if (driverContext.startsWith("NATIVE")) {
			return false;

		} else if (driverContext.startsWith("WEBVIEW")) {
			return true;
		}

		return false;
	}

	/**
	 * 
	 * @param driver
	 * @return
	 */
	private String getCurrentPageName(AppiumDriver driver) {

		if (driver instanceof AndroidDriver driver1) {

			return driver1.currentActivity();

		} else if (driver instanceof IOSDriver driver1) {

			return "NA";

		} else {

			log.warn("Driver is not an AppiumDriver. Hence, current page name cannot be determined");

			return "App";
		}
	}

	/**
	 * 
	 * @param request
	 * @return
	 */
	public ExecuteTaskResponse endSession(ExecuteTaskRequest request) {

		ExecuteTaskResponse response = new ExecuteTaskResponse();

		try {

			TaskHelper helper = (TaskHelper) SessionRegistry.getRegisteredObject();

			helper.getApplication().destroy();

			response.setResult(ActionResult.S);

		} catch (Exception e) {

			log.error(e.getMessage());

			response.setResult(ActionResult.F);

			response.setRemarks(e.getMessage());

		}

		return response;

	}

	/**
	 * 
	 * @param capsMap
	 * @return
	 */
	private MobileDevice getMobileDevice(Map<String, String> capsMap) {

		MobileDevice device = new MobileDevice();

		device.setPackageName(capsMap.remove("appPackage"));
		device.setApplicationActivity(capsMap.remove("appActivity"));
		device.setPlatform(capsMap.remove("platformName"));
		device.setBundleId(capsMap.remove("bundleId"));
		
		device.setMobileAppType(capsMap.remove("mobileAppType"));
		device.setBrowser(capsMap.remove("browser"));
		device.setUrl(capsMap.remove("url"));
		
		return device;
	}

	private MobileDevice getMobileDeviceForSession(MobileSessionModel mobileSessionRequest) {

		MobileDevice device = new MobileDevice();

		device.setMobileAppType(mobileSessionRequest.getApp().getMobileAppType());

		device.setPackageName(mobileSessionRequest.getApp().getAppPackage());

		device.setApplicationActivity(mobileSessionRequest.getApp().getAppActivity());

		device.setPlatform(mobileSessionRequest.getApp().getPlatform().name());

		device.setBundleId(mobileSessionRequest.getApp().getBundleId());

		device.setWebView(mobileSessionRequest.isWebView());

		return device;
	}

	public String getPageSource(RemoteWebDriver driver, MobileSessionModel mobileSessionRequest) throws Exception {

		try {

			if (mobileSessionRequest != null && mobileSessionRequest.isWebView()) {

				String appiumServerUrl = AppiumServer.getInstance().getAppiumServerUrl();

				AppiumDriverConfigUtils.getInstance().executeToConfigForWebViewPageSource(driver, appiumServerUrl);

				if (((SupportsContextSwitching) driver).getContext().startsWith("WEBVIEW")) {
					String pageSourceUrl = appiumServerUrl + "/session/" + driver.getSessionId() + "/source";
					return requestBuilder.get(pageSourceUrl, "pagesource").get("value").toString();
				}

			} else {
				AppiumDriverConfigUtils.getInstance().switchContext(driver, DeviceContext.NATIVE_VIEW);
			}

		} catch (Exception e) {
			throw new Exception(e.getMessage());
		}

		return driver.getPageSource();
	}

}
