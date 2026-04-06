package com.yethi.tenjin;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.yethi.tenjin.appium.device.config.DeviceConfiguration;

import lombok.extern.slf4j.Slf4j;

@Slf4j
class TesttingDeviceConfig {

	@Test
	void testConnectedDevicesList() {

		List<Device> list = DeviceConfiguration.scanDevices(config -> config.getConnectedDevices());

		for (Device connectedDevice : list) {

			log.info(connectedDevice.getStatus());
		}

		assertTrue(true);

	}
}
