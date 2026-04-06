package com.yethi.tenjin.plugins;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;

import org.springframework.stereotype.Component;

import com.yethi.tenjin.utilities.AgentProperties;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class DesktopExecutionServerUtil {
	String isDesktop = AgentProperties.getProperty("tenjin.desktop.enable");
	long processIdOfExecutionServer = -1;

	@PostConstruct
	public void intiateExecutionServer() {

		if (Boolean.valueOf(isDesktop)) {

			/**
			 * start the execution server....
			 * 
			 */
			this.launchExe(launchExecutionServer());

		}
	}

	@PreDestroy
	public void terminateExecutionServer() throws InterruptedException, IOException {

		/**
		 * if it true the turn of the server...
		 * 
		 */
		if (Boolean.valueOf(isDesktop)) {

			if(processIdOfExecutionServer!=0) {
				Process process = Runtime.getRuntime().exec(
		                "taskkill /F /PID " + processIdOfExecutionServer);
				BufferedReader reader = new BufferedReader(
		                new InputStreamReader(process.getInputStream())
		            );
		            String line;
		            while ((line = reader.readLine()) != null) {
		                System.out.println(line);
		            }

		            process.waitFor();
				log.info("DesktopExecution Server has been terminated..");
			}

			}
		}

	

	public void launchExe(String exePath) {
		try {
			ProcessBuilder processBuilder;
			processBuilder = new ProcessBuilder(exePath);
			processBuilder.redirectErrorStream(true); // Merge error stream with output stream
			Process process = processBuilder.start();
			processIdOfExecutionServer = process.pid();
			log.info("Started process with PID: " + processIdOfExecutionServer);
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	public String launchExecutionServer() {
		final String basePath = System.getProperty("user.dir") + File.separator + "agent" + File.separator
				+ "desktoputils" + File.separator + "DesktopAutomationAPI.exe";

		return basePath;

	}

}
