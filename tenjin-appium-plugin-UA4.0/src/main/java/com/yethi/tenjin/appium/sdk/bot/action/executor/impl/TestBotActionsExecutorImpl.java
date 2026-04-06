/**
 * 
 */
package com.yethi.tenjin.appium.sdk.bot.action.executor.impl;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.Platform;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yethi.tenjin.Action;
import com.yethi.tenjin.AgentHost;
import com.yethi.tenjin.ConditionType;
import com.yethi.tenjin.Device;
import com.yethi.tenjin.ExecutionControl;
import com.yethi.tenjin.Locator;
import com.yethi.tenjin.TestObject;
import com.yethi.tenjin.appium.device.model.MobileDevice;
import com.yethi.tenjin.appium.device.monitor.DeviceMonitorRegistry;
import com.yethi.tenjin.appium.device.monitor.DeviceMonitorService;
import com.yethi.tenjin.appium.sdk.adapter.AppiumApplication;
import com.yethi.tenjin.appium.sdk.adapter.Application;
import com.yethi.tenjin.appium.sdk.adapter.DefaultAdapterImpl;
import com.yethi.tenjin.appium.sdk.adapter.exception.DriverException;
import com.yethi.tenjin.appium.sdk.bot.action.executor.TestBotActionsExecutor;
import com.yethi.tenjin.appium.sdk.bot.actions.models.TestBotActionOutPut;
import com.yethi.tenjin.appium.sdk.bot.actions.models.TestBotActions;
import com.yethi.tenjin.appium.sdk.bot.actions.models.TestBotActionsOutPut;
import com.yethi.tenjin.appium.util.ActionControlStatus;
import com.yethi.tenjin.appium.util.ConditionLoopingUtility;
import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.executor.ActionType;
import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.executor.screenshot.ExecutionScreenshots;
import com.yethi.tenjin.executor.screenshot.ScreenshotType;
import com.yethi.tenjin.sdk.exceptions.AbortException;
import com.yethi.tenjin.sdk.plugins.PluginType;
import com.yethi.tenjin.sdk.tasks.TaskType;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskResponse;
import com.yethi.tenjin.utilities.AES;
import com.yethi.tenjin.utilities.AgentCommonUtils;
import com.yethi.tenjin.utilities.AgentProperties;
import com.yethi.tenjin.utilities.AgentSingletonUtill;
import com.yethi.tenjin.utilities.JsonUtils;
import com.yethi.tenjin.utilities.RSA;

import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;

/**
 * @author yethi
 *
 */

@Slf4j
public class TestBotActionsExecutorImpl implements TestBotActionsExecutor {

	DeviceMonitorRegistry deviceMonitorRegistry = new DeviceMonitorRegistry();

	List<String> logSteps = new LinkedList<>();

	private Application application;

	private AgentHost host;

	private long testBotId;

	private String taskType;

	AES aes = new AES();

	@Override
	public TestBotActionsOutPut execute(TestBotActions testBot, String taskType, AgentHost host) {

		logSteps.add("Beginning execution of action sequence");

		this.host = host;

		this.testBotId = testBot.getTestBotId();

		this.taskType = taskType;

		TestBotActionsOutPut actionsResult = new TestBotActionsOutPut();

		MobileDevice mobileDevice = getMobileDevice(testBot);

//		DeviceConfiguration
//				.init(config -> config.configDeviceProperties(testBot.getDevice().getDeviceId(), mobileDevice));

		this.application = new DefaultAdapterImpl();

		AppiumApplication appiumApp = (AppiumApplication) this.application;

		appiumApp.init();

		try {

			if (AgentSingletonUtill.getInstance().isAppiumSession()) {

				this.application.launch(mobileDevice);

				if (mobileDevice.getPlatform().equals(Platform.ANDROID)) {

					AgentSingletonUtill.getInstance().getAppiumApllicationList().put(mobileDevice.getPackageName(),
							this.application);

				} else {

					AgentSingletonUtill.getInstance().getAppiumApllicationList().put(mobileDevice.getBundleId(),
							this.application);
				}

			} else {

				// to get the application
				if (mobileDevice.getPlatform().equals(Platform.ANDROID)) {
					this.application = (Application) AgentSingletonUtill.getInstance().getAppiumApllicationList()
							.get(mobileDevice.getPackageName());
				} else {
					this.application = (Application) AgentSingletonUtill.getInstance().getAppiumApllicationList()
							.get(mobileDevice.getBundleId());
				}
			}

			// Tostart the device monitoring for the performance

			startDeviceMonitoring(testBot.getDevice(), testBot.getPeriodId());

		} catch (DriverException e) {

			// actionsResult = new TestBotActionsOutPut();

			log.error("Launching application failed because of ---> {}", e.getMessage());

			actionsResult.setResult(ActionResult.F);

			actionsResult.setRemarks(e.getMessage());

			actionsResult.setTestBotId(this.testBotId);

			application.destroy();

			// to get the application
			if (mobileDevice.getPlatform().equals(Platform.ANDROID)) {

				this.application = (Application) AgentSingletonUtill.getInstance().getAppiumApllicationList()
						.remove(mobileDevice.getPackageName());

			} else {

				this.application = (Application) AgentSingletonUtill.getInstance().getAppiumApllicationList()
						.remove(mobileDevice.getBundleId());
			}

			actionsResult.setScreenShots(ExecutionScreenshots.getScreenShots(application.getDriver()));

			return actionsResult;
		}

		// getting the AeSKey using the RSA

		String aesKey = getAesKey();

		ActionControlStatus actioncontrol = new ActionControlStatus();

		List<TestBotActionOutPut> actionsResultList = new ArrayList<>(1);

		actionsResult = this.processActions(testBot.getActions(), actioncontrol, actionsResultList, actionsResult,
				aesKey);

		actionsResult.setScreenShots(ExecutionScreenshots.getScreenShots(application.getDriver()));

		actionsResult.setTestBotId(testBot.getTestBotId());

//check if the clearsession is true or false based on the destroy the application

		if (testBot.getTestStep() != null) {

			AgentSingletonUtill.getInstance().setAppiumSession(testBot.getTestStep().isClearSession());

		}

		stopDeviceMonitoring(testBot.getDevice());

		if (AgentSingletonUtill.getInstance().isAppiumSession()) {

			this.application.destroy();

			// to get the application
			if (mobileDevice.getPlatform().equals(Platform.ANDROID)) {

				this.application = (Application) AgentSingletonUtill.getInstance().getAppiumApllicationList()
						.remove(mobileDevice.getPackageName());

			} else {

				this.application = (Application) AgentSingletonUtill.getInstance().getAppiumApllicationList()
						.remove(mobileDevice.getBundleId());
			}

		}

		logSteps.add("Ending of the  execution of action sequence");

		return actionsResult;

	}

	private void stopDeviceMonitoring(Device mobileDevice) {
		try {
			// its enterprise instancid is null
			if (StringUtils.isBlank(AgentProperties.getProperty("tenjin.instanceid")))
				return;

			log.info("Stoping the device monitoring....");

			deviceMonitorRegistry.remove(mobileDevice.getDeviceId());
			deviceMonitorRegistry.removeExecutionDevice(mobileDevice.getDeviceId());

			// TODO Auto-generated method stub
		} catch (Exception e) {
			// TODO: handle exception
		}
	}

	/**
	 * To capture the device matrix
	 * 
	 * @param mobileDevice
	 * @param string
	 */
	private void startDeviceMonitoring(Device mobileDevice, String priodId) {
		try {
			// its enterprise instancid is null
			if (StringUtils.isBlank(AgentProperties.getProperty("tenjin.instanceid")))
				return;

			deviceMonitorRegistry.clearDevices();

			deviceMonitorRegistry.clearExecutionDevices();

			// String periodId = cmdData.getPeriodId();

			deviceMonitorRegistry.addExecutionDevice(mobileDevice.getDeviceId());

			deviceMonitorRegistry.addDevice(mobileDevice.getDeviceId());

			DeviceMonitorService monitor = new DeviceMonitorService(mobileDevice, priodId, deviceMonitorRegistry);

//			ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
//
//			executor.setCorePoolSize(10);
//			executor.setMaxPoolSize(50);
//			executor.setThreadNamePrefix("Android");
//
//			executor.initialize();
//			executor.execute(monitor);

			ExecutorService executor = Executors.newCachedThreadPool();

			executor.execute(monitor);

		} catch (Exception e) {
			// TODO: handle exception
		}
	}

	private MobileDevice getMobileDevice(TestBotActions testBot) {

		MobileDevice mobileDevice = new MobileDevice();

		if (testBot.getDevice().getPlatform() != null) {
			mobileDevice.setPlatform(testBot.getDevice().getPlatform());
		} else {
			mobileDevice.setPlatform(testBot.getApplication().getPlatform().toString());
		}

		mobileDevice.setApplicationName(testBot.getApplication().getName());
		mobileDevice.setPackageName(testBot.getApplication().getAppPackage());
		mobileDevice.setApplicationActivity(testBot.getApplication().getAppActivity());
		mobileDevice.setBundleId(testBot.getApplication().getBundleId());

		mobileDevice.setMobileAppType(testBot.getApplication().getMobileAppType());
		
		if(!StringUtils.isBlank(testBot.getApplication().getBrowser())) {
			mobileDevice.setBrowser(testBot.getApplication().getBrowser());
		}else {
			mobileDevice.setBrowser(testBot.getDevice().getBrowser());
		}
		
		mobileDevice.setUrl(testBot.getApplication().getUrl());

		mobileDevice.setDeviceName(testBot.getDevice().getName());
		mobileDevice.setOsVersion(testBot.getDevice().getOsVersion());

		mobileDevice.setLaunchPlatform(testBot.getApplication().getLaunchPlatform());
		mobileDevice.setCloudPlatform(testBot.getApplication().getCloudPlatform());
		mobileDevice.setBrowserStackAppUrl(testBot.getApplication().getBrowserStackAppUrl());

		if (!StringUtils.isBlank(testBot.getDevice().getUdid())) {
			mobileDevice.setUdid(testBot.getDevice().getUdid());
		} else {
			mobileDevice.setUdid(testBot.getDevice().getDeviceId());
		}

		return mobileDevice;
	}

	// new method for the conditional looping

	/**
	 * 
	 * @param actions
	 * @param actioncontrol
	 * @param actionsResult2
	 * @return
	 * @throws Exception
	 */

	private TestBotActionsOutPut processActions(List<ExecutorAction> actions, ActionControlStatus actioncontrol,
			List<TestBotActionOutPut> actionsResult, TestBotActionsOutPut actionsOutPut, String aesKey) {

		boolean sequenceTerminated = false;

		try {

			TestBotElementAction elementAction = new TestBotElementAction();

			elementAction.setAppiumApplication((AppiumApplication) this.application);

			for (ExecutorAction localAction : actions) {
				// to manage the teststep and parent teststep runactionid

				ExecutorAction action = JsonUtils.fromJson(JsonUtils.toJson(localAction), ExecutorAction.class);

				if (action.getGuiId() != null) {

					action.setTestStepRunActionId(action.getGuiId());

				}

				if (action.getParentGuiId() != null) {

					action.setParentTestStepRunActionId(action.getParentGuiId());

				}

				// end

				TestBotActionOutPut actionResult = new TestBotActionOutPut();
				actionResult.setGuiId(action.getGuiId());

				if (Application.abortRun.get()) {

					actionResult = new TestBotActionOutPut(null, action, null, ActionResult.A, "Action is Aborted");

					throw new AbortException("Execution aborted by user.");
				}

				if (!sequenceTerminated) {

					/**
					 * Getting the encrypted data and decrypting it and setting the encrypted data
					 * to variable in later use.
					 */

					getDecrypteddata(aesKey, action);

					this.processLocatorsInfo(action);

					/**
					 * To handle the locator mismatch in online and enterprise
					 */

					this.verifyAction(application, action);

					/**
					 * Checking for the aaction weather its conditional or normal actions
					 */

					if (action.getActionType() != ActionType.CONDITIONAL) {

						/**
						 * It will add the action to map for the processing
						 */

						addActionToMap(action);

						/**
						 * Calling the execution processing the execute Actions
						 */

						actionResult = elementAction.perform(action);

						/**
						 * Removing the Action After the processing of the Action
						 */

						removeActionToMap(action);

						/**
						 * To get the failed screenshot for the Failed Actions
						 */

						getFailedScreenshot(actionResult, application);

					} else {

						if (actioncontrol.isIfconditionMet() && (action.getAction().equals(Action.elseIfAction)
								|| action.getAction().equals(Action.elseAction)
								|| action.getAction().equals(Action.ELSEIFACTION)
								|| action.getAction().equals(Action.ELSEACTION))) {

							/**
							 * skipped response to server for the if , else is condition met so we can skip
							 * the following action
							 */
							ExecutorAction actionLocal = JsonUtils.fromJson(JsonUtils.toJson(action),
									ExecutorAction.class);

							actionResult = new TestBotActionOutPut(null, actionLocal, null, ActionResult.SKIPPED,
									"Condition is  matched so skipped");

							/**
							 * setting the data back in the encrypted format
							 */

							encrytResponeData(actionResult, actionLocal, aesKey);

							/**
							 * Setting the Action to ActionOutPutResponse
							 */

							actionResult.setAction(actionLocal);

							/**
							 * Sending the live update response for the Skipped Actions
							 */

							logSteps.add(actionLocal.toString());

							this.sendResultToServer(actionResult);

							/**
							 * Adding the Action outPut for the bulk update
							 */

							actionsResult.add(actionResult);

							/**
							 * it will continue to take the next action for the execution
							 */

							continue;

						} else {

							/**
							 * Setting the condition to false for the normal Action to continue the upcoming
							 * if and elseIf conditions
							 */

							actioncontrol.setIfconditionMet(false);

						}

						/**
						 * Calling the conditional action processing method to handle the while , if,
						 * elseIf ,else,continue,break ,breakAll actions
						 */

						addActionToMap(action);

						/**
						 * Calling the conditional action processing method
						 */

						actionResult = conditionalActionProcessor(action, actioncontrol, actionsResult, actionsOutPut,
								aesKey);

						removeActionToMap(action);

					}

					if (shouldTerminate(actionResult)) {

						try {

							log.error(actionResult.getRemarks());

						} catch (NullPointerException e) {

							log.error("Execution terminated due to some internal error.");

						}

						sequenceTerminated = true;
					}

					ExecutorAction actionLocal = JsonUtils.fromJson(JsonUtils.toJson(actionResult.getAction()),
							ExecutorAction.class);

					/*
					 * if (actionLocal.getIterationSequence() != null &&
					 * Integer.parseInt(actionLocal.getIterationSequence()) > 1) {
					 * actionLocal.setActionId(UUID.randomUUID().toString()); }
					 */

					/**
					 * /** setting the data back in the encrypted format
					 */

					encrytResponeData(actionResult, actionLocal, aesKey);

					actionResult.setAction(actionLocal);

					actionsResult.add(actionResult);

				} else {

					actionResult.setAction(action);
					actionResult.setResult(ActionResult.N);
					actionResult.setRemarks("Action not executed due to failure/error of previous action.");
					actionsResult.add(actionResult);
				}

				// have to update the live update to server

				logSteps.add(action.toString());

				if (this.taskType.equals(TaskType.BOT_EXECUTE.task))
					this.sendResultToServer(actionResult);

				/**
				 * hard stop based on the action result
				 */

				if (actionResult.getResult().equals(ActionResult.F)
						&& (actionResult.getAction().getExecutionControl() != null
								&& actionResult.getAction().getExecutionControl() == ExecutionControl.STOP_ON_FAIL)) {
					break;
				}

				/**
				 * Setting the actionStatus control flags for the control of conditional looping
				 * action
				 */

				if (actioncontrol.isBreakFlag()) {

					break;
				}
				if (actioncontrol.isContinueFlag()) {

					break;

				}
				if (actioncontrol.isBreakAllFlag() && action.getParentTestStepRunActionId() != null) {

					break;

				} else {

					actioncontrol.setBreakAllFlag(false);

				}

			}

			if (isThereAnyActionFailed(actionsResult)) {

				actionsOutPut.setResult(ActionResult.F);

				actionsOutPut.setRemarks("Execution failed.");

			} else {

				actionsOutPut.setResult(ActionResult.S);

				actionsOutPut.setRemarks("Execution completed successfully.");
			}

			actionsOutPut.setActions(actionsResult);

		} catch (Exception e) {

			log.error(e.getMessage());

			actionsOutPut.setResult(ActionResult.F);

			actionsOutPut.setRemarks(e.getMessage());
		}

		return actionsOutPut;

	}

	/* Added to handle locators from tenjinonline for unification starts */

	/**
	 * 
	 * Encrypting the response data for the server
	 * 
	 */
	private void encrytResponeData(TestBotActionOutPut actionResult, ExecutorAction action, String aesKey) {
		if (aesKey != null && !aesKey.isBlank()) {

			if (action.getData() != null && !action.getData().isBlank())

				action.setData(aes.encryptData(action.getData()));

			if (actionResult.getOutput() != null && !actionResult.getOutput().isBlank())
				actionResult.setOutput(aes.encryptData(actionResult.getOutput()));
		}
	}

	/**
	 * 
	 * To get the screenshot for the Failed Action
	 * 
	 * @param actionResult
	 * @param application2
	 */
	private void getFailedScreenshot(TestBotActionOutPut actionResult, Application application2) {

		try {
			if (actionResult.getResult() == ActionResult.F || actionResult.getResult() == ActionResult.E) {

				actionResult.setScreenshot(
						ExecutionScreenshots.captureScreenshot(application.getDriver(), ScreenshotType.FAILUER, null));

			}
		} catch (Exception e) {

			log.error("Exception occured while taking the screenshot {}", e.getMessage());

		}

	}

	/**
	 * 
	 * @param action
	 * @return
	 * @throws Exception
	 */
	private ExecutorAction processLocatorsInfo(ExecutorAction action) throws Exception {

		try {

			if (action.getElement() != null && action.getElement().getIsRelativeLocator() != null
					&& action.getElement().getIsRelativeLocator()) {

				if (action.getElement() != null && action.getElement().getRelativeLocators() != null) {

					ObjectMapper objectMapper = new ObjectMapper();

					List<Locator> locators = objectMapper.readValue(action.getElement().getRelativeLocators(),
							new TypeReference<List<Locator>>() {
							});

					action.getElement().setRelativeLocator(locators);

				}

			} else {
				if (action.getElement() != null && action.getElement().getLocatorsInfo() != null) {

					ObjectMapper objectMapper = new ObjectMapper();

					List<Locator> locators = objectMapper.readValue(action.getElement().getLocatorsInfo(),
							new TypeReference<List<Locator>>() {
							});

					action.getElement().setLocators(locators);

				}
			}

		} catch (Exception e) {

			log.error("Error occured while processing locators for element." + e.getMessage());

			e.printStackTrace();

			throw new Exception("Error occured while processing locators for element." + e.getMessage());
		}

		return action;

	}

	/* Added to handle locators from tenjinonline for unification ends */

	/**
	 * 
	 * @param actions
	 * @param output
	 * @param blockOutput
	 * @param application
	 * @param block
	 * @param actionExecutor
	 * @param action
	 * @param actionsResult
	 * @param actionsOutPut
	 * @return
	 */
	public TestBotActionOutPut conditionalActionProcessor(ExecutorAction action, ActionControlStatus actionstatus,
			List<TestBotActionOutPut> actionsResult, TestBotActionsOutPut actionsOutPut, String aesKey) {

		TestBotActionOutPut executorActionOutput = null;

		switch (action.getAction()) {

		case WHILEACTION, whileAction:

			// Initialize iteration counters

			int iterationSequence = 1;

			int everyElementSequence = 1;

			// Check if the WHILE condition is initially true

			if (ConditionLoopingUtility.conditionCheck(action, iterationSequence, everyElementSequence,
					this.application)) {
				boolean whileconditonCheck = true;
				// Handle EVERY_ELEMENT condition type

				if (action.getConditionType().equals(ConditionType.EVERY_ELEMENT)) {

					everyElementSequence = ConditionLoopingUtility.handleEveryElement(application, action);

				}

				// send the action initiated response to the back end

				TestBotActionOutPut actionResult = ConditionLoopingUtility.addInitiatActionResponse(aesKey, action,
						actionsResult, aes);

				/**
				 * Sending the response to the server for the live update
				 */

				logSteps.add(action.toString());

				this.sendResultToServer(actionResult);

				// Main WHILE loop

				while (whileconditonCheck || ConditionLoopingUtility.conditionCheck(action, iterationSequence,
						everyElementSequence, this.application)) {

					whileconditonCheck = false;
					// Skip if there are no child actions

					if (action.getChildTestStepRunActions() == null || action.getChildTestStepRunActions().isEmpty())
						break;

					/**
					 * processing the child action to set the iteration and iteration sequence id
					 */

					ConditionLoopingUtility.settingIterationIdandsequence(action, iterationSequence);

					// Recursively process child actions

					processActions(action.getChildTestStepRunActions(), actionstatus, actionsResult, actionsOutPut,
							aesKey);

					// Handle EVERY_ELEMENT condition type

					if (ConditionLoopingUtility.removeElementOfEveryElement(action, iterationSequence,
							(AppiumApplication) application)) {

						everyElementSequence++;

					}

					// check for the iteration value to break the loop

					if (breakLoop(action, iterationSequence)) {
						ConditionLoopingUtility.settingActionControlStatus(actionstatus, action, iterationSequence);
						break;
					}

					// Aborting the execution inside the while condition
					if (Application.abortRun.get()) {
						break;

					}

					iterationSequence++;

					/**
					 * Setting the action control flag status to manage the conditional looping
					 * actions
					 */

					if (ConditionLoopingUtility.settingActionControlStatus(actionstatus, action, iterationSequence)) {
						break;
					}
				}

				ExecutorAction actionLocal = JsonUtils.fromJson(JsonUtils.toJson(action), ExecutorAction.class);

				ConditionLoopingUtility.getRuntimValue(actionLocal);

				executorActionOutput = new TestBotActionOutPut(null, actionLocal, null, ActionResult.S, null);

			} else {

				// Condition not met, skip WHILE loop

				ConditionLoopingUtility.getRuntimValue(action);

				executorActionOutput = new TestBotActionOutPut(null, action, null, ActionResult.SKIPPED,
						"Condition is not matched so skipped");
			}

			break;

		case IFACTION, ifAction:
		case ELSEIFACTION, elseIfAction: {

			// Check if the IF/ELSEIF condition is true

			if (ConditionLoopingUtility.conditionCheck(action, 0, 0, application)) {

				// send the action initiated response to the back end

				TestBotActionOutPut actionResult = ConditionLoopingUtility.addInitiatActionResponse(aesKey, action,
						actionsResult, aes);

				/**
				 * Sending the response to the server for live update
				 */

				logSteps.add(action.toString());

				this.sendResultToServer(actionResult);

				/**
				 * Checking for the empty child and breaking the flow
				 */

				if (action.getChildTestStepRunActions() == null || action.getChildTestStepRunActions().isEmpty()) {

					executorActionOutput = new TestBotActionOutPut(null, action, null, ActionResult.S, null);

					break;
				}

				/**
				 * Setting the iteration and the iteration sequence and parent iteration id for
				 * the conditional action processing
				 */

				ConditionLoopingUtility.settingIterationIdandsequence(action, 1);

				/**
				 * Calling the recursive action processing methos to handle child action of
				 * conditional action.
				 */

				processActions(action.getChildTestStepRunActions(), actionstatus, actionsResult, actionsOutPut, aesKey);

				/**
				 * Setting the ifConditionmet status to skip the execution of elseIf and else
				 * block
				 */

				actionstatus.setIfconditionMet(true);

				ExecutorAction actionLocal = JsonUtils.fromJson(JsonUtils.toJson(action), ExecutorAction.class);

				/**
				 * Setting the runtime field value to the action for the response
				 */

				ConditionLoopingUtility.getRuntimValue(actionLocal);

				executorActionOutput = new TestBotActionOutPut(null, actionLocal, null, ActionResult.S, null);

			} else {

				/**
				 * Condition not met, skip IF/ELSEIF block Setting the runtime field value to
				 * the action for the response
				 */

				ConditionLoopingUtility.getRuntimValue(action);

				executorActionOutput = new TestBotActionOutPut(null, action, null, ActionResult.SKIPPED,
						"Condition is not matched so skipped");
			}

			break;
		}
		case ELSEACTION, elseAction:

			// send the action initiated response to the back end

			TestBotActionOutPut actionResult = ConditionLoopingUtility.addInitiatActionResponse(aesKey, action,
					actionsResult, aes);

			/**
			 * Sending the response to the server for live update
			 */

			logSteps.add(action.toString());

			this.sendResultToServer(actionResult);

			/**
			 * Checking for the empty child and breaking the flow
			 */

			if (action.getChildTestStepRunActions() == null || action.getChildTestStepRunActions().isEmpty()) {

				executorActionOutput = new TestBotActionOutPut(null, action, null, ActionResult.S, null);

				break;
			}

			/**
			 * Setting the iteration and the iteration sequence and parent iteration id for
			 * the conditional action processing
			 */

			ConditionLoopingUtility.settingIterationIdandsequence(action, 1);

			/**
			 * Calling the recursive action processing methed's to handle child action of
			 * conditional action.
			 */

			processActions(action.getChildTestStepRunActions(), actionstatus, actionsResult, actionsOutPut, aesKey);

			/**
			 * Making the status of the ifConditionmet to false for the next action
			 */

			actionstatus.setIfconditionMet(false);

			ExecutorAction actionLocal = JsonUtils.fromJson(JsonUtils.toJson(action), ExecutorAction.class);

			/**
			 * Setting the runtime field value to the action for the response
			 */

			ConditionLoopingUtility.getRuntimValue(actionLocal);

			executorActionOutput = new TestBotActionOutPut(null, actionLocal, null, ActionResult.S, null);

			break;

		case BREAKACTION, breakAction:

			executorActionOutput = new TestBotActionOutPut(null, action, null, ActionResult.S, null);

			actionstatus.setBreakFlag(true);

			break;

		case CONTINUEACTION, continueAction:

			executorActionOutput = new TestBotActionOutPut(null, action, null, ActionResult.S, null);

			actionstatus.setContinueFlag(true);

			break;

		case BREAKALLACTION, breakAllAction:

			executorActionOutput = new TestBotActionOutPut(null, action, null, ActionResult.S, null);

			actionstatus.setBreakAllFlag(true);

			break;

		default:
			executorActionOutput = new TestBotActionOutPut(null, action, null, ActionResult.F,
					"Error in the action processing");

		}
		return executorActionOutput;
	}

	private boolean breakLoop(ExecutorAction action, int iterationSequence) {

		boolean breakTheLoop = false;

		switch (action.getConditionType()) {

		case ELEMENT, ASSERT:

			if (action.getMaxIteration() != null && (Integer.parseInt(action.getMaxIteration())) <= iterationSequence) {
				breakTheLoop = true;

			} else if (!StringUtils.isBlank(AgentProperties.getProperty("tenjin.instanceid"))
					&& action.getActionTimeout() != 0 && action.getActionTimeout() <= iterationSequence) {
				breakTheLoop = true;
			}

			break;

		case ITERATION, EVERY_ELEMENT:
			if (action.getData() != null && (Integer.parseInt(action.getData())) <= iterationSequence) {
				breakTheLoop = true;
			}
			break;

		default:
			break;
		}

		return breakTheLoop;

	}

	/**
	 * Sending the response to the serverF
	 * 
	 * @param actionResult
	 */

	private void sendResultToServer(TestBotActionOutPut actionResult) {

		String instanceId = StringUtils.trim(AgentProperties.getProperty("tenjin.instanceid"));

		/**
		 * For the enterprise applications
		 */
		if (StringUtils.isBlank(instanceId))
			return;

		ExecuteTaskResponse response = new ExecuteTaskResponse();

		response.setPlugin(PluginType.APPIUM.plugin);
		response.setType(TaskType.BOT_ACTION.task);

		response.setResult(actionResult.getResult());
		response.setRemarks(actionResult.getRemarks());
		response.setData(JsonUtils.toJson(actionResult));

//		response.setTaskId(this.testBotId);
		response.setTaskId(Long.valueOf(Thread.currentThread().getName()));
		response.setInstanceId(instanceId);

		try {

			String serverHostName = AgentProperties.getProperty("tenjin.host");
			String automationToken = AgentProperties.getProperty("tenjin.automation.token");

			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			headers.set("Authorization", automationToken);
			headers.set("X-INS-ID", instanceId);

			String apiEndpoint = serverHostName + "/api/remoteagent/agent_commands/result";

			HttpEntity<ExecuteTaskResponse> entity = new HttpEntity<>(response, headers);

			RestTemplate restTemplate = AgentCommonUtils.getRestTemplate();
//					restTemplate.getMessageConverters().add(new MappingJackson2HttpMessageConverter());

			restTemplate.postForEntity(apiEndpoint, entity, String.class);

		} catch (HttpClientErrorException e) {
			log.error("Error sending action result to server");
			log.error("The server returned {}", e.getStatusCode());
			log.error("Full stack trace: ", e);
		} catch (Exception e) {
			log.error("Error sending action result to server", e);
//						throw new Exception(e.getMessage());
		}

	}

	/**
	 * 
	 * @param actions
	 * @return
	 */

	private boolean isThereAnyActionFailed(List<TestBotActionOutPut> actions) {

		return actions.parallelStream().anyMatch(a -> a.getResult().equals(ActionResult.F));

	}

	/**
	 * 
	 * @param output
	 * @return
	 */

	private boolean shouldTerminate(@NonNull TestBotActionOutPut output) {
		return ((ActionResult.F.equals(output.getResult()) && output.getAction().isOnFail())
				|| (ActionResult.E.equals(output.getResult()) && output.getAction().isOnError()));
	}

	/**
	 * Verifies and prepares an action for execution. Sets the action type if not
	 * already set and handles frame switching for element actions.
	 *
	 * @param application The application context for execution.
	 * @param action      The action to verify and prepare.
	 * @return boolean indicating whether a frame switch occurred.
	 */

	private boolean verifyAction(Application application, ExecutorAction action) {

		/*
		 * For Web action bots, Action Type is not there in the properties. So, here it
		 * will be null. So i'm writing a logic that checks if element is present, then
		 * action type is ELEMENT. otherwise it's GENERIC. For now, i'm not supporting
		 * Custom Method.
		 */

		boolean flag = false;

		if (action.getAction() == Action.WHILEACTION || action.getAction() == Action.IFACTION
				|| action.getAction() == Action.ELSEIFACTION || action.getAction() == Action.BREAKACTION
				|| action.getAction() == Action.BREAKALLACTION || action.getAction() == Action.ELSEACTION
				|| action.getAction() == Action.CONTINUEACTION || action.getAction() == Action.whileAction
				|| action.getAction() == Action.ifAction || action.getAction() == Action.elseIfAction
				|| action.getAction() == Action.breakAction || action.getAction() == Action.breakAllAction
				|| action.getAction() == Action.elseAction || action.getAction() == Action.continueAction) {

			action.setActionType(ActionType.CONDITIONAL);

			return flag;
		}

		if (action.getActionType() == null) {

			if (action.getElement() != null) {

				action.setActionType(ActionType.ELEMENT);

			} else {

				action.setActionType(ActionType.GENERIC);

				action.setElement(new TestObject());

			}
		} else if (action.getActionType().equals(ActionType.GENERIC)) {

			action.setElement(new TestObject());

		}

		return flag;
	}

	/**
	 * 
	 * @param action
	 */
	private void addActionToMap(ExecutorAction action) {

		AgentSingletonUtill.getInstance().getActions().get(Thread.currentThread().getName()).add(action);

	}

	private void removeActionToMap(ExecutorAction action) {

		AgentSingletonUtill.getInstance().getActions().get(Thread.currentThread().getName()).remove(action);

	}

	/**
	 * To get the decrypted Data for the action processing
	 * 
	 * @param aesKey String
	 * @param action ExecutorAction
	 */

	public void getDecrypteddata(String aesKey, ExecutorAction action) {

		if (aesKey != null && !aesKey.isBlank()) {

			if (action.getData() != null && !action.getData().isBlank()) {

				action.setData(aes.decryptData(action.getData()));

			}
		}
	}

	/**
	 * to get the aes key of the ongoping task request
	 * 
	 * @return aesKey
	 */

	public String getAesKey() {

		String aesKey = AgentSingletonUtill.getInstance().getAesKey().get(Thread.currentThread().getName());

		if (aesKey != null && !aesKey.isBlank()) {

			RSA rsa = new RSA();

			aesKey = rsa.decryptData(aesKey);

			aes.setKey(aesKey);
		}

		return aesKey;
	}
}
