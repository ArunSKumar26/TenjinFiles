package com.yethi.tenjin.appium;

import java.util.List;
import java.util.Stack;

import org.apache.commons.lang3.StringUtils;

import com.yethi.tenjin.Device;
import com.yethi.tenjin.appium.device.config.ConnectedDeviceService;
import com.yethi.tenjin.appium.device.config.InstalledApplicationService;
import com.yethi.tenjin.appium.device.model.ConnectedDevice;
import com.yethi.tenjin.appium.device.model.TestApplication;
import com.yethi.tenjin.appium.sdk.adapter.Application;
import com.yethi.tenjin.appium.sdk.adapter.executor.impl.DataExecutorImpl;
import com.yethi.tenjin.appium.sdk.adapter.learner.AutoLearn;
import com.yethi.tenjin.appium.sdk.adapter.model.AutoLearnRequest;
import com.yethi.tenjin.appium.sdk.bot.TestBotRecorderAndExecutor;
import com.yethi.tenjin.appium.util.StepRuntimeValues;
import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.executor.TestData;
import com.yethi.tenjin.executor.TestDataResult;
import com.yethi.tenjin.sdk.tasks.Task;
import com.yethi.tenjin.sdk.tasks.TaskType;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskRequest;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskResponse;
import com.yethi.tenjin.utilities.AgentProperties;
import com.yethi.tenjin.utilities.AgentSingletonUtill;
import com.yethi.tenjin.utilities.JsonUtils;

import lombok.extern.slf4j.Slf4j;

/**
 * Mobile automation TenjinAppiumPlugin tasks are be initiated.
 * 
 * @author Virupaksha.VT
 *
 */
@Slf4j
public class TenjinAppiumPlugin implements Task {

	/**
	 * Respective automation tasks are initiated.
	 */

	public ExecuteTaskResponse execute(ExecuteTaskRequest request) {

		if (request.getTaskId() != 0) {

			Thread.currentThread().setName(String.valueOf(request.getTaskId()));

			AgentSingletonUtill.getInstance().getActions().put(Thread.currentThread().getName(), new Stack<>());

			AgentSingletonUtill.getInstance().getAesKey().put(Thread.currentThread().getName(), request.getAesKey());
		
			AgentSingletonUtill.getInstance().getSelfHealMap().put(Thread.currentThread().getName(),
					request.getIsSelfhealEnabled());
			
			
			/*
			 * AgentSingletonUtill.getInstance().getTaskId().put(Thread.currentThread().
			 * getName(), request.getTaskId());
			 */
		}

		if (request.getType().equalsIgnoreCase(TaskType.GET_CONNECTED_DEVICES.task)) {

			ExecuteTaskResponse response = new ExecuteTaskResponse();

			try {

				List<ConnectedDevice> connectedDevices = new ConnectedDeviceService().getConnectedDevices();

				if (connectedDevices == null) {
					response.setRemarks("Please verify device is connected properly.");
					response.setResult(ActionResult.F);

				} else {
					response.setTaskId(request.getTaskId());
					response.setData(JsonUtils.toJson(connectedDevices));
					response.setResult(ActionResult.S);

				}

			} catch (Exception e) {

				log.error(e.getMessage());
				response.setResult(ActionResult.F);
				response.setRemarks(e.getMessage());

			}

			response.setType(request.getType());
			response.setPlugin(request.getPlugin());
			response.setTaskId(request.getTaskId());

			return response;

		} else if (request.getType().equalsIgnoreCase(TaskType.GET_INSTALLED_APPLICATIONS.task)) {

			ExecuteTaskResponse response = new ExecuteTaskResponse();

			try {

				Device device = JsonUtils.fromJson(request.getData(), Device.class);

				List<TestApplication> appsList = new InstalledApplicationService().getInstalledApplications(device);

				if (appsList == null) {
					response.setRemarks(
							"Please verify device is connected properly. Error occured while fetching installed apps details.");
					response.setResult(ActionResult.F);
				} else {
					response.setTaskId(request.getTaskId());
					response.setData(JsonUtils.toJson(appsList));
					response.setResult(ActionResult.S);

				}

			} catch (Exception e) {
				log.error(e.getMessage());
				response.setResult(ActionResult.F);
				response.setRemarks(e.getMessage());
			}

			response.setType(request.getType());
			response.setPlugin(request.getPlugin());
			response.setTaskId(request.getTaskId());

			return response;

		}

		else if (request.getType().equalsIgnoreCase(TaskType.LAUNCH.task)) {

			ExecuteTaskResponse response = new ExecuteTaskResponse();

			try {

				TestBotRecorderAndExecutor launcher = new TestBotRecorderAndExecutor();

				response = launcher.launch(request);

			} catch (Exception e) {

				log.error(e.getMessage());
				response.setResult(ActionResult.F);
				response.setRemarks(e.getMessage());

			} finally {

				response.setTaskId(request.getTaskId());
				response.setType(request.getType());

				response.setPlugin(request.getPlugin());
			}

			return response;

		} else if (request.getType().equalsIgnoreCase(TaskType.END_SESSION.task)) {

			ExecuteTaskResponse response = new ExecuteTaskResponse();

			try {

				TestBotRecorderAndExecutor launcher = new TestBotRecorderAndExecutor();

				response = launcher.endSession(request);

			} catch (Exception e) {

				log.error(e.getMessage());

				response.setResult(ActionResult.F);

				response.setRemarks(e.getMessage());

			} finally {

				response.setTaskId(request.getTaskId());

				response.setType(request.getType());

				response.setPlugin(request.getPlugin());
			}

			return response;

		} else if (request.getType().equalsIgnoreCase(TaskType.SCAN_DEVICE.task)) {

			ExecuteTaskResponse response = new ExecuteTaskResponse();

			try {

				TestBotRecorderAndExecutor launcher = new TestBotRecorderAndExecutor();

				response = launcher.scanDevice(request);

			} catch (Exception e) {

				log.error(e.getMessage());

				response.setResult(ActionResult.F);

				response.setRemarks(e.getMessage());

			} finally {

				response.setTaskId(request.getTaskId());

				response.setType(request.getType());

				response.setPlugin(request.getPlugin());
			}

			return response;

		} else if (request.getType().equalsIgnoreCase(TaskType.AUTO_LEARN.task)) {

			ExecuteTaskResponse response = null;

			try {

				AutoLearnRequest learnRequest = JsonUtils.fromJson(request.getData(), AutoLearnRequest.class);

				AutoLearn learn = new AutoLearn();

				response = learn.start(request.getTaskId(), request.getType(), learnRequest);

			} catch (Exception e) {

				log.error(e.getMessage());

				response.setResult(ActionResult.F);

				response.setRemarks(e.getMessage());

			} finally {

				response.setTaskId(request.getTaskId());

				response.setPlugin(request.getPlugin());

				response.setType(request.getType());
			}

			return response;

		} else if (request.getType().equalsIgnoreCase(TaskType.EXECUTE.task)
				|| request.getType().equalsIgnoreCase(TaskType.EXTRACT.task)) {

			ExecuteTaskResponse response = null;

			String data = request.getData();

			TestData bot = JsonUtils.fromJson(data, TestData.class);

			try {

				log.info("Initaiting execution-----------------");

				DataExecutorImpl executor = new DataExecutorImpl();

				TestDataResult result = executor.execute(request.getTaskId(), request.getType(), bot,
						request.getHost());

				result.setTdGid(bot.getTestStep().getTdGid());

				result.setTdUid(bot.getTestStep().getTdUid());

				result.setTestStepRecordId(bot.getTestStep().getTestStepRecordId());

				result.setAppid(bot.getApplication().getAppId());

				result.setStepIteration(bot.getTestStep().getStepIteration());

				response = new ExecuteTaskResponse();

				response.setData(JsonUtils.toJson(result));

				response.setRemarks(result.getRemarks());

				response.setResult(result.getResult());

			} catch (Exception e) {

				log.error(e.getMessage());

				response = new ExecuteTaskResponse();

				TestDataResult result = new TestDataResult();

				result.setTdGid(bot.getTestStep().getTdGid());

				result.setTdUid(bot.getTestStep().getTdUid());

				result.setTestStepRecordId(bot.getTestStep().getTestStepRecordId());

				response.setData(JsonUtils.toJson(result));

				response.setRemarks(e.getMessage());

				response.setResult(ActionResult.F);

			} finally {

				response.setTaskId(request.getTaskId());

				response.setType(request.getType());

				response.setPlugin(request.getPlugin());

				StepRuntimeValues.clearAndGetRunTimeValues();

				if (Application.abortRun.get())
					Application.abortRun.set(false);
			}

			return response;

		} else if (request.getType().equalsIgnoreCase(TaskType.BOT_EXECUTE.task)
				|| request.getType().equalsIgnoreCase(TaskType.BOT_TESTSTEP_EXECUTE.task)) {

			ExecuteTaskResponse response = new ExecuteTaskResponse();

			try {
				TestBotRecorderAndExecutor launcher = new TestBotRecorderAndExecutor();
				
				log.info(JsonUtils.toJson(request, true));

				response = launcher.execute(request);

			} catch (Exception e) {
				log.error(e.getMessage());
				response.setResult(ActionResult.F);
				response.setRemarks(e.getMessage());

			} finally {

				response.setTaskId(request.getTaskId());
				response.setType(request.getType());
				response.setPlugin(request.getPlugin());

				String instanceId = StringUtils.trim(AgentProperties.getProperty("tenjin.instanceid"));

				if (!StringUtils.isBlank(instanceId))
					response.setInstanceId(instanceId);

				StepRuntimeValues.clearAndGetRunTimeValues();

				if (Application.abortRun.get())
					Application.abortRun.set(false);
			}

			return response;

		} else if (request.getType().equalsIgnoreCase(TaskType.ABORT.task)) {

			ExecuteTaskResponse response = new ExecuteTaskResponse();

			try {

				Application.abortRun.set(true);

				response.setType(request.getType());

				response.setResult(ActionResult.S);

			} catch (Exception e) {

				log.error(e.getMessage());

				response = new ExecuteTaskResponse();

				response.setRemarks(e.getMessage());

				response.setResult(ActionResult.F);

				response.setType(request.getType());

			} finally {

				response.setTaskId(request.getTaskId());

				response.setType(request.getType());

				response.setPlugin(request.getPlugin());
			}

			return response;
		}

		ExecuteTaskResponse response = new ExecuteTaskResponse();

		response.setPlugin(request.getPlugin());

		response.setRemarks("Unkown task, couldn't execute task.");

		log.error("Unkown task, couldn't execute task.");

		return response;
	}

}
