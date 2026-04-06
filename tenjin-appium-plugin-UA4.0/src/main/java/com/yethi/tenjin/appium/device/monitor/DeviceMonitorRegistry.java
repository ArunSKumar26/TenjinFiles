package com.yethi.tenjin.appium.device.monitor;

import java.util.HashSet;
import java.util.Set;

public class DeviceMonitorRegistry {
	
	private Set<String> devices = new HashSet<>();
	private Set<String> executionDevices = new HashSet<>();
	private Set<String> periodId = new HashSet<>();
	
	public void addExecutionDevice(String deviceId) {
		this.executionDevices.add(deviceId);
	}
	
	public void clearExecutionDevices() {
		if(!executionDevices.isEmpty()) {
			executionDevices.clear();
		}
	}
	
	public void clearDevices() {
		if(!devices.isEmpty()) {
			devices.clear();
		}
	}
	
	
	
	public void removeExecutionDevice(String deviceId) {
		executionDevices.remove(deviceId);
	}
	
	public void addDevice(String deviceId) {
		this.devices.add(deviceId);
	}
	
	public void remove(String deviceId) {
		devices.remove(deviceId);
	}
	
	public boolean isDeviceBeingMonitoried(String deviceId) {
		return devices.contains(deviceId);
	}
	public boolean isExecutionDevice(String deviceId) {
		return executionDevices.contains(deviceId);
	}
	
}
