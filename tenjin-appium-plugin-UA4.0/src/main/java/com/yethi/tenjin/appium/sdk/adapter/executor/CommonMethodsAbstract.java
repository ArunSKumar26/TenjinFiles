package com.yethi.tenjin.appium.sdk.adapter.executor;

import org.openqa.selenium.remote.RemoteWebDriver;

import com.yethi.tenjin.Location;
import com.yethi.tenjin.executor.ExecutorBlock;
import com.yethi.tenjin.sdk.exceptions.BridgeException;

public abstract class CommonMethodsAbstract implements CommonMethods {

	protected RemoteWebDriver driver;

	protected CommonMethodsAbstract(RemoteWebDriver driver) {
		
		this.driver = driver;
	
	}

	@Override
	public void navigateToPage(Location location) throws BridgeException {
		
		this.navigateToPageExtendForLearning(location);
	
	}

	@Override
	public void navigateToPage(ExecutorBlock block) throws BridgeException {
	
		this.navigateToPageExtendExecution(block);
	
	}

	public abstract void navigateToPageExtendForLearning(Location location) throws BridgeException;

	public abstract void navigateToPageExtendExecution(ExecutorBlock block) throws BridgeException;

}
