package com.yethi.tenjin;

import java.net.InetAddress;
import java.net.UnknownHostException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import com.yethi.tenjin.tasks.model.AgentHandshakeRequest;
import com.yethi.tenjin.tasks.model.ErrorResponse;
import com.yethi.tenjin.tasks.service.AppiumGetDeviceSchedulerService;
import com.yethi.tenjin.utilities.AgentProperties;
import com.yethi.tenjin.utilities.JsonUtils;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class ServerHandshakeHandler implements ApplicationListener<ApplicationReadyEvent> {

	@Autowired
	private RestTemplate restTemplate;

	@Autowired
	private CommandPoller commandPoller;

	@Autowired
	private AppiumGetDeviceSchedulerService appiumGetDeviceSchedulerService;

	@Value("${tenjin.agent.version}")
	String agentVesrion;

	public void initServerHandShake() {

		boolean pollingEnabled = Boolean.parseBoolean(AgentProperties.getProperty("polling.enabled"));
		if (!pollingEnabled) {
			return;
		}

		if (!doHandshake()) {
			log.error("AGENT IS TERMINATING. PLEASE FIX YOUR SETUP AND START THE AGENT AGAIN.");
			log.error("For any assistance, please contact Tenjin Support.");
			System.exit(1);
		}
	}

	private boolean doHandshake() {
		String token = AgentProperties.getProperty("tenjin.automation.token");
		String hostName = AgentProperties.getProperty("tenjin.host");
		String instanceId = AgentProperties.getProperty("tenjin.instanceid");
		restTemplate.getMessageConverters().add(new MappingJackson2HttpMessageConverter());

		String apiEndpoint = hostName + "/api/agent_commands";

		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		headers.set("Authorization", "Bearer " + token);

		// Added for tenjinonline starts
		if (!StringUtils.isBlank(instanceId)) {
			headers.set("X-INS-ID", instanceId);
			apiEndpoint = hostName + "/api/remoteagent/agent_commands";
		}
		// Added for tenjinonline ends
		AgentHandshakeRequest request = new AgentHandshakeRequest();
		request.setHostName(getHostName());
		request.setPort(AgentProperties.getProperty("agent.port"));
		request.setOsType(System.getProperty("os.name"));

		request.setVersion(agentVesrion);
		log.info("Agent version is {}", agentVesrion);
		HttpEntity<AgentHandshakeRequest> entity = new HttpEntity<>(request, headers);

		try {
			restTemplate.postForEntity(apiEndpoint, entity, Object.class);
			log.info("Handshake successful!");
			log.info("Connected to Tenjin server at {}", hostName);
			return true;
		} catch (HttpClientErrorException e) {
			log.error("Handshake with server failed");
			ErrorResponse errorResponse = parseError(e.getMessage());
			if (errorResponse != null) {
				log.error(errorResponse.getMessage());
			} else {
				log.error(e.getMessage());
			}

			String licenseErrorMsg = "AGENT LIMIT EXCEEDED. UPGRADE YOUR LICENSE TO ADD MORE AGENTS.";

			if (e.getMessage().contains(licenseErrorMsg)) {
				log.error(licenseErrorMsg);
			}

			return false;
		} catch (ResourceAccessException e) {
			log.error(
					"Error during handshake. The Server seems unavailable at {}. Please ensure Tenjin Server is running.",
					hostName);
			return false;
		} catch (Exception e) {
			log.error("Error occurred during server handshake: ", e);
			return false;
		}

	}

	private ErrorResponse parseError(String message) {
		try {
			return JsonUtils.fromJson(message, ErrorResponse.class);
		} catch (Exception e) {
			return null;
		}
	}

	private static String getHostName() {

		if (System.getProperty("os.name").toLowerCase().contains("win")) {
			return System.getenv("COMPUTERNAME");
		} else {

			String hostName = System.getenv("HOSTNAME");

			if (hostName == null || hostName.isEmpty()) {
				try {
					hostName = InetAddress.getLocalHost().getHostName();
				} catch (UnknownHostException e) {
					log.error("Couldn't get hostname for the system.");
					hostName = "Unknown Host";
				}
			}
			return hostName;
		}
	}

	@Override
	public void onApplicationEvent(ApplicationReadyEvent event) {

		initServerHandShake();

		commandPoller.init();

		appiumGetDeviceSchedulerService.init();

	}

}
