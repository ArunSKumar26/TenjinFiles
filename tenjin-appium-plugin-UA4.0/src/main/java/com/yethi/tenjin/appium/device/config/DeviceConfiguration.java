package com.yethi.tenjin.appium.device.config;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.openqa.selenium.Platform;

import com.android.ddmlib.IDevice;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.yethi.tenjin.Device;
import com.yethi.tenjin.appium.device.model.MobileDevice;
import com.yethi.tenjin.appium.sdk.adapter.exception.DeviceScanException;

import lombok.extern.slf4j.Slf4j;

/**
 * This class provide the connected device details.
 * 
 * @author Virupaksha.VT
 *
 */
@Slf4j
public class DeviceConfiguration {

	private AdbBridge adBridge;

	private List<Device> configConnectedDevices = null;

	private DeviceConfiguration() {

	}

	/**
	 * 
	 * @param dConfig
	 */
	public static void init(Consumer<DeviceConfiguration> dConfig) {

		DeviceConfiguration config = new DeviceConfiguration();

		try {

			dConfig.accept(config);

		} finally {
//			Modified By Vishnu starts
			if (config.adBridge != null) {

				config.stopAdb();

			}
		}
//			modified by Vishnu ends
	}

	/**
	 * To scan the connected devices
	 */
	public static List<Device> scanDevices(Consumer<DeviceConfiguration> dConfig) {

		DeviceConfiguration config = new DeviceConfiguration();

		if (System.getProperty("os.name").contains("Win")) {

			try {

				dConfig.accept(config);

			} finally {

				config.stopAdb();

			}
		}

		return config.getConnectedDevices();

	}

	/**
	 * 
	 * @param deviceId
	 * @param mobileDevice
	 */

	public void configDeviceProperties(String deviceId, MobileDevice mobileDevice) {

		try {

			if (mobileDevice.getPlatform().equals(Platform.ANDROID)) {

				this.configAndroidDeviceProperties(deviceId, mobileDevice);

			} else if (mobileDevice.getPlatform().equals(Platform.IOS)) {

				this.configIosDeviceProperties(deviceId, mobileDevice);

			}

		} catch (Exception e) {

			log.error(e.getMessage(), e);

		}
	}

	/**
	 * 
	 * @param deviceId
	 * @param mobileDevice
	 */

	private void configAndroidDeviceProperties(String deviceId, MobileDevice mobileDevice) {

		this.startAdb();

		log.debug("Started getting initial agent devices connected...");

		IDevice[] devices = adBridge.getADBInstance().getDevices();

		for (IDevice device : devices) {

			if (IDevice.DeviceState.ONLINE.equals(device.getState())
					&& (device.getSerialNumber().equalsIgnoreCase(deviceId))) {

				mobileDevice.setSerialNumber(device.getSerialNumber());

				mobileDevice.setUdid(device.getSerialNumber());

				mobileDevice.setDeviceName(device.getName());

			}
		}
	}

	/**
	 * 
	 * @param deviceId
	 * @param mobileDevice
	 */
	private void configIosDeviceProperties(String deviceId, MobileDevice mobileDevice) {

//		Added by Vishnu starts

		log.debug("Started getting initial agent devices connected...");

		List<Device> devices = this.getIOSDevices();

		for (Device device : devices) {

			if ((device.getStatus().equalsIgnoreCase("Connected"))
					&& (device.getDeviceId().equalsIgnoreCase(deviceId))) {

				mobileDevice.setSerialNumber(device.getDeviceId());

				mobileDevice.setUdid(device.getDeviceId());

				mobileDevice.setDeviceName(device.getName());

			}
		}
//		Added by Vishnu ends
	}

	/**
	 * 
	 * @return
	 */
	public List<Device> getConnectedDevices() {

		this.configConnectedDevices = new ArrayList<>(1);

		this.getConnectedAndroidDevices();

		this.getConnectedIOSDevices();

		return this.configConnectedDevices;
	}

	/**
	 * get the connected android devices
	 */
	private void getConnectedAndroidDevices() {

		try {
			if (System.getProperty("os.name").contains("Win")) {

				this.startAdb();

				log.debug("Started getting initial agent devices connected...");

				IDevice[] devices = adBridge.getADBInstance().getDevices();

				for (IDevice device : devices) {

					if (IDevice.DeviceState.ONLINE.equals(device.getState())) {

						configConnectedDevices.add(buildConnectedAndroidDevice(device));

					}
				}
			}
		} catch (Exception e) {

			log.error(e.getMessage(), e);

		}

	}

	/**
	 * To get the connected ios devices
	 */

	private void getConnectedIOSDevices() {

		if (System.getProperty("os.name").contains("Win")) {

			IosDeviceConfig iosDevice = new IosDeviceConfig();

			Iterator<JsonNode> nodes = null;

			try {

				nodes = iosDevice.getDevices();

			} catch (JsonProcessingException | DeviceScanException e) {

				log.error(e.getMessage());

			}

			if (nodes == null)
				return;

			while (nodes.hasNext()) {

				JsonNode node = nodes.next();

				try {

					node = iosDevice.getDeviceNode(node.get("udid").toString());

					configConnectedDevices.add(buildConnectedIosDevice(node));

				} catch (JsonProcessingException | DeviceScanException e) {

					log.error(e.getMessage());

				}
			}

		} else {

			List<Device> iosDevices = this.getIOSDevices();

			for (Device iosDevice : iosDevices) {

				configConnectedDevices.add(buildConnectedIOSDevice(iosDevice));

			}
		}
	}

	/**
	 * 
	 * @param iDevice
	 * @return
	 */
	private Device buildConnectedIOSDevice(Device iDevice) {

		Device device = new Device();

		device.setDeviceId(iDevice.getDeviceId());

		device.setName(iDevice.getName());

		device.setDeviceType((iDevice.getDeviceType()));

		device.setPlatform(iDevice.getPlatform());

		device.setOsVersion(iDevice.getOsVersion());

		device.setStatus(iDevice.getStatus());

		device.setManufacturer(iDevice.getManufacturer());

		device.setModel(iDevice.getModel());

		return device;
	}

	/**
	 * 
	 * @param iDevice
	 * @return
	 */
	private Device buildConnectedAndroidDevice(IDevice iDevice) {

		Device device = new Device();

		device.setDeviceId(iDevice.getSerialNumber());

		device.setName(iDevice.getProperty("ro.product.model"));

		device.setDeviceType((iDevice.isEmulator()) ? "Emulator" : "Physical");

		device.setPlatform(iDevice.getProperty("net.bt.name"));

		device.setOsVersion(iDevice.getProperty("ro.build.version.release"));

		device.setStatus(iDevice.getState().name());

		return device;

	}

	/**
	 * 
	 * @param deviceNode
	 * @return
	 */
	private Device buildConnectedIosDevice(JsonNode deviceNode) {

		Device device = new Device();

		device.setDeviceId(deviceNode.get("UniqueDeviceID").asText());

		device.setName(deviceNode.get("DeviceName").asText());

		device.setDeviceType("Physical");

		device.setPlatform(deviceNode.get("DeviceClass").asText());

		device.setOsVersion(deviceNode.get("ProductVersion").asText());

		device.setStatus(deviceNode.get("ActivationState").asText());

		return device;
	}

	/**
	 * 
	 * @return
	 */
	private DeviceConfiguration startAdb() {

		adBridge = new AdbBridge();

		adBridge.createBridge();

		return this;

	}

	/**
	 * To stop adb
	 */
	private void stopAdb() {
		this.adBridge.closeBridge();
	}

	/**
	 * to get the ios devcies
	 * 
	 * @return
	 */
	public List<Device> getIOSDevices() {

//		String xcrunPath = ToolsPathUtil.getInstance().getXcrunPath();
		
		ProcessBuilder builder = new ProcessBuilder("/bin/bash", "-c", "xctrace list devices");

		builder.redirectErrorStream(true);

		Process getIOSDeviceProcess = null;

		try {

			getIOSDeviceProcess = builder.start();

		} catch (IOException e) {

			log.debug("Error while starting the process for getting IOS devices : {}", e.getMessage());

			e.printStackTrace();
		}

		BufferedReader br = new BufferedReader(new InputStreamReader(getIOSDeviceProcess.getInputStream()));

		Stream<String> lines = br.lines();

		return processiOSdevicesOutput(lines);

	}

	/**
	 * 
	 * @param lines
	 * @return
	 */
	public List<Device> processiOSdevicesOutput(Stream<String> lines) {

		ArrayList<String> deviceList = (ArrayList<String>) lines.collect(Collectors.toList());

		List<Device> devices = new ArrayList<>();

		for (int i = 2; i < deviceList.size(); i++) {

			if (deviceList.get(i).split("\\(").length <= 2) {

				continue;

			} else if (!deviceList.get(i).isEmpty()) {

				Device device = new Device();

				String deviceDetails = deviceList.get(i);

				device.setName(deviceDetails.split("\\(")[0].trim());

				device.setModel(device.getName());

				device.setManufacturer("Apple");

				device.setStatus("Active");

				device.setDeviceId(
						deviceDetails.split("\\)")[deviceDetails.split("\\)").length - 1].replace("(", "").trim());

				String platFormRawInfo = deviceDetails.split("\\)")[deviceDetails.split("\\)").length - 2].trim();

				String platFormVersion = platFormRawInfo.split("\\(")[platFormRawInfo.split("\\(").length - 1].trim();

				device.setOsVersion(platFormVersion);

				device.setDeviceType(getIOSDeviceType(deviceList.get(i), device));

				device.setPlatform(device.getDeviceType().contains("iPhone") ? "iOS" : "Mac OS");

				devices.add(device);

			}
		}

		return devices;

	}

	/**
	 * To get the physical device and simulator for the automation
	 * 
	 * @param deviceDetails
	 * @param device
	 * @return
	 */
	public String getIOSDeviceType(String deviceDetails, Device device) {

		return deviceDetails.contains("Simulator") ? "Simulator"
				: (deviceDetails.contains("iPhone")) ? "iPhone" : device.getName();
	}

}
