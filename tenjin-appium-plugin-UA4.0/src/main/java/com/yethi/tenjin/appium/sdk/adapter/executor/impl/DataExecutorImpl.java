package com.yethi.tenjin.appium.sdk.adapter.executor.impl;

import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;

import com.yethi.tenjin.AgentHost;
import com.yethi.tenjin.AppCredentials;
import com.yethi.tenjin.Function;
import com.yethi.tenjin.appium.device.config.DeviceConfiguration;
import com.yethi.tenjin.appium.device.model.MobileDevice;
import com.yethi.tenjin.appium.sdk.adapter.AppiumApplication;
import com.yethi.tenjin.appium.sdk.adapter.Application;
import com.yethi.tenjin.appium.sdk.adapter.exception.DriverException;
import com.yethi.tenjin.appium.sdk.adapter.executor.DataExecutor;
import com.yethi.tenjin.appium.sdk.adapter.learner.ElementTypes;
import com.yethi.tenjin.appium.sdk.adapter.session.TaskHelper;
import com.yethi.tenjin.appium.sdk.adapter.task.AppiumTaskFactory;
import com.yethi.tenjin.automation.sessions.SessionRegistry;
import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.executor.ExecutionStatus;
import com.yethi.tenjin.executor.ExecutorActionOutput;
import com.yethi.tenjin.executor.ExecutorBlock;
import com.yethi.tenjin.executor.ExecutorBlockOutput;
import com.yethi.tenjin.executor.RunTimeValues;
import com.yethi.tenjin.executor.TestData;
import com.yethi.tenjin.executor.TestDataResult;
import com.yethi.tenjin.executor.screenshot.ExecutionScreenshots;
import com.yethi.tenjin.executor.screenshot.ScreenshotType;
import com.yethi.tenjin.sdk.adapter.CommonAttributes;
import com.yethi.tenjin.sdk.adapter.GenericArguments;
import com.yethi.tenjin.sdk.exceptions.AbortException;

import lombok.extern.slf4j.Slf4j;

/**
 * This class provides implementation for initializing Bot execution and
 * provoking basic steps of automation.
 * 
 * @author yethi
 *
 */

@Slf4j
public class DataExecutorImpl implements DataExecutor {

	@Override
	public TestDataResult execute(long taskId, String task, TestData testBot, AgentHost host) {

		TestDataResult result = new TestDataResult();

		ExecutionStatus adapterResult = null;

		AppCredentials credentials = testBot.getCredentials();

		Function function = testBot.getFunction();

		Application application = AppiumTaskFactory.createLauncherInstance(testBot.getApplication().getAdapter());

		TaskHelper helper = new TaskHelper();

		helper.setAut(testBot.getApplication());

		helper.setFunction(testBot.getFunction());

		helper.setHost(host);

		helper.setTask(task);

		helper.setTaskId(taskId);

		helper.setTestStep(testBot.getTestStep());

		if (application != null) {

			helper.setApplication(application);

			SessionRegistry.registerObject(helper);

		}

		MobileDevice mobileDevice = new MobileDevice();

		mobileDevice.setPlatform(testBot.getDevice().getPlatform());

		mobileDevice.setPackageName(testBot.getApplication().getAppPackage());

		mobileDevice.setApplicationName(testBot.getApplication().getName());

		mobileDevice.setApplicationActivity(testBot.getApplication().getAppActivity());

		mobileDevice.setBundleId(testBot.getApplication().getBundleId());

		DeviceConfiguration
				.init(config -> config.configDeviceProperties(testBot.getDevice().getDeviceId(), mobileDevice));

		AppiumApplication appiumApp = (AppiumApplication) application;

		appiumApp.setTask(task);

		appiumApp.setElementTypes(ElementTypes.getNativeTypes());

		appiumApp.init();

		try {

			application.launch(mobileDevice);

		} catch (DriverException e) {

			log.error("Launching application failed because of ---> {}", e.getMessage());

			ExecutionScreenshots.captureScreenshot(application.getDriver(), ScreenshotType.FAILUER, "Launching application failed because of ---> "+ e.getMessage());

			result.setResult(ActionResult.F);

			result.setRemarks(e.getMessage());

			application.destroy();

			result.setScreenShots(ExecutionScreenshots.getScreenShots(application.getDriver()));

			SessionRegistry.setSessionCleared(true);

			return result;

		}

		ExecutionScreenshots.setScreenshotOption(testBot.getTestStep().getScreenShotOption());

		GenericArguments args = GenericArguments.create();

		args.set(CommonAttributes.FUNCTION_CODE, function.getCode());

		args.set(CommonAttributes.MENU_PATH, function.getMenuPath());

		List<ExecutorBlock> executorBlocks = testBot.getBlocks();

		List<ExecutorBlockOutput> blocksOutPut = null;

		try {

			try {

				if (SessionRegistry.isSessionCleared() && function.isLoginRequired()) {

					application.login(credentials.getUserName(), credentials.getPassword());

				}

				if (Application.abortRun.get()) {

					application.destroy();

					throw new AbortException();
				}

				try {

					application.navigateToFunction(args);

				} catch (Exception e1) {

					log.error("Failed navigate because of ---> {}", e1.getMessage());

					ExecutionScreenshots.captureScreenshot(application.getDriver(), ScreenshotType.FAILUER, "Failed navigate because of ---> "+ e1.getMessage());

					result.setResult(ActionResult.F);

					result.setRemarks(e1.getMessage());

					application.destroy();

					result.setScreenShots(ExecutionScreenshots.getScreenShots(application.getDriver()));

					SessionRegistry.setSessionCleared(true);

					return result;

				}

				try {

					blocksOutPut = appiumApp.getExecutorTaskAbstract().execute(appiumApp, mobileDevice, executorBlocks);

					if (!Application.abortRun.get()) {

						adapterResult = ((AppiumApplication) application).getExecutorTaskAbstract()
								.processIterationStatus();

						if (adapterResult == null) {

							if (isActionFailedInAnyScreen(blocksOutPut)) {

								result.setResult(ActionResult.F);

								testBot.getTestStep().setClearSession(true);

								result.setRemarks("Execution failed.");

							} else {

								result.setResult(ActionResult.S);

								result.setRemarks("Execution completed successfully.");
							}

						} else {

							if (StringUtils.isEmpty(adapterResult.getMessage())) {

								if (isActionFailedInAnyScreen(blocksOutPut)) {

									result.setResult(ActionResult.F);

									result.setRemarks("Execution failed.");

								} else {

									result.setResult(adapterResult.getResult());

									result.setRemarks("Execution completed successfully.");
								}

							} else {

								if (!testBot.getTestStep().getExecutionType().equalsIgnoreCase("negative")
										&& isActionFailedInAnyScreen(blocksOutPut)) {

									result.setResult(ActionResult.F);

								} else {

									result.setResult(adapterResult.getResult());

								}

								result.setRemarks(adapterResult.getMessage());
							}
						}
					}

				} catch (Exception e) {

					log.error("Execution failed because of ---> {}", e.getMessage());

					ExecutionScreenshots.captureScreenshot(application.getDriver(), ScreenshotType.FAILUER, "Execution failed because of ---> "+ e.getMessage());

					result.setResult(ActionResult.F);

					result.setRemarks(e.getMessage());

				}

				result.setBlocksResults(blocksOutPut);

			} catch (Exception e2) {

				result.setResult(ActionResult.F);

				result.setRemarks(e2.getMessage());

			}

			try {

				application.recover();

				if (testBot.getTestStep().isClearSession() || Application.abortRun.get())
					application.logout();

			} catch (Exception e) {

				ExecutionScreenshots.captureScreenshot(application.getDriver(), ScreenshotType.FAILUER, e.getMessage());

				log.error("Recovery and/or logout failed", e);

				result.setResult(ActionResult.F);

				result.setRemarks("Recovery and/or logout failed.");

			}

		} catch (Exception e) {

			ExecutionScreenshots.captureScreenshot(application.getDriver(), ScreenshotType.FAILUER, "Tenjin agent internal error : "+ e.getMessage());

			log.error("Tenjin agent internal error {}", e);

			result.setResult(ActionResult.F);

			result.setRemarks("Internal error. Please contact Tenjin support.");

		} finally {

			SessionRegistry.setSessionCleared(testBot.getTestStep().isClearSession());

			result.setScreenShots(ExecutionScreenshots.getScreenShots(application.getDriver()));

			Map<String, String> runtimeValues = RunTimeValues.clearAndGetRunTimeValues();

			if (runtimeValues != null)
				result.setRunTimeValues(runtimeValues);

			if (testBot.getTestStep().isClearSession() || Application.abortRun.get()) {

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

	/**
	 * 
	 * @param blocksOutPut
	 * @return
	 */
	private boolean isActionFailedInAnyScreen(List<ExecutorBlockOutput> blocksOutPut) {

		return blocksOutPut.parallelStream().anyMatch(b -> isThereAnyActionFailed(b.getActions()));

	}

	/**
	 * 
	 */
	private boolean isThereAnyActionFailed(List<ExecutorActionOutput> actions) {

		return actions.parallelStream().anyMatch(a -> a.getResult().equals(ActionResult.F));

	}

}
