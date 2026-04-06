package com.yethi.tenjin.sdk.selenium;

import java.io.IOException;
import java.net.Socket;
import java.time.Duration;
import java.time.temporal.ChronoUnit;

import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.ImmutableCapabilities;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebDriver;

import com.yethi.tenjin.ApplicationUnderTest;
import com.yethi.tenjin.automation.sessions.SessionRegistry;
import com.yethi.tenjin.sdk.adapter.Application;
import com.yethi.tenjin.sdk.adapter.ErrorMessages;
import com.yethi.tenjin.sdk.adapter.GuiApplication;
import com.yethi.tenjin.sdk.drivers.CustomHttpCommandExecutor;
import com.yethi.tenjin.sdk.exceptions.AutException;
import com.yethi.tenjin.sdk.exceptions.BridgeException;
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
import com.yethi.tenjin.sdk.providers.impl.DefaultLocatorProvider;
import com.yethi.tenjin.sdk.providers.impl.DefaultMRBHeaderProvider;
import com.yethi.tenjin.sdk.providers.impl.DefaultPathProvider;
import com.yethi.tenjin.sdk.providers.impl.DefaultScreenTitleProvider;
import com.yethi.tenjin.sdk.providers.impl.DefaultWebApplicationDiscoveryProvider;
import com.yethi.tenjin.sdk.providers.impl.DefaultWrapperProvider;
import com.yethi.tenjin.selenium.tasks.TaskHelper;
import com.yethi.tenjin.selenium.tasks.models.LauncherMode;
import com.yethi.tenjin.selenium.utils.BrowserPortChecker;
import com.yethi.tenjin.sessions.AutomationSession;
import com.yethi.tenjin.sessions.BrowserType;
import com.yethi.tenjin.sessions.RemoteWebSessionService;
import com.yethi.tenjin.sessions.WebSessionService;

import lombok.extern.slf4j.Slf4j;

/**
 * <p>
 * This class is generic part of Selenium adapter development. To start
 * development of adapter this class should be extend in adapter project.
 * <p>
 * Please see the {@link Application} class for generic methods.
 * 
 * @author Sriram Sridharan
 * @author Virupaksha.VT
 * 
 */

@Slf4j
public abstract class SeleniumApplication extends GuiApplication {

	protected RemoteWebDriver driver;

	protected Capabilities capabilities;

	protected final int DEFAULT_IMPLICIT_WAIT_TIMEOUT = 10;

	protected final Duration IMPLICIT_WAIT_DURATION = Duration.of(DEFAULT_IMPLICIT_WAIT_TIMEOUT, ChronoUnit.SECONDS);

	public RemoteWebDriver getDriver() {
		return driver;
	}

	public void init() {
		capabilities = new ImmutableCapabilities();
	}

	@Override
	public AutomationSession launch(String url, BrowserType browser, LauncherMode mode) throws AutException {

		if (browser == null) {
			log.error("Error launching application. Browser is not specified");
			throw new BridgeException(ErrorMessages.NO_BROWSER_SPECIFIED);
		}

		if (StringUtils.isEmpty(url)) {
			log.error("Error launching application. URL is not provided");
			throw new BridgeException(ErrorMessages.NO_URL_SPECIFIED);
		}

		AutomationSession session = null;

		try {
			session = new WebSessionService().setLaunchMode(mode).createSession(browser, this.capabilities);

			driver = new RemoteWebDriver(
					new CustomHttpCommandExecutor(session.getSessionId().toString(), session.getRemoteHostAddr()),
					session.getCapabilities());

			setImplicitWait();
//check the condition before loading the url is it for opened browser or not
//			if ((launchMode.equalsIgnoreCase("inspect") && !browser.equals(BrowserType.IE))
//					|| !launchMode.equalsIgnoreCase("inspect")) {
			
			TaskHelper helper = (TaskHelper) SessionRegistry.getRegisteredObject();

			ApplicationUnderTest aut = (helper != null) ? helper.getAut() : null;
			if (aut == null || aut.getIsOpenedBrowser() == null || !Boolean.TRUE.equals(aut.getIsOpenedBrowser())
					|| !isPortOpen("localhost", aut.getPort(),browser.name())) {
				driver.get(url);
			}

		} catch (Exception e) {
			log.error("Error launching application", e);
			throw new BridgeException(ErrorMessages.NOT_LAUNCHED_SPECIFIED_URL);
		}

		log.info("Launched --> {} on {}", url, browser.toString());
		return session;
	}

	/**
	 * 
	 * @param host
	 * @param port
	 * @return
	 */
	private static boolean isPortOpen(String host, String portvalue, String browser) {
		int port = Integer.valueOf(portvalue);
		if (port == 0)
			return false;
		try (Socket socket = new Socket(host, port)) {

			// check for the type of browser using

			String process = BrowserPortChecker.getProcessUsingPort(port);
			
			log.info(browser +" is using port " + port);
			return process.equalsIgnoreCase(browser) ? true : false;

		} catch (IOException e) {
			return false;
		}
	}


	/* Added by Vishnu starts */
	@Override
	public AutomationSession launch(ApplicationUnderTest app, String url, BrowserType browser) throws AutException {
		if (browser == null) {
			log.error("Error launching application. Browser is not specified");
			throw new BridgeException(ErrorMessages.NO_BROWSER_SPECIFIED);
		}
		if (StringUtils.isEmpty(url)) {
			log.error("Error launching application. URL is not provided");
			throw new BridgeException(ErrorMessages.NO_URL_SPECIFIED);
		}

		AutomationSession session = null;

		try {

			log.info("Launching browser in cloud platform : {}", app.getLaunchPlatform());
			session = new RemoteWebSessionService().createSession(app.getCloudPlatform(), browser, this.capabilities);

			driver = new RemoteWebDriver(
					new CustomHttpCommandExecutor(session.getSessionId().toString(), session.getRemoteHostAddr()),
					session.getCapabilities());

			setImplicitWait();

			driver.get(url);
			log.info("Launched --> {} on {}", url, session.getBrowser());
		} catch (Exception e) {
			log.error("Error launching application", e);
			throw new BridgeException(ErrorMessages.NOT_LAUNCHED_SPECIFIED_URL);
		}

		return session;
	}
	/* Added by Vishnu ends */

	@Override
	public AutomationSession launch(String url, BrowserType browser) {

		return launch(url, browser, LauncherMode.NORMAL);
	}

	@Override
	public void destroy() {
		try {
			driver.quit();
			killBackgroundRunningDriver();
		} catch (Exception e) {
			log.warn("Error while closing driver", e);
		}
	}

	/**
	 * Killing background running driver object from system process
	 */
	private void killBackgroundRunningDriver() {

		TaskHelper helper = (TaskHelper) SessionRegistry.getRegisteredObject();

		String browserName = helper.getAut().getBrowser().toUpperCase();

		String systemType = System.getProperty("os.name").toLowerCase();

		if (systemType.contains("win")) {
			try {

				if (browserName.contains(BrowserType.CHROME.name())) {
					Runtime.getRuntime().exec("taskkill /f /im chromedriver.exe");
					log.info("Killed background running chromedriver.exe process.");
				} else if (browserName.contains(BrowserType.FIREFOX.name())) {
					Runtime.getRuntime().exec("taskkill /f /im geckodriver.exe");
					log.info("Killed background running geckodriver.exe");
				} else if (browserName.contains(BrowserType.EDGE.name())) {
					Runtime.getRuntime().exec("taskkill /f /im msedgedriver.exe");
					log.info("Killed background running msedgedriver.exe");
				} else if (browserName.contains(BrowserType.IE.name())) {
					Runtime.getRuntime().exec("taskkill /f /im IEDriverServer.exe");
					log.info("Killed background running IEDriverServer.exe");
				}

			} catch (IOException e) {
				log.warn("Failed to kill background running one or more driver .exe process.");
			}
		}
	}

	public void setImplicitWait() {
		setImplicitWait(DEFAULT_IMPLICIT_WAIT_TIMEOUT);
	}

	public void setImplicitWait(int seconds) {
		if (driver == null) {
			log.warn("Cannot set implicit wait --> driver is null");
			return;
		}

		driver.manage().timeouts().implicitlyWait(IMPLICIT_WAIT_DURATION);
		log.debug("Set implicit wait to {} seconds", seconds);
	}

	public void clearImplicitWait() {
		if (driver == null) {
			log.warn("Cannot clear implicit wait --> driver is null");
			return;
		}

		driver.manage().timeouts().implicitlyWait(Duration.of(0, ChronoUnit.SECONDS));
	}

	@Override
	public LabelProvider getLabelProvider() {
		return new DefaultLabelProvider();
	}

	@Override
	public LocatorProvider getLocatorProvider() {
		return new DefaultLocatorProvider(this.getBrowser());
	}

	@Override
	public ElementProvider getElementProvider() {
		return new DefaultElementProvider();
	}

	@Override
	public ClassificationProvider getClassificatioProvider() {
		return new DefaultClassificationProvider();
	}

	@Override
	public boolean validateElement(WebElement element) {
		return element.isDisplayed();
	}

	@Override
	public MRBHeaderProvider getMRBHeaderProvider() {
		return new DefaultMRBHeaderProvider();
	}

	@Override
	public ScreenTitleProvider getScreenTitleProvider() {
		return new DefaultScreenTitleProvider();
	}

	@Override
	public WrapperProvider getWrapperProvider() {
		return new DefaultWrapperProvider();
	}

	@Override
	public PathProvider getPathProvider() {
		return new DefaultPathProvider(this);
	}

	@Override
	public ApplicationDiscoveryProvider getDiscoverer() {
		return new DefaultWebApplicationDiscoveryProvider(this);
	}

}
