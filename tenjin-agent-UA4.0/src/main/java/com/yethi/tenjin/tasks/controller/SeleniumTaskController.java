package com.yethi.tenjin.tasks.controller;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;
import org.openqa.selenium.json.Json;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.yethi.tenjin.ApplicationUnderTest;
import com.yethi.tenjin.Function;
import com.yethi.tenjin.TestObject;
import com.yethi.tenjin.executor.ExecutorBlock;
import com.yethi.tenjin.executor.TestData;
import com.yethi.tenjin.executor.TestStep;
import com.yethi.tenjin.sdk.plugins.PluginType;
import com.yethi.tenjin.sdk.tasks.TaskType;
import com.yethi.tenjin.sdk.tasks.models.EventRequest;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskRequest;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskResponse;
import com.yethi.tenjin.tasks.model.RecordRequest;
import com.yethi.tenjin.tasks.model.WebCommandRequest;
import com.yethi.tenjin.tasks.service.TasksService;
import com.yethi.tenjin.utilities.AgentProperties;
import com.yethi.tenjin.utilities.JsonUtils;

import lombok.extern.slf4j.Slf4j;

/**
 * @author Virupaksha.VT
 *
 */
@Slf4j
@CrossOrigin("*")
@RestController
public class SeleniumTaskController {

	private final TasksService tasksService;

	public SeleniumTaskController(TasksService tasksService) {

		this.tasksService = tasksService;

	}

	@PostMapping("/sessions")
	public ResponseEntity<ExecuteTaskResponse> launchAut(@RequestBody ExecuteTaskRequest request) {

		log.info("Launch application request accepted.");

		return ResponseEntity.ok().body(tasksService.launchSeleniumSession(request));

	}

	@PostMapping("/api/learn1")
	public ResponseEntity<String> extension(@RequestBody String request) {

		log.info("Assited learning initaited.");

		return ResponseEntity.ok().body(tasksService.handleLearnRequestFromExtension(request));

	}

	@PostMapping("/api/startsession")
	public ResponseEntity<Object> startsession(@RequestBody String sessionRequest) {

		String obj = new JSONObject(sessionRequest).getJSONObject("app").get("appId").toString();

		sessionRequest = sessionRequest.replace(obj, "12345");

		WebCommandRequest commandRequest = JsonUtils.fromJson(sessionRequest, WebCommandRequest.class);

		if (commandRequest.getWebActions() != null && commandRequest.getWebActions().size() > 0) {

			ExecuteTaskRequest request1 = new ExecuteTaskRequest();

			sessionRequest = sessionRequest.replace(obj, "12345");

			request1.setData(sessionRequest);

			request1.setPlugin(PluginType.SELENIUM.plugin);

			request1.setTaskId(12345);

			request1.setHost(null);

			request1.setType(TaskType.LAUNCH_ONLINE.task);

			// tasksService.launchSeleniumSession(request1);

			try {
				Thread.sleep(5000);
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

			sessionRequest = sessionRequest.replace("resolvedElement", "element");

			commandRequest = JsonUtils.fromJson(sessionRequest, WebCommandRequest.class);

			ExecuteTaskRequest request = new ExecuteTaskRequest();

			TestData testObjecData = new TestData();

			TestStep step = new TestStep();

			step.setClearSession(false);
			testObjecData.setTestStep(step);
			List<ExecutorBlock> listvblocks = new ArrayList<>();

			ExecutorBlock block = new ExecutorBlock();

			block.setActions(commandRequest.getWebActions());

			listvblocks.add(block);

			testObjecData.setBlocks(listvblocks);

			ApplicationUnderTest app = commandRequest.getApp();

			app.setBrowser(commandRequest.getBrowser());

			Function function = new Function();

			function.setId(commandRequest.getFunctionId());

			function.setName(commandRequest.getTestBotName());

			function.setLocations("location");

			testObjecData.setFunction(function);

			testObjecData.setApplication(app);

			request.setData(JsonUtils.toJson(testObjecData));

			request.setTaskId(12345);

			request.setPlugin(PluginType.SELENIUM.plugin);

			request.setType(TaskType.BOT_EXECUTE.task);

			tasksService.utilityLogin(request, request1);

		} else {
			ExecuteTaskRequest request = new ExecuteTaskRequest();

			sessionRequest = sessionRequest.replace(obj, "12345");

			request.setData(sessionRequest);

			request.setPlugin(PluginType.SELENIUM.plugin);

			request.setTaskId(12345);

			request.setHost(null);

			request.setType(TaskType.LAUNCH_ONLINE.task);
			tasksService.cleareventRequestlist();
			tasksService.launchSeleniumSession(request);
		}
		return ResponseEntity.status(HttpStatus.NO_CONTENT).build();

	}

	@PostMapping("/api/record")
	public ResponseEntity<Object> record(@RequestBody RecordRequest recordRequest) {

		if (!recordRequest.isEnableRecord()) {

			tasksService.geteventRequestlist(recordRequest.getParentActionId());

		}

		tasksService.cleareventRequestlist();

		return ResponseEntity.status(HttpStatus.NO_CONTENT).build();

	}

	@PostMapping("/api/learn")
	public ResponseEntity<String> learn(@RequestBody String commandRequestl) {

		try {

			String obj = new JSONObject(commandRequestl).getJSONObject("app").get("appId").toString();

			commandRequestl = commandRequestl.replace("resolvedElement", "element");

			// String obj = new
			// JSONObject(commandRequestl).getJSONObject("app").get("appId").toString();

			commandRequestl = commandRequestl.replace(obj, "12345");

			WebCommandRequest commandRequest = JsonUtils.fromJson(commandRequestl, WebCommandRequest.class);

			if (commandRequest.isLaunchBrowser()) {

				ExecuteTaskRequest request = new ExecuteTaskRequest();

				commandRequestl = commandRequestl.replace(obj, "12345");

				request.setData(commandRequestl);

				request.setPlugin(PluginType.SELENIUM.plugin);

				request.setTaskId(12345);

				request.setHost(null);

				request.setType(TaskType.LAUNCH_ONLINE.task);

				tasksService.launchSeleniumSession(request);

			}
			ExecuteTaskRequest request1 = new ExecuteTaskRequest();

			TestData testObjecData = new TestData();

			List<ExecutorBlock> listvblocks = new ArrayList<>();

			ExecutorBlock block = new ExecutorBlock();

			block.setActions(commandRequest.getWebActions());

			listvblocks.add(block);

			testObjecData.setBlocks(listvblocks);

			ApplicationUnderTest app = new ApplicationUnderTest();

			app.setBrowser(commandRequest.getBrowser());

			Function function = new Function();

			function.setId(commandRequest.getFunctionId());

			function.setName(commandRequest.getTestBotName());

			function.setLocations("location");

			testObjecData.setFunction(function);

			testObjecData.setApplication(app);

			request1.setData(JsonUtils.toJson(testObjecData));

			request1.setTaskId(12345);

			request1.setPlugin(PluginType.SELENIUM.plugin);

			request1.setType(TaskType.LEARN.task);

			tasksService.replayAction(request1);

			return ResponseEntity.ok().body("Application learnt successfully");
		} catch (Exception e) {

			// to check the tenjinonline or enterprise
			String instance = AgentProperties.getProperty("tenjin.instanceid");
			if (!StringUtils.isBlank(instance)) {
				try {

					tasksService.addEventRequest(commandRequestl);

					log.info(commandRequestl.toString());

				} catch (Exception e1) {

					return ResponseEntity.badRequest().body(e.getMessage());
				}
				 return ResponseEntity.ok().build();
			}

			log.info("Assited learning initaited.");

			return ResponseEntity.ok().body(tasksService.handleLearnRequestFromExtension(commandRequestl));
		}
	}

	@PostMapping("/api/metadata/elements/resolve")
	public ResponseEntity<Object> resolveElement(@RequestBody EventRequest request) {

		try {

			// tasksService.addEventRequest(request);
			tasksService.addEventRequest(request.toString());

			log.info(request.toString());

		} catch (Exception e) {

			return ResponseEntity.badRequest().body(e.getMessage());

		}

		return ResponseEntity.ok().build();
	}

	@DeleteMapping("/api/sessions")
	public ResponseEntity<Object> destroySession() {

		ExecuteTaskRequest request = new ExecuteTaskRequest();

		request.setPlugin(PluginType.SELENIUM.plugin);

		request.setTaskId(12345);

		request.setHost(null);

		request.setType(TaskType.END_SESSION.task);

		tasksService.abortTask(request);

		return ResponseEntity.status(HttpStatus.NO_CONTENT).build();

	}

}
