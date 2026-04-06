package com.yethi.tenjin.sdk.adapter;

import java.util.Collections;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.html5.LocalStorage;
import org.openqa.selenium.remote.RemoteExecuteMethod;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.remote.html5.RemoteWebStorage;

import com.yethi.tenjin.sdk.drivers.CustomHttpCommandExecutor;
import com.yethi.tenjin.sdk.exceptions.BridgeException;
import com.yethi.tenjin.sessions.AutomationSession;
import com.yethi.tenjin.sessions.BrowserType;
import com.yethi.tenjin.sessions.WebSessionService;

@TestMethodOrder(value = OrderAnnotation.class)
@TestInstance(Lifecycle.PER_CLASS)
public class LauncherTest {

	private static final String URL = "https://kotakbank456--kotakuat.my.salesforce.com/";
	private static final String PATH = "E:\\TenjinEnterprise\\adapter-standardization\\learner-test-extension";
	
	
	@Test
	void launchChromeBrowser() {
		AutomationSession session = null;
		try {
			Capabilities capabilities = new MutableCapabilities(Collections.singletonMap("tenjin-extension",PATH));
			session = new WebSessionService().createSession(BrowserType.CHROME, capabilities);
			
			RemoteWebDriver driver = new RemoteWebDriver(new CustomHttpCommandExecutor(session.getSessionId().toString(), session.getRemoteHostAddr()), session.getCapabilities());
			driver.get(URL);
			RemoteExecuteMethod executeMethod = new RemoteExecuteMethod((RemoteWebDriver) driver);
			RemoteWebStorage webStorage = new RemoteWebStorage(executeMethod);
			LocalStorage localStorage = webStorage.getLocalStorage();
			localStorage.setItem("locations","Test 1,Test 2");
			
		} catch (Exception e) {
			throw new BridgeException(ErrorMessages.NOT_LAUNCHED_SPECIFIED_URL);
		} 
		Assertions.assertTrue(true);
	}
	
	
	
	void launchEdgeBrowser() {
		AutomationSession session = null;
		try {
			Capabilities capabilities = new MutableCapabilities(Collections.singletonMap("tenjin-extension",PATH));
			session = new WebSessionService().createSession(BrowserType.EDGE, capabilities);
			
			RemoteWebDriver driver = new RemoteWebDriver(new CustomHttpCommandExecutor(session.getSessionId().toString(), session.getRemoteHostAddr()), session.getCapabilities());
			
			
			driver.get(URL);
		} catch (Exception e) {
			throw new BridgeException(ErrorMessages.NOT_LAUNCHED_SPECIFIED_URL);
		} 
		Assertions.assertTrue(true);
	}
	
	
	void launchFireFoxBrowser() {
		AutomationSession session = null;
		try {
			Capabilities capabilities = new MutableCapabilities(Collections.singletonMap("tenjin-extension",PATH));
			session = new WebSessionService().createSession(BrowserType.FIREFOX, capabilities);
			
			RemoteWebDriver driver = new RemoteWebDriver(new CustomHttpCommandExecutor(session.getSessionId().toString(), session.getRemoteHostAddr()), session.getCapabilities());
			
			
			driver.get(URL);
		} catch (Exception e) {
			throw new BridgeException(ErrorMessages.NOT_LAUNCHED_SPECIFIED_URL);
		} 
		Assertions.assertTrue(true);
	}
	
}
