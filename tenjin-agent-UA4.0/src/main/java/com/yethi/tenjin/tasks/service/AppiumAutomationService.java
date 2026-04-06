package com.yethi.tenjin.tasks.service;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Map;

import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.sdk.plugins.PluginType;
import com.yethi.tenjin.sdk.tasks.Task;
import com.yethi.tenjin.sdk.tasks.TaskType;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskRequest;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskResponse;
import com.yethi.tenjin.tasks.PluginFactory;
import com.yethi.tenjin.utilities.JsonUtils;

import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;

/**
 * @author Virupaksha.VT
 *
 */
@Slf4j
@Service
@Lazy
public class AppiumAutomationService {

	private final PluginFactory pluginFactory;

	private final ConfigurableApplicationContext applicationContext;

	public AppiumAutomationService(PluginFactory pluginFactory, ConfigurableApplicationContext applicationContext) {
		this.pluginFactory = pluginFactory;
		this.applicationContext = applicationContext;
	}

	public ExecuteTaskResponse execute(ExecuteTaskRequest request) {

		try {

			Task task = pluginFactory.getPlugin(request.getPlugin());
			log.info("Initialized plugin --> {}", request.getPlugin());

			return task.execute(request);

		} catch (Exception e) {
			log.error("Plugin Initialization failed", e);
			return null;
		}
	}

	public ExecuteTaskResponse launch(Map<String, String> capabilities) {
		ExecuteTaskResponse resp = null;
		try {
			ExecuteTaskRequest request = new ExecuteTaskRequest();
			request.setPlugin(PluginType.APPIUM.plugin);
			request.setData(JsonUtils.toJson(capabilities).toString());
			request.setType(TaskType.LAUNCH.task);
			Task task = pluginFactory.getPlugin(request.getPlugin());
			log.info("Initialized plugin --> {}", request.getPlugin());

			resp = task.execute(request);

		} catch (Exception e) {
			log.error("Plugin Initialization failed", e);
			resp = new ExecuteTaskResponse();
			resp.setResult(ActionResult.F);
			resp.setRemarks(e.getMessage());
		}

		return resp;
	}

	public ExecuteTaskResponse scanScreen(String sessionId) {

		ExecuteTaskResponse resp = null;

		try {
			ExecuteTaskRequest request = new ExecuteTaskRequest();
			request.setPlugin(PluginType.APPIUM.plugin);
			request.setData(sessionId);
			request.setType(TaskType.SCAN_DEVICE.task);
			Task task = pluginFactory.getPlugin(request.getPlugin());
			log.info("Initialized plugin --> {}", request.getPlugin());

			return task.execute(request);

		} catch (Exception e) {
			log.error("Plugin Initialization failed", e);
			resp = new ExecuteTaskResponse();
			resp.setResult(ActionResult.F);
			resp.setRemarks(e.getMessage());
		}

		return resp;
	}

	public ExecuteTaskResponse close(String sessionId) {
		ExecuteTaskResponse resp = null;
		try {
			ExecuteTaskRequest request = new ExecuteTaskRequest();
			request.setPlugin(PluginType.APPIUM.plugin);
			request.setData(sessionId);
			request.setType(TaskType.END_SESSION.task);
			Task task = pluginFactory.getPlugin(request.getPlugin());
			log.info("Initialized plugin --> {}", request.getPlugin());

			resp = task.execute(request);

		} catch (Exception e) {
			log.error("Failed to close session {}", e);
			resp = new ExecuteTaskResponse();
			resp.setResult(ActionResult.F);
			resp.setRemarks(e.getMessage());

		}
		return resp;
	}

	@PreDestroy
	public void stopServices() {

		Class<?> cls;
		try {
			cls = applicationContext.getBeanFactory().getBeanClassLoader()
					.loadClass("com.yethi.tenjin.appium.config.AppiumServer");
			Method method = cls.getMethod("stopAppium");
			method.invoke(null);
		} catch (ClassNotFoundException | IllegalStateException | NoSuchMethodException | SecurityException
				| IllegalAccessException | IllegalArgumentException | InvocationTargetException e) {
			log.warn(e.getMessage());
		}

	}
	
	public ExecuteTaskResponse launch(String jsonRequest) {
		ExecuteTaskResponse resp = null;
		try {
			ExecuteTaskRequest request = new ExecuteTaskRequest();
			request.setPlugin(PluginType.APPIUM.plugin);
			request.setData(jsonRequest);
			request.setType(TaskType.LAUNCH.task);
			Task task = pluginFactory.getPlugin(request.getPlugin());
			log.info("Initialized plugin --> {}", request.getPlugin());

			resp = task.execute(request);

		} catch (Exception e) {
			log.error("Plugin Initialization failed", e);
			resp = new ExecuteTaskResponse();
			resp.setResult(ActionResult.F);
			resp.setRemarks(e.getMessage());
		}

		return resp;
	}

	public ExecuteTaskResponse scanDeviceScreen(String jsonRequest) {

		ExecuteTaskResponse resp = null;

		try {
			ExecuteTaskRequest request = new ExecuteTaskRequest();
			request.setPlugin(PluginType.APPIUM.plugin);
			request.setData(jsonRequest);
			request.setType(TaskType.SCAN_DEVICE.task);
			Task task = pluginFactory.getPlugin(request.getPlugin());
			log.info("Initialized plugin --> {}", request.getPlugin());

			return task.execute(request);

		} catch (Exception e) {
			log.error("Plugin Initialization failed", e);
			resp = new ExecuteTaskResponse();
			resp.setResult(ActionResult.F);
			resp.setRemarks(e.getMessage());
		}

		return resp;
	}
	
	public ExecuteTaskResponse getInstalledApps(String jsonRequest) {

		ExecuteTaskResponse resp = null;

		try {
			ExecuteTaskRequest request = new ExecuteTaskRequest();
			request.setPlugin(PluginType.APPIUM.plugin);
			request.setData(jsonRequest);
			request.setType(TaskType.GET_INSTALLED_APPLICATIONS.task);
			Task task = pluginFactory.getPlugin(request.getPlugin());
			log.info("Initialized plugin --> {}", request.getPlugin());

			return task.execute(request);

		} catch (Exception e) {
			log.error("Plugin Initialization failed", e);
			resp = new ExecuteTaskResponse();
			resp.setResult(ActionResult.F);
			resp.setRemarks(e.getMessage());
		}

		return resp;
	}


}
