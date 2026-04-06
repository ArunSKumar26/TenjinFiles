package com.yethi.tenjin.selenium.executor.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;

import com.yethi.tenjin.Action;
import com.yethi.tenjin.AppCredentials;
import com.yethi.tenjin.Function;
import com.yethi.tenjin.agent.executor.ExecutionStatus;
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
import com.yethi.tenjin.sdk.adapter.CommonAttributes;
import com.yethi.tenjin.sdk.adapter.GenericArguments;
import com.yethi.tenjin.sdk.tasks.TaskType;
import com.yethi.tenjin.selenium.executor.BlockExecutor;
import com.yethi.tenjin.selenium.executor.Executor;
import com.yethi.tenjin.selenium.tasks.TaskHelper;
import com.yethi.tenjin.selenium.utils.SwitchToLatestWindow;
import com.yethi.tenjin.utilities.AgentCommonUtils;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DataExecutorImpl implements Executor {

	@Override
	public TestDataResult execute(TestData testBot, Application application) {

		TestDataResult result = new TestDataResult();

		AppCredentials credentials = testBot.getCredentials();
		Function function = testBot.getFunction();
		ExecutionScreenshots
				.setScreenshotOption(testBot.getTestStep() != null ? testBot.getTestStep().getScreenShotOption() : 1);
		GenericArguments args = GenericArguments.create();

		boolean isLoginRequired = false;

		boolean shouldClearSession = (testBot.getTestStep() == null) || testBot.getTestStep().isClearSession();

		if (function != null) {
			isLoginRequired = function.isLoginRequired();
			args.set(CommonAttributes.FUNCTION_CODE, function.getCode());
			args.set(CommonAttributes.MENU_PATH, function.getMenuPath());

			if (function.getUserDefinedValues() != null && !function.getUserDefinedValues().isEmpty()) {
				args.set(CommonAttributes.USERDEFINED_VALUES,
						AgentCommonUtils.processUserDefinedListofValuesToMap(function.getUserDefinedValues()));
			}
		}

		try {

			if (SessionRegistry.isSessionCleared() && isLoginRequired) {
				application.login(credentials.getUserName(), credentials.getPassword());
			}

		} catch (Exception e) {
			log.error("Login failed because of ---> {}", e.getMessage());
			ExecutionScreenshots.captureScreenshot(application.getDriver(), ScreenshotType.FAILUER, "Login Failled : " + e.getMessage());
			result.setResult(ActionResult.F);
			result.setRemarks("Login Failled : " + e.getMessage());
			result.setScreenShots(ExecutionScreenshots.getScreenShots(application.getDriver()));
			application.destroy();
			SessionRegistry.setSessionCleared(true);
			return result;
		}

		try {

			if (!Application.abortRun.get())
				this.executeBlocks(application, args, testBot, result);

			application.recover();

			if (shouldClearSession || Application.abortRun.get())
				application.logout();

		} catch (Exception e) {
			ExecutionScreenshots.captureScreenshot(application.getDriver(), ScreenshotType.FAILUER, "Internal automation error.");
			log.error("Tenjin agent internal error {}", e);
			result.setResult(ActionResult.F);
			result.setRemarks("Internal automation error.");
		} finally {

			SessionRegistry.setSessionCleared(shouldClearSession);
			result.setScreenShots(ExecutionScreenshots.getScreenShots(application.getDriver()));
			Map<String, String> runtimeValues = RunTimeValues.clearAndGetRunTimeValues();

			if (runtimeValues != null)
				result.setRunTimeValues(runtimeValues);

			if (shouldClearSession || Application.abortRun.get()) {
				SwitchToLatestWindow.clearWindowStack();
				application.destroy();
			}
		}

		if (Application.abortRun.get()) {
			result.setResult(ActionResult.A);
			result.setRemarks("Execution aborted.");
			SessionRegistry.setSessionCleared(true);
		}

		return result;
	}

	private TestDataResult executeBlocks(Application application, GenericArguments args, TestData testBot,
			TestDataResult result) {

		ExecutionStatus adapterResult = null;
		boolean isTerminated = false;
		List<ExecutorBlockOutput> blocksOutPut = new ArrayList<>();

		try {

			application.navigateToFunction(args);

			TaskHelper helper = (TaskHelper) SessionRegistry.getRegisteredObject();

			BlockExecutor executingBlock = new DataBlockExecutorImpl();

			List<ExecutorBlock> executorBlocks = testBot.getBlocks();

			for (ExecutorBlock block : executorBlocks) {

				if (helper.getTask().equalsIgnoreCase(TaskType.EXTRACT.task)
						&& block.getScreen().isMultiRecordBlock()) {
					MRBBlockExtractionmpl extractingBlock = new MRBBlockExtractionmpl();
					List<ExecutorBlockOutput> outputList = extractingBlock.execute(application, block);
					blocksOutPut.addAll(outputList);
				} else {
					ExecutorBlockOutput output = executingBlock.execute(application, block);
					blocksOutPut.add(output);
					if (output.isTerminateRun()) {
						isTerminated = true;
						break;
					}
				}
			}

			if (!Application.abortRun.get()) {

				if (!isTerminated)
					adapterResult = application.postExecution();

				result = updateExecutionResult(testBot, blocksOutPut, adapterResult, result);
			}

		} catch (Exception e) {
			log.error("Execution failed because of ---> {}", e.getMessage());
			ExecutionScreenshots.captureScreenshot(application.getDriver(), ScreenshotType.FAILUER, "Internal automation error.");
			result.setResult(ActionResult.F);
			result.setRemarks(e.getMessage());
		}

		result.setBlocksResults(blocksOutPut);

		return result;
	}

	private TestDataResult updateExecutionResult(TestData testBot, List<ExecutorBlockOutput> blocksOutPut,
			ExecutionStatus adapterResult, TestDataResult result) {

		if (adapterResult != null && adapterResult.getStatus() != null) {

			result.setResult(adapterResult.getStatus());
			result.setRemarks(adapterResult.getMessage());

			if (!testBot.getTestStep().getExecutionType().equalsIgnoreCase("negative")
					&& isActionFailedInAnyScreen(blocksOutPut)) {
				result.setResult(ActionResult.F);
				result.setRemarks(this.getActionMessage(blocksOutPut));
			}

			if (result.getRemarks() == null || StringUtils.isEmpty(result.getRemarks())) {
				result.setRemarks("Execution completed.");
			}

		} else {

			if (!testBot.getTestStep().getExecutionType().equalsIgnoreCase("negative")) {

				if (isActionFailedInAnyScreen(blocksOutPut)) {
					result.setResult(ActionResult.F);
					result.setRemarks(this.getActionMessage(blocksOutPut));
				} else if (isActionUntestedInAnyScreen(blocksOutPut)) {
					result.setResult(ActionResult.F);
					result.setRemarks("Query Element that your Trying is not Present in the Table ");
				} else {
					result.setResult(ActionResult.S);
					result.setRemarks("Execution completed.");
				}
			} else {

				if (testBot.getTestStep().getExecutionType().equalsIgnoreCase("negative")) {

					if (isActionFailedInAnyScreen(blocksOutPut)) {
						result.setResult(ActionResult.S);
						result.setRemarks(this.getActionMessage(blocksOutPut));
					} else {
						result.setResult(ActionResult.F);
						result.setRemarks("Execution completed. Test case type is negative.");
					}
				}
			}

		}

		return result;
	}

	private boolean isActionFailedInAnyScreen(List<ExecutorBlockOutput> blocksOutPut) {

		return blocksOutPut.parallelStream().anyMatch(b -> isThereAnyActionFailed(b.getActions()));

	}

	private String getActionMessage(List<ExecutorBlockOutput> actions) {

		return actions.stream().filter(b -> isThereAnyActionFailed(b.getActions())).findFirst().get().getRemarks();

	}

//	private String getreMarks(List<ExecutorActionOutput> actions) {
//		actions.stream().filter(t->t.getRemarks())
//		
//	}
	private boolean isThereAnyActionFailed(List<ExecutorActionOutput> actions) {

		return actions.parallelStream().anyMatch(a -> a.getResult().equals(ActionResult.F));

	}

	private boolean isActionUntestedInAnyScreen(List<ExecutorBlockOutput> blocksOutPut) {

		return blocksOutPut.parallelStream().anyMatch(b -> isThereAnyActionUntested(b.getActions()));

	}

	private boolean isThereAnyActionUntested(List<ExecutorActionOutput> actions) {

		return actions.parallelStream().anyMatch(action -> action.getAction().getAction().equals(Action.QUERY)
				&& action.getResult().equals(ActionResult.N));
	}

}
