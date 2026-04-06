package com.yethi.tenjin.selenium.utils;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.html5.LocalStorage;
import org.openqa.selenium.remote.RemoteExecuteMethod;
import org.openqa.selenium.remote.html5.RemoteWebStorage;

import com.yethi.tenjin.ApplicationUnderTest;
import com.yethi.tenjin.Function;
import com.yethi.tenjin.LaunchPlatform;
import com.yethi.tenjin.agent.selenium.utils.CommonUtils;
import com.yethi.tenjin.agent.selenium.utils.ElementUtils;
import com.yethi.tenjin.agent.selenium.utils.IEBrowserElementUtils;
import com.yethi.tenjin.agent.selenium.utils.OtherBrowsersElementUtils;
import com.yethi.tenjin.automation.sessions.SessionRegistry;
import com.yethi.tenjin.sdk.adapter.Application;
import com.yethi.tenjin.sdk.adapter.GuiApplication;
import com.yethi.tenjin.sdk.exceptions.AutException;
import com.yethi.tenjin.sdk.exceptions.BridgeException;
import com.yethi.tenjin.sdk.selenium.SeleniumApplication;
import com.yethi.tenjin.selenium.tasks.TaskHelper;
import com.yethi.tenjin.selenium.tasks.models.LauncherMode;
import com.yethi.tenjin.sessions.AutomationSession;
import com.yethi.tenjin.sessions.BrowserType;
import com.yethi.tenjin.utilities.AgentProperties;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class Launcher {

	public String launch(Application application, ApplicationUnderTest app, Function function, LauncherMode mode) {
		TaskHelper helper = (TaskHelper) SessionRegistry.getRegisteredObject();
		helper.setAut(app);
		BrowserType browserType = null;
		AutomationSession session = null;

		switch (app.getBrowser().toUpperCase().split("-")[0]) {

		case "CHROME":
			browserType = BrowserType.CHROME;
			break;
		case "GOOGLE CHROME":
			browserType = BrowserType.CHROME;
			break;
		case "FIREFOX":
			browserType = BrowserType.FIREFOX;
			break;
		case "MICROSOFT EDGE", "EDGE":
			browserType = BrowserType.EDGE;
			break;
		case "MICROSOFT INTERNET EXPLORER":
			browserType = BrowserType.IE;
			break;
		case "SAFARI":
			browserType = BrowserType.SAFARI;
			break;

		default:
			browserType = BrowserType.CHROME;
			break;
		}

		((GuiApplication) application).setBrowser(browserType);

		((SeleniumApplication) application).init();

		if (mode == null || mode.equals(LauncherMode.NORMAL)) {

			try {
				if (app.getLaunchPlatform() != null && (app.getLaunchPlatform().equals((LaunchPlatform.BROWSERSTACK))
						|| app.getLaunchPlatform().equals((LaunchPlatform.SAUCELABS)))) {
					session = application.launch(app, app.getUrl(), browserType);

				} else {
					session = application.launch(app.getUrl(), browserType);
				}
			} catch (BridgeException e) {
				application.destroy();
				throw new AutException(e.getMessage());
			}

		} else {

			try {

				session = application.launch(app.getUrl(), browserType, mode);

				try {
					RemoteExecuteMethod executeMethod = new RemoteExecuteMethod(application.getDriver());
					RemoteWebStorage webStorage = new RemoteWebStorage(executeMethod);
					LocalStorage localStorage = webStorage.getLocalStorage();

					ElementUtils elementutil = null;
					if (browserType.equals(BrowserType.IE)) {
						elementutil = new IEBrowserElementUtils();
					} else {
						elementutil = new OtherBrowsersElementUtils();
					}

					if (mode.equals(LauncherMode.POINT_AND_SHOOT)) {
						String compositeXpath = elementutil.buildCompositeXpath(application.getElementTypes());
						localStorage.setItem("tjnComposite", CommonUtils.simpleDataEncryption(compositeXpath));

						localStorage.setItem("locations", function.getLocations());
					}

					localStorage.setItem("agent.port", AgentProperties.getProperty("agent.port"));
					JavascriptExecutor js = (JavascriptExecutor) application.getDriver();
					js.executeScript("window.name = JSON.stringify({ 'agent.port': arguments[0] });",
							Integer.parseInt(AgentProperties.getProperty("agent.port")));
				} catch (WebDriverException e) {
					log.warn(e.getMessage());
				}

			} catch (BridgeException e) {
				application.destroy();
				throw new AutException(e.getMessage());
			}

		}

		return session.getSessionId().toString();
	}

}
