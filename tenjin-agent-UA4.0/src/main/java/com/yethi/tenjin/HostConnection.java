package com.yethi.tenjin;

import java.net.URI;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.sdk.tasks.models.AgentCommandResult;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskRequest;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskResponse;
import com.yethi.tenjin.tasks.exception.InternalServerException;
import com.yethi.tenjin.utilities.AgentProperties;
import com.yethi.tenjin.utilities.AgentSingletonUtill;
import com.yethi.tenjin.utilities.JsonUtils;

import jakarta.annotation.PostConstruct;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

/**
 * @author Virupaksha.VT
 *
 */

@Component
@Slf4j
public class HostConnection {

	@Setter
	private String callBackUri;
	@Setter
	private String token;

	private String serverHostName;
	private String automationToken;

	@Autowired
	private RestTemplate restTemplate;

	@PostConstruct
	public void initialize() {
		this.automationToken = AgentProperties.getProperty("tenjin.automation.token");
		this.serverHostName = AgentProperties.getProperty("tenjin.host");
	}

	public void sendResponseToServer(ExecuteTaskResponse response) {
		
		//log.info(JsonUtils.toJson(response));

		restTemplate.getMessageConverters().add(new MappingJackson2HttpMessageConverter());

		boolean pollingEnabled = Boolean.parseBoolean(AgentProperties.getProperty("polling.enabled"));
		try {

			String apiEndpoint = (pollingEnabled) ? this.getApiEndPointPath(callBackUri) : callBackUri;

			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			headers.set("AccessToken", token);

			HttpEntity<ExecuteTaskResponse> entity = new HttpEntity<>(response, headers);

			restTemplate.postForEntity(apiEndpoint, entity, String.class);
			log.info("Successfully sent data to server");
		} catch (Exception e) {
			log.error("error sending data to server", e);
			throw new InternalServerException(e.getMessage());
		}
	}

	public void sendResponseToServer(ExecuteTaskResponse response, long taskId, long commandId,
			ExecuteTaskRequest request) {
        
		AgentCommandResult result = new AgentCommandResult();
		result.setTaskId(taskId);
		result.setId(commandId);
		result.setResponse(response);
		//log.info(JsonUtils.toJson(response));
		restTemplate.getMessageConverters().add(new MappingJackson2HttpMessageConverter());
		String apiEndpoint = serverHostName + "/api/agent_commands/result";

		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		headers.set("Authorization", automationToken);

		String instanceId = StringUtils.trim(AgentProperties.getProperty("tenjin.instanceid"));

		try {
			if (!StringUtils.isBlank(instanceId)) {

				if (request.getType().equals("abort")) {

					response.setType(request.getType());

					response.setTaskId(request.getTaskId());

				}
//added to handle the startup failing
				if ((response.getResult() == ActionResult.F
						&& (response.getData() != null && !response.getData().contains("startTime")))) {

					response.setData(null);

				}

				response.setDataSetId(request.getDataSetId());

				response.setInstanceId(instanceId);

				headers.set("X-INS-ID", instanceId);

				apiEndpoint = serverHostName + "/api/remoteagent/agent_commands/result";

				// uncomment for the live update processing and comment for the bulk update
                
				HttpEntity<ExecuteTaskResponse> entity = new HttpEntity<>(response, headers);
				log.info(JsonUtils.toJson(response));
				// uncomment for the bulk update and comment for the live update

				// HttpEntity<AgentCommandResult> entity = new HttpEntity<>(result, headers);
				restTemplate.postForEntity(apiEndpoint, entity, String.class);

			} else {
				//log.info(JsonUtils.toJson(result));
				HttpEntity<AgentCommandResult> entity = new HttpEntity<>(result, headers);

				restTemplate.postForEntity(apiEndpoint, entity, String.class);

			}

			log.info("Successfully sent data to server");
		} catch (HttpClientErrorException e) {
			log.error("Error sending result to server");
			log.error("The server returned {}", e.getStatusCode());
			log.error("Full stack trace: ", e);
		} catch (Exception e) {
			log.error("error sending data to server", e);
			throw new InternalServerException(e.getMessage());
		}
	}

	public void sendConnectedDeviceListToServer(ExecuteTaskResponse response) {

		if (response.getData().equals("[]"))
			return;

		restTemplate.getMessageConverters().add(new MappingJackson2HttpMessageConverter());
		String agentTokenId = AgentProperties.getProperty("tenjin.automation.token");
		String apiEndpoint = serverHostName + "/api/remoteagent01/" + agentTokenId + "/devices";

		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		headers.set("Authorization", automationToken);

		String instanceId = StringUtils.trim(AgentProperties.getProperty("tenjin.instanceid"));

		/* Added for TenjinOnline starts */
		if (!StringUtils.isBlank(instanceId)) {
			headers.set("X-INS-ID", instanceId);
		} else {
			return;
		}
		/* Added for TenjinOnline ends */

		HttpEntity<String> entity = new HttpEntity<>(response.getData(), headers);

		try {
			restTemplate.postForEntity(apiEndpoint, entity, String.class);
			log.debug("Successfully sent connected device list to server");
		} catch (HttpClientErrorException e) {
			log.error("Error sending connected device list to server");
			log.error("The server returned {}", e.getStatusCode());
			log.error("Full stack trace: ", e);
		} catch (Exception e) {
			log.error("error sending data to server", e);
//				throw new InternalServerException(e.getMessage());
		}
	}

	private String getApiEndPointPath(String apiEndpoint) throws Exception {

		try {
			return serverHostName + new URI(apiEndpoint).getPath();
		} catch (Exception e) {
			log.error("Error occured while getting URI path. Please check the callbackURI format. {}", e.getMessage());
			throw new InternalServerException(
					"Error occured while getting URI path. Please check the callbackURI format.");
		}

	}

}
