package com.yethi.tenjin.tasks.service;

import org.json.JSONObject;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.sdk.plugin.database.bot.models.SdkBotDBConnModule;
import com.yethi.tenjin.sdk.plugins.PluginType;
import com.yethi.tenjin.sdk.tasks.Task;
import com.yethi.tenjin.sdk.tasks.TaskType;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskRequest;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskResponse;
import com.yethi.tenjin.tasks.PluginFactory;
import com.yethi.tenjin.utilities.JsonUtils;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Lazy
public class DataBaseAutomationService {

	private final PluginFactory pluginFactory;

	public DataBaseAutomationService(PluginFactory pluginFactory) {
		this.pluginFactory = pluginFactory;
	}

	public ExecuteTaskResponse testConnection(ExecuteTaskRequest request) {

		try {

			Task task = pluginFactory.getPlugin(request.getPlugin());
			log.info("Initialized plugin --> {}", request.getPlugin());

			return task.execute(request);

		} catch (Exception e) {
			log.error("Plugin Initialization failed", e);
			ExecuteTaskResponse response = new ExecuteTaskResponse();
			response.setRemarks(e.getMessage());
			response.setResult(ActionResult.F);
			return response;
		}
	}

	public String testDBconnection(SdkBotDBConnModule request) {

		try {
			ExecuteTaskRequest executeTaskRequest = new ExecuteTaskRequest();

			executeTaskRequest.setPlugin(PluginType.DATABASE.plugin);
			executeTaskRequest.setType(TaskType.DB_CONNECTION_TEST.task);
			executeTaskRequest.setData(JsonUtils.toJson(request));

			Task task = pluginFactory.getPlugin(executeTaskRequest.getPlugin());
			log.info("Initialized plugin --> {}", executeTaskRequest.getPlugin());

			ExecuteTaskResponse executeTaskResponse = task.execute(executeTaskRequest);

			if (executeTaskResponse.getResult().equals(ActionResult.S)) {
				return "true";
			} else {
				return executeTaskResponse.getRemarks();
			}

		} catch (Exception e) {
			log.error("Plugin Initialization failed", e);
			ExecuteTaskResponse response = new ExecuteTaskResponse();
			response.setRemarks(e.getMessage());
			response.setResult(ActionResult.F);
			return e.getMessage();
		}

	}

	public String getAllColumnName(String request) {

		JSONObject jsonObjResponse = null;

		ExecuteTaskResponse executeTaskResponse = null;

		try {
			ExecuteTaskRequest executeTaskRequest = new ExecuteTaskRequest();

			executeTaskRequest.setPlugin(PluginType.DATABASE.plugin);
			executeTaskRequest.setType(TaskType.DB_GET_ALL_COLUMN_NAME.task);
			executeTaskRequest.setData(request);

			Task task = pluginFactory.getPlugin(executeTaskRequest.getPlugin());
			log.info("Initialized plugin --> {}", executeTaskRequest.getPlugin());

			executeTaskResponse = task.execute(executeTaskRequest);
			
			if(executeTaskResponse.getResult().equals(ActionResult.S)) {
		        jsonObjResponse = new JSONObject(executeTaskResponse.getData());
				jsonObjResponse.put("message", "Columns fetched successfully");
				
			}else {
				jsonObjResponse = new JSONObject();
				jsonObjResponse.put("data", "");
				jsonObjResponse.put("message", executeTaskResponse.getRemarks());
			}
			
			return jsonObjResponse.toString();

		} catch (Exception e) {
			log.error("Plugin Initialization failed", e);
			ExecuteTaskResponse response = new ExecuteTaskResponse();
			response.setRemarks(e.getMessage());
			response.setResult(ActionResult.F);
//			return response;

			jsonObjResponse.put("data", "");
			jsonObjResponse.put("message", e.getMessage());
			return jsonObjResponse.toString();
		}
	}

}
