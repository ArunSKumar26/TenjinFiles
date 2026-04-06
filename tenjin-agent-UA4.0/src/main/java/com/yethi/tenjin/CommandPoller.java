package com.yethi.tenjin;

import java.time.Duration;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import com.yethi.tenjin.sdk.plugins.PluginType;
import com.yethi.tenjin.sdk.tasks.TaskType;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskRequest;
import com.yethi.tenjin.tasks.model.AgentCommandDto;
import com.yethi.tenjin.tasks.model.ErrorResponse;
import com.yethi.tenjin.tasks.service.TasksService;
import com.yethi.tenjin.utilities.AgentProperties;
import com.yethi.tenjin.utilities.JsonUtils;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class CommandPoller {

	@Autowired
	private TasksService tasksService;

	@Autowired
	private RestTemplate restTemplate;

	private final TaskScheduler scheduler;

	private final boolean pollingEnabled;

	public CommandPoller() {
		this.scheduler = new ThreadPoolTaskScheduler();
		pollingEnabled = Boolean.parseBoolean(AgentProperties.getProperty("polling.enabled"));
		((ThreadPoolTaskScheduler) scheduler).initialize();
	}

	public void init() {
		if (pollingEnabled) {
			log.info("Polling is enabled. Tasks will be polled from the server");
			scheduler.scheduleWithFixedDelay(this::pollServer, Duration.ofSeconds(5));
		} else {
			log.info("Polling is disabled. Server will push tasks to this agent.");
		}
	}

	public void pollServer() {
		String token = AgentProperties.getProperty("tenjin.automation.token");
		String hostName = AgentProperties.getProperty("tenjin.host");

		restTemplate.getMessageConverters().add(new MappingJackson2HttpMessageConverter());
		String apiEndpoint = hostName + "/api/agent_commands";

		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		headers.set("Authorization", "Bearer " + token);

		String instanceId = AgentProperties.getProperty("tenjin.instanceid");

		if (!StringUtils.isBlank(instanceId)) {
			headers.set("X-INS-ID", instanceId);
			apiEndpoint = hostName + "/api/remoteagent/agent_commands";
		}

		log.debug("Checking for tasks");

		HttpEntity<String> entity = new HttpEntity<>(headers);
		try {
			ResponseEntity<AgentCommandDto> response = restTemplate.exchange(apiEndpoint, HttpMethod.GET, entity,
					AgentCommandDto.class);
			AgentCommandDto command = response.getBody();

			if (command != null) {
				log.info("Received command {}", command.getId());
				initiateCommandExecution(command);
			}

		} catch (HttpClientErrorException e) {
			log.error("Handshake with server failed");
			ErrorResponse errorResponse = parseError(e.getMessage());
			if (errorResponse != null) {
				log.error(errorResponse.getMessage());
			}
			if (e.getMessage().contains("Invalid Automation Token. Please verify your Tenjin Agent Registration")) {
				log.info(
						"Terminating Agent due to invalid Automation Token. Please verify your Tenjin Agent Registration.");
				System.exit(0);
			} else {
				log.error(e.getMessage());
			}
		} catch (ResourceAccessException e) {
			log.error("Error during handshake. The Server seems unavailable at " + hostName
					+ ". Please ensure Tenjin Server is running.");
		} catch (Exception e) {
			log.error("Error occurred during server handshake: ", e);
		}
	}

	private void initiateCommandExecution(AgentCommandDto command) {
		ExecuteTaskRequest request = null;
		if (!StringUtils.isEmpty(command.getCommandData())) {
			request = JsonUtils.fromJson(command.getCommandData(), ExecuteTaskRequest.class);
			request.setCommandId(command.getId());
		} else {
			request = new ExecuteTaskRequest();
		}

		if (request.getType().equalsIgnoreCase(TaskType.LAUNCH.task)) {
			tasksService.launchSeleniumSessionAndInformServer(request);
		} else if (request.getType() != null && (request.getType().equalsIgnoreCase(TaskType.CLOSE_BROWSER.task)
				|| request.getType().equalsIgnoreCase(TaskType.END_SESSION.task)
				|| request.getType().equalsIgnoreCase(TaskType.ABORT.task))) {
			tasksService.abortTaskAndInformServer(request);
		} else {
			log.info("Starting task {}", request.getType());
			tasksService.runTask(request);
		}
	}

	private ErrorResponse parseError(String message) {
		try {
			return JsonUtils.fromJson(message, ErrorResponse.class);
		} catch (Exception e) {
			return null;
		}
	}

}
