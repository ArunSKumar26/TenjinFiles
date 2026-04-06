package com.yethi.tenjin.appium.device.monitor;

public class MonitoringDataCollectorFactory {

	private MonitoringDataCollectorFactory() {

	}

	public static MonitoringDataCollector create(String platform) {
		if(platform == null) {
			return null;
		}
		
		if("android".equalsIgnoreCase(platform)) return new AndroidMonitoringDataCollector();
		if("ios".equalsIgnoreCase(platform)) return new IosMonitoringDataCollector();
		
		return null;
	}

}
