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
import com.yethi.tenjin.selenium.utils.SwitchToTargetContext;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DataBlockExecutorImpl implements BlockExecutor {

	@Override
	public ExecutorBlockOutput execute(Application application, ExecutorBlock block) {

		log.info("Beginning execution of block...");

		if (Application.abortRun.get()) {
			return new ExecutorBlockOutput(null, new ArrayList<>(), ActionResult.E, true, "Execution aborted.");
		}

		if (block == null) {
			log.error("Error executing block. Block is null");
			ExecutionScreenshots.captureScreenshot(application.getDriver(), ScreenshotType.FAILUER, "Error executing block. Block is empty");
			return new ExecutorBlockOutput(null, new ArrayList<>(), ActionResult.E, false, "Block is empty");
		}

		ExecutorBlockOutput output = null;

		if (block.getScreen() != null) {
			try {

				SwitchToTargetContext contextSwitcher = new SwitchToTargetContext();
				contextSwitcher.switchToContext(application.getDriver(), block.getScreen().getPath());

			} catch (Exception e) {
				log.error("Error switching to the context", e);
				ExecutionScreenshots.captureScreenshot(application.getDriver(), ScreenshotType.FAILUER, "Error switching to the context.");
				output = new ExecutorBlockOutput();
				output.setScreen(block.getScreen());
				output.setTerminateRun(true);
				output.setResult(ActionResult.E);
				output.setRemarks(
						"Could not determine or switch to the correct Screen Context. Ensure page path is setup correctly.");
				return output;
			}
		}

		try {
			ActionsExecutor sequenceExecutor = new DataActionsExecutorImpl();
			output = sequenceExecutor.executeActionSequence(application, block);
			output.setScreen(block.getScreen());
		} catch (Exception e) {
			log.error("Uncaught exception while executing action sequence", e);
			ExecutionScreenshots.captureScreenshot(application.getDriver(), ScreenshotType.FAILUER, "Uncaught exception while executing action sequence");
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
