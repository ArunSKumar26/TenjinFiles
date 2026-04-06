package com.yethi.tenjin.appium.util;

import java.io.File;

import com.yethi.tenjin.sdk.exceptions.AutException;

/**
 * This class provides file location paths in the system like exa. for Java,
 * Appium GUI Server, node, Android SDK, xcrun.
 * 
 * @author yethi
 *
 */
public class ToolsPathUtil {

	private static ToolsPathUtil instance;

	private static final String rootPath = System.getProperty("user.dir") + File.separator + "agent" + File.separator
			+ "runtime";

	private static final String rootAgentFolderPath = System.getProperty("user.dir") + File.separator + "agent";

	private ToolsPathUtil() {

	}

	/**
	 * 
	 * @return
	 */

	public String getBaseApkFolderPath() {

		StringBuilder sb = new StringBuilder();

		sb.append(rootPath);
		sb.append(File.separator);
		sb.append("baseApk");

		return sb.toString();
	}

	public String getBaseApkPath() {

		StringBuilder sb = new StringBuilder();

		sb.append(getBaseApkFolderPath());
		sb.append(File.separator);
		sb.append("base.apk");

		return sb.toString();
	}

	public static ToolsPathUtil getInstance() {

		if (instance == null)
			instance = new ToolsPathUtil();

		return instance;
	}

	/**
	 * 
	 * @return
	 */
	public String getAppiumPath() {

		if (System.getProperty("os.name").contains("Win")) {

			StringBuilder sb = new StringBuilder();

			sb.append(rootPath);

			sb.append(File.separator);
			sb.append("windowsArtifacts");
			sb.append(File.separator);
			sb.append("appium");
			sb.append(File.separator);
			sb.append("appiumWindows");
			sb.append(File.separator);
			sb.append("node_modules");
			sb.append(File.separator);
			sb.append("appium");
			sb.append(File.separator);
			sb.append("build");
			sb.append(File.separator);
			sb.append("lib");
			sb.append(File.separator);
			sb.append("main.js");

			return sb.toString();

		} else if (System.getProperty("os.name").contains("Mac")) {

			return this.getAppiumPathInMac();

		} else {
			return this.getAppiumPathInLinux();
		}
	}

	/**
	 * 
	 * @return
	 */
	public String getNodePath() {

		StringBuilder sb = new StringBuilder();
		if (System.getProperty("os.name").contains("Win")) {

			sb.append(rootPath);
			sb.append(File.separator);
			sb.append("windowsArtifacts");
			sb.append(File.separator);
			sb.append("node");
			sb.append(File.separator);
			sb.append("nodeWindows");
			sb.append(File.separator);
			sb.append("node.exe");

		} else if (System.getProperty("os.name").contains("Mac")) {

			String osArch = System.getProperty("os.arch");
			 
			sb.append(rootPath);
			sb.append(File.separator);
			sb.append("macArtifacts");
			sb.append(File.separator);
			sb.append("node");
			sb.append(File.separator);
			sb.append("nodeMac");
			sb.append(File.separator);
 
			if (osArch.contains("aarch64") || osArch.contains("arm64")) {
				sb.append("nodeARM64");
			} else if (osArch.contains("x86_64") || osArch.contains("amd64")) {
				sb.append("nodeX64");
			}
 
			sb.append(File.separator);
			sb.append("bin");
			sb.append(File.separator);
			sb.append("node");

		} else if (System.getProperty("os.name").contains("Linux")) {
			sb.append(rootPath);
			sb.append(File.separator);
			sb.append("linuxArtifacts");
			sb.append(File.separator);
			sb.append("node");
			sb.append(File.separator);
			sb.append("nodeLinux");
			sb.append(File.separator);
			sb.append("bin");
			sb.append(File.separator);
			sb.append("node");

		}
		return sb.toString();
	}

	public String getLogPath() {

		StringBuilder sb = new StringBuilder();
		sb.append(rootPath);
		sb.append(File.separator);
		sb.append("appiumlogs.log");

		return sb.toString();

	}

	public String getMobileChromeDriverPath() {

		StringBuilder sb = new StringBuilder();

		String osName = System.getProperty("os.name");

		if (osName.contains("Win")) {
			
			sb.append(rootAgentFolderPath);
			sb.append(File.separator);
			sb.append("drivers");
			sb.append(File.separator);
			sb.append("mobile");
			sb.append(File.separator);
			sb.append("browser-driver");
			sb.append(File.separator);
			sb.append("chromedriver.exe");

		} else if (osName.contains("Mac")) {
			
			sb.append(rootAgentFolderPath);
			sb.append(File.separator);
			sb.append("drivers");
			sb.append(File.separator);
			sb.append("mobile");
			sb.append(File.separator);
			sb.append("browser-driver");
			sb.append(File.separator);
			sb.append("./chromedriver");
		}

		return sb.toString();

	}

	/**
	 * 
	 * @return
	 */
	public String getJavaHomeInWindows() {

		StringBuilder sb = new StringBuilder();

		sb.append(System.getProperty("user.dir"));
		sb.append(File.separator);
		sb.append("jre");
		sb.append(File.separator);
		sb.append("jre_windows");

		return sb.toString();
	}

	public String getJavaHomeInMac() {
		 
		String osArch = System.getProperty("os.arch");
 
		StringBuilder sb = new StringBuilder();
		sb.append(System.getProperty("user.dir"));
		sb.append(File.separator);
		sb.append("jre");
		sb.append(File.separator);
		sb.append("jre_mac");
		sb.append(File.separator);
 
		if (osArch.contains("aarch64") || osArch.contains("arm64")) {
			sb.append("jre_mac_ARM64");
 
		} else if (osArch.contains("x86_64") || osArch.contains("amd64")) {
			sb.append("jre_mac_x64");
		}
 
		return sb.toString();
	}

	public String getJavaHomeInLinux() {

		StringBuilder sb = new StringBuilder();

		sb.append(System.getProperty("user.dir"));
		sb.append(File.separator);
		sb.append("jre");
		sb.append(File.separator);
		sb.append("jre_linux");

		return sb.toString();
	}

	/**
	 * 
	 * @return
	 */
	public String getAndroidSdkRootPathForWindows() {

		StringBuilder sb = new StringBuilder();

		sb.append(rootPath);
		sb.append(File.separator);
		sb.append("windowsArtifacts");
		sb.append(File.separator);
		sb.append("android");
		sb.append(File.separator);
		sb.append("androidWindows");

		return sb.toString();

	}

	public String getWindowsAdbDirectory() {

		StringBuilder sb = new StringBuilder();

		sb.append(rootPath);
		sb.append(File.separator);
		sb.append("windowsArtifacts");
		sb.append(File.separator);
		sb.append("android");
		sb.append(File.separator);
		sb.append("androidWindows");
		sb.append(File.separator);
		sb.append("platform-tools");
		sb.append(File.separator);
		sb.append("adb.exe");

		return sb.toString();
	}

	public String getLinuxAdbDirectory() {

		StringBuilder sb = new StringBuilder();

		sb.append(rootPath);
		sb.append(File.separator);
		sb.append("linuxArtifacts");
		sb.append(File.separator);
		sb.append("androidLinux");
		sb.append(File.separator);
		sb.append("android-sdk");
		sb.append(File.separator);
		sb.append("platform-tools");
		sb.append(File.separator);
		sb.append("./adb");

		return sb.toString();

	}

	public String getAAPTDirectory() {
		 
		StringBuilder sb = new StringBuilder();
 
		String osName = System.getProperty("os.name");
 
		if (osName.contains("Win")) {
			sb.append(rootPath);
			sb.append(File.separator);
			sb.append("windowsArtifacts");
			sb.append(File.separator);
			sb.append("android");
			sb.append(File.separator);
			sb.append("androidWindows");
			sb.append(File.separator);
			sb.append("build-tools");
			sb.append(File.separator);
			sb.append("35.0.0");
			sb.append(File.separator);
			sb.append("aapt.exe");
 
		} else if (osName.contains("Mac")) {
 
			sb.append(rootPath);
			sb.append(File.separator);
			sb.append("macArtifacts");
			sb.append(File.separator);
			sb.append("android");
			sb.append(File.separator);
			sb.append("androidMac");
			sb.append(File.separator);
			sb.append("build-tools");
			sb.append(File.separator);
			sb.append("33.0.1");
			sb.append(File.separator);
			sb.append("./aapt");
 
		} else if (osName.contains("Linux")) {
			
			sb.append(rootPath);
			sb.append(File.separator);
			sb.append("linuxArtifacts");
			sb.append(File.separator);
			sb.append("android");
			sb.append(File.separator);
			sb.append("androidLinux");
			sb.append(File.separator);
			sb.append("build-tools");
			sb.append(File.separator);
			sb.append("33.0.1");
			sb.append(File.separator);
			sb.append("./aapt");
		}
 
		return sb.toString();
 
	}

	/**
	 * 
	 * @return
	 */
	public String getPlatformToolsDirectory() {

		StringBuilder sb = new StringBuilder();

		sb.append(rootPath);
		sb.append(File.separator);
		sb.append("windowsArtifacts");
		sb.append(File.separator);
		sb.append("android");
		sb.append(File.separator);
		sb.append("androidWindows");
		sb.append(File.separator);
		sb.append("platform-tools");

		return sb.toString();

	}

	/**
	 * 
	 * @return
	 */
	public String getXcrunPath() {

		StringBuilder sb = new StringBuilder();

		sb.append(rootPath);
		sb.append(File.separator);
		sb.append("ios");
		sb.append(File.separator);
		sb.append("xcrun");

		return sb.toString();

	}

	/**
	 * 
	 * @return
	 */
	public String getIdeviceinstallerPath() {

		StringBuilder sb = new StringBuilder();

		sb.append(rootPath);

		sb.append(File.separator);
		sb.append("macArtifacts");
		sb.append(File.separator);
		sb.append("ideviceinstaller");
		sb.append(File.separator);
		sb.append("ideviceinstaller");

		return sb.toString();

	}

	/**
	 * 
	 * @return
	 */

	public String getPlatformToolsDirectoryInMac() {

		StringBuilder sb = new StringBuilder();

		sb.append(rootPath);
		sb.append(File.separator);
		sb.append("macArtifacts");
		sb.append(File.separator);
		sb.append("android");
		sb.append(File.separator);
		sb.append("androidMac");
		sb.append(File.separator);
		sb.append("platform-tools");

		return sb.toString();

	}

	/**
	 * 
	 * @return
	 */
	public String getMacAdbDirectory() {

		StringBuilder sb = new StringBuilder();

		sb.append(rootPath);
		sb.append(File.separator);
		sb.append("macArtifacts");
		sb.append(File.separator);
		sb.append("android");
		sb.append(File.separator);
		sb.append("androidMac");
		sb.append(File.separator);
		sb.append("platform-tools");
		sb.append(File.separator);
		sb.append("./adb");

		return sb.toString();

	}

	/**
	 * 
	 * @return
	 */
	public String getAppiumPathInMac() {

		StringBuilder sb = new StringBuilder();

		sb.append(rootPath);
		sb.append(File.separator);
		sb.append("macArtifacts");
		sb.append(File.separator);
		sb.append("appium");
		sb.append(File.separator);
		sb.append("appiumMac");
		sb.append(File.separator);
		sb.append("node_modules");
		sb.append(File.separator);
		sb.append("appium");
		sb.append(File.separator);
		sb.append("build");
		sb.append(File.separator);
		sb.append("lib");
		sb.append(File.separator);
		sb.append("main.js");

		return sb.toString();

	}

	/**
	 * 
	 * @return
	 */
	public String getAndroidSdkRootInMac() {

		StringBuilder sb = new StringBuilder();

		sb.append(rootPath);
		sb.append(File.separator);
		sb.append("macArtifacts");
		sb.append(File.separator);
		sb.append("android");
		sb.append(File.separator);
		sb.append("androidMac");
		return sb.toString();

	}

	public String getAppiumPathInLinux() {

		StringBuilder sb = new StringBuilder();

		sb.append(rootPath);
		sb.append(File.separator);
		sb.append("linuxArtifacts");
		sb.append(File.separator);
		sb.append("appiumLinux");
		sb.append(File.separator);
		sb.append("node_modules");
		sb.append(File.separator);
		sb.append("appium");
		sb.append(File.separator);
		sb.append("build");
		sb.append(File.separator);
		sb.append("lib");
		sb.append(File.separator);
		sb.append("main.js");

		return sb.toString();

	}

	/**
	 * 
	 * @return
	 */
	public String getIosConfigApp() {

		StringBuilder sb = new StringBuilder();

		sb.append(rootPath);
		sb.append(File.separator);
		sb.append("ios");
		sb.append(File.separator);
		sb.append("ios");
		return sb.toString();
	}

	public String getApkfilePath() throws Exception {

		File directoryPath = new File(ToolsPathUtil.getInstance().getAutomationApkFolder());
		String[] contents = directoryPath.list();

		if (contents.length > 0) {
			return directoryPath + File.separator + contents[0];
		}

		throw new Exception("Please install apk on device or palce apk file in agent->runtime->apk folder.");
	}

	public String getAutomationApkFolder() {
		StringBuilder sb = new StringBuilder();

		sb.append(rootPath);
		sb.append(File.separator);
		sb.append("apk");

		return sb.toString();
	}

	public String getAPKFileName() {
		File directoryPath = new File(ToolsPathUtil.getInstance().getAutomationApkFolder());
		String[] contents = directoryPath.list();
		if (contents == null || contents.length == 0) {
			throw new AutException(
					"No APK files found. Please install the APK on the device or place the APK file in the agent->runtime->apk folder.");
		}
		File apkFile = new File(directoryPath, contents[0]);
		if (!apkFile.exists() || !apkFile.isFile()) {
			throw new AutException("Invalid APK file path: " + apkFile.getAbsolutePath());
		}
		return apkFile.getName();
	}

	public String getAndroidSdkRootInLinux() {
		StringBuilder sb = new StringBuilder();
		sb.append(rootPath);
		sb.append(File.separator);
		sb.append("linuxArtifacts");
		sb.append(File.separatorChar);
		sb.append("androidLinux");
		sb.append(File.separatorChar);
		sb.append("android-sdk");
		return sb.toString();
	}

}