package com.yethi.tenjin.appium.sdk.adapter;

import java.util.concurrent.atomic.AtomicBoolean;

import org.openqa.selenium.Capabilities;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebDriver;

import com.yethi.tenjin.appium.device.model.MobileDevice;
import com.yethi.tenjin.appium.sdk.adapter.exception.DriverException;
import com.yethi.tenjin.appium.sdk.adapter.provider.ClassificationProvider;
import com.yethi.tenjin.appium.sdk.adapter.provider.ElementProvider;
import com.yethi.tenjin.appium.sdk.adapter.provider.LabelProvider;
import com.yethi.tenjin.appium.sdk.adapter.provider.LocatorProvider;
import com.yethi.tenjin.appium.sdk.adapter.provider.impl.DefaultClassificationProvider;
import com.yethi.tenjin.appium.sdk.adapter.provider.impl.DefaultElementProvider;
import com.yethi.tenjin.appium.sdk.adapter.provider.impl.DefaultLabelProvider;
import com.yethi.tenjin.appium.sdk.adapter.provider.impl.DefaultLocatorProvider;
import com.yethi.tenjin.executor.RunTimeValues;
import com.yethi.tenjin.sdk.adapter.GenericArguments;


/**
 * This interface provides the implementation of generic methods for automation.
 * <p>
 * 
 * @see #launch(MobileDevice device, Capabilities capabilities)
 * @see #login(String username, String password)
 * @see #navigateToFunction(GenericArguments args)
 * @see #recover()
 * @see #logout()
 * @see #destroy()
 * @see #getClassicationProvider()
 * @see #getLocatorProvider()
 * @see #getElementProvider()
 * 
 * 
 * @author yethi
 * 
 */

public interface Application {

	AtomicBoolean abortRun = new AtomicBoolean(false);

	public RemoteWebDriver getDriver();

	/**
	 * This method implements the logic for launching application.
	 * @return {@link void}
	 */
	public void launch(MobileDevice device) throws DriverException;

	public void launch(MobileDevice device, Capabilities capabilities) throws DriverException;

	/**
	 * This method implements the logic for application login.
	 * <p>
	 * @return {@link void}
	 * @param username
	 * @param password
	 */
	public void login(String username, String password);

	/**
	 * This method implements the navigation to automation screen.
	 * <p>
	 * @return {@link void}
	 * @param GenericArguments {@link GenericArguments}
	 * 
	 */
	public void navigateToFunction(GenericArguments args);


	/**
	 * This method implements before logout to close all opened screens.
	 * @return {@link void}
	 */
	public void recover();

	/**
	 * This method is used to logout.
	 * @return {@link void}
	 */
	public void logout();

	/**
	 * This will destroy the launched AUT application.
	 * @return {@link void}
	 */
	public void destroy();
	
	/**
	 * This method will be use to initialize ClassificatioProvider for classifying
	 * element type.
	 *
	 * @return {@link ClassificationProvider}
	 * @see {@link DefaultClassificationProvider}
	 */
	public ClassificationProvider getClassicationProvider();
	
	/**
	 * This method will be use to define locator for element.
	 *
	 * @return {@link LocatorProvider}
	 * @see {@link  DefaultLocatorProvider}
	 */
	public LocatorProvider getLocatorProvider();
	
	/**
	 * This method will be use to give label for element.
	 *
	 * @return {@link LabelProvider}
	 * @see {@link  DefaultLabelProvider}
	 */
	public LabelProvider getLabelProvider();
	
	/**
	 * This method will be use to locate the element and return.
	 *
	 * @return {@link ElementProvider}
	 * @see {@link  DefaultElementProvider}
	 */
	public ElementProvider getElementProvider();

	/**
	 * This method is to validate element should be skip while learning.
	 * @return {@link boolean}
	 **/
	public boolean validateElement(WebElement remoteWebElement);

}
