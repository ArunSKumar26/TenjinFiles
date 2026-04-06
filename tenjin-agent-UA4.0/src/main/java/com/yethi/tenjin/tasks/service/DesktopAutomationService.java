package com.yethi.tenjin.tasks.service;

import java.util.Map;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import com.yethi.tenjin.HostConnection;
import com.yethi.tenjin.sdk.tasks.Task;
import com.yethi.tenjin.sdk.tasks.TaskType;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskRequest;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskResponse;
import com.yethi.tenjin.tasks.PluginFactory;
import com.yethi.tenjin.utilities.AgentSingletonUtill;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Lazy
public class DesktopAutomationService {

	private final PluginFactory pluginFactory;

	private final HostConnection hostConnection;

	public DesktopAutomationService(PluginFactory pluginFactory, HostConnection hostConnection) {
		this.pluginFactory = pluginFactory;
		this.hostConnection = hostConnection;

	}

	public String extension(String data, Map<String, Task> taskPluginMap, ExecuteTaskRequest taskrequest) {

		try {
			ExecuteTaskRequest request = taskrequest;
			Task task = pluginFactory.getPlugin(request.getPlugin());
			request.setTaskId(Long.parseLong(taskPluginMap.entrySet().iterator().next().getKey()));
			long id=(long) AgentSingletonUtill.getInstance().getSessionList().get("commandId");
			request.setCommandId(id);
			if (request.getType().equalsIgnoreCase(TaskType.GET_LOCATIONS.task)
					|| request.getType().equalsIgnoreCase("COMPOSITEXPATH")) {
				ExecuteTaskResponse response = task.execute(request);
				return response.getData();
			} else {
				if (request.getType().equalsIgnoreCase("ASSISTEDLEARN") ||request.getType().equalsIgnoreCase("LEARN")) {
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
}
