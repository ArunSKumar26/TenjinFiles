package com.yethi.tenjin.appium.device.monitor;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.apache.commons.lang3.StringUtils;

import com.yethi.tenjin.Device;
import com.yethi.tenjin.appium.device.model.DevicePerformanceData;
import com.yethi.tenjin.appium.device.model.ShellCommandResponse;
import com.yethi.tenjin.appium.util.ToolsPathUtil;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class AndroidMonitoringDataCollector implements MonitoringDataCollector {

	@Override
	public DevicePerformanceData collect(Device device, String periodId) {
		
		String deviceId = null;
		if (device.getDeviceId().contains("emulator")) {
			String[] deviceIdArray = device.getDeviceId().split("-");
			deviceId = deviceIdArray[0] + "-" + deviceIdArray[1];
		} else {
			deviceId = device.getDeviceId();
		}
		return startPerformanceDataCapture(deviceId, periodId, device.getOsVersion());
	}

	public DevicePerformanceData startPerformanceDataCapture(String deviceId, String periodId, String osVersion) {

		// cpuCores = this.getCpuCores(deviceId);
		int version = Integer.parseInt(osVersion.split(Pattern.quote("."))[0]);
		if (version == 5 || version == 6) {
			String cpuUsageCmd = "shell top -m 25";
			return getPerformanceDetailsForLegacyVesrions(deviceId, periodId, 2, cpuUsageCmd);
		} else if (version == 7) {
			String cpuUsageCmd = "shell top -m25 -o %CPU -k CPU";
			return getPerformanceDetailsForLegacyVesrions(deviceId, periodId, 4, cpuUsageCmd);
		} else if (version == 8 || version == 9) {
			String cpuUsageCmd = "shell top -s9 -o %CPU";
			return getPerformanceDetails(deviceId, periodId, cpuUsageCmd);
		} else if (version >= 10) {
			String cpuUsageCmd = "shell top -m25 -o %CPU -k CPU";
			return getPerformanceDetails(deviceId, periodId, cpuUsageCmd);
		}
		return null;

	}

	public DevicePerformanceData getPerformanceDetails(String deviceId, String periodId, String cpuUsageCmd) {

		List<String> reader = filterAndroidDeviceDetails("-s " + deviceId + " " + cpuUsageCmd).getResult();
		DevicePerformanceData pd = new DevicePerformanceData();
		// connectedDeviceService.destroyProcess();
		Iterator<String> itr = reader.iterator();

		float sum = 0;
		while (itr.hasNext()) {
			String currentLine = itr.next();
			if (currentLine.contains("Mem:")) {
				pd.setMemoryUsed(this.procesMemory(currentLine));
			} else if (currentLine.contains("%CPU")) {
				while (itr.hasNext()) {
					String cpuline = itr.next();
					cpuline = cpuline.replace("", "").replace("[", "").replace("1m", "").replace("m", "");

					if (!cpuline.isEmpty() && !cpuline.contains("HJTasks") && !cpuline.contains("Me")
							&& !cpuline.contains("Swap") && !cpuline.contains("CPU") && !cpuline.contains("user")) {
						try {
							sum = sum + Float.parseFloat(cpuline);
						} catch (Exception e) {
							log.error("Error while capturing performance details  {} ", e.getMessage());
						}
					}
				}
				sum = sum / getCpuCores(deviceId);
				pd.setCpuData(Double.valueOf(String.format("%.2f", sum)));
				pd.setDeviceId(deviceId);
				pd.setPeriodId(periodId);
				pd.setBatteryInfo(this.processBatteryLevel(deviceId));
				break;
			}

		}
		pd.setCapturedTime(LocalDateTime.now());
		return pd;

	}

	@SuppressWarnings("unused")
	public DevicePerformanceData getPerformanceDetailsForLegacyVesrions(String deviceId, String periodId, int CPU_INDEX,
			String cpuUsageLegacyCmd) {
		double sum = 0;
		List<String> result = filterAndroidDeviceDetails("-s " + deviceId + " " + cpuUsageLegacyCmd).getResult();
		List<String> cpuData = result;
		DevicePerformanceData pd = new DevicePerformanceData();
		for (int i = 0; i < result.size(); i++) {

			String currentLine = result.get(i);
			if (currentLine.contains("PID")) {
				cpuData.remove(i);

				CPU_INDEX = getIndexForCpu(currentLine, CPU_INDEX);
				for (int j = 2; j < result.size(); j++) {
					String cpuline = null;
					cpuline = cpuData.get(j);
					if (!cpuline.isEmpty()) {
						sum = sum + Float.parseFloat(
								this.removeEmtyVal(cpuline.trim().split(" ")).get(CPU_INDEX).replace("%", " "));
					}
					sum = sum / getCpuCores(deviceId);
					pd.setCpuData(Double.valueOf(String.format("%.2f", sum)));
					pd.setDeviceId(deviceId);
					pd.setPeriodId(periodId);
					pd.setBatteryInfo(this.processBatteryLevel(deviceId));
					sum = 0;
					break;
				}

			} else {
				cpuData.remove(i);
			}
		}
		pd.setCapturedTime(LocalDateTime.now());
		pd.setMemoryUsed(processMemoryForLegacyVersions(deviceId));
		return pd;

	}

	private double processMemoryForLegacyVersions(String deviceId) {
		String ramUsageLegacyCmd = "shell dumpsys meminfo | grep -E 'Used RAM'";
		Stream<String> reader = filterAndroidDeviceDetails("-s " + deviceId + " " + ramUsageLegacyCmd).getReader()
				.lines().limit(5);
		Iterator<String> itr = reader.iterator();
		String line = null;
		line = itr.next();
		line = StringUtils.trim(line.split(Pattern.quote("("))[0].split(":")[1].replace(",", ""));
		if (line.contains("kB")) {
			line = line.replace("kB", "");
		} else {
			line = line.trim();
			line = line.replace("K", "");
		}
		return Double.valueOf(line) / 1000;
	}

	private int getIndexForCpu(String currentLine, int CPU_INDEX) {
		int count = 0;
		String[] headers = currentLine.trim().split(" ");
		for (int i = 0; i < headers.length; i++) {
			if (!headers[i].isEmpty()) {
				count += 1;
				if (headers[i].contains("%")) {
					CPU_INDEX = count - 1;
					break;
				}
			}
		}
		return CPU_INDEX;
	}

	public List<String> removeEmtyVal(String[] array) {
		List<String> validArray = new ArrayList<>();
		for (int i = 0; i < array.length; i++) {
			if (!array[i].isEmpty()) {
				validArray.add(array[i]);
			}
		}
		return validArray;
	}

	private float getCpuCores(String deviceId) {
		float count = 0;
		String cpuCoresCmd = "shell cat /proc/cpuinfo | grep 'processor'";
		Stream<String> reader = filterAndroidDeviceDetails("-s " + deviceId + " " + cpuCoresCmd).getReader().lines()
				.limit(50);
		Iterator<String> itr = reader.iterator();
		while (itr.hasNext()) {
			if (!itr.next().isEmpty()) {
				count = count + 1;
			}
		}
		return count;
	}

	private double procesMemory(String currentLine) {
		String[] mem = currentLine.split(",")[1].split(" ");
		return Double.valueOf(String.format("%.2f", Double.valueOf(mem[2].toLowerCase().replace("k", "")) / 1000));
	}

	private double processBatteryLevel(String deviceId) {

		String batteryInfoCmd = "shell dumpsys battery | grep -E 'level'";
		Stream<String> reader = filterAndroidDeviceDetails("-s " + deviceId + " " + batteryInfoCmd).getReader().lines()
				.limit(5);
		try

		{
			Iterator<String> itr = reader.iterator();
			String line = itr.next();
			line = StringUtils.trim(line.split(":")[1]);
			return Double.valueOf(String.format("%.0f", Double.valueOf(line)));
		} catch (Exception e) {
			// TODO: handle exception
		}
		return 0;
	}

	public ShellCommandResponse filterAndroidDeviceDetails(String path) {

		ShellCommandResponse cmdResposne = new ShellCommandResponse();

		List<String> result = new ArrayList<>();

		BufferedReader reader = null;
		try {
			Process p = getProcessBuilderForAndroidDeviceDetails(path);

			if (path.contains("top")) {

				reader = new BufferedReader(new InputStreamReader(p.getInputStream()));

				Iterator<String> itr = reader.lines().limit(50).iterator();
				while (itr.hasNext()) {
					String line = itr.next();
					if (!line.isEmpty()) {
						result.add(line);
					}
				}
				p.destroy();
			}
			reader = new BufferedReader(new InputStreamReader(p.getInputStream()));
		} catch (Exception e) {

			e.printStackTrace();
		}
		cmdResposne.setResult(result);
		cmdResposne.setReader(reader);
		return cmdResposne;

	}

	public Process getProcessBuilderForAndroidDeviceDetails(String path) {

		String MacOs_ADB_DIRECTORY = ToolsPathUtil.getInstance().getMacAdbDirectory();
		String WINDOWS_ADB_DIRECTORY = ToolsPathUtil.getInstance().getWindowsAdbDirectory();
		String LINUX_ADB_DIRECTORY = ToolsPathUtil.getInstance().getLinuxAdbDirectory();

		Process p = null;

		try {

			if (System.getProperty("os.name").toLowerCase().contains("win")) {

				p = Runtime.getRuntime().exec(WINDOWS_ADB_DIRECTORY + " " + path);

			} else if (System.getProperty("os.name").toLowerCase().contains("mac")) {

				ProcessBuilder builder = new ProcessBuilder("/bin/bash", "-c", MacOs_ADB_DIRECTORY + " " + path);

				builder.redirectErrorStream(true);
				p = builder.start();

			} else if (System.getProperty("os.name").toLowerCase().contains("lin")) {

				ProcessBuilder builder = new ProcessBuilder("bash", "-c", LINUX_ADB_DIRECTORY + " " + path);

				builder.redirectErrorStream(true);
				p = builder.start();
			}
		} catch (IOException e) {
			log.error("Error while starting the builder process for android device details {} ", e.getMessage());
		}

		return p;
	}

}
