package com.yethi.tenjin.tasks.service;

import java.util.Map;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import com.yethi.tenjin.HostConnection;
import com.yethi.tenjin.sdk.plugins.PluginType;
import com.yethi.tenjin.sdk.tasks.Task;
import com.yethi.tenjin.sdk.tasks.TaskType;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskRequest;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskResponse;
import com.yethi.tenjin.tasks.PluginFactory;
import com.yethi.tenjin.utilities.JsonUtils;

import lombok.extern.slf4j.Slf4j;

/**
 * @author Virupaksha.VT
 *
 */
@Slf4j
@Service
@Lazy
public class SeleniumAutomationService {

	private String extensionTaskId;

	private final PluginFactory pluginFactory;

	private final HostConnection hostConnection;

//	private final TasksService tasksService;

	public SeleniumAutomationService(PluginFactory pluginFactory, HostConnection hostConnection) {
		this.pluginFactory = pluginFactory;
		this.hostConnection = hostConnection;
//		this.tasksService = tasksService;
	}

	public ExecuteTaskResponse launchApplication(ExecuteTaskRequest request, Task task) {
//		boolean pollingEnabled = Boolean.parseBoolean(AgentProperties.getProperty("polling.enabled"));
//		if(!pollingEnabled) {
		try {
			hostConnection.setCallBackUri(request.getHost().getCallBackUri());
			hostConnection.setToken(request.getHost().getToken());
		} catch (Exception e) {
			// TODO: handle exception
		}
//		}else{
//			String serverHostName = AgentProperties.getProperty("tenjin.host");
//			hostConnection.setCallBackUri(serverHostName + "/api/public/metadata/persist");
//		}
		extensionTaskId = String.valueOf(request.getTaskId());
		log.info("Initialized plugin {}", request.getPlugin());
		return task.execute(request);
	}

	public ExecuteTaskResponse addexetentionElement(ExecuteTaskRequest request, Task task) {
		log.info("Initialized plugin {}", request.getPlugin());
		return task.execute(request);
	}

	public String extension(String data, Map<String, Task> taskPluginMap) {

		try {

			ExecuteTaskRequest request = JsonUtils.fromJson(data, ExecuteTaskRequest.class);

			request.setPlugin(PluginType.SELENIUM.plugin);

//			Task task = tasksService.getTaskPluginMap().get(extensionTaskId);

			Task task = pluginFactory.getPlugin(request.getPlugin());

			if (request.getType().equalsIgnoreCase(TaskType.GET_LOCATIONS.task)
					|| request.getType().equalsIgnoreCase("COMPOSITEXPATH")) {
				ExecuteTaskResponse response = task.execute(request);
				return response.getData();
			} else {
				if (request.getType().equalsIgnoreCase("ASSISTEDLEARN")) {
					request.setData(data);
				} else if (request.getType().equalsIgnoreCase("ELEMENTRECORDING")) {
					request.setData(request.getData());
				}

				ExecuteTaskResponse response = task.execute(request);

				hostConnection.sendResponseToServer(response);

				return "Learning successfull.";
			}

		} catch (Exception e) {
			log.error("Learning failed", e);
			return "Learning failed.";
		}
	}

	public void closeBrowser(ExecuteTaskRequest request) {

		request.setPlugin(PluginType.SELENIUM.plugin);
		Task task = pluginFactory.getPlugin(request.getPlugin());
		log.info("Initialized plugin --> {}", request.getPlugin());

		log.info("Beginning execution of task {}", request.getTaskId());
		task.execute(request);
		log.info("Successfully completed execution of task {}", request.getTaskId());

	}

}
