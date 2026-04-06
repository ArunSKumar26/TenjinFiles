package com.yethi.tenjin.sdk.adapter;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebDriver;

import com.yethi.tenjin.ApplicationUnderTest;
import com.yethi.tenjin.agent.executor.ExecutionStatus;
import com.yethi.tenjin.agent.learner.ElementType;
import com.yethi.tenjin.sdk.exceptions.ExecutorException;
import com.yethi.tenjin.sdk.providers.ApplicationDiscoveryProvider;
import com.yethi.tenjin.sdk.providers.ClassificationProvider;
import com.yethi.tenjin.sdk.providers.ElementProvider;
import com.yethi.tenjin.sdk.providers.LabelProvider;
import com.yethi.tenjin.sdk.providers.LocatorProvider;
import com.yethi.tenjin.sdk.providers.MRBHeaderProvider;
import com.yethi.tenjin.sdk.providers.PathProvider;
import com.yethi.tenjin.sdk.providers.ScreenTitleProvider;
import com.yethi.tenjin.sdk.providers.WrapperProvider;
import com.yethi.tenjin.sdk.providers.impl.DefaultClassificationProvider;
import com.yethi.tenjin.sdk.providers.impl.DefaultElementProvider;
import com.yethi.tenjin.sdk.providers.impl.DefaultLabelProvider;
import com.yethi.tenjin.sdk.providers.impl.DefaultMRBHeaderProvider;
import com.yethi.tenjin.sdk.providers.impl.DefaultPathProvider;
import com.yethi.tenjin.sdk.providers.impl.DefaultScreenTitleProvider;
import com.yethi.tenjin.sdk.providers.impl.DefaultWrapperProvider;
import com.yethi.tenjin.selenium.tasks.models.LauncherMode;
import com.yethi.tenjin.sessions.AutomationSession;
import com.yethi.tenjin.sessions.BrowserType;

/**
 * This interface provides the implementation of generic methods for automation.
 * <p>
 * 
 * @see #login(String, String)
 * @see #navigateToFunction(GenericArguments)
 * @see #validateElement(WebElement)
 * @see #getClassificatioProvider()
 * @see #getDiscoverer()
 * @see #getElementProvider()
 * @see #getLabelProvider()
 * @see #getLocatorProvider()
 * @see #getMRBHeaderProvider()
 * @see #getPathProvider()
 * @see #getWrapperProvider()
 * @see #getScreenTitleProvider()
 * @see #postExecution()
 * @see #recover(GenericArguments)
 * @see #logout()
 * @see #handleAlerts(WebDriver driver)
 * 
 * @author Sriram Sridharan
 * @author Virupaksha.VT
 * 
 */
public interface Application {

	AtomicBoolean abortRun = new AtomicBoolean(false);

	public RemoteWebDriver getDriver();

	/**
	 * This method implements the logic for launching application.
	 * <p>
	 * 
	 * @param url
	 * @param browser {@link BrowserType}
	 */
	public AutomationSession launch(String url, BrowserType browser);

	public AutomationSession launch(String url, BrowserType browser, LauncherMode learnerType);
	
	/* Added by Vishnu starts */
	public AutomationSession launch(ApplicationUnderTest app, String url, BrowserType browser);
	/* Added by Vishnu ends */

	/**
	 * This method implements the logic for application login.
	 * <p>
	 * 
	 * @param username
	 * @param password
	 */
	public void login(String username, String password);

	/**
	 * This method implements the logic for application login.
	 * <p>
	 * 
	 * @param username {@code String}
	 * @param password {@code String}
	 * @param args     {@code GenericArguments}
	 * 
	 * @see {@link GenericArguments}
	 */
	public void login(String username, String password, GenericArguments args);

	/**
	 * This method implements the navigation to automation screen.
	 * <p>
	 * 
	 * @param args {@code GenericArguments}
	 * 
	 * @see {@link GenericArguments}
	 * 
	 */
	public void navigateToFunction(GenericArguments args);

	/**
	 * This method implements capturing the execution result and status at end of
	 * the flow.
	 * <p>
	 * Please see the {@link ExecutionStatus}.
	 * 
	 * @return ExecutionStatus
	 * 
	 */
	public ExecutionStatus postExecution() throws ExecutorException;

	/**
	 * This method implements before logout to close all opened screens.
	 * 
	 */
	public void recover() throws ExecutorException;

	/**
	 * This method is used for before logout to close all opened screens and alerts.
	 *
	 * @param GenericArguments {@link GenericArguments}
	 * 
	 */
	public void recover(GenericArguments args);

	/**
	 * This method is used to logout.
	 * 
	 */
	public void logout() throws ExecutorException;

	/**
	 * This method is used to implement logout.
	 * 
	 * @param args, {@code GenericArguments} is key, value pair object, {Use
	 *              {@code CommonAttributes} as key or String}.
	 * 
	 * @see {@link CommonAttributes}
	 * 
	 */
	public void logout(GenericArguments args);

	/**
	 * This will destroy the launched AUT application.
	 * 
	 */
	public void destroy();

	/**
	 * This will return list of default element types.
	 * 
	 */
	public List<ElementType> getElementTypes();

	/**
	 * This implements the logic for identifying label of elements.
	 * 
	 * @return {@link LabelProvider}
	 * 
	 * @see {@link DefaultLabelProvider}
	 */
	public LabelProvider getLabelProvider();

	/**
	 * This method will be use to initialize LocatorProvider for identifying the
	 * locators of element.
	 *
	 * @return LocatorProvider
	 *
	 */
	public LocatorProvider getLocatorProvider();

	/**
	 * This method will be use to initialize ElementProvider for locating the
	 * element .
	 *
	 * @return ElementProvider
	 * 
	 * @see {@link DefaultElementProvider}
	 */
	public ElementProvider getElementProvider();

	/**
	 * This method will be use to initialize ClassificatioProvider for classifying
	 * element type.
	 *
	 * @return {@link ClassificationProvider}
	 * 
	 * @see {@link DefaultClassificationProvider}
	 * 
	 */
	public ClassificationProvider getClassificatioProvider();

	/**
	 * This method will be use to initialize MRBHeaderProvider for identifying MRB
	 * header;
	 *
	 * @return {@link MRBHeaderProvider}
	 * 
	 * @see {@link DefaultMRBHeaderProvider}
	 * 
	 */
	public MRBHeaderProvider getMRBHeaderProvider();

	/**
	 * This method is to vlidate element should be skip while learning.
	 **/
	public boolean validateElement(WebElement element);

	/**
	 * This method will be use to initialize ScreenTitleProvider in Legacy
	 * AutoLearn;
	 *
	 * @return ScreenTitleProvider
	 * 
	 * @see {@link DefaultScreenTitleProvider}
	 * 
	 */
	public ScreenTitleProvider getScreenTitleProvider();

	/**
	 * This method will be use to initialize WrapperProvider in Legacy AutoLearn;
	 *
	 * @return WrapperProvider
	 * 
	 * @see {@link DefaultWrapperProvider}
	 * 
	 */
	public WrapperProvider getWrapperProvider();

	/**
	 * This will used to handle the alerts during the execution.
	 * 
	 * @param driver
	 * 
	 */
	public void handleAlerts(WebDriver driver);

	/**
	 * This method will be use to initialize PathProvider object for identifying
	 * TAB,Links and Accordions in Legacy AutoLearn;
	 *
	 * @return {@link PathProvider}
	 * 
	 * @see {@link DefaultPathProvider}
	 */
	public PathProvider getPathProvider();

	/**
	 * This method will be use to initialize ApplicationDiscoveryProvider in Legacy
	 * AutoLearn;
	 *
	 * @return ApplicationDiscoveryProvider
	 */
	public ApplicationDiscoveryProvider getDiscoverer();

}
