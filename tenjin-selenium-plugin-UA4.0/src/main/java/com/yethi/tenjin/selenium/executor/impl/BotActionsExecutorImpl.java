package com.yethi.tenjin.selenium.executor.impl;

import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import javax.net.ssl.SSLContext;

import org.apache.commons.lang3.StringUtils;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.ssl.NoopHostnameVerifier;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactory;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactoryBuilder;
import org.apache.hc.core5.ssl.SSLContexts;
import org.apache.hc.core5.ssl.TrustStrategy;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import com.yethi.tenjin.Action;
import com.yethi.tenjin.ConditionType;
import com.yethi.tenjin.ExecutionControl;
import com.yethi.tenjin.TestObject;
import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.executor.ActionType;
import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.executor.ExecutorActionOutput;
import com.yethi.tenjin.executor.ExecutorBlock;
import com.yethi.tenjin.executor.ExecutorBlockOutput;
import com.yethi.tenjin.executor.screenshot.ExecutionScreenshots;
import com.yethi.tenjin.executor.screenshot.ScreenshotType;
import com.yethi.tenjin.sdk.adapter.Application;
import com.yethi.tenjin.sdk.tasks.TaskType;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskResponse;
import com.yethi.tenjin.selenium.executor.ActionExecutor;
import com.yethi.tenjin.selenium.executor.ActionsExecutor;
import com.yethi.tenjin.selenium.utils.ActionControlStatus;
import com.yethi.tenjin.selenium.utils.ConditionLoopingUtility;
import com.yethi.tenjin.selenium.utils.SwitchToLatestWindow;
import com.yethi.tenjin.selenium.utils.SwitchToTargetContext;
import com.yethi.tenjin.utilities.AES;
import com.yethi.tenjin.utilities.AgentCommonUtils;
import com.yethi.tenjin.utilities.AgentProperties;
import com.yethi.tenjin.utilities.AgentSingletonUtill;
import com.yethi.tenjin.utilities.JsonUtils;
import com.yethi.tenjin.utilities.RSA;

import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class BotActionsExecutorImpl implements ActionsExecutor {

	private static final String DEFAULT_ACTIONS_FAILUER_MSG = "Action not executed due to failure/error of previous action.";

	AES aes = new AES();

	List<String> logSteps = new LinkedList<>();

	/**
	 * Executes a sequence of actions defined in the given ExecutorBlock. This is
	 * the main entry point for action execution.
	 *
	 * @param application The application context for execution.
	 * @param block       The ExecutorBlock containing the actions to be executed.
	 * @return ExecutorBlockOutput containing the results of the execution.
	 */

	@Override
	public ExecutorBlockOutput executeActionSequence(Application application, ExecutorBlock block) {

		log.info("Beginning execution of action sequence");

		logSteps.add("Beginning execution of action sequence");

		List<ExecutorActionOutput> output = new ArrayList<>();

		ExecutorBlockOutput blockOutput = new ExecutorBlockOutput();

		List<ExecutorAction> actions = block.getActions();

		if (actions == null || actions.isEmpty()) {

			log.error("Error executing action sequence. Action sequence is empty");

			blockOutput.setActions(output);

			return blockOutput;
		}

		/**
		 * to get and decrypt the aes key from rsa key
		 */

		String aesKey = getAesKey();

		ActionExecutor actionExecutor = new ActionExecutorImpl();

		ActionControlStatus actioncontrol = new ActionControlStatus();

		/**
		 * Calling the process action method to process the general and conditional
		 * actions
		 */

		ExecutorBlockOutput executorblacout = processActions(actions, output, blockOutput, application, block,
				actionExecutor, actioncontrol, aesKey);

		logSteps.add("Ending of the  execution of action sequence");

		return executorblacout;
	}

	/**
	 * Processes a list of actions, executing each one in sequence. Handles
	 * execution flow control and collects output for each action.
	 *
	 * @param actions        List of actions to be executed.
	 * @param output         List to store the output of each action.
	 * @param blockOutput    The overall output for the block of actions.
	 * @param application    The application context for execution.
	 * @param block          The ExecutorBlock containing the actions.
	 * @param actionExecutor The executor for individual actions.
	 * @param actioncontrol  Status object for controlling action flow.
	 * @return ExecutorBlockOutput containing the results of all executed actions.
	 */

	public ExecutorBlockOutput processActions(List<ExecutorAction> actions, List<ExecutorActionOutput> output,
			ExecutorBlockOutput blockOutput, Application application, ExecutorBlock block,
			ActionExecutor actionExecutor, ActionControlStatus actioncontrol, String aesKey) {

		boolean sequenceTerminated = false;

		int index = 0;

		int totalActions = actions.size();
		/**
		 * Iterating All the Action to Execute
		 */

		for (ExecutorAction localAction : actions) {

			// to manage the teststep and parent teststep runactionid
			
			/*Using new action object to not update reference action update starts  */			
			ExecutorAction action = JsonUtils.fromJson(JsonUtils.toJson(localAction), ExecutorAction.class);
			/*Using new action object to not update reference action update ends  */	

			if (action.getGuiId() != null) {

				action.setTestStepRunActionId(action.getGuiId());

			}

			if (action.getParentGuiId() != null) {

				action.setParentTestStepRunActionId(action.getParentGuiId());

			}

//end 

			if (Application.abortRun.get()) {

				return new ExecutorBlockOutput(null, output, ActionResult.A, false, "Execution aborted.");

			}

			ExecutorActionOutput actionOutput;

			/**
			 * If action is null it will return the action as skipped
			 */

			if (action.getAction() == null) {

				actionOutput = new ExecutorActionOutput(action, null, ActionResult.SKIPPED, "Action is null skipped");

				continue;

			}

			/**
			 * To set and verify the Action type, so it will be used to categorize the
			 * Action to perform
			 */

			boolean isFrameSwitched = this.verifyAction(application, action);

			log.debug("Executing action {} out of {}", index, totalActions);

			if (!sequenceTerminated) {

				/**
				 * Getting the encrypted data and Decrypting it and setting the encrypted data
				 * to variable in later use.
				 */

				getDecrypteddata(aesKey, action);

				/**
				 * Based on the action type calling the conditional and general action
				 * processing
				 */

				if (action.getActionType() != ActionType.CONDITIONAL) {
					/**
					 * It will add the action to map for the processing
					 */

					addActionToMap(action);

					/**
					 * Calling the execution processing to execute Actions
					 */

					actionOutput = actionExecutor.executeAction(application, action);

					/**
					 * Removing the Action After the processing of the Action
					 */

					removeActionToMap(action);

					/**
					 * To get the failed screenshot for the Failed Actions
					 */

					getFailedScreenshot(actionOutput, application);

				} else {

					if (actioncontrol.isIfconditionMet() && (action.getAction().equals(Action.elseIfAction)
							|| action.getAction().equals(Action.elseAction)
							|| action.getAction().equals(Action.ELSEIFACTION)
							|| action.getAction().equals(Action.ELSEACTION))) {

						/**
						 * skipped response to server for the if , elseIf condition met so we can skip
						 * the following action
						 */
						ExecutorAction actionlocal = JsonUtils.fromJson(JsonUtils.toJson(action), ExecutorAction.class);

						actionOutput = new ExecutorActionOutput(actionlocal, null, ActionResult.SKIPPED,
								"Condition is matched so skipped");

						/**
						 * setting the data back in the encrypted format
						 */

						encrytResponeData(actionOutput, actionlocal, aesKey);

						/**
						 * Setting the Action to ActionOutPutResponse
						 */

						actionOutput.setAction(actionlocal);

						/**
						 * Sending the live update response for the Skipped Actions
						 */

						logSteps.add(actionlocal.toString());

						sendResultToServer(actionOutput);

						/**
						 * Adding the Action outPut for the bulk update
						 */

						output.add(actionOutput);

						/**
						 * it will continue to take the next action for the execution
						 */

						continue;

					} else {

						/**
						 * Setting the condition to false for the normal Action to continue the upcoming
						 * if and elseif conditions
						 */

						actioncontrol.setIfconditionMet(false);

					}

					/**
					 * Calling the conditional action processing method to handle the while , if,
					 * elseIf ,else,continue,break ,breakAll actions
					 */

					addActionToMap(action);

					actionOutput = conditionalActionProcessor(actions, output, blockOutput, application, block,
							actionExecutor, action, actioncontrol, aesKey);

					removeActionToMap(action);

				}

				/**
				 * For managing the object reference to handle the Action execution
				 */

				ExecutorAction actionLocal = JsonUtils.fromJson(JsonUtils.toJson(actionOutput.getAction()),
						ExecutorAction.class);

				/*
				 * if (actionLocal.getIterationSequence() != null &&
				 * Integer.parseInt(actionLocal.getIterationSequence()) > 1) {
				 * actionLocal.setActionId(UUID.randomUUID().toString()); }
				 */

				/**
				 * /** setting the data back in the encrypted format
				 */

				encrytResponeData(actionOutput, actionLocal, aesKey);

				actionOutput.setAction(actionLocal);

				output.add(actionOutput);

				// have to update the live update to server

				logSteps.add(action.toString());

				sendResultToServer(actionOutput);

				/**
				 * hard stop based on the action result
				 */

				if (actionOutput.getResult().equals(ActionResult.F) && (actionLocal.getExecutionControl() != null
						&& actionLocal.getExecutionControl() == ExecutionControl.STOP_ON_FAIL)) {
					break;
				}

				/**
				 * switching for the latest window after the click action
				 */

				if (action.getAction().equals(Action.CLICK))
					SwitchToLatestWindow.process(application.getDriver());

				if (isFrameSwitched)
					application.getDriver().switchTo().defaultContent();

				if (shouldTerminate(actionOutput)) {

					try {

						log.error(actionOutput.getRemarks());

					} catch (NullPointerException e) {

						log.error("Execution terminated due to some internal error.");
					}
					sequenceTerminated = true;
				}

			} else {

				output.add(new ExecutorActionOutput(action, null, ActionResult.N, DEFAULT_ACTIONS_FAILUER_MSG));

			}

			index++;

			/**
			 * Setting the actionStatus control flags for the control of conditional looping
			 * action
			 */

			if (actioncontrol.isBreakFlag() || actioncontrol.isContinueFlag()
					|| (actioncontrol.isBreakAllFlag() && action.getParentTestStepRunActionId() != null)) {

				break;

			} else {

				actioncontrol.setBreakAllFlag(false);

			}

		}

//		ExecutionScreenshots.captureScreenshot(application.getDriver(), ScreenshotType.ENDOFPAGE);

		log.info("Completed execution of action sequence");

		blockOutput.setActions(output);

		blockOutput.setTerminateRun(sequenceTerminated);

		return blockOutput;
	}

	/**
	 * Processes conditional actions such as WHILE, IF, ELSEIF, ELSE, BREAK,
	 * CONTINUE, and BREAKALL. Handles the execution flow for these conditional
	 * structures.
	 *
	 * @param actions        List of all actions.
	 * @param output         List to store the output of each action.
	 * @param blockOutput    The overall output for the block of actions.
	 * @param application    The application context for execution.
	 * @param block          The ExecutorBlock containing the actions.
	 * @param actionExecutor The executor for individual actions.
	 * @param action         The current conditional action to process.
	 * @param actionstatus   Status object for controlling action flow.
	 * @return ExecutorActionOutput for the processed conditional action.
	 */

	public ExecutorActionOutput conditionalActionProcessor(List<ExecutorAction> actions,
			List<ExecutorActionOutput> output, ExecutorBlockOutput blockOutput, Application application,
			ExecutorBlock block, ActionExecutor actionExecutor, ExecutorAction action, ActionControlStatus actionstatus,
			String aesKey) {

		ExecutorAction conditionalAction = JsonUtils.fromJson(JsonUtils.toJson(action), ExecutorAction.class);

		ExecutorActionOutput executorActionOutput = null;

		switch (conditionalAction.getAction()) {

		case WHILEACTION, whileAction:

			// Initialize iteration counters

			int iterationSequence = 1;

			int everyElementSequence = 1;

			// Check if the WHILE condition is initially true

			if (ConditionLoopingUtility.conditionCheck(conditionalAction, application, iterationSequence,
					everyElementSequence)) {

				// Handle EVERY_ELEMENT condition type

				boolean whileconditonCheck = true;

				if (conditionalAction.getConditionType().equals(ConditionType.EVERY_ELEMENT)) {

					everyElementSequence = ConditionLoopingUtility.handleEveryElement(application, conditionalAction);

				}

				// send the action initiated response to the back end

				ExecutorActionOutput actionOutput = ConditionLoopingUtility.addInitiatActionResponse(aesKey,
						conditionalAction, output, aes);

				/**
				 * Sending the response to the server for the live update
				 */

				logSteps.add(action.toString());

				sendResultToServer(actionOutput);

				// Main WHILE loop

				while (whileconditonCheck || (ConditionLoopingUtility.conditionCheck(conditionalAction, application,
						iterationSequence, everyElementSequence))) {

					whileconditonCheck = false;

					// Skip if there are no child actions

					if (conditionalAction.getChildTestStepRunActions() == null
							|| conditionalAction.getChildTestStepRunActions().isEmpty())
						break;

					/**
					 * processing the child action to set the iteration and iteration sequence id
					 */

					ConditionLoopingUtility.settingIterationIdandsequence(conditionalAction, iterationSequence);

					// Recursively process child actions

					processActions(conditionalAction.getChildTestStepRunActions(), output, blockOutput, application,
							block, actionExecutor, actionstatus, aesKey);
					/*
										*//**
											 * Setting the action control flag status to manage the conditional looping
											 * actions
											 *//*
												 *
												 * if (ConditionLoopingUtility.settingActionControlStatus(actionstatus,
												 * conditionalAction,iterationSequence)) { break; }
												 */

					// Handle EVERY_ELEMENT condition type

					if (ConditionLoopingUtility.removeElementOfEveryElement(conditionalAction, iterationSequence,
							application)) {

						everyElementSequence++;

					}

					// check for the iteration value to break the loop

					if (breakLoop(conditionalAction, iterationSequence)) {
						ConditionLoopingUtility.settingActionControlStatus(actionstatus, conditionalAction,
								iterationSequence);
						break;
					}

					iterationSequence++;

					/**
					 * Setting the action control flag status to manage the conditional looping
					 * actions
					 */

					if (ConditionLoopingUtility.settingActionControlStatus(actionstatus, conditionalAction,
							iterationSequence)) {
						break;
					}

					// Aborting the execution inside the while condition
					if (Application.abortRun.get()) {

						ConditionLoopingUtility.getRuntimValue(conditionalAction);

						executorActionOutput = new ExecutorActionOutput(conditionalAction, null, ActionResult.A, null);

						break;

					}
				}

				ConditionLoopingUtility.getRuntimValue(conditionalAction);

				executorActionOutput = new ExecutorActionOutput(conditionalAction, null, ActionResult.S, null);

			} else {

				// Condition not met, skip WHILE loop

				ConditionLoopingUtility.getRuntimValue(conditionalAction);

				executorActionOutput = new ExecutorActionOutput(conditionalAction, null, ActionResult.SKIPPED,
						"Condition is not matched so skipped");
			}

			break;

		case IFACTION, ifAction:
		case ELSEIFACTION, elseIfAction:

			// Check if the IF/ELSEIF condition is true

			if (ConditionLoopingUtility.conditionCheck(conditionalAction, application, 0, 0)) {

				// send the action initiated response to the back end

				ExecutorActionOutput actionOutput = ConditionLoopingUtility.addInitiatActionResponse(aesKey,
						conditionalAction, output, aes);
				/**
				 * Sending the response to the server for live update
				 */

				logSteps.add(action.toString());

				sendResultToServer(actionOutput);

				/**
				 * Checking for the empty child and breaking the flow
				 */

				if (conditionalAction.getChildTestStepRunActions() == null
						|| conditionalAction.getChildTestStepRunActions().isEmpty()) {

					executorActionOutput = new ExecutorActionOutput(conditionalAction, null, ActionResult.S, null);

					break;
				}

				/**
				 * Setting the iteration and the iteration sequence and parent iteration id for
				 * the conditional action processing
				 */

				ConditionLoopingUtility.settingIterationIdandsequence(conditionalAction, 1);

				/**
				 * Calling the recursive action processing methos to handle child action of
				 * conditional action.
				 */

				processActions(conditionalAction.getChildTestStepRunActions(), output, blockOutput, application, block,
						actionExecutor, actionstatus, aesKey);

				/**
				 * Setting the ifConditionmet status to skip the execution of elseIf and else
				 * block
				 */

				actionstatus.setIfconditionMet(true);

				/**
				 * Setting the runtime field value to the action for the response
				 */

				ConditionLoopingUtility.getRuntimValue(conditionalAction);

				executorActionOutput = new ExecutorActionOutput(conditionalAction, null, ActionResult.S, null);

			} else {

				/**
				 * Condition not met, skip IF/ELSEIF block Setting the runtime field value to
				 * the action for the response
				 */

				ConditionLoopingUtility.getRuntimValue(conditionalAction);

				executorActionOutput = new ExecutorActionOutput(conditionalAction, null, ActionResult.SKIPPED,
						"Condition is not matched so skipped");
			}

			break;

		case ELSEACTION, elseAction:

			// send the action initiated response to the back end

			ExecutorActionOutput actionOutput = ConditionLoopingUtility.addInitiatActionResponse(aesKey,
					conditionalAction, output, aes);

			/**
			 * Sending the response to the server for live update
			 */

			logSteps.add(action.toString());

			sendResultToServer(actionOutput);

			/**
			 * Checking for the empty child and breaking the flow
			 */

			if (conditionalAction.getChildTestStepRunActions() == null
					|| conditionalAction.getChildTestStepRunActions().isEmpty()) {

				executorActionOutput = new ExecutorActionOutput(conditionalAction, null, ActionResult.S, null);

				break;
			}

			/**
			 * Setting the iteration and the iteration sequence and parent iteration id for
			 * the conditional action processing
			 */

			ConditionLoopingUtility.settingIterationIdandsequence(conditionalAction, 1);

			/**
			 * Calling the recursive action processing methos to handle child action of
			 * conditional action.
			 */

			processActions(conditionalAction.getChildTestStepRunActions(), output, blockOutput, application, block,
					actionExecutor, actionstatus, aesKey);

			/**
			 * Making the status of the ifConditionmet to false for the next action
			 */

			actionstatus.setIfconditionMet(false);

			/**
			 * Setting the runtime field value to the action for the response
			 */

			ConditionLoopingUtility.getRuntimValue(conditionalAction);

			executorActionOutput = new ExecutorActionOutput(conditionalAction, null, ActionResult.S, null);

			break;

		case BREAKACTION, breakAction:

			// Set break flag and create output

			executorActionOutput = new ExecutorActionOutput(conditionalAction, null, ActionResult.S, null);

			actionstatus.setBreakFlag(true);

			break;

		case CONTINUEACTION, continueAction:

			// Set continue flag and create output

			executorActionOutput = new ExecutorActionOutput(conditionalAction, null, ActionResult.S, null);

			actionstatus.setContinueFlag(true);

			break;

		case BREAKALLACTION, breakAllAction:

			// Set breakAll flag and create output

			executorActionOutput = new ExecutorActionOutput(conditionalAction, null, ActionResult.S, null);

			actionstatus.setBreakAllFlag(true);

			break;

		default:

			// Handle unknown action type

			executorActionOutput = new ExecutorActionOutput(conditionalAction, null, ActionResult.F,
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

		/**
		 * For the learning of the metadata elements so making it as a generic action
		 */

		if (action.getAction().equals(Action.learn)) {

			action.setActionType(ActionType.GENERIC);

			return flag;

		}

		/**
		 * Checking and setting the action type for the conditional loop actions for the
		 * processing
		 */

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

		/**
		 * checking for the action type to set the element and generic action type for
		 * the normal action
		 */

		if (action.getActionType() == null) {

			/**
			 * For the element based actions
			 */

			if (action.getElement() != null) {

				action.setActionType(ActionType.ELEMENT);

				String parentFrame = action.getElement().getParentFrame();

				if (parentFrame != null && !parentFrame.isEmpty()) {

					SwitchToTargetContext contextSwitcher = new SwitchToTargetContext();

					contextSwitcher.switchToContext(application.getDriver(), action.getElement().getParentFrame());

					flag = true;
				}

			} else {

				/**
				 * for the non element based global Actions
				 */

				action.setActionType(ActionType.GENERIC);

				action.setElement(new TestObject());

			}

		} else if (action.getActionType().equals(ActionType.GENERIC)) {

			action.setElement(new TestObject());

		}

		return flag;
	}

	/**
	 * Determines whether the execution sequence should be terminated based on the
	 * action output.
	 *
	 * @param output The output of the executed action.
	 * @return boolean indicating whether the sequence should be terminated.
	 */

	private boolean shouldTerminate(@NonNull ExecutorActionOutput output) {

		return ((ActionResult.F.equals(output.getResult()) && output.getAction().isOnFail())
				|| (ActionResult.E.equals(output.getResult()) && output.getAction().isOnError()));

	}

	/**
	 * To adding the Action to the map for the processing
	 * 
	 * @param action
	 */

	private void addActionToMap(ExecutorAction action) {

		AgentSingletonUtill.getInstance().getActions().get(Thread.currentThread().getName()).add(action);

	}

	/**
	 * Removing the action from the map after processing the Action
	 * 
	 * @param action
	 */

	private void removeActionToMap(ExecutorAction action) {

		AgentSingletonUtill.getInstance().getActions().get(Thread.currentThread().getName()).remove(action);

	}

	/**
	 * Sending the response to the serverF
	 * 
	 * @param actionResult
	 */

	private void sendResultToServer(ExecutorActionOutput actionResult) {

		String instanceId = StringUtils.trim(AgentProperties.getProperty("tenjin.instanceid"));

		/**
		 * For the enterprise applications
		 */
		if (StringUtils.isBlank(instanceId))
			return;

		ExecuteTaskResponse response = new ExecuteTaskResponse();

		response.setData(JsonUtils.toJson(actionResult));

		response.setType(TaskType.BOT_ACTION.task);

		response.setResult(actionResult.getResult());

		response.setRemarks(actionResult.getRemarks());

		response.setPlugin("com.yethi.tenjin.selenium.TenjinSeleniumPlugin");

		try {

			String serverHostName = AgentProperties.getProperty("tenjin.host");
			String automationToken = AgentProperties.getProperty("tenjin.automation.token");
			response.setTaskId(Long.valueOf(Thread.currentThread().getName()));
			response.setInstanceId(instanceId);	
			
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			headers.set("Authorization", automationToken);
			headers.set("X-INS-ID", instanceId);
			
			String apiEndpoint = serverHostName + "/api/remoteagent/agent_commands/result";

			HttpEntity<ExecuteTaskResponse> entity = new HttpEntity<>(response, headers);

			RestTemplate restTemplate = AgentCommonUtils.getRestTemplate();
//					restTemplate.getMessageConverters().add(new MappingJackson2HttpMessageConverter());

			restTemplate.postForEntity(apiEndpoint, entity, String.class);

		} catch (Exception e) {

			log.warn(e.getMessage());

		}

	}

	/**
	 * to get the aes key of the ongoing task request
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
	 * get the screenshot for the Failed Action To
	 * 
	 */

	public void getFailedScreenshot(ExecutorActionOutput actionOutput, Application application) {

		if (actionOutput.getResult() == ActionResult.F || actionOutput.getResult() == ActionResult.E) {

			try {

				String screenshot = ExecutionScreenshots.captureScreenshot(application.getDriver(),
						ScreenshotType.FAILUER, actionOutput.getRemarks());

				screenshot = screenshot != null ? screenshot
						: ((TakesScreenshot) application.getDriver()).getScreenshotAs(OutputType.BASE64);

				actionOutput.setScreenShot(screenshot);

			} catch (Exception e) {

				log.error("Exception Occured while Taking the Failed Screenshot {}", e.getMessage());

			}

		}

	}

	/**
	 * 
	 * Encrypting the response data for the server
	 * 
	 * @param aesKey
	 * 
	 */

	public void encrytResponeData(ExecutorActionOutput actionOutput, ExecutorAction actionLocal, String aesKey) {

		if (aesKey != null && !aesKey.isBlank()) {

			if (actionLocal.getData() != null && !actionLocal.getData().isBlank())

				actionLocal.setData(aes.encryptData(actionLocal.getData()));

			if (actionOutput.getOutput() != null && !actionOutput.getOutput().isBlank())
				actionOutput.setOutput(aes.encryptData(actionOutput.getOutput()));

		}
	}

}
