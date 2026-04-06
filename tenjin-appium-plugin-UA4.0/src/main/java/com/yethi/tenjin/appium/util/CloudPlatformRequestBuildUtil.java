package com.yethi.tenjin.appium.util;

import org.json.JSONException;
import org.json.JSONObject;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yethi.tenjin.CloudPlatform;
import com.yethi.tenjin.LaunchPlatform;
import com.yethi.tenjin.sdk.plugin.common.models.CloudDevice;
import com.yethi.tenjin.sdk.plugin.common.models.DeviceFarm;

import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

/**
 * 
 */
@Slf4j
@Setter
@Getter
public class CloudPlatformRequestBuildUtil {

	private LaunchPlatform launchplatform;

	public CloudPlatform buildCloudplatform(String data) {

		JSONObject json = new JSONObject(data);
		CloudPlatform cloudplatform = null;
		try {

			cloudplatform = build(json);

		} catch (Exception e) {

			log.error("couldn't start the cloud session------>{}", e.getMessage());

		}
		return cloudplatform;

	}

	private CloudDevice convertDevice(JSONObject data) throws IllegalArgumentException {

		ObjectMapper mapper = new ObjectMapper();

		CloudDevice df = null;
		try {

			if (data.get("device").toString() != null || !(data.get("device").toString().isEmpty())) {
				mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				df = mapper.readValue(data.get("device").toString(), CloudDevice.class);
			}

		} catch (JsonProcessingException | JSONException e) {
			throw new IllegalArgumentException("Missing parameter device");
		}

		return df;
	}

	private DeviceFarm convertDeviceFarm(JSONObject data) throws IllegalArgumentException {

		ObjectMapper mapper = new ObjectMapper();

		DeviceFarm df = null;

		try {

			if (data.get("deviceFarm").toString() != null || !(data.get("deviceFarm").toString().isEmpty())) {
				mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				df = mapper.readValue(data.get("deviceFarm").toString(), DeviceFarm.class);

			}

		} catch (JsonProcessingException | JSONException e) {
			throw new IllegalArgumentException("Missing parameter deviceFarm");

		}

		return df;
	}

	private CloudPlatform build(JSONObject json) {
		// sauce labs //browser stack
		CloudPlatform cloudPlatForm = new CloudPlatform();
		CloudDevice device = convertDevice(json);
		DeviceFarm deviceFarm = convertDeviceFarm(json);

//		cloudPlatForm.setBrowser(device.getBrowser());
//		cloudPlatForm.setBrowserVersion(device.getBrowserVersion());
//		if (!device.getOs().contains("OS X")) {
//			cloudPlatForm.setOs(device.getOs());
//			cloudPlatForm.setOsVersion(device.getOs().split(" ")[1]);
//		} else {
//			/**
//			 * implemented for the mac os
//			 */
//			String browserVersion = device.getOs();
//			cloudPlatForm.setOs(device.getOs());
//			cloudPlatForm.setOsVersion(browserVersion.replace("OS X", "").trim());
//
//		}
//		cloudPlatForm.setResolution("");
		cloudPlatForm.setUserName(deviceFarm.getUserName());
		cloudPlatForm.setAccesskey(deviceFarm.getApiKey());
		launchplatform = this.setCloudProvideName(device.getCloudProviderName());
		cloudPlatForm.setPlatform(launchplatform.toString());
		return cloudPlatForm;
	}

	private LaunchPlatform setCloudProvideName(String cloudProvideName) {
		LaunchPlatform launch = null;
		if (cloudProvideName != null && !cloudProvideName.equals("")) {

			switch (cloudProvideName.toLowerCase()) {
			case "browser stack":

				launch = LaunchPlatform.BROWSERSTACK;
				break;

			case "sauce labs":
				launch = LaunchPlatform.SAUCELABS;
				break;

			default:
				launch = LaunchPlatform.LOCAL;
				break;
			}

		}
		return launch;

	}

}
