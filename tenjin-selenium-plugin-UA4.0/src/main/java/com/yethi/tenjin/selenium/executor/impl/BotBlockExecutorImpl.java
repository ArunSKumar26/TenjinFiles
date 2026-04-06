/**
 * 
 */
package com.yethi.tenjin.selenium.executor.impl;

import java.util.ArrayList;

import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.executor.ExecutorBlock;
import com.yethi.tenjin.executor.ExecutorBlockOutput;
import com.yethi.tenjin.executor.screenshot.ExecutionScreenshots;
import com.yethi.tenjin.executor.screenshot.ScreenshotType;
import com.yethi.tenjin.sdk.adapter.Application;
import com.yethi.tenjin.selenium.executor.ActionsExecutor;
import com.yethi.tenjin.selenium.executor.BlockExecutor;

import lombok.extern.slf4j.Slf4j;

/**
 * @author Virupaksha.VT
 *
 */
@Slf4j
public class BotBlockExecutorImpl implements BlockExecutor {

	@Override
	public ExecutorBlockOutput execute(Application application, ExecutorBlock block) {

		log.info("Beginning execution of block...");

		if (Application.abortRun.get()) {
			return new ExecutorBlockOutput(null, new ArrayList<>(), ActionResult.E, true, "Execution aborted.");
		}

		if (block == null) {
			log.error("Error executing block. Block is null");
			ExecutionScreenshots.captureScreenshot(application.getDriver(), ScreenshotType.FAILUER, "Error executing block. Block is null");
			return new ExecutorBlockOutput(null, new ArrayList<>(), ActionResult.E, false, "Block is empty");
		}

		ExecutorBlockOutput output = null;

		try {
			
			ActionsExecutor sequenceExecutor = new BotActionsExecutorImpl();
			
			output = sequenceExecutor.executeActionSequence(application, block);
			output.setScreen(block.getScreen());
			
		} catch (Exception e) {
			log.error("Uncaught exception while executing action sequence", e);
			ExecutionScreenshots.captureScreenshot(application.getDriver(), ScreenshotType.FAILUER, "Uncaught exception while executing action sequence : "+e.getMessage());
			output = new ExecutorBlockOutput();
			output.setTerminateRun(true);
			output.setResult(ActionResult.E);
			output.setRemarks("An internal error occurred. Please contact Tenjin Support.");
			return output;
		}

		if (block.getScreen() != null)
			log.info("Successfully completed execution of {} screen", block.getScreen().getTitle());
		else
			log.info("Successfully completed execution of block");

		return output;

	}



}
