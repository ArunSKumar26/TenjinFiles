package com.yethi.tenjin.appium.device.model;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class DevicePerformanceData {

	private String deviceId;
	private double cpuData;
	private double memoryUsed;
	private double batteryInfo;
	private String periodId;
	private LocalDateTime capturedTime;

}