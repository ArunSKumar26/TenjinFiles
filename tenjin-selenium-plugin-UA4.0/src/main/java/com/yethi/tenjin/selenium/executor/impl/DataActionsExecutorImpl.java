package com.yethi.tenjin.selenium.executor.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.yethi.tenjin.Action;
import com.yethi.tenjin.Locator;
import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.executor.ExecutorActionOutput;
import com.yethi.tenjin.executor.ExecutorBlock;
import com.yethi.tenjin.executor.ExecutorBlockOutput;
import com.yethi.tenjin.executor.screenshot.ExecutionScreenshots;
import com.yethi.tenjin.executor.screenshot.ScreenshotType;
import com.yethi.tenjin.sdk.adapter.Application;
import com.yethi.tenjin.selenium.executor.ActionExecutor;
import com.yethi.tenjin.selenium.executor.ActionsExecutor;
import com.yethi.tenjin.selenium.utils.StepRuntimeValues;
import com.yethi.tenjin.selenium.utils.SwitchToLatestWindow;
import com.yethi.tenjin.utilities.AgentCommonUtils;

import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DataActionsExecutorImpl implements ActionsExecutor {

	private static final String DEFAULT_ACTIONS_FAILUER_MSG = "Not executed due to an error in one of the previous action(s).";

	@Override
	public ExecutorBlockOutput executeActionSequence(Application application, ExecutorBlock block) {

		log.info("Beginning execution of action sequence");

		List<ExecutorActionOutput> output = new ArrayList<>();
		ExecutorBlockOutput blockOutput = new ExecutorBlockOutput();
		ActionExecutor actionExecutor = null;
		boolean sequenceTerminated = false;

		List<ExecutorAction> actions = block.getActions();

		if (actions == null || actions.isEmpty()) {
			log.error("Error executing action sequence. Action sequence is empty");
			blockOutput.setActions(output);
			return blockOutput;
		}

		if (block.getScreen() != null && block.getScreen().isMultiRecordBlock()) {

			try {

				MRBActionExecutorImpl mrbActionExecutorImpl = new MRBActionExecutorImpl();
				List<Locator> locators = new ArrayList<>(1);
				locators.add(block.getScreen().getLocator());
				mrbActionExecutorImpl.getAccessor(application.getDriver(), application.getElementTypes(),
						block.getScreen().getType());
				actions = mrbActionExecutorImpl.findMRBTargetRow(application, locators, actions);
				actionExecutor = mrbActionExecutorImpl;

			} catch (Exception e) {
				log.error("Execution terminated because of {}", e.getMessage());
				sequenceTerminated = true;
			}
		} else {
			actionExecutor = new ActionExecutorImpl();
		}

		int index = 0;
		int totalActions = actions.size();

		for (ExecutorAction action : actions) {

			if (Application.abortRun.get()) {
				return new ExecutorBlockOutput(null, output, ActionResult.F, false, "Execution aborted.");
			}

			if (!sequenceTerminated) {
				log.debug("Executing action {} out of {}", index, totalActions);
				ExecutorActionOutput actionOutput = actionExecutor.executeAction(application, action);
				output.add(actionOutput);

				if (action.getAction().equals(Action.CLICK))
					SwitchToLatestWindow.process(application.getDriver());

				if (shouldTerminate(actionOutput)) {
					try {
						log.error(actionOutput.getRemarks());
						blockOutput.setRemarks(actionOutput.getRemarks());
					} catch (NullPointerException e) {
						log.error("Execution terminated due to some internal error.");
					}
					sequenceTerminated = true;

				} else if (action.getAction().equals(Action.OUTPUT)) {

					this.processStepRuntimeValues(block, actionOutput);
				}

				if (actionOutput.getResult().equals(ActionResult.F) || actionOutput.getResult().equals(ActionResult.E))
					ExecutionScreenshots.captureScreenshot(application.getDriver(), ScreenshotType.FAILUER, actionOutput.getRemarks());

			} else {
				output.add(new ExecutorActionOutput(action, null, ActionResult.N, DEFAULT_ACTIONS_FAILUER_MSG));
			}

			index++;
		}

		ExecutionScreenshots.captureScreenshot(application.getDriver(), ScreenshotType.ENDOFPAGE, null);

		log.info("Completed execution of action sequence");
		blockOutput.setActions(output);
		blockOutput.setTerminateRun(sequenceTerminated);
		return blockOutput;
	}

	private boolean shouldTerminate(@NonNull ExecutorActionOutput output) {
		return ActionResult.F.equals(output.getResult()) && output.getAction().isTerminateOnError();
	}

	private void processStepRuntimeValues(ExecutorBlock block, ExecutorActionOutput actionOutput) {

		StringBuilder key = new StringBuilder();

		if (block.getScreen().getTdRid()!=null && Integer.valueOf(block.getScreen().getTdRid()) > 1) {
			key.append(block.getScreen().getTitle()).append(",")
					.append(actionOutput.getAction().getElement().getLabel()).append("[")
					.append(block.getScreen().getTdRid()).append("]");

		} else {
			key.append(block.getScreen().getTitle()).append(",")
					.append(actionOutput.getAction().getElement().getLabel());
		}
		StepRuntimeValues.setRunTimeValue(key.toString(), actionOutput.getOutput());
	
	}

}
