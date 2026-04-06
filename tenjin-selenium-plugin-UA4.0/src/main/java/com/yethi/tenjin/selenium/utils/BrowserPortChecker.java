package com.yethi.tenjin.selenium.utils;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.Socket;
import java.util.List;

public class BrowserPortChecker {

	public static boolean isPortOpen(String host, int port) {
		try (Socket socket = new Socket(host, port)) {
			return true;
		} catch (Exception e) {
			return false;
		}
	}

	public static String getProcessUsingPort(int port) {
		String os = System.getProperty("os.name").toLowerCase();
		List<String> command;

		if (os.contains("win")) {
			try {
				// Step 1: Get PID from netstat
				ProcessBuilder netstatBuilder = new ProcessBuilder("cmd.exe", "/c", "netstat -ano | findstr :" + port);
				Process netstatProcess = netstatBuilder.start();

				BufferedReader reader = new BufferedReader(new InputStreamReader(netstatProcess.getInputStream()));
				String line;
				String pid = null;

				while ((line = reader.readLine()) != null) {
					line = line.trim();
					String[] parts = line.split("\\s+");
					if (parts.length >= 5 && parts[1].endsWith(":" + port)) {
						pid = parts[4]; // PID is the last column
						break;
					}
				}
				netstatProcess.waitFor();

				if (pid != null) {
					// Step 2: Get process name from tasklist
					ProcessBuilder tasklistBuilder = new ProcessBuilder("cmd.exe", "/c",
							"tasklist /FI \"PID eq " + pid + "\"");
					Process tasklistProcess = tasklistBuilder.start();

					BufferedReader taskReader = new BufferedReader(
							new InputStreamReader(tasklistProcess.getInputStream()));
					while ((line = taskReader.readLine()) != null) {
						line = line.toLowerCase();
						if (line.contains("chrome")||line.contains("google")) {
							return "chrome";
						} else if (line.contains("msedge") || line.contains("microsoftedge")) {
							return "edge";
						}
					}
					tasklistProcess.waitFor();
				}

			} catch (Exception e) {
				e.printStackTrace();
			}
		} else if (os.contains("mac") || os.contains("nix") || os.contains("nux")) {
			command = List.of("bash", "-c", "lsof -i :" + port + " | grep LISTEN");
			try {
				ProcessBuilder builder = new ProcessBuilder(command);
				Process process = builder.start();

				BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
				String line;
				while ((line = reader.readLine()) != null) {
					line = line.toLowerCase();
					if (line.contains("chrome")||line.contains("google")) {
						return "chrome";
					} else if (line.contains("msedge") || line.contains("microsoft")) {
						return "edge";
					}
				}
				process.waitFor();
			} catch (Exception e) {
				e.printStackTrace();
			}
		} else {
			return "Unsupported OS";
		}

		return "unknown";

	}

	public static void main(String[] args) {
		int port = 9222; // Example port (e.g., DevTools for Chrome/Edge)
		String host = "localhost";

		if (isPortOpen(host, port)) {
			String process = getProcessUsingPort(port);
			switch (process) {
			case "chrome":
				System.out.println(" Chrome is using port " + port);
				break;
			case "edge":
				System.out.println(" Edge is using port " + port);
				break;
			case "unknown":
				System.out.println(" Port " + port + " is open, but not used by Chrome or Edge.");
				break;
			default:
				System.out.println(" Could not determine process for port " + port);
			}
		} else {
			System.out.println(" Port " + port + " is closed.");
		}
	}
}
