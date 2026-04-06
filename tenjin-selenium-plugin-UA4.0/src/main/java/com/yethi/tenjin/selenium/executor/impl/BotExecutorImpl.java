/**
 * 
 */
package com.yethi.tenjin.selenium.executor.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.yethi.tenjin.automation.sessions.SessionRegistry;
import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.executor.ExecutorActionOutput;
import com.yethi.tenjin.executor.ExecutorBlock;
import com.yethi.tenjin.executor.ExecutorBlockOutput;
import com.yethi.tenjin.executor.RunTimeValues;
import com.yethi.tenjin.executor.TestData;
import com.yethi.tenjin.executor.TestDataResult;
import com.yethi.tenjin.executor.screenshot.ExecutionScreenshots;
import com.yethi.tenjin.executor.screenshot.ScreenshotType;
import com.yethi.tenjin.sdk.adapter.Application;
import com.yethi.tenjin.sdk.exceptions.ExecutorException;
import com.yethi.tenjin.sdk.tasks.TaskType;
import com.yethi.tenjin.selenium.assistedlearner.DefaultAssistedLearnerImpl;
import com.yethi.tenjin.selenium.executor.BlockExecutor;
import com.yethi.tenjin.selenium.executor.Executor;
import com.yethi.tenjin.selenium.tasks.TaskHelper;
import com.yethi.tenjin.selenium.utils.SwitchToLatestWindow;

import lombok.extern.slf4j.Slf4j; 

/* @author Virupaksha.VT
 *
 */

@Slf4j
public class BotExecutorImpl implements Executor {

	@Override
	public TestDataResult execute(TestData testBot, Application application) {

		TestDataResult result = new TestDataResult();

		List<ExecutorBlockOutput> blocksOutPut = new ArrayList<>();

		boolean isDefaultAdapter = (application instanceof DefaultAssistedLearnerImpl);

		boolean shouldClearSession = testBot.getTestStep() != null ? testBot.getTestStep().isClearSession() : true;

		ExecutionScreenshots
				.setScreenshotOption(testBot.getTestStep() != null ? testBot.getTestStep().getScreenShotOption() : 4);

		UtilityBotExecutorImpl utilityBot = isDefaultAdapter ? new UtilityBotExecutorImpl(new BotActionsExecutorImpl())
				: new UtilityBotExecutorImpl();

		try {

			if (!isDefaultAdapter && SessionRegistry.isSessionCleared()) {

				if (testBot.getCredentials() == null || testBot.getFunction() == null)
					throw new ExecutorException("Failed to retrieve details: Credentials or function data is missing.");

				utilityBot.login(testBot.getCredentials(), application);

				utilityBot.navigate(testBot.getFunction(), application);

			} else if (!isDefaultAdapter && !SessionRegistry.isSessionCleared()) {

				utilityBot.navigate(testBot.getFunction(), application);

			} else if (testBot.getUtilityActions() != null && SessionRegistry.isSessionCleared()) {

				ExecutorBlockOutput loginblockoutput = utilityBot.login(testBot.getUtilityActions().get("Login"),
						application);

				blocksOutPut.add(loginblockoutput);

			}

			if (!Application.abortRun.get()) {
				try {
					this.executeBlocks(application, blocksOutPut, testBot);
				} catch (Exception e) {
					log.error(e.getMessage());
				}
			}

			if (!isDefaultAdapter) {
				try {
					utilityBot.recovery(application);

					if (shouldClearSession)
						utilityBot.logout(application);
				} catch (Exception e) {
					log.error(e.getMessage());
				}

			} else if (testBot.getUtilityActions() != null) {

				ExecutorBlockOutput recoveryblockoutput = utilityBot
						.recovery(testBot.getUtilityActions().get("Recover"), application);
				blocksOutPut.add(recoveryblockoutput);

				if (shouldClearSession) {
					ExecutorBlockOutput logoutblockoutput = utilityBot.logout(testBot.getUtilityActions().get("LogOut"),
							application);
					blocksOutPut.add(logoutblockoutput);
				}

			}

			if (!Application.abortRun.get()) {

				if (isActionFailedInAnyScreen(blocksOutPut)) {
					result.setResult(ActionResult.F);
					try {
						testBot.getTestStep().setClearSession(true);
					} catch (Exception e) {
						// TODO: handle exception
					}
					result.setRemarks("Execution failed.");
				} else {
					result.setResult(ActionResult.S);
					result.setRemarks("Execution completed successfully.");
				}
			}

		} catch (ExecutorException e) {

			ExecutionScreenshots.captureScreenshot(application.getDriver(), ScreenshotType.FAILUER, "Internal error please check the logs.");
			log.error("Tenjin agent internal error {}", e);
			result.setResult(ActionResult.F);
			result.setRemarks(e.getMessage());

		} catch (Exception e) {
			ExecutionScreenshots.captureScreenshot(application.getDriver(), ScreenshotType.FAILUER, "Internal error please check the logs.");
			log.error("Tenjin agent internal error {}", e);
			result.setResult(ActionResult.F);
			result.setRemarks("Internal automation error.");

		} finally {

			result.setBlocksResults(blocksOutPut);

			SessionRegistry.setSessionCleared(shouldClearSession);

			result.setScreenShots(ExecutionScreenshots.getScreenShots(application.getDriver()));
			Map<String, String> runtimeValues = RunTimeValues.clearAndGetRunTimeValues();

			if (runtimeValues != null)
				result.setRunTimeValues(runtimeValues);

			if (shouldClearSession || Application.abortRun.get()) {
				SwitchToLatestWindow.clearWindowStack();
				application.destroy();
			}

			if (Application.abortRun.get()) {
				result.setResult(ActionResult.A);
				result.setRemarks("Execution aborted.");
				SessionRegistry.setSessionCleared(true);
			}
		}
		return result;
	}

	private void executeBlocks(Application application, List<ExecutorBlockOutput> blocksOutPut, TestData testBot) {

		TaskHelper helper = (TaskHelper) SessionRegistry.getRegisteredObject();

		BlockExecutor executingBlock = new BotBlockExecutorImpl();

		List<ExecutorBlock> executorBlocks = testBot.getBlocks();

		for (ExecutorBlock block : executorBlocks) {

			if (helper.getTask().equalsIgnoreCase(TaskType.EXTRACT.task) && block.getScreen().isMultiRecordBlock()) {
				MRBBlockExtractionmpl extractingBlock = new MRBBlockExtractionmpl();
				List<ExecutorBlockOutput> outputList = extractingBlock.execute(application, block);
				blocksOutPut.addAll(outputList);
			} else {
				ExecutorBlockOutput output = executingBlock.execute(application, block);
				blocksOutPut.add(output);
				if (output.isTerminateRun()) {
					break;
				}
			}
		}

	}

	private boolean isActionFailedInAnyScreen(List<ExecutorBlockOutput> blocksOutPut) {

		return blocksOutPut.parallelStream().anyMatch(b -> isThereAnyActionFailed(b.getActions()));

	}

	private boolean isThereAnyActionFailed(List<ExecutorActionOutput> actions) {

		return actions.parallelStream().anyMatch(a -> a.getResult().equals(ActionResult.F));

	}

}
