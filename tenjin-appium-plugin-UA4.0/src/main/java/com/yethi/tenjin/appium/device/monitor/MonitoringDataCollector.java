package com.yethi.tenjin.appium.device.monitor;

import com.yethi.tenjin.Device;
import com.yethi.tenjin.appium.device.model.DevicePerformanceData;

public interface MonitoringDataCollector {
	
	default DevicePerformanceData collect(Device device,String periodId) {
		return null;
	}
	
}
