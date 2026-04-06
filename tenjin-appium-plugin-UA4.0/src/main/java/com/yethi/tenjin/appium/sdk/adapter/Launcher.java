package com.yethi.tenjin.appium.sdk.adapter;

import com.yethi.tenjin.appium.device.model.MobileDevice;
import com.yethi.tenjin.appium.sdk.adapter.task.AppiumTaskFactory;

import lombok.extern.slf4j.Slf4j;
 
/**
 * This class initiate the respective application active session through automation.
 * @author yethi
 *
 */
@Slf4j
public class Launcher {


	public void launchApplication(MobileDevice device,String adapter) {
		
		log.info("Initaiting application launch...");
		
		Application application = AppiumTaskFactory.createLauncherInstance(adapter);
		
		application.launch(device);
		
	}

}
