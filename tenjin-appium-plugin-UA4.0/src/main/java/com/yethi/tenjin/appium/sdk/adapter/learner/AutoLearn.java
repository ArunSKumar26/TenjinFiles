package com.yethi.tenjin.appium.sdk.adapter.learner;

import java.util.List;

import com.yethi.tenjin.AppCredentials;
import com.yethi.tenjin.Function;
import com.yethi.tenjin.Location;
import com.yethi.tenjin.appium.device.config.DeviceConfiguration;
import com.yethi.tenjin.appium.device.model.MobileDevice;
import com.yethi.tenjin.appium.sdk.adapter.AppiumApplication;
import com.yethi.tenjin.appium.sdk.adapter.Application;
import com.yethi.tenjin.appium.sdk.adapter.exception.DriverException;
import com.yethi.tenjin.appium.sdk.adapter.model.AutoLearnRequest;
import com.yethi.tenjin.appium.sdk.adapter.session.TaskHelper;
import com.yethi.tenjin.appium.sdk.adapter.task.AppiumTaskFactory;
import com.yethi.tenjin.automation.sessions.SessionRegistry;
import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.sdk.adapter.CommonAttributes;
import com.yethi.tenjin.sdk.adapter.GenericArguments;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskResponse;
import com.yethi.tenjin.utilities.JsonUtils;

import lombok.extern.slf4j.Slf4j;

/**
 * This class provided for initializing Bot executor for Auto learning the
 * screens and in which it executes basic steps of application automation.
 * 
 * @author yethi
 *
 */
@Slf4j
public class AutoLearn {

	/**
	 * 
	 * @param taskId
	 * @param task
	 * @param request
	 * @return
	 */
	public ExecuteTaskResponse start(long taskId, String task, AutoLearnRequest request) {

		ExecuteTaskResponse response = new ExecuteTaskResponse();
		
		List<Location> learntLocation = null;

		TaskHelper helper = new TaskHelper();
		
		helper.setAut(request.getApplication());
		
		helper.setFunction(request.getFunction());
		
		helper.setTask(task);
		
		helper.setTaskId(taskId);

		Application application = AppiumTaskFactory.createLauncherInstance(request.getApplication().getAdapter());

		if (application != null) {
			
			SessionRegistry.registerObject(helper);
		
		} else {
			
			response.setResult(ActionResult.F);
			
			response.setRemarks("Couldn't initailize adapter.");
			
			return response;
		
		}

		Function function = request.getFunction();

		AppCredentials appCredentials = request.getCredentials();

		MobileDevice mobileDevice = new MobileDevice();
		
		mobileDevice.setPlatform(request.getDevice().getPlatform());
		
		mobileDevice.setPackageName(request.getApplication().getAppPackage());
		
		mobileDevice.setApplicationName(request.getApplication().getName());
		
		mobileDevice.setApplicationActivity(request.getApplication().getAppActivity());
		
		mobileDevice.setUdid(request.getDevice().getDeviceId());
		
		mobileDevice.setBundleId(request.getApplication().getBundleId());

		try {

			DeviceConfiguration
					.init(config -> config.configDeviceProperties(request.getDevice().getDeviceId(), mobileDevice));

			AppiumApplication appiumApp = (AppiumApplication) application;
			
			appiumApp.setTask(task);
			
			appiumApp.setElementTypes(ElementTypes.getNativeTypes());
			
			appiumApp.init();
			
			appiumApp.getLearnerTaskAbstract().setFunction(function);
			
			appiumApp.getLearnerTaskAbstract().setAppId(request.getApplication().getAppId());

			try {

				application.launch(mobileDevice);

			} catch (DriverException e) {
				
				log.error(e.getMessage());
				
				application.destroy();
				
				response.setRemarks(e.getMessage());
				
				return response;
			
			}

			if (function.isLoginRequired())
				application.login(appCredentials.getUserName(), appCredentials.getPassword());

			GenericArguments args = GenericArguments.create();
			
			args.set(CommonAttributes.FUNCTION_CODE, function.getCode());
			
			args.set(CommonAttributes.MENU_PATH, function.getMenuPath());

			try {
			
				application.navigateToFunction(args);
			
			} catch (Exception e1) {
			
				log.error(e1.getMessage());
				
				response.setResult(ActionResult.F);
				
				response.setRemarks("Couldn't naviagate to function.");
				
				return response;
			}

			try {
				
				learntLocation = appiumApp.getLearnerTaskAbstract().learn(appiumApp, mobileDevice,
						request.getAssistedLearningData());
				
				response.setData(JsonUtils.toJson(learntLocation));
				
				response.setResult(ActionResult.S);
				
				response.setRemarks("Learning Successfull.");
			
			} catch (Exception e) {
			
				log.error(e.getMessage());
				
				response.setResult(ActionResult.F);
				
				response.setRemarks(e.getMessage());
			
			}

			application.recover();
		
			application.logout();

		} catch (Exception e) {
			
			log.error(e.getMessage());
			
			response.setResult(ActionResult.F);
			
			response.setRemarks(e.getMessage());
		
		} finally {
		
			application.destroy();
			
			response.setTaskId(helper.getTaskId());
			/* Added by Vishnu starts */
			Application.abortRun.set(false);
			/* Added by Vishnu ends */
		}

		return response;
	}

}
