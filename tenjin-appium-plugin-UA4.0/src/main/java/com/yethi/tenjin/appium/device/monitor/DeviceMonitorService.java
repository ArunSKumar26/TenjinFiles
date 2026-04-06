package com.yethi.tenjin.appium.device.monitor;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import com.yethi.tenjin.Device;
import com.yethi.tenjin.appium.device.model.DevicePerformanceData;
import com.yethi.tenjin.utilities.AgentProperties;
import com.yethi.tenjin.utilities.JsonUtils;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DeviceMonitorService implements Runnable {

	private DeviceMonitorRegistry deviceMonitorRegistry;

	@Autowired
	private RestTemplate restTemplate;

	private Device device;

	private String periodId;

	private final int interval = 500;

	public DeviceMonitorService(Device device, String periodId, DeviceMonitorRegistry deviceMonitorRegistry) {

		this.device = device;

		this.periodId = periodId;

		this.deviceMonitorRegistry = deviceMonitorRegistry;

	}

	@Override
	public void run() {

		if (device.getPlatform().equalsIgnoreCase("android")) {

			MonitoringDataCollector collector = MonitoringDataCollectorFactory
					.create(device.getPlatform().toLowerCase());
			// periodId = UUID.randomUUID().toString();
			while (deviceMonitorRegistry.isDeviceBeingMonitoried(device.getDeviceId())
					|| deviceMonitorRegistry.isExecutionDevice(device.getDeviceId())) {

				DevicePerformanceData data = collector.collect(device, periodId);
				data.setPeriodId(periodId);
				sendPerormanceDataToServer(data);
				wait(interval);
			}

			log.info("Monitoring has been stopped for period : {} ", periodId);
			sendPErformanceDataCaptureStoppedStatus(periodId);

		} else {
			log.debug("Device performance monitoring is under development for iOS devices");
		}
	}

	private void wait(int interval) {
		try {
			Thread.sleep(interval);
		} catch (Exception ignore) {
		}
	}

	private void sendPerormanceDataToServer(DevicePerformanceData data) {
		log.info("Data{} ", data);
		sendPerformanceDataResponse(data);
	}

	public void sendPerformanceDataResponse(DevicePerformanceData devicePerformanceData) {
		
		

		try {
			RestTemplate restTemplate = new RestTemplate();

			String instanceId = AgentProperties.getProperty("tenjin.instanceid");

			String serverHostName = AgentProperties.getProperty("tenjin.host");
			String automationToken = AgentProperties.getProperty("tenjin.automation.token");

			String url = serverHostName + "/api/remote-agent/performanceDatacommand/response";

			HttpHeaders headers = new HttpHeaders();

			headers.set("X-INS-ID", instanceId);
			headers.set("Authorization", automationToken);

			headers.setContentType(MediaType.APPLICATION_JSON);

			HttpEntity<DevicePerformanceData> postData = new HttpEntity<>(devicePerformanceData,headers);

			ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, postData, String.class);

			log.info("Successfully updated period status to COMPLETED for period {} ", periodId);

		} catch (Exception e) {

			log.warn(e.getMessage());
		}

		/*
		 * 
		 * 
		 * 
		 * 
		 * 
		 * 
		 * try {
		 * 
		 * HttpClient client = HttpClient.newHttpClient();
		 * 
		 * HttpRequest request = null; String instanceId =
		 * AgentProperties.getProperty("tenjin.instanceid"); if
		 * (!StringUtils.isBlank(instanceId)) {
		 * 
		 * String serverHostName = AgentProperties.getProperty("tenjin.host");
		 * 
		 * request = HttpRequest.newBuilder() .uri(URI.create(serverHostName +
		 * "/api/remote-agent/performanceDatacommand/response")) .header("Content-Type",
		 * "application/json").header("X-INS-ID", instanceId) .header("Authorization",
		 * AgentProperties.getProperty("tenjin.automation.token"))
		 * .POST(HttpRequest.BodyPublishers.ofString(JsonUtils.toJson(
		 * devicePerformanceData))).build(); }
		 * 
		 * HttpResponse<String> clientResponse = client.send(request,
		 * HttpResponse.BodyHandlers.ofString());
		 * 
		 * log.info("Response: {} : {}", clientResponse.statusCode(),
		 * clientResponse.body());
		 * 
		 * } catch (InterruptedException | IOException e) {
		 * 
		 * log.warn(e.getMessage()); }
		 */
	}

	public void sendPErformanceDataCaptureStoppedStatus(String periodId) {
		try {
			RestTemplate restTemplate = new RestTemplate();

			String instanceId = AgentProperties.getProperty("tenjin.instanceid");

			String serverHostName = AgentProperties.getProperty("tenjin.host");
			String automationToken = AgentProperties.getProperty("tenjin.automation.token");

			String url = serverHostName + "/api/remote-agent/device/period/" + periodId + "/setStatus/completed";

			HttpHeaders headers = new HttpHeaders();

			headers.set("X-INS-ID", instanceId);
			headers.set("Authorization", automationToken);

			headers.setContentType(MediaType.APPLICATION_JSON);

			HttpEntity<String> postData = new HttpEntity<>(headers);

			ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.PUT, postData, String.class);

			log.info("Successfully updated period status to COMPLETED for period {} ", periodId);

		} catch (Exception e) {

			log.warn(e.getMessage());
		}

	}

}
