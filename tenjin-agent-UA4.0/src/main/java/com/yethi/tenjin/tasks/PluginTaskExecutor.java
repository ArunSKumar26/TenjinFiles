package com.yethi.tenjin.tasks;

import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.sdk.tasks.Task;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskRequest;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskResponse;

import lombok.extern.slf4j.Slf4j;

/**
 * @author Sriram Sridharan
 * @author Virupaksha.VT
 *
 */
@Slf4j
public class PluginTaskExecutor {

	public ExecuteTaskResponse execute(Task plugin, ExecuteTaskRequest request) {

		if (plugin == null || request == null) {
			log.error("Plugin and/or request is null. Cannot execute task");
			throw new IllegalArgumentException("Plugin and/or task manifest is missing");
		}

		ExecuteTaskResponse response = null;

		try {
			log.info("Beginning execution of task {}", request.getTaskId());
			response = plugin.execute(request);
			log.info("Successfully completed execution of task {}", request.getTaskId());

		} catch (Exception e) {
			log.error("Internal error couldn't start task beacause => {}", e.getMessage());
			response = new ExecuteTaskResponse();
			response.setPlugin(request.getPlugin());
			response.setTaskId(request.getTaskId());
			response.setRemarks(e.getMessage());
			response.setType(request.getType());
			response.setResult(ActionResult.F);
		}

		return response;
	}

}
