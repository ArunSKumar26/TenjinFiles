package com.yethi.tenjin.appium.sdk.adapter.executor.impl;

import java.util.ArrayList;

import com.yethi.tenjin.appium.sdk.adapter.AppiumApplication;
import com.yethi.tenjin.appium.sdk.adapter.Application;
import com.yethi.tenjin.appium.sdk.adapter.executor.ActionSequenceExecutor;
import com.yethi.tenjin.appium.sdk.adapter.executor.BlockExecutor;
import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.executor.ExecutorBlock;
import com.yethi.tenjin.executor.ExecutorBlockOutput;
import com.yethi.tenjin.executor.screenshot.ExecutionScreenshots;
import com.yethi.tenjin.executor.screenshot.ScreenshotType;

import lombok.extern.slf4j.Slf4j;

/**
 * This class provides implementation for each block execution.
 * @author yethi
 *
 */

@Slf4j
public class BlockExecutorImpl implements BlockExecutor {

	@Override
	public ExecutorBlockOutput execute(AppiumApplication application, ExecutorBlock block) {

		if (block == null) {
		
			log.error("Error executing block. Block is null");
			
			return new ExecutorBlockOutput(null, new ArrayList<>(), ActionResult.F, false, "Block is empty");
		
		}

		/* Added by Vishnu starts */
		if (Application.abortRun.get()) {
		
			return new ExecutorBlockOutput(null, new ArrayList<>(), ActionResult.E, true, "Execution aborted.");
		
		}
		/* Added by Vishnu Ends */
		
		log.info("Executing screen {}", block.getScreen().getTitle());

		ExecutorBlockOutput output = null;
		
		try {

			application.getExecutorTaskAbstract().prePageExecution(block);

			ActionSequenceExecutor sequenceExecutor = new ActionSequenceExecutorImpl();
		
			output = sequenceExecutor.executeActionSequence(application, block);
			
			output.setScreen(block.getScreen());
			
			log.info("Successfully completed execution of {} screen", block.getScreen().getTitle());

			application.getExecutorTaskAbstract().postPageExecution(block);
			
		} catch (Exception e) {
			
			log.error(e.getMessage());
			
			ExecutionScreenshots.captureScreenshot(application.getDriver(),ScreenshotType.FAILUER, e.getMessage());
			
			output = new ExecutorBlockOutput();
			
			output.setScreen(block.getScreen());
			
			output.setTerminateRun(true);
			
			output.setResult(ActionResult.F);
			
			output.setRemarks("Internal error contact Tenjin support.");
			
			return output;
		
		}

		return output;
	}

}
