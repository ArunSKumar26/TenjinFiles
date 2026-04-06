package com.yethi.tenjin.selenium.adapter.autolearner.legacy;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import com.yethi.tenjin.ApplicationUnderTest;
import com.yethi.tenjin.Function;
import com.yethi.tenjin.automation.sessions.SessionRegistry;
import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.sdk.adapter.Application;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskResponse;
import com.yethi.tenjin.selenium.assistedlearner.DefaultAssistedLearnerImpl;
import com.yethi.tenjin.selenium.tasks.SeleniumTaskFactory;
import com.yethi.tenjin.selenium.tasks.TaskHelper;
import com.yethi.tenjin.selenium.tasks.models.LauncherMode;
import com.yethi.tenjin.selenium.utils.Launcher;
import com.yethi.tenjin.selenium.utils.SwitchToLatestWindow;
import com.yethi.tenjin.utilities.JsonUtils;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class LegacyLearner {

	public ExecuteTaskResponse learn(long taskId, String taskType, String data) {
		log.debug("Initiaing legacy learner task");
		log.debug("task data --> {}", data);
		ExecuteTaskResponse response = new ExecuteTaskResponse();

		long startMillis = System.currentTimeMillis();
		LegacyLearnResponse legacyLearnResponse = new LegacyLearnResponse();

		LegacyLearnRequest request = JsonUtils.fromJson(data, LegacyLearnRequest.class);
		legacyLearnResponse.setRequest(request);
		legacyLearnResponse.setStartTime(new Date());

		launchApplication(taskId, taskType, request.getApplication(), request.getFunction(), LauncherMode.NORMAL);

		TaskHelper taskHelper = (TaskHelper) SessionRegistry.getRegisteredObject();

		if (taskHelper == null || taskHelper.getApplication() == null) {
			log.error("Error --> No Application Session present");
			response.setResult(ActionResult.E);
			response.setRemarks(
					"No application session was found. Either the application under test was not launched, or there was an interruption in the connection. Please try again.");
			return response;
		}

		log.info("Launched Application --> {}", taskHelper.getAut().getName());

		if (request.getFunction().isLoginRequired())
			taskHelper.getApplication().login(request.getCredentials().getUserName(),
					request.getCredentials().getPassword());

		log.info("Logged in as {}", request.getCredentials().getUserName());

		List<LocationLearningResult> locations = new ArrayList<>();

		try {

//			locations = new FunctionLearner(taskHelper.getAut().getAppId(), taskHelper.getApplication(),
//					request.getFunction()).learnFunction(request.getAssistedLearningData());

			FunctionLearner functionLearner = ((FunctionLearner) taskHelper.getApplication().getDiscoverer());

			functionLearner.setAppId(taskHelper.getAut().getAppId());
			functionLearner.setFunction(request.getFunction());

			locations = functionLearner.learnFunction(request.getAssistedLearningData());

			Optional<LocationLearningResult> errorResult = locations.stream()
					.filter(r -> r.getResult().equals(LearningResult.FAILURE)).findFirst();

			if (errorResult.isPresent()) {
				legacyLearnResponse.setResult(LearningResult.FAILURE);
			} else {
				legacyLearnResponse.setResult(LearningResult.SUCCESS);
			}

		} catch (Exception e) {
			legacyLearnResponse.setResult(LearningResult.FAILURE);
			legacyLearnResponse.setRemarks(e.getMessage());
		}

		legacyLearnResponse.setEndTime(new Date());
		legacyLearnResponse.setElapsedTime(System.currentTimeMillis() - startMillis);
		legacyLearnResponse.setLocations(locations);
		response.setData(JsonUtils.toJson(legacyLearnResponse));
		response.setRemarks(legacyLearnResponse.getRemarks());

		try {

			taskHelper.getApplication().recover();
			log.info("Recovered..");

			taskHelper.getApplication().logout();
			log.info("Logged out");

			if (Application.abortRun.get()) {
				response.setResult(ActionResult.A);
				response.setRemarks("Internal error please contact tenjin support.");
			} else {

				if (legacyLearnResponse.getResult().equals(LearningResult.SUCCESS)) {
					response.setResult(ActionResult.S);
				} else {
					response.setResult(ActionResult.F);
				}
				String outputData = JsonUtils.toJson(locations);
				response.setData(outputData);
			}

		} catch (Exception e) {
			log.error(e.getMessage());
			response.setResult(ActionResult.E);
			response.setRemarks("Internal error please contact tenjin support.");
		} finally {
			taskHelper.getApplication().destroy();
			SwitchToLatestWindow.clearWindowStack();
			Application.abortRun.set(false);
		}

		return response;
	}

	private void launchApplication(long taskId, String taskType, ApplicationUnderTest aut, Function function, LauncherMode mode) {
//		Launcher launcher = new Launcher();
//		launcher.launch(taskId, aut, function, mode);

		Application application = SeleniumTaskFactory.createLauncherInstance(aut.getAdapter());

		if (application == null) {
			log.info("Initializing Default adapter");
			application = new DefaultAssistedLearnerImpl();
		}
		
		TaskHelper data = new TaskHelper();
		data.setTaskId(taskId);
		data.setTask(taskType);
		data.setApplication(application);
		data.setAut(aut);
		data.setFunction(function);

		SessionRegistry.registerObject(data);

		Launcher launch = new Launcher();

		launch.launch(application, aut, function, mode);

		log.info("Application launched successfully.");

	}

}
