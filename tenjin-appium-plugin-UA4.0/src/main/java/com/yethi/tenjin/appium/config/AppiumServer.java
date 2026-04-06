package com.yethi.tenjin.appium.config;

import java.io.File;
import java.io.IOException;
import java.net.ServerSocket;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import com.yethi.tenjin.appium.util.ToolsPathUtil;

import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

/**
 * Appium GUI Server's runtime session is handled.
 * 
 * @author Virupaksha.VT
 *
 */
@Slf4j
public class AppiumServer {

	@Getter
	private AppiumDriverLocalService appiumDriverLocalService;

	@Getter
	private int registeredPort;

	@Getter
	private boolean running = false;

	private static AppiumServer instance;

	@Getter
	private String appiumServerUrl;

	private String defaultIPAddress;

	private AppiumServer() {
		this.defaultIPAddress = "127.0.0.1";
	}

	public static AppiumServer getInstance() {

		if (instance == null) {

			instance = new AppiumServer();

			return instance;
		}

		return instance;

	}

	/**
	 * Starts the runtime Appium GUI server instance.
	 * 
	 */

	public boolean startAppium(boolean isChromeDriverAutoDownload) {

		if (getInstance().getAppiumDriverLocalService() != null && isRunning())
			return true;

		log.info("Starting appium server.................");

		try {
			File appiumFile = new File(ToolsPathUtil.getInstance().getAppiumPath());

			File nodePath = new File(ToolsPathUtil.getInstance().getNodePath());

			File logFile = new File(ToolsPathUtil.getInstance().getLogPath());

			this.registeredPort = this.getAvailablePort();

			appiumDriverLocalService = AppiumDriverLocalService
					.buildService(new AppiumServiceBuilder().withEnvironment(this.getEnvironmentVariables())
							.usingDriverExecutable(nodePath).withLogFile(logFile).usingPort(this.registeredPort)
							.withAppiumJS(appiumFile).withIPAddress(this.defaultIPAddress)
							.withArgument(GeneralServerFlag.LOG_LEVEL, "info").withTimeout(Duration.ofSeconds(120))
							.withArgument(() -> "--allow-insecure", "*:chromedriver_autodownload")
							.withArgument(() -> "--allow-cors"));

			this.appiumServerUrl = "http://" + this.defaultIPAddress + ":" + this.registeredPort;

			int count = 0;
			while (!appiumDriverLocalService.isRunning() && count < 5) {
				count++;
				try {
					appiumDriverLocalService.start();
					log.info("Appium server started on port {}:", this.registeredPort);
				} catch (Exception e) {
					log.info("Retrying to start Appium server... Attempt: " + count);
				}
				Thread.sleep(500);
			}

			running = appiumDriverLocalService.isRunning();
			return running;

		} catch (Exception e) {

			log.error(e.getMessage());

			running = false;

			Thread.currentThread().interrupt();
		}

		return false;
	}

	/**
	 * Stops the respective running Appium server instance.
	 * 
	 */
	public void stopAppium() {

		running = false;

		if (getInstance().getAppiumDriverLocalService().isRunning()) {

			getInstance().getAppiumDriverLocalService().stop();

			log.info("Stopped appium server..........");

			stopAdbProcess();

			stopNodeProcess();
		}
	}

	/**
	 * Stop the adb process
	 */

	private void stopAdbProcess() {

		String os = System.getProperty("os.name").toLowerCase();

		String command;

		if (os.contains("nix") || os.contains("nux") || os.contains("mac")) {
			// Linux or macOS
			command = "pkill -f adb";

		} else if (os.contains("win")) {
			// Windows
			command = "taskkill /f /im adb.exe";

		} else {

			log.warn("Unsupported operating system: " + os);

			return;
		}

		executeCommand(command, "ADB process");
	}

	/**
	 * Stop the node which running
	 */
	private void stopNodeProcess() {

		String os = System.getProperty("os.name").toLowerCase();

		String command;

		if (os.contains("nix") || os.contains("nux") || os.contains("mac")) {
			// Linux or macOS
			command = "pkill -f node";

		} else if (os.contains("win")) {
			// Windows
			command = "taskkill /f /im node.exe";

		} else {

			log.warn("Unsupported operating system: " + os);

			return;
		}

		executeCommand(command, "Node process");
	}

	/**
	 * 
	 * @param command
	 * @param processName
	 */

	private void executeCommand(String command, String processName) {

		try {

			Process process = Runtime.getRuntime().exec(command);

			int exitCode = process.waitFor();

			log.info(processName + " terminated with exit code: " + exitCode);

		} catch (IOException | InterruptedException e) {

			log.warn(e.getMessage());

			Thread.currentThread().interrupt();
		}
	}

	/**
	 * Runtime support environment are defined
	 * 
	 */
	private Map<String, String> getEnvironmentVariables() {

		Map<String, String> env = new HashMap<>();

		if (System.getProperty("os.name").contains("Win")) {

			env.put("ANDROID_SDK_ROOT", ToolsPathUtil.getInstance().getAndroidSdkRootPathForWindows());
			env.put("ANDROID_HOME", ToolsPathUtil.getInstance().getAndroidSdkRootPathForWindows());
			env.put("JAVA_HOME", ToolsPathUtil.getInstance().getJavaHomeInWindows());

		} else if (System.getProperty("os.name").contains("Mac")) {

			env.put("ANDROID_SDK_ROOT", ToolsPathUtil.getInstance().getAndroidSdkRootInMac());
			env.put("ANDROID_HOME", ToolsPathUtil.getInstance().getAndroidSdkRootInMac());
			env.put("JAVA_HOME", ToolsPathUtil.getInstance().getJavaHomeInMac());

		} else if (System.getProperty("os.name").contains("Lin")) {

			env.put("ANDROID_SDK_ROOT", ToolsPathUtil.getInstance().getAndroidSdkRootInLinux());
			env.put("ANDROID_HOME", ToolsPathUtil.getInstance().getAndroidSdkRootInLinux());
			env.put("JAVA_HOME", ToolsPathUtil.getInstance().getJavaHomeInLinux());

		}

		return env;
	}

	/**
	 * Getting active running port.
	 */
	private int getAvailablePort() {

		int port = 0;

		try (ServerSocket serverSocket = new ServerSocket(port);) {

			port = serverSocket.getLocalPort();

		} catch (IOException e) {

			log.error("Failed to identify avialable free port beacuase {}", e.getMessage());

		}

		return port;
	}

}
