package com.yethi.tenjin.sessions;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.Socket;
import java.net.URL;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.ImmutableCapabilities;
import org.openqa.selenium.Proxy;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.firefox.FirefoxProfile;
import org.openqa.selenium.ie.InternetExplorerDriver;
import org.openqa.selenium.ie.InternetExplorerOptions;
import org.openqa.selenium.remote.HttpCommandExecutor;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.safari.SafariDriver;
import org.openqa.selenium.safari.SafariOptions;

import com.yethi.tenjin.automation.sessions.SessionRegistry;
import com.yethi.tenjin.sdk.exceptions.BridgeException;
import com.yethi.tenjin.selenium.tasks.TaskHelper;
import com.yethi.tenjin.selenium.tasks.models.LauncherMode;
import com.yethi.tenjin.selenium.utils.BrowserPortChecker;
import com.yethi.tenjin.selenium.utils.TenjinProxyServer;
import com.yethi.tenjin.utilities.AgentProperties;
import com.yethi.tenjin.utilities.PathUtil;

import io.github.bonigarcia.wdm.WebDriverManager;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class WebSessionService {

	private LauncherMode launchMode = LauncherMode.NORMAL;
	private String extension = "--load-extension=";

	@Getter
	private String chromeDriverPath = null;
	@Getter
	private String edgeDriverPath = null;
	@Getter
	private String ieDriverPath = null;
	@Getter
	private String fireFoxDriverPath = null;
	@Getter
	private String safaripath = null;

	private Proxy proxy = null;

	private boolean driverManagerFlag = true;

	public WebSessionService setLaunchMode(LauncherMode launchMode) {

		if (launchMode == null)
			return this;

		this.launchMode = launchMode;

		String proxyEnabled = AgentProperties.getProperty("agent.proxy");

		if (proxyEnabled != null && proxyEnabled.equals("true")) {
			TenjinProxyServer.getInstance().start();
			proxy = new Proxy();
			proxy.setAutodetect(false);
			proxy.setHttpProxy("localhost:9090");
		}

		return this;
	}

	public AutomationSession createSession(BrowserType browser, Capabilities capabilities) {
		AutomationSession session = startSession(capabilities, browser);
		session.setBrowser(browser);
		return session;
	}

	public AutomationSession createSession(BrowserType browser) {
		Capabilities caps = new ImmutableCapabilities();
		return createSession(browser, caps);
	}

	public AutomationSession createSession(Capabilities caps) {
		String browserName = (String) caps.getCapability("browserName");
		BrowserType browser = resolveBrowser(browserName);
		return startSession(caps, browser);

	}

	public AutomationSession createSession(CreateSessionRequest request) {

		String browserName = (String) request.getCapabilities().get("browserName");
		Capabilities caps = new ImmutableCapabilities(request.getCapabilities());
		BrowserType browser = resolveBrowser(browserName);
		return startSession(caps, browser);

	}

	private AutomationSession startSession(Capabilities caps, BrowserType browser) {

		/* Added by Vishnu for TAS3-333 starts */
		try {
			String driverManagerProp = AgentProperties.getProperty("driver.manager");
			if (driverManagerProp != null && driverManagerProp.toLowerCase().startsWith("n")) {
				this.driverManagerFlag = false;
				setConfiguredPathForDrivers(browser);
			}
		} catch (Exception e) {
			throw new BridgeException("Error occured while processing browser driver configuration.");
		}
		/* Added by Vishnu for TAS3-333 ends */

		switch (browser) {
		case CHROME:
			return launchChrome(caps);
		case FIREFOX:
			return launchFirefox(caps);
		case EDGE:
			return launchEdge(caps);
		case IE:
			return launchIE(caps);
		case SAFARI:
			return launchSafari(caps);
		default:
			throw new BridgeException("Unsupported Browser - " + browser.toString());
		}
	}

	private AutomationSession launchIE(Capabilities caps) {

		if (this.driverManagerFlag) {
			WebDriverManager.iedriver().cachePath(PathUtil.getInstance().getDriversPath()).setup();
		} else {
			System.setProperty("webdriver.ie.driver", this.ieDriverPath);
		}

		InternetExplorerOptions options = new InternetExplorerOptions();
		options.merge(caps);
		options.attachToEdgeChrome();
		options.setCapability("requireWindowFocus", true);
		options.setCapability("ie.ensureCleanSession", true);
		options.setCapability("ignoreZoomSetting", true);
		options.setCapability("nativeEvents", true);
		options.setCapability("ignoreProtectedModeSettings", true);
		options.setAcceptInsecureCerts(true);

		if (proxy != null) {
			options.setProxy(proxy);
		}
		if (!StringUtils.isBlank(AgentProperties.getProperty("browser.headless"))
				&& AgentProperties.getProperty("browser.headless").equals("true")) {

			// options.setCapability("--headless", true);

		}
		RemoteWebDriver driver = new InternetExplorerDriver(options);

		driver.manage().window().maximize();

		AutomationSession session = new AutomationSession();
		session.setSessionId(driver.getSessionId());
		session.setRemoteHostAddr(((HttpCommandExecutor) driver.getCommandExecutor()).getAddressOfRemoteServer());
		session.setCapabilities(driver.getCapabilities());
		return session;
	}

	private AutomationSession launchEdge(Capabilities caps) {
		
		System.setProperty("wdm.edgeDriverUrl", "https://msedgedriver.microsoft.com/");
		
		if (this.driverManagerFlag) {
			WebDriverManager.edgedriver().cachePath(PathUtil.getInstance().getDriversPath()).setup();
		} else {
			System.setProperty("webdriver.edge.driver", this.edgeDriverPath);
		}

		EdgeOptions options = new EdgeOptions();
		options.merge(caps);
		options.addArguments("--remote-allow-origins=*");
		options.setAcceptInsecureCerts(true);

		if (proxy != null) {
			options.setProxy(proxy);
		} else if (launchMode.equals(LauncherMode.POINT_AND_SHOOT)) {
			options.addArguments(extension + PathUtil.getInstance().getExtensionPath() + File.separator + "chrome");
		} else if (launchMode.equals(LauncherMode.ELEMENTS_RECORDING)) {

			// if (StringUtils.isBlank(AgentProperties.getProperty("tenjin.instanceid"))) {
			options.addArguments(
					extension + PathUtil.getInstance().getExtensionPath() + File.separator + "tjnrecorder");
			/*
			 * } else { options.addArguments(extension+
			 * "/Users/yethi/Workspace/tenjinonlinefrontend/learner-test-extension");
			 * 
			 * options.addArguments( extension + PathUtil.getInstance().getExtensionPath() +
			 * File.separator + "tjnrecorder");
			 * 
			 * }
			 */
		}

//		added custom display scale factor for headless starts
		if (!StringUtils.isBlank(AgentProperties.getProperty("browser.headless"))
				&& AgentProperties.getProperty("browser.headless").equals("true")) {

			options.addArguments("--headless");
//			if(!StringUtils.isBlank(AgentProperties.getProperty("browser.headless.screensize"))) {				
//				options.addArguments("--force-device-scale-factor=" + AgentProperties.getProperty("browser.headless.screensize"));
//			} else {
//				options.addArguments("--force-device-scale-factor=0.60");
//			}
			
		}
//		added custom display scale factor for headless ends

		// to check the is openbrowser enabled and the given port is running
		TaskHelper helper = (TaskHelper) SessionRegistry.getRegisteredObject();

		if (helper != null && helper.getAut() != null && helper.getAut().getIsOpenedBrowser() != null
				&& helper.getAut().getIsOpenedBrowser() && isPortOpen("localhost", helper.getAut().getPort(), "edge")) {
			options.setExperimentalOption("debuggerAddress", "localhost:" + helper.getAut().getPort());
		}

		EdgeDriver driver = new EdgeDriver(options);
		
//		added for closed shadow root elements starts
		driver.executeCdpCommand(
        	    "Page.addScriptToEvaluateOnNewDocument",
        	    Map.of("source",
        	        "const orig = Element.prototype.attachShadow;" +
        	        "Element.prototype.attachShadow = function(opts) {" +
        	        "  opts = opts || {};" +
        	        "  opts.mode = 'open';" +
        	        "  return orig.call(this, opts);" +
        	        "};"
        	    )
        	);
//		added for closed shadow root elements ends
		
		driver.manage().window().maximize();
		AutomationSession session = new AutomationSession();
		session.setSessionId(driver.getSessionId());
		session.setRemoteHostAddr(((HttpCommandExecutor) driver.getCommandExecutor()).getAddressOfRemoteServer());
		session.setCapabilities(driver.getCapabilities());
		return session;

	}

	private AutomationSession launchFirefox(Capabilities caps) {

		if (this.driverManagerFlag) {
			WebDriverManager.firefoxdriver().cachePath(PathUtil.getInstance().getDriversPath()).setup();
		} else {
			System.setProperty("webdriver.gecko.driver", this.fireFoxDriverPath);
		}

		FirefoxOptions options = new FirefoxOptions();
		options.setAcceptInsecureCerts(true);
		options.merge(caps);
		FirefoxProfile profile = new FirefoxProfile();
		if (proxy != null) {

			options.setProxy(proxy);

		} else if (launchMode.equals(LauncherMode.POINT_AND_SHOOT)) {

			profile.addExtension(new File(PathUtil.getInstance().getExtensionPath() + File.separator + "firefox"
					+ File.separator + "pointandshoot.xpi"));

		} else if (launchMode.equals(LauncherMode.ELEMENTS_RECORDING)) {

			// if (StringUtils.isBlank(AgentProperties.getProperty("tenjin.instanceid"))) {

			profile.addExtension(
					new File(PathUtil.getInstance().getExtensionPath() + File.separator + "tjnrecorder.xpi"));

			/*
			 * } else {
			 * 
			 * profile.addExtension( new File(PathUtil.getInstance().getExtensionPath() +
			 * File.separator + "tjnrecorderOnline.xpi"));
			 * 
			 * }
			 */
		}

		if (!StringUtils.isBlank(AgentProperties.getProperty("browser.headless"))
				&& AgentProperties.getProperty("browser.headless").equals("true")) {

			options.addArguments("--headless");
//			if(!StringUtils.isBlank(AgentProperties.getProperty("browser.headless.screensize"))) {				
//				options.addPreference("layout.css.devPixelsPerPx", AgentProperties.getProperty("browser.headless.screensize"));
//			} else {
//				options.addPreference("layout.css.devPixelsPerPx", 0.60);
//			}

		}
		options.setProfile(profile);
		FirefoxDriver driver = new FirefoxDriver(options);
		driver.manage().window().maximize();
		AutomationSession session = new AutomationSession();
		session.setSessionId(driver.getSessionId());
		session.setRemoteHostAddr(((HttpCommandExecutor) driver.getCommandExecutor()).getAddressOfRemoteServer());
		session.setCapabilities(driver.getCapabilities());
		return session;
	}

	private AutomationSession launchChrome(Capabilities caps) {

		if (this.driverManagerFlag) {
			WebDriverManager.chromedriver().cachePath(PathUtil.getInstance().getDriversPath()).setup();
		} else {
			System.setProperty("webdriver.chrome.driver", this.chromeDriverPath);
		}

		ChromeOptions options = new ChromeOptions();
		options.merge(caps);
		options.addArguments("--disable-notifications");
		options.addArguments("--remote-allow-origins=*");

		options.setAcceptInsecureCerts(true);
		/*
		 * options.setExperimentalOption("excludeSwitches",
		 * Collections.singletonList("enable-automation"));
		 * 
		 * Map<String, Object> prefs = new HashMap<>();
		 * prefs.put("credentials_enable_service", false);
		 * prefs.put("profile.password_manager_enabled", false);
		 * options.setExperimentalOption("prefs", prefs);
		 */

		if (proxy != null) {
			options.setProxy(proxy);
		} else if (launchMode.equals(LauncherMode.POINT_AND_SHOOT)) {
			options.addArguments(extension + PathUtil.getInstance().getExtensionPath() + File.separator + "chrome");
		} else if (launchMode.equals(LauncherMode.ELEMENTS_RECORDING)) {

			// if (StringUtils.isBlank(AgentProperties.getProperty("tenjin.instanceid"))) {
			options.addArguments(
					extension + PathUtil.getInstance().getExtensionPath() + File.separator + "tjnrecorder");
			/*
			 * } else { options.addArguments( extension +
			 * PathUtil.getInstance().getExtensionPath() + File.separator +
			 * "tjnrecorderOnline"); }
			 */
		}

		if (!StringUtils.isBlank(AgentProperties.getProperty("browser.headless"))
				&& AgentProperties.getProperty("browser.headless").equals("true")) {

			options.addArguments("--headless");
//			if(!StringUtils.isBlank(AgentProperties.getProperty("browser.headless.screensize"))) {				
//				options.addArguments("--force-device-scale-factor=" + AgentProperties.getProperty("browser.headless.screensize"));
//			} else {
//				options.addArguments("--force-device-scale-factor=0.60");
//			}

		}
		// for the opened browser using
		TaskHelper helper = (TaskHelper) SessionRegistry.getRegisteredObject();

		if (helper != null && helper.getAut() != null && helper.getAut().getIsOpenedBrowser() != null
				&& helper.getAut().getIsOpenedBrowser()
				&& isPortOpen("localhost", helper.getAut().getPort(), "chrome")) {

			options.setExperimentalOption("debuggerAddress", "localhost:" + helper.getAut().getPort());

		} else {
			options.setExperimentalOption("excludeSwitches", Collections.singletonList("enable-automation"));
			options.addArguments("--disable-features=DisableLoadExtensionCommandLineSwitch");
			Map<String, Object> prefs = new HashMap<>();
			prefs.put("credentials_enable_service", false);
			prefs.put("profile.password_manager_enabled", false);
			options.setExperimentalOption("prefs", prefs);
		}

		ChromeDriver driver = new ChromeDriver(options);
		
//		added for closed shadow root elements starts
		driver.executeCdpCommand(
        	    "Page.addScriptToEvaluateOnNewDocument",
        	    Map.of("source",
        	        "const orig = Element.prototype.attachShadow;" +
        	        "Element.prototype.attachShadow = function(opts) {" +
        	        "  opts = opts || {};" +
        	        "  opts.mode = 'open';" +
        	        "  return orig.call(this, opts);" +
        	        "};"
        	    )
        	);
//		added for closed shadow root elements ends
		
		driver.manage().window().maximize();
		AutomationSession session = new AutomationSession();
		session.setSessionId(driver.getSessionId());
		session.setRemoteHostAddr(((HttpCommandExecutor) driver.getCommandExecutor()).getAddressOfRemoteServer());
		session.setCapabilities(driver.getCapabilities());

		return session;
	}

	private AutomationSession launchSafari(Capabilities caps) {

		if (this.driverManagerFlag) {
			WebDriverManager.safaridriver().cachePath(PathUtil.getInstance().getDriversPath()).setup();
		}

		SafariOptions options = new SafariOptions().merge(caps);
		options.setAcceptInsecureCerts(true);

		if (proxy != null) {
			proxy.setSslProxy("localhost:9090");
			options.setProxy(proxy);
		}

		SafariDriver driver = new SafariDriver(options);
		driver.manage().window().maximize();
		AutomationSession session = new AutomationSession();
		session.setSessionId(driver.getSessionId());
		session.setRemoteHostAddr(((HttpCommandExecutor) driver.getCommandExecutor()).getAddressOfRemoteServer());
		session.setCapabilities(driver.getCapabilities());
		return session;
	}

	private BrowserType resolveBrowser(String browserName) {
		try {
			return BrowserType.valueOf(browserName.toUpperCase());
		} catch (Exception e) {
			log.error("Error --> Unknown Browser {}", browserName);
			throw new BridgeException("Unsupported Browser - " + browserName);
		}
	}

	/* Added by Vishnu starts for TAS3-333 configured driver paths starts */
	public void setConfiguredPathForDrivers(BrowserType browser) {

		switch (browser) {

		case CHROME:
			chromeDriverPath = PathUtil.getInstance().getDriversPath() + File.separator + "chromedriver.exe";
			break;
		case EDGE:
			edgeDriverPath = PathUtil.getInstance().getDriversPath() + File.separator + "msedgedriver.exe";
			break;
		case FIREFOX:
			fireFoxDriverPath = PathUtil.getInstance().getDriversPath() + File.separator + "geckodriver.exe";
			break;
		case IE:
			ieDriverPath = PathUtil.getInstance().getDriversPath() + File.separator + "IEDriverServer.exe";
			break;

//		case SAFARI:
//			safaripath = PathUtil.getInstance().getAndroidPath() + File.separator + "";
//			break;
		default:
			throw new BridgeException("Error occured while processing browser driver configuration.");
		}
	}

	/* Added by Vishnu starts for configured driver paths ends */

	// ---- Port Check ----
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

			log.info("Chrome is using port " + port);
			return process.equals(browser) ? true : false;

		} catch (IOException e) {
			return false;
		}
	}

	
}