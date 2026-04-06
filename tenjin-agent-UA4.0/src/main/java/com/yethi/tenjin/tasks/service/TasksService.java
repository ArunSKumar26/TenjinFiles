package com.yethi.tenjin.tasks.service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;

import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.yethi.tenjin.HostConnection;
import com.yethi.tenjin.Locator;
import com.yethi.tenjin.ResolvedScreen;
import com.yethi.tenjin.TestObject;
import com.yethi.tenjin.automation.sessions.SessionRegistry;
import com.yethi.tenjin.crypto.Crypto;
import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.sdk.exceptions.BridgeException;
import com.yethi.tenjin.sdk.plugins.PluginType;
import com.yethi.tenjin.sdk.tasks.Task;
import com.yethi.tenjin.sdk.tasks.TaskType;
import com.yethi.tenjin.sdk.tasks.models.BotActionRequest;
import com.yethi.tenjin.sdk.tasks.models.Element;
import com.yethi.tenjin.sdk.tasks.models.ElementRecorderRequest;
import com.yethi.tenjin.sdk.tasks.models.ElementRequest;
import com.yethi.tenjin.sdk.tasks.models.EventRequest;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskRequest;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskResponse;
import com.yethi.tenjin.sdk.tasks.models.Screen;
import com.yethi.tenjin.sdk.tasks.models.UnresolvedScreen;

import com.yethi.tenjin.tasks.PluginFactory;
import com.yethi.tenjin.tasks.PluginTaskExecutor;
import com.yethi.tenjin.tasks.TaskInitializedResponse;
import com.yethi.tenjin.tasks.exception.SessionNotFoundException;
import com.yethi.tenjin.utilities.AgentProperties;
import com.yethi.tenjin.utilities.AgentSingletonUtill;
import com.yethi.tenjin.utilities.JsonUtils;
import com.yethi.tenjin.utilities.ObjectMapperUtils;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

/**
 * @author Virupaksha.VT
 *
 */

@Slf4j
@Service
public class TasksService {

	private Map<String, CompletableFuture<ExecuteTaskResponse>> runningTasks = new ConcurrentHashMap<>(1);

	LinkedList<BotActionRequest> botActionsRequestList = new LinkedList<BotActionRequest>();

	LinkedList<EventRequest> eventRequestList = new LinkedList<EventRequest>();

	@Autowired
	ExtentionLearner exentionlearner;

	@Getter
	private Map<String, Task> taskPluginMap = new ConcurrentHashMap<>(1);

	private final PluginFactory pluginFactory;

	private final HostConnection hostConnection;

	@Autowired
	private RequestBuilder requestBuilder;
	
	@Autowired
	private  DesktopAutomationService desktopAutomationService;


	private final SeleniumAutomationService selAutomationService;
	

	/**
	 * 
	 * @param pluginFactory
	 * @param hostConnection
	 * @param selAutomationService
	 */
	public TasksService(PluginFactory pluginFactory, HostConnection hostConnection,
			SeleniumAutomationService selAutomationService) {

		this.pluginFactory = pluginFactory;

		this.hostConnection = hostConnection;

		this.selAutomationService = selAutomationService;

	}

	/**
	 * 
	 * @param request
	 * @return
	 */
	public TaskInitializedResponse runTask(ExecuteTaskRequest request) {

		TaskInitializedResponse response = ObjectMapperUtils.map(request, TaskInitializedResponse.class);

		Task task = pluginFactory.getPlugin(request.getPlugin());

		log.info("Initialized plugin --> {}", request.getPlugin());

		if (request.getData() == null || request.getData().isEmpty())
			throw new SessionNotFoundException("Task Initialization failed.");

		if (!StringUtils.isBlank(request.getAesKey()) && (request.getPlugin().equals(PluginType.API.plugin)
				|| request.getPlugin().equals(PluginType.DATABASE.plugin)
				|| request.getPlugin().equals(PluginType.EMAIL.plugin))) {
			String data = new Crypto().getDecryptedData(request.getAesKey(), request.getData());
			request.setData(data);
		}

		initExecution(task, request);

		response.setResult(ActionResult.S);

		return response;

	}

	/**
	 * 
	 * @param plugin
	 * @param request
	 */
	private void initExecution(Task plugin, ExecuteTaskRequest request) {

		String taskId = String.valueOf(request.getTaskId());

		try {

			ThreadPoolExecutor executor = (ThreadPoolExecutor) Executors.newCachedThreadPool();

			CompletableFuture<ExecuteTaskResponse> task = CompletableFuture.supplyAsync(() -> {

				// LocalDateTime starttime = LocalDateTime.now();

				// log.info("Execution Started on {} for task Id {}", starttime, taskId);

				if (taskPluginMap.containsKey(taskId)) {

					Task runningTask = taskPluginMap.get(taskId);

					return runningTask.execute(request);

				} else {

					PluginTaskExecutor taskExecutor = new PluginTaskExecutor();

					return taskExecutor.execute(plugin, request);

				}

			}, executor);

			if (!taskPluginMap.containsKey(taskId))
				taskPluginMap.put(taskId, plugin);

			runningTasks.put(taskId, task);

			task.whenComplete((result, error) -> {

				// LocalDateTime endtime = LocalDateTime.now();

				// log.info("Execution Started on {} for task Id {}", endtime, taskId);

				String id = null;

				try {

					id = String.valueOf(result.getTaskId());

					if (SessionRegistry.isSessionCleared()) {

						taskPluginMap.remove(id);

					}

					runningTasks.remove(id);

				} catch (Exception e) {

					log.error("Task {} encountered an error: ", error.getMessage());
				}

				if (error != null) {

					log.error("Encountered an error: {} {}", error.getMessage(), error.getLocalizedMessage());

					ExecuteTaskResponse response = new ExecuteTaskResponse();
					response.setResult(ActionResult.A);
					response.setRemarks(error.getMessage().toString());
					response.setTaskId(request.getTaskId());
					response.setPlugin(request.getPlugin());
					response.setData(request.getData());

					hostConnection.setCallBackUri(request.getHost().getCallBackUri());
					hostConnection.setToken(request.getHost().getToken());

					if (!StringUtils.isBlank(request.getAesKey()) && (request.getPlugin().equals(PluginType.API.plugin)
							|| request.getPlugin().equals(PluginType.DATABASE.plugin))) {

						// String data = new Crypto().getEncryptedData(request.getAesKey(),
						// result.getData());
						// result.setData(data);

					}

					hostConnection.sendResponseToServer(response, request.getTaskId(), request.getCommandId(), request);

				} else {

					boolean pollingEnabled = Boolean.parseBoolean(AgentProperties.getProperty("polling.enabled"));

					if (pollingEnabled) {

						if (request.getType().equals(TaskType.GET_CONNECTED_DEVICES.task)) {
							hostConnection.sendConnectedDeviceListToServer(result);
						} else {

							hostConnection.setCallBackUri(request.getHost().getCallBackUri());
							hostConnection.setToken(request.getHost().getToken());

							if (!StringUtils.isBlank(request.getAesKey())
									&& (request.getPlugin().equals(PluginType.API.plugin)
											|| request.getPlugin().equals(PluginType.DATABASE.plugin))) {
								// String data = new Crypto().getEncryptedData(request.getAesKey(),
								// result.getData());
								// result.setData(data);
							}

							hostConnection.sendResponseToServer(result, request.getTaskId(), request.getCommandId(),
									request);

						}

					} else {

						hostConnection.sendResponseToServer(result);

					}
				}
			});

		} catch (Exception e) {

			log.error("Error initializing task {}", request.getTaskId(), e);

			Thread.currentThread().interrupt();

			throw new BridgeException("Could not initialize task due to an unexpected error. Please contact support.");

		}

	}

	/**
	 * 
	 * @param request
	 */

	public void abortTaskAndInformServer(ExecuteTaskRequest request) {

		ExecuteTaskResponse response = null;

		try {

			response = abortTask(request);

		} catch (Exception e) {

			log.error("Error occurred while aborting task", e);

			response = new ExecuteTaskResponse();

			response.setType(request.getType());

			response.setRemarks("Task :" + request.getTaskId() + " couldn't abort due to error: " + e.getMessage());

			response.setResult(ActionResult.E);

		} finally {

			hostConnection.sendResponseToServer(response, request.getTaskId(), request.getCommandId(), request);

		}
	}

	/**
	 * 
	 * @param request
	 * @return
	 */

	public ExecuteTaskResponse launchSeleniumSession(ExecuteTaskRequest request) {

		Task task = pluginFactory.getPlugin(request.getPlugin());

		log.info("Initialized Plugin --> {}", request.getPlugin());

		ExecuteTaskResponse response = selAutomationService.launchApplication(request, task);

		getTaskPluginMap().put(String.valueOf(request.getTaskId()), task);

		return response;

	}

	/**
	 * 
	 * @param request
	 */
	public void replayAction(ExecuteTaskRequest request) {

		Task task = taskPluginMap.get("12345");

		task.execute(request);

		JSONObject response = null;

		String unresolvedScreen = AgentSingletonUtill.getInstance().getUnresolvedScreen();// response.get("testBotScreenData").toString();

		String serverHostName = AgentProperties.getProperty("tenjin.host");
		;// AgentSingletonUtill.getInstance().getServerHostName();

		String headerName = "X-INS-ID";

		String instanceId = AgentProperties.getProperty("tenjin.instanceid");// AgentSingletonUtill.getInstance().getInstanceId();

		log.info("sending data to metadata service");

		String url = serverHostName + "/api/public/functions/" + AgentSingletonUtill.getInstance().getFunctionName()
				+ "/elements/resolve/bulk";

		/**
		 * handling the testbaotscreen data over the network UnresolvedScreen
		 */

		List<Set<ElementRequest>> list = new LinkedList<>();

		List<Set<ElementRequest>> failedlist = new LinkedList<>();

		UnresolvedScreen localScreenData = JsonUtils.fromJson(unresolvedScreen, UnresolvedScreen.class);

		try {

			Set<ElementRequest> elementsSet = localScreenData.getElements();

			int elemCount = 0;

			Set<ElementRequest> elementsSetLocal = new LinkedHashSet<>();

			for (ElementRequest elementRequest : elementsSet) {

				elemCount++;

				elementsSetLocal.add(elementRequest);

				if (elemCount == 21) {

					log.info("Elements added in first call is {}", elementsSetLocal.size());

					elemCount = 0;

					list.add(elementsSetLocal);

					elementsSetLocal = new LinkedHashSet<>();

				}

			}

			if (elemCount < 21) {

				log.info("Elements added in first call is {}", elementsSetLocal.size());

				list.add(elementsSetLocal);

			}
		} catch (Exception e) {
			// TODO: handle exception
		}

		/**
		 * sending the data to the metadata service
		 */
		for (Set<ElementRequest> localelm : list) {

			localScreenData.setElements(localelm);

			unresolvedScreen = JsonUtils.toJson(localScreenData).toString();

			int retryCount = 4;

			boolean status = true;

			while (retryCount > 0 && status) {

				try {

					response = requestBuilder.post(url, unresolvedScreen, headerName, instanceId);

					response.put("status", "0");

					response.put("message", "Screen sent to the metadata");

					status = false;

				} catch (Exception e) {

					retryCount--;

					log.error("Error while sending Screen to the metadata retrying the call");

					if (retryCount == 0) {

						failedlist.add(localelm);

						log.error("Error while sending Screen to the metadata");

						response.put("status", "1");

						response.put("message", "Error while sending Screen to the metadata");

					}
				}
			}
		}
		/**
		 * removing the entries
		 */
		AgentSingletonUtill.getInstance().setLearningSessionId(null);
		AgentSingletonUtill.getInstance().setUnresolvedScreen(null);
	}

	/**
	 * 
	 * @param request
	 */
	public void launchSeleniumSessionAndInformServer(ExecuteTaskRequest request) {

		ExecuteTaskResponse response = null;

		try {

			Task task = pluginFactory.getPlugin(request.getPlugin());

			log.info("Initialized Plugin --> {}", request.getPlugin());
			getTaskPluginMap().put(String.valueOf(request.getTaskId()), task);
			
			response = selAutomationService.launchApplication(request, task);

			

		} catch (Exception e) {

			log.error("Error occurred while aborting task", e);

			response = new ExecuteTaskResponse();

			response.setType(request.getType());

			response.setRemarks("Task :" + request.getTaskId() + " start due to error: " + e.getMessage());

			response.setResult(ActionResult.E);

		} finally {

			hostConnection.sendResponseToServer(response, request.getTaskId(), request.getCommandId(), request);

		}
	}

	/**
	 * 
	 * @param data
	 * @return
	 */
	public String handleLearnRequestFromExtension(String data) {

		return selAutomationService.extension(data, taskPluginMap);
		

	}
	public String handleLearnRequestFromDotNetServer(String data) {
        ExecuteTaskRequest taskRequest=new ExecuteTaskRequest();
        taskRequest.setType("ASSISTEDLEARN");
        taskRequest.setPlugin(PluginType.DESKTOP.plugin);
		return desktopAutomationService.extension(data, taskPluginMap,taskRequest);

	}

	/**
	 * 
	 * @param request
	 * @return
	 */

	public ExecuteTaskResponse abortTask(ExecuteTaskRequest request) {
		String taskId = String.valueOf(request.getTaskId());

		CompletableFuture<ExecuteTaskResponse> task = runningTasks.get(taskId);

		if (task != null) {

			Task runningTask = taskPluginMap.get(taskId);

			ExecuteTaskResponse response = runningTask.execute(request);

			task.cancel(true);

			runningTasks.remove(taskId);

			taskPluginMap.remove(taskId);

			return response;

		} else if (taskPluginMap.containsKey(taskId)) {

			Task runningTask = taskPluginMap.get(taskId);

			ExecuteTaskResponse response = runningTask.execute(request);

			taskPluginMap.remove(taskId);

			return response;

		}

		ExecuteTaskResponse response = new ExecuteTaskResponse();

		response.setType(request.getType());
		try {
			log.info("closing the desktop session with pid "+ AgentSingletonUtill.getInstance().getSessionList().get("desktopSession"));
			Runtime.getRuntime().exec("taskkill /F /PID "+ AgentSingletonUtill.getInstance().getSessionList().get("desktopSession"));
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		response.setRemarks("Task :" + taskId + " is not executing.");

		response.setResult(ActionResult.E);

		return response;
	}

	/**
	 * To adding the recorded elements from the extension
	 * 
	 * @param request
	 */

	public void addEventRequest(String requestdata) {

		try {
//process the request to map the recorded element
			ExecuteTaskRequest request12 = JsonUtils.fromJson(requestdata, ExecuteTaskRequest.class);

			ElementRecorderRequest element = JsonUtils.fromJson(request12.getData(), ElementRecorderRequest.class);

			EventRequest request = new EventRequest();
			TestObject testeleme = element.getScreen().getElements().get(0);
			request.setAction(element.getAction().name());
			request.setData(element.getData());
			com.yethi.tenjin.sdk.tasks.models.Element eleme = new Element();
			eleme.setAction(element.getAction().name());
			eleme.setLabel(testeleme.getLabel());
			LinkedHashSet<Locator> loc = new LinkedHashSet<Locator>();
			loc.addAll(testeleme.getLocators());
			eleme.setLocators(loc);
			eleme.setDropValues(testeleme.getDropValues());
			eleme.setTag(testeleme.getTag());
			eleme.setName(testeleme.getName());
			eleme.setDimension(testeleme.getDimension());
			eleme.setCoordinates(testeleme.getCoordinates());
			eleme.setScreenshot(testeleme.getScreenshot());
			eleme.setElementClass(testeleme.getElementClass());
			eleme.setXpath(testeleme.getXpath());
			Screen scren = new Screen();
			ResolvedScreen screnn = testeleme.getScreen() != null ? testeleme.getScreen() : new ResolvedScreen();
			scren.setDimension(testeleme.getScreen().getDimension());
			scren.setScreenshot(testeleme.getScreenshot());
			scren.setTitle(element.getScreen().getTitle());
			scren.setLogicalName(element.getScreen().getTitle());
			scren.setType(element.getScreen().getType());
			scren.setUri(element.getScreen().getUri());
			scren.setLocator(element.getScreen().getLocator());
			scren.setIsRoot(screnn.isRoot());
			eleme.setScreen(scren);
			eleme.setText(testeleme.getText());
			request.setElement(eleme);

			eventRequestList.add(request);

		} catch (Exception e) {

		}

	}

	/**
	 * Clearing the entries after completing the recording
	 */

	public void cleareventRequestlist() {

		eventRequestList.clear();

		AgentSingletonUtill.getInstance().getEventRequestListMap().clear();

	}

	/**
	 * 
	 * @param recordingEnabled
	 * @param functionId
	 * @return
	 */

	public String recordingSwitch(boolean recordingEnabled, String functionId) {

		String status = null;

		if (!recordingEnabled) {

			try {

				JSONObject response = geteventRequestlist(null);

				cleareventRequestlist();

				log.info("received response from test builder");

			} catch (Exception e) {

			}

		} else {

			cleareventRequestlist();

		}

		return status;
	}

	/**
	 * 
	 * @param string
	 * @return
	 */
	public JSONObject geteventRequestlist(String parentActionId) {

		/*
		 * List<EventRequest> eventsRequest = new ArrayList<EventRequest>();
		 * 
		 * eventsRequest = AgentSingletonUtill.getInstance().getEventRequestListMap()
		 * .get(AgentSingletonUtill.getInstance().getFunctionName());
		 */
		exentionlearner.setParentActionId(parentActionId);
		if (eventRequestList != null && !eventRequestList.isEmpty()) {
			JSONObject response = exentionlearner.getUnResolveElementList(eventRequestList);
			return response;
		}
		return null;
	}

	public void utilityLogin(ExecuteTaskRequest request, ExecuteTaskRequest request1) {

		launchSeleniumSession(request1);
		try {
			Thread.sleep(5000);
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		Task task = pluginFactory.getPlugin(request.getPlugin());

		task.execute(request);

		try {
			Thread.sleep(5000);
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		cleareventRequestlist();
	}

}
