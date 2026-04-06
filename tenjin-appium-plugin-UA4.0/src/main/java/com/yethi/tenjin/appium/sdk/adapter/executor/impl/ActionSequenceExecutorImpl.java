package com.yethi.tenjin.appium.sdk.adapter.executor.impl;

import java.util.ArrayList;
import java.util.List;

import com.yethi.tenjin.appium.sdk.adapter.AppiumApplication;
import com.yethi.tenjin.appium.sdk.adapter.Application;
import com.yethi.tenjin.appium.sdk.adapter.executor.ActionExecutor;
import com.yethi.tenjin.appium.sdk.adapter.executor.ActionSequenceExecutor;
import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.executor.ExecutorActionOutput;
import com.yethi.tenjin.executor.ExecutorBlock;
import com.yethi.tenjin.executor.ExecutorBlockOutput;
import com.yethi.tenjin.executor.screenshot.ExecutionScreenshots;
import com.yethi.tenjin.executor.screenshot.ScreenshotType;
import com.yethi.tenjin.sdk.adapter.ErrorMessages;

import lombok.extern.slf4j.Slf4j;

/**
 * This class gives implementation for each action execution.
 * 
 * @author yethi
 *
 */
@Slf4j
public class ActionSequenceExecutorImpl implements ActionSequenceExecutor {

	@Override
	public ExecutorBlockOutput executeActionSequence(AppiumApplication application, ExecutorBlock block) {

		log.info("Beginning execution of action sequence");

		List<ExecutorActionOutput> output = new ArrayList<>();

		ExecutorBlockOutput blockOutput = new ExecutorBlockOutput();

		ActionExecutor actionExecutor = null;

		boolean sequenceTerminated = false;

		List<ExecutorAction> actions = block.getActions();

		if (actions == null || actions.isEmpty()) {

			log.error("Error executing action sequence. Action sequences are empty");

			blockOutput.setActions(output);

			return blockOutput;

		}

		if (block.getScreen().isMultiRecordBlock()) {

			application.getExecutorTaskAbstract().preMultiRecordPageAreaExecution(block);

//			Need to implement 

			application.getExecutorTaskAbstract().postMultiRecordPageAreaExecution(block);

		} else {

			application.getExecutorTaskAbstract().preSingleRecordPageAreaExecution(block);

			actionExecutor = new ActionExecutorImpl();

			application.getExecutorTaskAbstract().postSingleRecordPageAreaExecution(block);

		}

		if (actionExecutor == null) {

			log.error("Error executing action sequence. Action sequences are empty");

			blockOutput.setActions(output);

			return blockOutput;

		}

		int index = 1;

		int totalActions = actions.size();

		for (ExecutorAction action : actions) {

			if (Application.abortRun.get()) {

				return new ExecutorBlockOutput(null, output, ActionResult.F, false, "Execution aborted.");

			}

			if (!sequenceTerminated) {

				application.getExecutorTaskAbstract().preFieldExecution(block.getScreen(), action);

				log.debug("Executing action {} out of {}", index, totalActions);

				ExecutorActionOutput actionOutput = actionExecutor.executeAction(application, action);

				application.getExecutorTaskAbstract().postFieldExecution(block.getScreen(), action);

				output.add(actionOutput);

				if (shouldTerminate(actionOutput)) {

					sequenceTerminated = true;

				}

			} else {

				output.add(new ExecutorActionOutput(action, null, ActionResult.N,
						ErrorMessages.DEFAULT_ACTIONS_FAILUER_MSG));

			}

			index++;
		}

		ExecutionScreenshots.captureScreenshot(application.getDriver(), ScreenshotType.ENDOFPAGE, null);

		log.info("Completed execution of action sequence");

		blockOutput.setActions(output);

		blockOutput.setTerminateRun(sequenceTerminated);

		return blockOutput;

	}

	/**
	 * 
	 * @param output
	 * @return
	 */
	
	private boolean shouldTerminate(ExecutorActionOutput output) {

		return output == null || ActionResult.F.equals(output.getResult()) && output.getAction().isTerminateOnError();

	}

}
