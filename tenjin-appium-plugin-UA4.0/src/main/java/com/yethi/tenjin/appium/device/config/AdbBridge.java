package com.yethi.tenjin.appium.device.config;

import java.io.File;
import com.android.ddmlib.AndroidDebugBridge;
import com.yethi.tenjin.appium.util.ToolsPathUtil;
import com.yethi.tenjin.utilities.PathUtil;
import lombok.extern.slf4j.Slf4j;

/**
 * This class provides the AdbBridge instance handling.
 * 
 * @author yethi
 *
 */

@Slf4j
public class AdbBridge {

	private AndroidDebugBridge adbInstance;

	private boolean bridgeInitialized = false;

	/**
	 * To create the adb bridge
	 */
	public void createBridge() {

		if (!bridgeInitialized) {

			log.info("Initialising Android Bridge");

			AndroidDebugBridge.initIfNeeded(false);

			adbInstance = AndroidDebugBridge.createBridge(getAdbFile().getAbsolutePath(), true);

			this.waitForAdbInitialization();

			bridgeInitialized = true;
		}
	}

	/**
	 * To close the adb bridge
	 */

	public void closeBridge() {

		try {

			if (bridgeInitialized) {

				log.info("Closing Android Bridge");

				AndroidDebugBridge.disconnectBridge();

				AndroidDebugBridge.terminate();

				bridgeInitialized = false;

				adbInstance = null;

			}

		} catch (Exception e) {

			log.error(e.getMessage(), e);

		}
	}

	/**
	 * To get the adb instance
	 * 
	 * @return AndroidDebugBridge
	 */
	public AndroidDebugBridge getADBInstance() {

		return adbInstance;

	}

	/**
	 * To get the adb file path
	 * 
	 * @return File
	 */
	public File getAdbFile() {

		String os = System.getProperty("os.name").toUpperCase();

		String adbToolPath = null;

		if (os.startsWith("WIN")) {

			adbToolPath = ToolsPathUtil.getInstance().getWindowsAdbDirectory();

		} else {

			adbToolPath = ToolsPathUtil.getInstance().getMacAdbDirectory();

		}

		return new File(adbToolPath);
	}

	/**
	 * To start the ADB
	 */
	
	private void waitForAdbInitialization() {

		byte retries = 0;

		while (!adbInstance.hasInitialDeviceList()) {

			log.debug("Waiting for initial list of device .....");

			try {

				Thread.sleep(100L);

				retries++;

			} catch (InterruptedException interruptedException) {

				Thread.currentThread().interrupt();

				log.warn("Interrupted while waiting for initial device list from ADB");
			}

			if (retries == 40) {

				log.warn("Timed out while waiting for initial device list from ADB");

				break;
			}
		}
	}

}
