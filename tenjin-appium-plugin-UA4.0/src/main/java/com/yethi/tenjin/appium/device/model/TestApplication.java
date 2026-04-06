package com.yethi.tenjin.appium.device.model;

import lombok.Data;

@Data
public class TestApplication {

	String applicationName;
	String packageName;
	String launchActivityName;
	String bundleId;

}
