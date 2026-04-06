package com.yethi.tenjin.appium.device.config;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.yethi.tenjin.Device;
import com.yethi.tenjin.appium.device.model.ConnectedDevice;
import com.yethi.tenjin.appium.util.ToolsPathUtil;

import lombok.extern.slf4j.Slf4j;

/**
 * 
 * @author yethi
 *
 */

@Slf4j
public class ConnectedDeviceService {


	private static final String MODEL_PROP = "shell getprop ro.product.model";

	private static final String NAME_PROP = "shell getprop ro.product.name";

	private static final String SDK_VERSION_PROP = "shell getprop ro.build.version.release";

	private static final String VENDOR_PROP = "shell getprop ro.product.manufacturer";

	private static final String DEVICE_TYPE_PROP = "shell getprop ro.hardware";

	/**
	 * 
	 * @param process
	 */

	private void endProcess(Process process) {

		try {

			while (process != null && process.isAlive()) {

				try {

					Thread.sleep(500);

				} catch (InterruptedException e) {

					log.warn("Thread interrupted {} ", e);

					Thread.currentThread().interrupt();

				}

				process.destroy();
			}

		} catch (Exception e) {

			log.error("Error occured while end procces.");

		}
	}

	/**
	 * 
	 * @param p
	 */
	
	private void waitForProcess(Process p) {
		
		try {
		
			if (p != null)
				p.waitFor();

		} catch (InterruptedException e) {

			log.error("Error occured while process wait. Thread interuption error {}." + e.getMessage());
		}

	}

	/**
	 * 
	 * @return
	 */
	public List<ConnectedDevice> getConnectedDevices() {

		List<ConnectedDevice> connectedDevices = new ArrayList<>();

		if (System.getProperty("os.name").toLowerCase().contains("win")) {

			connectedDevices.addAll(getAndroidDevices());

		} else if (System.getProperty("os.name").toLowerCase().contains("mac")) {
			connectedDevices.addAll(getAndroidDevices());
			connectedDevices.addAll(getiOSDevices());

		} else if (System.getProperty("os.name").toLowerCase().contains("lin")) {

			connectedDevices.addAll(getAndroidDevices());
		}

		return connectedDevices;

	}


	private List<ConnectedDevice> getiOSDevices() {

//		String xcrunPath = ToolsPathUtil.getInstance().getXcrunPath();
//		getPermissionForFiles(xcrunPath);

		ProcessBuilder builder = new ProcessBuilder("/bin/bash", "-c", " xctrace list devices");

		builder.redirectErrorStream(true);

		Process getiOSDeviceProcess = null;

		try {

			getiOSDeviceProcess = builder.start();

			waitForProcess(getiOSDeviceProcess);

		} catch (IOException e) {

			log.debug("Error while starting the process for getting iOS devices : {}", e.getMessage());

			e.printStackTrace();

		}

//		while (getiOSDeviceProcess.isAlive()) {
//			try {
//				log.debug("getiOSDeviceProcess.isAlive()");
//				Thread.sleep(500);
//			} catch (InterruptedException e) {
//				log.warn("Thread interrupted while checking the process status of getiOSDevices {} ", e);
//				Thread.currentThread().interrupt();
//			}
//		}

		BufferedReader r = new BufferedReader(new InputStreamReader(getiOSDeviceProcess.getInputStream()));

		return processiOSdevicesOutput(r.lines());

	}


	private List<ConnectedDevice> processiOSdevicesOutput(Stream<String> lines) {

		ArrayList<String> deviceList = (ArrayList<String>) lines.collect(Collectors.toList());

		List<ConnectedDevice> connectedDevices = new ArrayList<>();

		log.debug("Processing the iosDevice listing {}", deviceList.size());

		for (int i = 2; i < deviceList.size(); i++) {

			if (deviceList.get(i).contains("== Simulators ==") || deviceList.get(i).contains("== Devices Offline ==")) {
				 
				log.debug("== Simulators == {} or == Devices Offline ==", deviceList.size());

				break;

			} else if (deviceList.get(i).split("\\(").length <= 2) {

				log.debug("== continue == {}", deviceList.size());

				continue;

			} else if (!deviceList.get(i).isEmpty()) {

				log.debug("== Device == {}", deviceList.get(i));

				ConnectedDevice connectedDevice = new ConnectedDevice();
				Device device = new Device();

				device.setName(deviceList.get(i).split("\\(")[0].trim());

				device.setOsVersion(deviceList.get(i).split("\\(")[1].replace(")", ""));

				device.setDeviceId(deviceList.get(i).split("\\(")[2].replace(")", "").trim());

				device.setPlatform("IOS");

				device.setManufacturer("Apple");

				device.setDeviceType("Physical");

				device.setStatus("Connected");

				connectedDevice.setDevice(device);
				
				connectedDevices.add(connectedDevice);

			}
		}

		return connectedDevices;
	}

	private List<Device> processiOSAlldevicesOutput(Stream<String> lines) {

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

	private String getIOSDeviceType(String deviceDetails, Device device) {

		return deviceDetails.contains("Simulator") ? "Simulator"
				: (deviceDetails.contains("iPhone")) ? "iPhone" : device.getName();
	}

	private List<ConnectedDevice> getAndroidDevices() {

		BufferedReader reader = this.filterAndroidDeviceDetails("devices");

		if (reader == null) {

			log.info("in the mac Android listing");

			log.error("Could not check for android devices");

			return new ArrayList<>();
		}

		return getAndroidDevicesDetails(reader);

	}

	private List<ConnectedDevice> getAndroidDevicesDetails(BufferedReader reader) {
		String line = null;

		List<ConnectedDevice> deviceList = new ArrayList<>();

		try {

			line = reader.readLine();

		} catch (IOException e) {

			log.info("Error while reading list of android devices {} ", e.getMessage());

		}

		while (line != null) {

			try {
				if (!line.isEmpty() && !line.contains("List of devices attached") && !line.equals("")
						&& !line.contains("unauthorized")) {

					String[] data = line.split("\t");

					try {
						if (data != null && data[0] != null && data[1] != null) {

							deviceList.add(getAndroidDevice(data[0]));
						}

					} catch (ArrayIndexOutOfBoundsException e) {

						log.debug("Error while getting connected devices {} ", e.getMessage());

					}
				}

				line = reader.readLine();

			} catch (IOException e) {

				log.error("Error while adding a connected android device on Windows {} ", e.getMessage());
			}
		}

		return deviceList;
	}

	private ConnectedDevice getAndroidDevice(String deviceId) {

		ConnectedDevice connectedDevice = new ConnectedDevice();
		
		Device device = new Device();

		device.setPlatform("ANDROID");

		device.setDeviceId(deviceId);

		device.setStatus("Connected");

		device.setModel(getAndroidDeviceProperty(deviceId, MODEL_PROP));

		device.setName(getAndroidDeviceProperty(deviceId, NAME_PROP));

		device.setOsVersion(getAndroidDeviceProperty(deviceId, SDK_VERSION_PROP));

		device.setManufacturer(getAndroidDeviceProperty(deviceId, VENDOR_PROP));

		device.setDeviceType(getAndroidDeviceType(getAndroidDeviceProperty(deviceId, DEVICE_TYPE_PROP)));
		
		connectedDevice.setDevice(device);

		return connectedDevice;
	}

	private String getAndroidDeviceProperty(String deviceId, String command) {

		try {

			return filterAndroidDeviceDetails("-s " + deviceId + " " + command).readLine();

		} catch (IOException e) {

			log.error("Error occured while processing for AndroidDeviceProperty {}.", e.getMessage());

		}
		return null;

	}

	private String getAndroidDeviceType(String output) {

		if ( output != null && (output.contains("generic") || output.contains("goldfish") || output.contains("sdk")
				|| output.contains("ranchu")))
			return "Emulator";

		return "Physical";

	}

	private BufferedReader filterAndroidDeviceDetails(String path) {

		Process p = null;

		List<String> result;

		BufferedReader reader = null;

		try {
			p = getProcessBuilderForAndroidDeviceDetails(path);

			if (p != null && path.contains("top")) {

				reader = new BufferedReader(new InputStreamReader(p.getInputStream()));

				Iterator<String> itr = reader.lines().limit(50).iterator();

				if (itr.hasNext()) {

					result = new ArrayList<>();

					while (itr.hasNext()) {

						String line = itr.next();

						if (!line.isEmpty()) {

							result.add(line);

						}
					}
				}
			}

			if (p != null) {

				reader = new BufferedReader(new InputStreamReader(p.getInputStream()));

			} else {

				log.info("Android devicebuilder is returning null");
			}

		} catch (Exception e) {

			log.error("Error getting android device details: {}", e.getMessage());

		} finally {

			endProcess(p);
		}

		return reader;

	}

	private Process getProcessBuilderForAndroidDeviceDetails(String path) {

		Process p = null;

		try {

			if (System.getProperty("os.name").toLowerCase().contains("win")) {

				String[] commandArray = {ToolsPathUtil.getInstance().getWindowsAdbDirectory(), path};
				p = Runtime.getRuntime().exec(ToolsPathUtil.getInstance().getWindowsAdbDirectory() +" "+ path);
				
			} else if (System.getProperty("os.name").toLowerCase().contains("mac")) {

				ProcessBuilder builder = new ProcessBuilder("/bin/bash", "-c",
						ToolsPathUtil.getInstance().getMacAdbDirectory() + " " + path);

				builder.redirectErrorStream(true);

				p = builder.start();
			}
			else if (System.getProperty("os.name").toLowerCase().contains("lin")) {
				ProcessBuilder builder = new ProcessBuilder("bash", "-c",
						ToolsPathUtil.getInstance().getLinuxAdbDirectory() + " " + path);
				builder.redirectErrorStream(true);
				p = builder.start();
			}
		} catch (IOException e) {

			log.error("Error while starting the builder process for android device details {} ", e.getMessage());

		}

		waitForProcess(p);

		return p;
	}

}
