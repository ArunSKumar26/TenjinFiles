package com.yethi.tenjin.appium.device.config;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.apache.commons.lang3.StringUtils;

import com.yethi.tenjin.Device;
import com.yethi.tenjin.appium.device.model.TestApplication;
import com.yethi.tenjin.appium.util.ToolsPathUtil;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class InstalledApplicationService {

	private String AAPT_x86_PATH = null;
	private String AAPT_x64_PATH = null;
	private String AAPT_32_BIT_PUSH_COMMAND = null;
	private String AAPT_64_BIT_PUSH_COMMAND = null;
	private static final String AAPT_32_BIT_INSTALL_COMMAND = " shell chmod 0777 /data/local/tmp/aapt_x86";
	private static final String AAPT_64_BIT_INSTALL_COMMAND = " shell chmod  0777 /data/local/tmp/aapt_x64";
	private static final String AAPT_32_BIT_BADGING_COMMAND = "/data/local/tmp/aapt_x86 d badging";
	private static final String AAPT_64_BIT_BADGING_COMMAND = " shell  /data/local/tmp/aapt_x64 d badging ";

	private static final String LIST_APK_DIRECTORY_COMMAND = " shell pm list packages  -f";

	private static final String[] LIST_APP_PACKAGES_COMMAND_ARRAY = { "shell", "pm", "list packages -3" };

	private String WINDOWS_ADB_DIRECTORY = null;
	private String MACBOOK_ADB_DIRECTORY = null;
	private String LINUX_ADB_DIRECTORY = null;
	private String CURRENT_ADB_DIRECTORY = null;

	private boolean aapt32 = true;

	private void setPaths() {
		MACBOOK_ADB_DIRECTORY = ToolsPathUtil.getInstance().getMacAdbDirectory();
		WINDOWS_ADB_DIRECTORY = ToolsPathUtil.getInstance().getWindowsAdbDirectory();
//		LINUX_ADB_DIRECTORY = ToolsPathUtil.getInstance().getLinuxAdbDirectory();
//		AAPT_x86_PATH = ToolsPathUtil.getInstance().getWindowsAAPTDirectory() + "aapt_x86";
//		AAPT_x64_PATH = ToolsPathUtil.getInstance().getWindowsAAPTDirectory() + "aapt_x64";
//		AAPT_32_BIT_PUSH_COMMAND = " push " + AAPT_x86_PATH + " /data/local/tmp";
//		AAPT_64_BIT_PUSH_COMMAND = " push " + AAPT_x64_PATH + " /data/local/tmp";
	}

	public List<TestApplication> getInstalledApplications(Device device) throws Exception {

		List<TestApplication> installedApps = new ArrayList<>(1);

		if (device.getPlatform().equalsIgnoreCase("android")) {
			installedApps.addAll(getAndroidApplications(device.getDeviceId()));

		} else if (device.getPlatform().equalsIgnoreCase("ios")) {
			installedApps.addAll(getiOSApps(device.getDeviceId()));
		}

		return installedApps;
	}

	private List<TestApplication> getAndroidApplications(String deviceId) throws Exception {

		setPaths();

		if (System.getProperty("os.name").toLowerCase().contains("win")) {
			CURRENT_ADB_DIRECTORY = WINDOWS_ADB_DIRECTORY;

		} else if (System.getProperty("os.name").toLowerCase().contains("mac")) {
			CURRENT_ADB_DIRECTORY = MACBOOK_ADB_DIRECTORY;

		} else if (System.getProperty("os.name").toLowerCase().contains("lin")) {
			CURRENT_ADB_DIRECTORY = LINUX_ADB_DIRECTORY;
		}

//		installAAPT(deviceId);
		Process getAppProcess = null;
		BufferedReader reader = null;

		List<TestApplication> applicationList = new ArrayList<>(1);

		try {

			String[] commandArray = { CURRENT_ADB_DIRECTORY, "-s", deviceId };
			String[] finalCommandArray = concatenateStringArrays(commandArray, LIST_APP_PACKAGES_COMMAND_ARRAY);

			getAppProcess = Runtime.getRuntime().exec(finalCommandArray);
			getAppProcess.waitFor();

			reader = new BufferedReader(new InputStreamReader(getAppProcess.getInputStream()));
			String line = "";
			String packageName = "";

			line = reader.readLine();
			while (line != null) {

				if (line.contains("package")) {
					packageName = line.replace("package:", "");

					TestApplication app = getAndroidApps(deviceId, packageName);

					if (!app.getApplicationName().isEmpty()) {
						applicationList.add(app);
					}
				}
				line = reader.readLine();
			}

			aapt32 = true;
			return applicationList;

		} catch (Exception e) {
			log.error(" {}", e.getMessage());
			throw new Exception("Error in getting List of application.");

		} finally {
			reader.close();
			getAppProcess.destroy();
		}
	}

	public static String[] concatenateStringArrays(String[]... arrays) {
		return Stream.of(arrays).flatMap(Arrays::stream).toArray(String[]::new);
	}

	private void getPullTheApkToLocal(String deviceId, String packageName) {

		Process getAppProcess = null;
		BufferedReader reader = null;

		String apkLocalPath = null;

		try {
			String[] apkPathCommand = { CURRENT_ADB_DIRECTORY, "-s", deviceId, "shell", "pm path", packageName };

			getAppProcess = Runtime.getRuntime().exec(apkPathCommand);
			getAppProcess.waitFor();

			reader = new BufferedReader(new InputStreamReader(getAppProcess.getInputStream()));

			String line = null;

			while ((line = reader.readLine()) != null) {

				if (line.startsWith("package:")) {
					apkLocalPath = line.split("package:")[1];
					break;
				}
			}

			if (apkLocalPath != null) {
				String[] apkPullToLocalCommand = { CURRENT_ADB_DIRECTORY, "-s", deviceId, "pull", apkLocalPath,
						ToolsPathUtil.getInstance().getBaseApkFolderPath() };

				getAppProcess = Runtime.getRuntime().exec(apkPullToLocalCommand);
				getAppProcess.waitFor();
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	private String getAppLabel(String apkDirectory, String deviceId, String grepKeyword) {

//		String[] aapt32BitCommandArray = {CURRENT_ADB_DIRECTORY , "-s", deviceId, "shell" , "/data/local/tmp/aapt_x86 d badging", apkDirectory,
//				"|", "grep", grepKeyword};

		String[] aapt32BitCommandArray = { ToolsPathUtil.getInstance().getAAPTDirectory(), "dump", "badging",
				ToolsPathUtil.getInstance().getBaseApkPath() };

		String[] aapt64BitCommandArray = null;

//		String[] aapt64BitCommandArray = {CURRENT_ADB_DIRECTORY , "-s", deviceId, "shell",  "/data/local/tmp/aapt_x64 d badging", apkDirectory,
//				"|","grep", grepKeyword};

		String label = "";
		try {
			if (aapt32) {
				label = runAAPT(aapt32BitCommandArray, grepKeyword);

//				if (label.equalsIgnoreCase("")) {
//					label = runAAPT(aapt64BitCommandArray, grepKeyword);
//
//					if (label.equalsIgnoreCase("")) {
//						aapt32 = true;
//						return label;
//					} else {
//						aapt32 = false;
//						return label;
//					}
//
//				} else {
//					aapt32 = true;
//				}

			} else {
				label = runAAPT(aapt64BitCommandArray, grepKeyword);
			}

		} catch (NullPointerException e) {
			log.debug("Error while fetching app label {} ", e.getMessage());
			e.printStackTrace();
		}

		return label;
	}

	private String runAAPT(String[] aaptCommand, String grepKeyword) {

		Process appLabelProcess = null;

		try {

			appLabelProcess = Runtime.getRuntime().exec(aaptCommand);	
//			appLabelProcess.waitFor();

		} catch (Exception e) {
			e.printStackTrace();
		}
//		finally {
//			appLabelProcess.destroy();
//		}
		return getLabel(grepKeyword, appLabelProcess);
	}

	private String getApplicationLabel(String apkDirectory, String deviceId, String grepKeyword) {

		String[] aaptCommand = { ToolsPathUtil.getInstance().getAAPTDirectory(), "dump", "badging",
				ToolsPathUtil.getInstance().getBaseApkPath() };

		String label = "";
		try {
			label = getLabelProcesed(aaptCommand, grepKeyword);

		} catch (NullPointerException e) {
			log.debug("Error while fetching app label {} ", e.getMessage());
			e.printStackTrace();
		}

		return label;
	}

	private String getLabelProcesed(String[] aaptCommand, String grepKeyword) {

		Process appLabelProcess = null;

		try {

			appLabelProcess = Runtime.getRuntime().exec(aaptCommand);
//			appLabelProcess.waitFor();

		} catch (Exception e) {
			e.printStackTrace();
		}
//		finally {
//			appLabelProcess.destroy();
//		}
		return getLabel(grepKeyword, appLabelProcess);
	}

	private String getLabel(String grepKeyword, Process appLabelProcess) {

		String label = "";
		String line = "";

		try {

			BufferedReader reader = new BufferedReader(new InputStreamReader(appLabelProcess.getInputStream()));

			while ((line = reader.readLine()) != null) {
				if (line.contains(grepKeyword)) {
					if (grepKeyword.toLowerCase().contains("launch")) {
						label = line.split("'")[1];
					} else {
						label = line.replace(grepKeyword, "").replace("'", "").trim();
					}

				} else if (line.contains(grepKeyword.replace("'", ""))) {
					String[] l = line.split(":")[1].split("icon")[0].split("=");
					label = l[0].replace("'", "").trim();
				}
			}

		} catch (IOException e) {
			log.error("Error while getting label : ", e.getMessage());

		} finally {
			try {
				if (appLabelProcess != null) {
					appLabelProcess.destroy();
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

		return label;

	}

	private String getApkDirectory(String deviceId, String packageName) {

		Process getAndroidAppsProcess = null;
		String apkDirectory = null;

		try {

			String[] commandArray = { CURRENT_ADB_DIRECTORY, "-s", deviceId, "shell", "pm", "list packages -f", "|",
					"grep", packageName };

			getAndroidAppsProcess = Runtime.getRuntime().exec(commandArray);

			BufferedReader reader = new BufferedReader(new InputStreamReader(getAndroidAppsProcess.getInputStream()));

			String line = null;
			while ((line = reader.readLine()) != null) {
				if (line.contains(packageName)) {

					String[] arr = line.split("=");
					if (!arr[arr.length - 1].equalsIgnoreCase(packageName)) {
						continue;
					}

					String removeText = "=" + packageName;
					apkDirectory = line.split(":")[1].replace(removeText, "").trim();
					break;
				}
			}

		} catch (IOException e) {
			log.debug("Error while fetching apk directory {} ", e.getMessage());
			e.printStackTrace();
		} finally {
			getAndroidAppsProcess.destroy();
		}

		return apkDirectory;
	}

	private TestApplication getAndroidApps(String deviceId, String packageName) {

		getPullTheApkToLocal(deviceId, packageName);

		String apkDirectory = getApkDirectory(deviceId, packageName);

		TestApplication app = new TestApplication();
//		app.setApplicationName(getAppLabel(apkDirectory, deviceId, "application-label:"));
		app.setApplicationName(getApplicationLabel(apkDirectory, deviceId, "application-label:"));
		app.setPackageName(packageName);
		app.setLaunchActivityName(getLauncherActivity(deviceId, apkDirectory, packageName));

		return app;
	}

	public String getLauncherActivity(String deviceId, String apkDirectory, String packageName) {

//		String apkDirectory = getApkDirectory(deviceId, packageName);

//		String launchActivityName = getAppLabel(apkDirectory, deviceId, "launchable-activity:");
		String launchActivityName = getApplicationLabel(apkDirectory, deviceId, "launchable-activity:");

		if (StringUtils.isBlank(launchActivityName)) {
			Process launcherActivtyProcess = null;

			try {
//				launcherActivtyProcess = Runtime.getRuntime().exec( CURRENT_ADB_DIRECTORY + " -s " + deviceId + " shell pm dump " + packageName
//						+ " | grep -A 1 MAIN" );
				String[] commandArray = { CURRENT_ADB_DIRECTORY, "-s", deviceId + "shell", "pm", "dump" + packageName,
						" | grep -A 1 MAIN" };

				launcherActivtyProcess = Runtime.getRuntime().exec(commandArray);

				BufferedReader reader = new BufferedReader(
						new InputStreamReader(launcherActivtyProcess.getInputStream()));

				String line = null;
				while ((line = reader.readLine()) != null) {
					if (line.contains(packageName)) {
						for (String word : line.split(" ")) {
							if (word.contains(packageName)) {
								launchActivityName = word.replace(packageName + "/", "").trim();
								break;
							}
						}
						break;
					}
				}

			} catch (IOException e) {
				log.debug("Error while fetching launcher activity {} ", e.getMessage());
				e.printStackTrace();
			} finally {
				launcherActivtyProcess.destroy();
			}
		}

		return launchActivityName;
	}

	private void installAAPT(String deviceId) {

		Process push_32bit_Process = null;
		Process install_32bit_Process = null;

		try {
			String[] commandArray = { CURRENT_ADB_DIRECTORY, " -s" + deviceId + AAPT_32_BIT_PUSH_COMMAND };
			push_32bit_Process = Runtime.getRuntime().exec(commandArray);
			processStop(push_32bit_Process);

		} catch (Exception e) {
			log.warn("Thread interrupted while installing aapt ", e);
			Thread.currentThread().interrupt();
		}

		try {
			String[] commandArray = { CURRENT_ADB_DIRECTORY, " -s" + deviceId + AAPT_64_BIT_PUSH_COMMAND };
			push_32bit_Process = Runtime.getRuntime().exec(commandArray);
			processStop(push_32bit_Process);

		} catch (IOException e) {
			log.warn("Thread interrupted while installing aapt ", e);
			Thread.currentThread().interrupt();
		}

		try {
			String[] commandArray = { CURRENT_ADB_DIRECTORY, " -s" + deviceId + AAPT_32_BIT_INSTALL_COMMAND };
			install_32bit_Process = Runtime.getRuntime().exec(commandArray);
			processStop(install_32bit_Process);

		} catch (IOException e) {
			log.warn("Thread interrupted while installing aapt ", e);
			Thread.currentThread().interrupt();
		}

		try {
			String[] commandArray = { CURRENT_ADB_DIRECTORY, " -s" + deviceId + AAPT_64_BIT_INSTALL_COMMAND };
			install_32bit_Process = Runtime.getRuntime().exec(commandArray);
			processStop(install_32bit_Process);

		} catch (IOException e) {
			log.warn("Thread interrupted while installing aapt ", e);
			Thread.currentThread().interrupt();
		}

	}

	private void processStop(Process process) {

		while (process.isAlive()) {
			try {
				Thread.sleep(1000);
			} catch (InterruptedException e) {
				log.warn("Thread interrupted while installing aapt {} ", e.getMessage());
				Thread.currentThread().interrupt();
			}
		}

		process.destroy();
	}

	public List<TestApplication> getiOSApps(String deviceId) {

		String ideviceinstallerPath = ToolsPathUtil.getInstance().getIdeviceinstallerPath();

		getPermissionForFiles(ideviceinstallerPath);

		ProcessBuilder builder = new ProcessBuilder("zsh", "-c", ideviceinstallerPath + " -l");
		builder.redirectErrorStream(true);
		Process getiOSAppsProcess = null;

		try {
			getiOSAppsProcess = builder.start();
			getiOSAppsProcess.waitFor();
		} catch (Exception e) {
			log.debug("Error while starting the process for getting iOS Apps : {}", e.getMessage());
			e.printStackTrace();
		}

		BufferedReader r = new BufferedReader(new InputStreamReader(getiOSAppsProcess.getInputStream()));
		Stream<String> lines = r.lines();
		return filteriOSApps(lines);
	}

	private List<TestApplication> filteriOSApps(Stream<String> lines) {

		ArrayList<String> apps = (ArrayList<String>) lines.collect(Collectors.toList());

		List<TestApplication> appList = new ArrayList<>();

		for (int i = 1; i < apps.size(); i++) {

			String[] app = apps.get(i).replace("\"", "").split(",");

			TestApplication application = new TestApplication();
			application.setApplicationName(app[2].trim());
			application.setBundleId(app[0]);
			appList.add(application);
		}

		return appList;

	}

	private void getPermissionForFiles(String path) {

		try {

			ProcessBuilder builder = new ProcessBuilder("chmod", "755", path);
			builder.redirectErrorStream(true);
			Process getPermission = null;

			try {
				getPermission = builder.start();
				getPermission.waitFor();
			} catch (IOException e) {
				log.debug("Error while starting the process for getting iOS devices : {}", e.getMessage());
				e.printStackTrace();
			}

//			BufferedReader r = new BufferedReader(new InputStreamReader(getPermission.getInputStream()));
//		
//			Stream<String> lines = r.lines();
//			processiOSdevicesOutput(lines);

		} catch (Exception e) {
			log.info("Exception in the access permission ...");
		}

	}

}
