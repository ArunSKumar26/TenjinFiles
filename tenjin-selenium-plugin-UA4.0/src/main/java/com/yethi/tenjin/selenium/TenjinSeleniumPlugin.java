package com.yethi.tenjin.selenium;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.LinkedList;
import java.util.Stack;

import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yethi.tenjin.ApplicationUnderTest;
import com.yethi.tenjin.Function;
import com.yethi.tenjin.SessionRequest;
import com.yethi.tenjin.agent.selenium.utils.CommonUtils;
import com.yethi.tenjin.agent.selenium.utils.OtherBrowsersElementUtils;
import com.yethi.tenjin.automation.sessions.SessionRegistry;
import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.executor.TestData;
import com.yethi.tenjin.executor.TestDataResult;
import com.yethi.tenjin.sdk.adapter.Application;
import com.yethi.tenjin.sdk.tasks.Task;
import com.yethi.tenjin.sdk.tasks.TaskType;
import com.yethi.tenjin.sdk.tasks.models.EventRequest;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskRequest;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskResponse;
import com.yethi.tenjin.selenium.adapter.autolearner.AutoLearner;
import com.yethi.tenjin.selenium.adapter.autolearner.AutoLearnerRequest;
import com.yethi.tenjin.selenium.adapter.autolearner.legacy.LegacyLearner;
import com.yethi.tenjin.selenium.assistedlearner.AssistedLearner;
import com.yethi.tenjin.selenium.assistedlearner.DefaultAssistedLearnerImpl;
import com.yethi.tenjin.selenium.cloudplatformutil.CloudPlatformExecutionUtil;
import com.yethi.tenjin.selenium.cloudplatformutil.Device;
import com.yethi.tenjin.selenium.element.recorder.models.ElementRecorderRequest;
import com.yethi.tenjin.selenium.executor.Executor;
import com.yethi.tenjin.selenium.executor.impl.BotExecutorImpl;
import com.yethi.tenjin.selenium.executor.impl.DataExecutorImpl;
import com.yethi.tenjin.selenium.tasks.SeleniumTaskFactory;
import com.yethi.tenjin.selenium.tasks.TaskHelper;
import com.yethi.tenjin.selenium.tasks.models.ApplicationLaunchRequest;
import com.yethi.tenjin.selenium.tasks.models.ApplicationLaunchResponse;
import com.yethi.tenjin.selenium.tasks.models.DataSetUpdateRequest;
import com.yethi.tenjin.selenium.tasks.models.LauncherMode;
import com.yethi.tenjin.selenium.utils.Launcher;
import com.yethi.tenjin.selenium.utils.StepRuntimeValues;
import com.yethi.tenjin.selenium.utils.SwitchToLatestWindow;
import com.yethi.tenjin.selenium.utils.TenjinProxyServer;
import com.yethi.tenjin.utilities.AgentProperties;
import com.yethi.tenjin.utilities.AgentSingletonUtill;
import com.yethi.tenjin.utilities.JsonUtils;

import lombok.extern.slf4j.Slf4j;

/**
 * @author Virupaksha.VT
 *
 */

@Slf4j
public class TenjinSeleniumPlugin implements Task {

	@Override
	public ExecuteTaskResponse execute(ExecuteTaskRequest request) {

		if (request.getTaskId() != 0) {

			Thread.currentThread().setName(String.valueOf(request.getTaskId()));

			AgentSingletonUtill.getInstance().getActions().put(Thread.currentThread().getName(), new Stack<>());

			AgentSingletonUtill.getInstance().getAesKey().put(Thread.currentThread().getName(), request.getAesKey());

			AgentSingletonUtill.getInstance().getSelfHealMap().put(Thread.currentThread().getName(),
					request.getIsSelfhealEnabled());

		}

		if (request.getType().equalsIgnoreCase(TaskType.ELEMENT_RECORDING.task)) {

			ExecuteTaskResponse response = new ExecuteTaskResponse();

			long timestamp = System.currentTimeMillis();

			ElementRecorderRequest element = JsonUtils.fromJson(request.getData(), ElementRecorderRequest.class);

			element.getScreen().getElements().get(0).setId(timestamp);

			TaskHelper helper = (TaskHelper) SessionRegistry.getRegisteredObject();

			element.setBotId(helper.getBotId());

			response.setResult(ActionResult.S);

			String outputData = JsonUtils.toJson(element);

			response.setData(outputData);

			response.setTaskId(helper.getTaskId());

			response.setType(LauncherMode.ELEMENTS_RECORDING.toString());

			return response;

		} else if (request.getType().equalsIgnoreCase(TaskType.ASSISTED_LEARN.task)) {

			AssistedLearner assistedLearner = new AssistedLearner();

			ExecuteTaskResponse response = assistedLearner.learn(request.getData());

			response.setType(request.getType());

			return response;

		} else if (request.getType().equalsIgnoreCase(TaskType.LEGACY_LEARN.task)) {

			ExecuteTaskResponse response = null;

			try {
				response = new LegacyLearner().learn(request.getTaskId(), request.getType(), request.getData());
			} catch (Exception e) {

				response = new ExecuteTaskResponse();

				response.setResult(ActionResult.F);

				response.setRemarks(e.getMessage());

			} finally {

				response.setTaskId(request.getTaskId());

				response.setType(request.getType());

				response.setPlugin(request.getPlugin());
			}

			return response;

		} else if (request.getType().equalsIgnoreCase(TaskType.LAUNCH.task)) {

			ExecuteTaskResponse response = null;

			String data = request.getData();

			ApplicationLaunchRequest sessionCreationRequest = JsonUtils.fromJson(data, ApplicationLaunchRequest.class);

			String sessionId = null;

			if (sessionCreationRequest.getLauncherMode() == null)

				sessionCreationRequest.setLauncherMode(LauncherMode.POINT_AND_SHOOT);

			try {

				sessionId = this.launchApplication(request.getTaskId(), request.getType(),
						sessionCreationRequest.getApplication(), sessionCreationRequest.getFunction(),
						sessionCreationRequest.getLauncherMode());

				// TaskHelper helper = (TaskHelper) SessionRegistry.getRegisteredObject();
				TaskHelper helper = (TaskHelper) AgentSingletonUtill.getInstance().getSessionList()
						.get(Thread.currentThread().getName());

				helper.setAut(sessionCreationRequest.getApplication());

				helper.setFunction(sessionCreationRequest.getFunction());

				if (sessionCreationRequest.getLauncherMode() == LauncherMode.ELEMENTS_RECORDING)
					helper.setBotId(sessionCreationRequest.getBotId());

				response = new ExecuteTaskResponse();

				response.setResult(ActionResult.S);

				response.setData(JsonUtils.toJson(new ApplicationLaunchResponse(sessionId)));

			} catch (Exception e) {

				response = new ExecuteTaskResponse();

				response.setResult(ActionResult.F);

				response.setRemarks(e.getMessage());

				TenjinProxyServer.getInstance().stop();

			}

			response.setTaskId(request.getTaskId());

			response.setType(request.getType());

			response.setPlugin(request.getPlugin());

			return response;

		} else if (request.getType().equalsIgnoreCase(TaskType.EXECUTE.task)
				|| request.getType().equalsIgnoreCase(TaskType.EXTRACT.task)
				|| request.getType().equalsIgnoreCase(TaskType.BOT_STEP_EXECUTE.task)
				|| request.getType().equalsIgnoreCase(TaskType.BOT_EXECUTE.task)) {

			TaskHelper helper = null;

			ExecuteTaskResponse response = null;

			String data = request.getData();
			TestData bot = JsonUtils.fromJson(data, TestData.class);
			if (this.checkForCloudPlatform(data)) {
				CloudPlatformExecutionUtil cloudPlatformUtil = new CloudPlatformExecutionUtil();
				bot.getApplication().setCloudPlatform(cloudPlatformUtil.buildCloudplatform(data));
				bot.getApplication().setLaunchPlatform(cloudPlatformUtil.getLaunchplatform());

			}

			try {

				if (SessionRegistry.isSessionCleared()) {

					this.launchApplication(request.getTaskId(), request.getType(), bot.getApplication(),
							bot.getFunction(), LauncherMode.NORMAL);

				}
				// TaskHelper helper =
				// (TaskHelper)AgentSingletonUtill.getInstance().getSessionList().get(Thread.currentThread().getName());

				helper = (TaskHelper) SessionRegistry.getRegisteredObject();

				helper.setAut(bot.getApplication());

				helper.setFunction(bot.getFunction());

				helper.setTask(request.getType());

				helper.setTestStep(bot.getTestStep());

				Executor executor = (request.getType().equalsIgnoreCase(TaskType.BOT_STEP_EXECUTE.task)
						|| request.getType().equalsIgnoreCase(TaskType.BOT_EXECUTE.task))
								? (Executor) new BotExecutorImpl()
								: new DataExecutorImpl();

				Instant startTime = Instant.now();

				TestDataResult result = executor.execute(bot, helper.getApplication());

				response = new ExecuteTaskResponse();

				if (bot.getTestStep() != null) {

					result.setTdGid(bot.getTestStep().getTdGid());

					result.setTdUid(bot.getTestStep().getTdUid());

					result.setStepIteration(bot.getTestStep().getStepIteration());

					result.setTestStepRecordId(bot.getTestStep().getTestStepRecordId());
				}

				result.setAppid(bot.getApplication().getAppId());

				result.setTestBotId(bot.getTestBotId());

				String instanceId = StringUtils.trim(AgentProperties.getProperty("tenjin.instanceid"));

				if (!StringUtils.isBlank(instanceId)) {

					Instant endTime = Instant.now();

					DataSetUpdateRequest datasetRequest = new DataSetUpdateRequest(
							bot.getBlocks().get(0).getActions().getLast().getTestStepRunActionId(),
							startTime.toString(), endTime.toString());

					response.setData(JsonUtils.toJson(datasetRequest));
					response.setDataSetId(request.getDataSetId());

				} else {
					response.setData(JsonUtils.toJson(result));
				}

				response.setRemarks(result.getRemarks());
				response.setResult(result.getResult());

			} catch (Exception e) {

				log.error(e.getMessage());

				response = new ExecuteTaskResponse();

				TestDataResult result = new TestDataResult();

				result.setTdGid(bot.getTestStep().getTdGid());

				result.setTdUid(bot.getTestStep().getTdUid());

				result.setAppid(bot.getApplication().getAppId());

				result.setStepIteration(bot.getTestStep().getStepIteration());

				result.setTestStepRecordId(bot.getTestStep().getTestStepRecordId());

				result.setTestBotId(bot.getTestBotId());

				response.setData(JsonUtils.toJson(result));

				response.setRemarks(e.getMessage());

				response.setResult(ActionResult.F);

			} finally {

				response.setTaskId(request.getTaskId());

				response.setType(request.getType());

				response.setPlugin(request.getPlugin());

				response.setInstanceId(StringUtils.trim(AgentProperties.getProperty("tenjin.instanceid")));

				StepRuntimeValues.clearAndGetRunTimeValues();

				if (Application.abortRun.get())
					Application.abortRun.set(false);

			}

			return response;

		} else if (request.getType().equalsIgnoreCase(TaskType.AUTO_LEARN.task)) {

			String data = request.getData();

			AutoLearnerRequest autoLearnRequest = JsonUtils.fromJson(data, AutoLearnerRequest.class);

			ExecuteTaskResponse response = null;
			try {

				this.launchApplication(request.getTaskId(), request.getType(), autoLearnRequest.getApplication(),
						autoLearnRequest.getFunction(), LauncherMode.NORMAL);

				TaskHelper helper = (TaskHelper) SessionRegistry.getRegisteredObject();

				helper.setAut(autoLearnRequest.getApplication());

				helper.setFunction(autoLearnRequest.getFunction());

				AutoLearner autoLearn = new AutoLearner();

				response = autoLearn.learn(autoLearnRequest, helper.getApplication());

			} catch (Exception e) {

				log.error(e.getMessage());

				response = new ExecuteTaskResponse();

				response.setRemarks(e.getMessage());

				response.setResult(ActionResult.F);
			}

			response.setTaskId(request.getTaskId());

			response.setType(request.getType());

			response.setPlugin(request.getPlugin());

			SessionRegistry.setSessionCleared(true);

			return response;

		} else if (request.getType().equalsIgnoreCase(TaskType.GET_LOCATIONS.task)) {

			TaskHelper helper = (TaskHelper) SessionRegistry.getRegisteredObject();

			ExecuteTaskResponse response = new ExecuteTaskResponse();

			if (helper == null) {

				response.setResult(ActionResult.F);

			} else {

				response.setResult(ActionResult.S);

				response.setData(helper.getFunction().getLocations());

			}

			return response;

		} else if (request.getType().equalsIgnoreCase(TaskType.GET_COMPOSITE_XPATH.task)) {

			TaskHelper helper = (TaskHelper) SessionRegistry.getRegisteredObject();

			ExecuteTaskResponse response = new ExecuteTaskResponse();

			if (helper == null) {

				response.setResult(ActionResult.F);

			} else {

				response.setResult(ActionResult.S);

				String compositeXpath = new OtherBrowsersElementUtils()
						.buildCompositeXpath(helper.getApplication().getElementTypes());

				response.setData(CommonUtils.simpleDataEncryption(compositeXpath));
			}

			return response;

		} else if (request.getType().equalsIgnoreCase(TaskType.LAUNCH_ONLINE.toString())) {

			ExecuteTaskResponse response = null;
			SessionRegistry.setSessionCleared(false);
			String data = request.getData();

			SessionRequest session = JsonUtils.fromJson(data, SessionRequest.class);

			session.getApp().setBrowser(session.getBrowser());

			ApplicationLaunchRequest sessionCreationRequest = new ApplicationLaunchRequest();

			sessionCreationRequest.setApplication(session.getApp());

			sessionCreationRequest.setBotId1(session.getTestBotId());

			sessionCreationRequest.setTestBotName(session.getTestBotName());

			Function function = new Function();

			function.setId(session.getFunctionId());

			function.setName(session.getTestBotName());

			function.setLocations("location");

			sessionCreationRequest.setFunction(function);

			String sessionId = null;

			if (sessionCreationRequest.getLauncherMode() == null)
				sessionCreationRequest.setLauncherMode(LauncherMode.ELEMENTS_RECORDING);

			try {
				if (AgentSingletonUtill.getInstance().getLearningSessionId() == null && session.isLaunchBrowser()) {

					sessionId = this.launchApplication(request.getTaskId(), request.getType(),
							sessionCreationRequest.getApplication(), sessionCreationRequest.getFunction(),
							sessionCreationRequest.getLauncherMode());
//				return response;
				}
				AgentSingletonUtill.getInstance().setLearningSessionId(sessionId);

				AgentSingletonUtill.getInstance().setFunctionName(session.getFunctionId());

				AgentSingletonUtill.getInstance().setBotId(session.getTestBotId());

				AgentSingletonUtill.getInstance().setBotName(session.getTestBotName());

				AgentSingletonUtill.getInstance().getEventRequestListMap().put(session.getTestBotName(),
						new LinkedList<EventRequest>());

				TaskHelper helper = (TaskHelper) SessionRegistry.getRegisteredObject();

				helper.setAut(sessionCreationRequest.getApplication());

				helper.setFunction(sessionCreationRequest.getFunction());

				response = new ExecuteTaskResponse();

				response.setResult(ActionResult.S);

				response.setData(JsonUtils.toJson(new ApplicationLaunchResponse(session.getRecordingSessionId())));

			} catch (Exception e) {

				response = new ExecuteTaskResponse();

				response.setResult(ActionResult.F);

				response.setRemarks(e.getMessage());

				TenjinProxyServer.getInstance().stop();

			}

			response.setTaskId(request.getTaskId());

			response.setType(request.getType());

			response.setPlugin(request.getPlugin());

			return response;

		} else if (request.getType().equalsIgnoreCase(TaskType.RECORD.task)) {

			ExecuteTaskResponse response = new ExecuteTaskResponse();

			if ((AgentSingletonUtill.getInstance().getEventRequestListMap())
					.get(AgentSingletonUtill.getInstance().getFunctionName()) != null) {

				LinkedList<EventRequest> eventList = new LinkedList<>();

				eventList.add(JsonUtils.fromJson(request.getData(), EventRequest.class));

				AgentSingletonUtill.getInstance().getEventRequestListMap()
						.put(AgentSingletonUtill.getInstance().getFunctionName(), eventList);

			} else {
				AgentSingletonUtill.getInstance().getEventRequestListMap()
						.get(AgentSingletonUtill.getInstance().getFunctionName())
						.add(JsonUtils.fromJson(request.getData(), EventRequest.class));
			}
			response.setTaskId(request.getTaskId());

			response.setType(request.getType());

			response.setPlugin(request.getPlugin());

			return response;

		}

		else if (request.getType().equalsIgnoreCase(TaskType.LEARN.name())) {

			TaskHelper helper = null;

			ExecuteTaskResponse response = null;

			String data = request.getData();

			TestData bot = JsonUtils.fromJson(data, TestData.class);

			try {

				helper = (TaskHelper) SessionRegistry.getRegisteredObject();

				helper.setAut(bot.getApplication());

				helper.setFunction(bot.getFunction());

				helper.setTask(request.getType());

				helper.setTestStep(bot.getTestStep());

				Executor executor = new BotExecutorImpl();

				TestDataResult result = executor.execute(bot, helper.getApplication());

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

				result.setAppid(bot.getApplication().getAppId());

				result.setStepIteration(bot.getTestStep().getStepIteration());

				result.setTestStepRecordId(bot.getTestStep().getTestStepRecordId());

				result.setTestBotId(bot.getTestBotId());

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

		} else {

			TaskHelper helper = (TaskHelper) SessionRegistry.getRegisteredObject();

			ExecuteTaskResponse response = new ExecuteTaskResponse();

			try {

				if (request.getType().equalsIgnoreCase(TaskType.END_SESSION.task)) {

					AgentSingletonUtill.getInstance().setLearningSessionId(null);

					SwitchToLatestWindow.closeAllWindows(helper.getApplication().getDriver());

					SwitchToLatestWindow.clearWindowStack();

					helper.getApplication().destroy();

					TenjinProxyServer.getInstance().stop();

				} else if (request.getType().equalsIgnoreCase(TaskType.CLOSE_BROWSER.task)) {

					try {
						AgentSingletonUtill.getInstance().setLearningSessionId(null);

						SwitchToLatestWindow.closeAllWindows(helper.getApplication().getDriver());

						SwitchToLatestWindow.clearWindowStack();

						helper.getApplication().logout();

						helper.getApplication().destroy();

						SessionRegistry.setSessionCleared(true);

					} catch (Exception e) {

					}
				} else if (request.getType().equalsIgnoreCase(TaskType.ABORT.task)) {

					Application.abortRun.set(true);
				}

				response.setType(request.getType());

				response.setResult(ActionResult.S);

			} catch (Exception e) {

				log.error(e.getMessage());

				response = new ExecuteTaskResponse();

				response.setRemarks(e.getMessage());

				response.setResult(ActionResult.F);

				response.setType(request.getType());

			} finally {

				SessionRegistry.setSessionCleared(true);

				response.setTaskId(request.getTaskId());

				response.setType(request.getType());

				response.setPlugin(request.getPlugin());

			}

			return response;
		}
	}

	private String launchApplication(long taskId, String taskType, ApplicationUnderTest app, Function function,
			LauncherMode mode) {

		Application application = null;

		// if (taskType.equalsIgnoreCase(TaskType.BOT_STEP_EXECUTE.task)
		// || taskType.equalsIgnoreCase(TaskType.BOT_EXECUTE.task)) {
		//
		// String adapter = AgentProperties.getProperty("bot.selenium.adapter");
		// boolean isAdapterEnabled = (adapter != null && adapter.equals("true"));
		//
		// if (isAdapterEnabled)
		// application = SeleniumTaskFactory.createLauncherInstance(app.getAdapter());
		//
		// } else {
		application = SeleniumTaskFactory.createLauncherInstance(app.getAdapter());
		// }

		if (application == null) {

			log.info("Initializing Default adapter");

			application = new DefaultAssistedLearnerImpl();

		}

		TaskHelper data = new TaskHelper();

		data.setTaskId(taskId);

		data.setTask(taskType);

		data.setApplication(application);

		SessionRegistry.registerObject(data);

		AgentSingletonUtill.getInstance().getSessionList().put(Thread.currentThread().getName(),
				SessionRegistry.getRegisteredObject());

		Launcher launch = new Launcher();

		String sessionId = launch.launch(application, app, function, mode);

		log.info("Application launched successfully and created session ---> {}", sessionId);

		return sessionId;
	}

	boolean checkForCloudPlatform(String data) {

		JSONObject json = new JSONObject(data);
		Device device = null;
		try {
			if (json.get("device") != null) {
				log.info("checking for the cloud browser property");
				ObjectMapper maper = new ObjectMapper();
				maper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				device = maper.readValue(json.get("device").toString(), Device.class);

			}
		} catch (Exception e) {

			return false;
		}
		return device.isCloudBrowser();
	}

}
