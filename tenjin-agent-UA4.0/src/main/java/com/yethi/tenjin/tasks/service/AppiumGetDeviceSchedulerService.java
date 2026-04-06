package com.yethi.tenjin.tasks.service;

import java.time.Duration;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Service;

import com.yethi.tenjin.HostConnection;
import com.yethi.tenjin.sdk.plugins.PluginType;
import com.yethi.tenjin.sdk.tasks.Task;
import com.yethi.tenjin.sdk.tasks.TaskType;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskRequest;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskResponse;
import com.yethi.tenjin.tasks.PluginFactory;
import com.yethi.tenjin.utilities.AgentProperties;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Lazy
public class AppiumGetDeviceSchedulerService {

	@Autowired
	private final PluginFactory pluginFactory;

	@Autowired
	private HostConnection hostConnection;

	private Task plugin;
	private TaskScheduler scheduler;
	private ExecuteTaskRequest request;

	public AppiumGetDeviceSchedulerService(PluginFactory pluginFactory, HostConnection hostConnection) {

		this.pluginFactory = pluginFactory;
		this.hostConnection = hostConnection;

		this.scheduler = new ThreadPoolTaskScheduler();
	}

	public void init() {

		try {
			plugin = pluginFactory.getPlugin(PluginType.APPIUM.plugin);
		} catch (Exception e) {
			log.debug("Could not load appium plugin.");
		}

		if (plugin != null && !StringUtils.isBlank(AgentProperties.getProperty("tenjin.instanceid"))) {

			this.request = new ExecuteTaskRequest();

			request.setTaskId(0);
			request.setPlugin(PluginType.APPIUM.plugin);
			request.setType(TaskType.GET_CONNECTED_DEVICES.task);

			((ThreadPoolTaskScheduler) scheduler).initialize();
			scheduler.scheduleWithFixedDelay(this::getConnectedDevices, Duration.ofSeconds(10));

		}

	}

	private void getConnectedDevices() {

		try {
			ExecuteTaskResponse response = plugin.execute(this.request);

			hostConnection.sendConnectedDeviceListToServer(response);

		} catch (Exception e) {
			log.error("Error occured while listing connected devices. " + e.getMessage());
			e.getStackTrace();
		}

	}

}
