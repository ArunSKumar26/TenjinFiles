/**
 * 
 */
package com.yethi.tenjin.selenium.utils;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.util.concurrent.TimeUnit;

import com.yethi.tenjin.sdk.exceptions.LearnerException;
import com.yethi.tenjin.utilities.PathUtil;

import lombok.extern.slf4j.Slf4j;

/**
 * @author Virupaksha.VT
 *
 */

@Slf4j
public class TenjinProxyServer {

	private static final String PID_FILE = "proxy-pid.txt";
	private static final String BACKUP_PID_FILE = "proxy-pid-backup.txt";

	private static TenjinProxyServer serverInstance;

	private boolean isRunning;

	private TenjinProxyServer() {
	}

	public static TenjinProxyServer getInstance() {

		if (serverInstance == null) {
			serverInstance = new TenjinProxyServer();

			Runtime.getRuntime().addShutdownHook(new Thread(() -> {
				serverInstance.stopProcess();
			}));

			return serverInstance;
		}

		return serverInstance;
	}

	public void start() {

		Process process;

		try {

			String os = System.getProperty("os.name").toLowerCase();
			String jreExecutable;

			String jre = PathUtil.getInstance().getRootPath() + File.separator + "jre" + File.separator + "bin";
			String proxyJar = PathUtil.getInstance().getExtensionPath() + File.separator + "tenjin-proxy.jar";

			ProcessBuilder pb = new ProcessBuilder();

			if (os.contains("win")) {
				jreExecutable = "javaw.exe";
				jre = jre + File.separator + jreExecutable;
				pb.command("\"" + jre + "\"", "-jar", "\"" + proxyJar + "\"");
			} else {
				jreExecutable = "java";
				jre = jre + File.separator + jreExecutable;
				pb.command(jre, "-jar", proxyJar);
			}

			process = pb.start();

			BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
			String line;
			while ((line = reader.readLine()) != null) {
				if (line.contains("Starting to accept connections")) {
					process.getInputStream().close();
					process.getOutputStream().close();
					process.getErrorStream().close();
					isRunning = true;
					break;
				}
			}

			writePidToFile(process);

			log.info("Proxy server started. PID written to " + PID_FILE);

			// Wait for the process to exit and then cleanup
//			int exitCode = process.waitFor();
//
//			if (exitCode == 0)

		} catch (IOException e) {
			log.error(e.getMessage());
			throw new LearnerException("Failed to start proxy server.");
		}

	}

	public void stop() {

		if (isRunning)
			this.stopProcess();

	}

	private void stopProcess() {
		try {

			String pid = readPidFromFile();

			if (pid != null) {
				stopProcessByPid(pid);

				this.isRunning = false;

				clearPidFromFile();
			} else {
				log.warn("Unable to determine PID from file.");
			}
		} catch (IOException e) {
			log.error(e.getMessage());
		}
	}

	private void writePidToFile(Process process) {
		int maxAttempts = 3;
		int attempt = 0;

		while (attempt < maxAttempts) {
			FileLock lock = null;

			try (FileOutputStream fos = new FileOutputStream(PID_FILE); FileChannel channel = fos.getChannel()) {

				lock = channel.tryLock();
				if (lock != null) {
					try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(fos))) {
						writer.write(String.valueOf(getProcessId(process)));
					}

					backupPidToFile(String.valueOf(getProcessId(process)));

					break;
				} else {
					log.warn("Unable to acquire lock for PID file. Retrying...");
				}
			} catch (IOException e) {
				log.error(e.getMessage());
			} finally {
				if (lock != null && lock.isValid()) {
					try {
						lock.release();
					} catch (IOException e) {
						log.error(e.getMessage());
					}
				}
			}

			try {
				Thread.sleep(1000);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			}

			attempt++;
		}
	}

	private String readPidFromFile() throws IOException {
		try (FileInputStream fis = new FileInputStream(PID_FILE); FileChannel channel = fis.getChannel()) {

			FileLock lock = channel.tryLock(0, Long.MAX_VALUE, true);

			if (lock != null) {
				try (BufferedReader reader = new BufferedReader(new InputStreamReader(fis))) {
					return reader.readLine();
				} finally {
					if (lock != null && lock.isValid()) {
						try {
							lock.release();
						} catch (IOException e) {
							log.warn(e.getMessage());
						}
					}
				}
			} else {
				log.warn("Unable to acquire lock for PID file.");
			}
		} catch (FileNotFoundException e) {
			log.warn(e.getMessage());
		}
		return null;
	}

	private void stopProcessByPid(String pid) throws IOException {
		String os = System.getProperty("os.name").toLowerCase();

		try {
			ProcessBuilder processBuilder;
			if (os.contains("win")) {

				processBuilder = new ProcessBuilder("taskkill", "/F", "/PID", pid);
			} else {

				processBuilder = new ProcessBuilder("kill", "-9", pid);
			}

			Process stopProcess = processBuilder.start();
			stopProcess.waitFor(5, TimeUnit.SECONDS);

			log.warn("Process with PID " + pid + " stopped successfully.");
		} catch (InterruptedException e) {
			log.error(e.getMessage());
			Thread.currentThread().interrupt();
		}
	}

	private void backupPidToFile(String pid) {
		try (BufferedWriter writer = new BufferedWriter(new FileWriter(BACKUP_PID_FILE))) {
			writer.write(pid);
		} catch (IOException e) {
			log.warn(e.getMessage());
		}
	}

	private void clearPidFromFile() {
		try (FileOutputStream fos = new FileOutputStream(PID_FILE); FileChannel channel = fos.getChannel();) {
			FileLock lock = channel.tryLock();
			if (lock != null) {
				try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(fos))) {
					writer.write("");
				} finally {
					if (lock != null && lock.isValid()) {
						try {
							lock.release();
						} catch (IOException e) {
							log.error(e.getMessage());
						}
					}
				}
			} else {
				log.warn("Unable to acquire lock for PID file (clearing).");
			}
		} catch (IOException e) {
			log.error(e.getMessage());
		}
	}

	private long getProcessId(Process process) {
		try {

			return process.pid();
		} catch (NoSuchMethodError e) {

			try {
				if (process.getClass().getName().equals("java.lang.UNIXProcess")) {
					java.lang.reflect.Field pidField = process.getClass().getDeclaredField("pid");
					pidField.setAccessible(true);
					return pidField.getLong(process);
				}
			} catch (Exception ex) {
				ex.printStackTrace();
			}
		}
		return -1;
	}

}
