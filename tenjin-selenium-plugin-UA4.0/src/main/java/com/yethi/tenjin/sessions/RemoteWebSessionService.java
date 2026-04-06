package com.yethi.tenjin.sessions;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.ie.InternetExplorerOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.safari.SafariOptions;

import com.yethi.tenjin.CloudPlatform;
import com.yethi.tenjin.LaunchPlatform;
import com.yethi.tenjin.sdk.exceptions.AutException;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class RemoteWebSessionService {

	private AutomationSession startSession(CloudPlatform platformInfo, BrowserType browser, Capabilities caps) {

		if (platformInfo.getPlatform() != null
				&& platformInfo.getPlatform().equalsIgnoreCase((LaunchPlatform.BROWSERSTACK).toString())) {

			return launchBrowserstackWeb(platformInfo, caps, browser);

		} else if (platformInfo.getPlatform() != null
				&& platformInfo.getPlatform().equalsIgnoreCase((LaunchPlatform.SAUCELABS).toString())) {
			return launchSauceLabsWeb(platformInfo, caps);

		} else {
			log.error("Error in launch platform details.");
			throw new WebDriverException("Error in launch platform details.");
		}

	}

	public AutomationSession createSession(CloudPlatform platformInfo, BrowserType browser, Capabilities capabilities) {

		AutomationSession session = startSession(platformInfo, browser, capabilities);

		session.setBrowser(browser);

		return session;

	}

	@SuppressWarnings("deprecation")

	private AutomationSession launchBrowserstackWeb(CloudPlatform platformInfo, Capabilities caps,
			BrowserType browser) {

		URL serverUrl = null;
		RemoteWebDriver driver = null;

		String username = platformInfo.getUserName();
		String accessKey = platformInfo.getAccesskey();

		String browserLocal = platformInfo.getBrowser() != null ? platformInfo.getBrowser()
				: browser.name().toLowerCase();

		try {
			serverUrl = new URL("https://" + username + ":" + accessKey + "@hub-cloud.browserstack.com/wd/hub");

			Map<String, Object> browserstackOptions = new HashMap<>();

			if (platformInfo.isTunnelEnabled()) {
				browserstackOptions.put("local", "true");
			}

			switch (browserLocal) {

			case "chrome":

				ChromeOptions chromeOptions = new ChromeOptions();

				if (platformInfo.getOs().contains("OS X")) {
					MutableCapabilities capabilities = setMutableCapabalities(platformInfo, browserLocal);
					driver = new RemoteWebDriver(serverUrl, capabilities);

				} else {

					chromeOptions.setCapability("bstack:options", browserstackOptions);
					chromeOptions.setPlatformName(platformInfo.getOs());
					chromeOptions.setBrowserVersion(platformInfo.getBrowserVersion());
					chromeOptions.setAcceptInsecureCerts(true);

					driver = new RemoteWebDriver(serverUrl, chromeOptions);
				}
				break;

			case "firefox":

				FirefoxOptions firefoxOptions = new FirefoxOptions();

				if (platformInfo.getOs().contains("OS X")) {
					MutableCapabilities capabilities = setMutableCapabalities(platformInfo, browserLocal);
					driver = new RemoteWebDriver(serverUrl, capabilities);

				} else {

					firefoxOptions.setCapability("bstack:options", browserstackOptions);
					firefoxOptions.setPlatformName(platformInfo.getOs());
					firefoxOptions.setBrowserVersion(platformInfo.getBrowserVersion());
					firefoxOptions.setAcceptInsecureCerts(true);

					driver = new RemoteWebDriver(serverUrl, firefoxOptions);
				}
				break;

			case "edge":

				EdgeOptions edgeOptions = new EdgeOptions();

				if (platformInfo.getOs().contains("OS X")) {
					MutableCapabilities capabilities = setMutableCapabalities(platformInfo, browserLocal);
					driver = new RemoteWebDriver(serverUrl, capabilities);

				} else {

					edgeOptions.setCapability("bstack:options", browserstackOptions);
					edgeOptions.setPlatformName(platformInfo.getOs());
					edgeOptions.setBrowserVersion(platformInfo.getBrowserVersion());
					edgeOptions.setAcceptInsecureCerts(true);

					driver = new RemoteWebDriver(serverUrl, edgeOptions);
				}
				break;

			case "safari":

				SafariOptions safariOptions = new SafariOptions();

				if (platformInfo.getOs().contains("OS X")) {
					MutableCapabilities capabilities = setMutableCapabalities(platformInfo, browserLocal);
					driver = new RemoteWebDriver(serverUrl, capabilities);

				} else {

					safariOptions.setCapability("bstack:options", browserstackOptions);
					safariOptions.setPlatformName("OS X");
					safariOptions.setBrowserVersion(platformInfo.getBrowserVersion());
					safariOptions.setAcceptInsecureCerts(true);

					driver = new RemoteWebDriver(serverUrl, safariOptions);
				}
				break;

			}

			driver.manage().window().maximize();

			log.info("Browser launched successfully.");

		} catch (Exception e) {
			log.error("Could not launch application in browserstack." + e.getMessage());
//			throw new Exception("Could not launch application in browserstack."+e.getMessage());

		}

		AutomationSession session = new AutomationSession();
		session.setSessionId(driver.getSessionId());
		session.setRemoteHostAddr(serverUrl);
		session.setCapabilities(driver.getCapabilities());

		return session;

	}

	private AutomationSession launchSauceLabsWeb(CloudPlatform platformInfo, Capabilities caps) {

		URL serverUrl = null;
		RemoteWebDriver driver = null;

		try {
			log.info("setting  capabilities ");

			if (!StringUtils.isBlank(platformInfo.getRegion())) {
				serverUrl = new URL("https://ondemand." + platformInfo.getRegion() + ".saucelabs.com:443/wd/hub");

			} else {
				serverUrl = new URL("https://ondemand.us-west-1.saucelabs.com:443/wd/hub");
			}

			driver = launchBrowserForSauce(platformInfo, caps, serverUrl);

			driver.manage().window().maximize();
			log.info("Browser launched successfully.");

		} catch (AutException e) {

			log.error(e.getMessage());
			throw new WebDriverException(e.getMessage());

		} catch (Exception e) {

			log.error("ERROR launching [{}] on browser stack", platformInfo.getBrowser(), e);
			throw new WebDriverException("Could not launch " + platformInfo.getBrowser() + " browser on Soucelabs.");
		}

		AutomationSession session = new AutomationSession();
		session.setSessionId(driver.getSessionId());
		session.setRemoteHostAddr(serverUrl);
		session.setCapabilities(driver.getCapabilities());

		return session;

	}

	private RemoteWebDriver launchBrowserForSauce(CloudPlatform platformInfo, Capabilities capabilities, URL url) {

		RemoteWebDriver driver = null;

		try {

			String browserName = platformInfo.getOs() + " " + platformInfo.getOsVersion();

			Map<String, Object> sauceOptions = new HashMap<>();
			sauceOptions.put("username", platformInfo.getUserName());
			sauceOptions.put("accessKey", platformInfo.getAccesskey());

			if (platformInfo.isTunnelEnabled()) {
				sauceOptions.put("tunnelIdentifier", "tenjin");
			}

			switch (platformInfo.getBrowser().toUpperCase()) {

			case "CHROME":
				ChromeOptions chOptions = new ChromeOptions();

				chOptions.setPlatformName(browserName);
				chOptions.setBrowserVersion(platformInfo.getBrowserVersion());

				chOptions.setCapability("sauce:options", sauceOptions);

				if (capabilities != null)
					chOptions.merge(capabilities);

				driver = new RemoteWebDriver(url, chOptions);

				break;
			case "GOOGLE CHROME":
				ChromeOptions gchOptions = new ChromeOptions();

				gchOptions.setPlatformName(browserName);
				gchOptions.setBrowserVersion(platformInfo.getBrowserVersion());

				gchOptions.setCapability("sauce:options", sauceOptions);

				if (capabilities != null)
					gchOptions.merge(capabilities);

				driver = new RemoteWebDriver(url, gchOptions);
				break;
			case "FIREFOX":
				FirefoxOptions ffOptions = new FirefoxOptions();

				ffOptions.setPlatformName(browserName);
				ffOptions.setBrowserVersion(platformInfo.getBrowserVersion());

				ffOptions.setCapability("sauce:options", sauceOptions);

				if (capabilities != null)
					ffOptions.merge(capabilities);

				driver = new RemoteWebDriver(url, ffOptions);
				break;
			case "MICROSOFT EDGE":
				EdgeOptions mseOptions = new EdgeOptions();

				mseOptions.setPlatformName(browserName);
				mseOptions.setBrowserVersion(platformInfo.getBrowserVersion());

				mseOptions.setCapability("sauce:options", sauceOptions);

				if (capabilities != null)
					mseOptions.merge(capabilities);

				driver = new RemoteWebDriver(url, mseOptions);
				break;
			case "MICROSOFT INTERNET EXPLORER":
				InternetExplorerOptions ieOptions = new InternetExplorerOptions();

				ieOptions.setPlatformName(browserName);
				ieOptions.setBrowserVersion(platformInfo.getBrowserVersion());

				ieOptions.setCapability("sauce:options", sauceOptions);

				if (capabilities != null)
					ieOptions.merge(capabilities);

				driver = new RemoteWebDriver(url, ieOptions);
				break;
			case "SAFARI":
				SafariOptions sfrOptions = new SafariOptions();

				sfrOptions.setPlatformName(browserName);
				sfrOptions.setBrowserVersion(platformInfo.getBrowserVersion());

				sfrOptions.setCapability("sauce:options", sauceOptions);

				if (capabilities != null)
					sfrOptions.merge(capabilities);

				driver = new RemoteWebDriver(url, sfrOptions);
				break;

			default:
				ChromeOptions dfOptions = new ChromeOptions();

				dfOptions.setPlatformName(browserName);
				dfOptions.setBrowserVersion(platformInfo.getBrowserVersion());

				dfOptions.setCapability("sauce:options", sauceOptions);

				if (capabilities != null)
					dfOptions.merge(capabilities);

				driver = new RemoteWebDriver(url, dfOptions);
				break;
			}
		} catch (Exception e) {
			log.error("ERROR launching [{}] on browser stack", platformInfo.getBrowser(), e);
			throw new WebDriverException("Could not launch " + platformInfo.getBrowser() + " browser on Soucelabs.");
		}

		return driver;

	}

	public MutableCapabilities setMutableCapabalities(CloudPlatform platformInfo, String browser) {

		HashMap<String, Object> browserstackOptions = new HashMap<String, Object>();

		MutableCapabilities capabilities = new MutableCapabilities();

		capabilities.setCapability("browserName", browser.toString().toLowerCase());
		browserstackOptions.put("os", "OS X");
		browserstackOptions.put("osVersion", platformInfo.getOsVersion());
		browserstackOptions.put("browserVersion", platformInfo.getBrowserVersion().trim());
		capabilities.setCapability("bstack:options", browserstackOptions);
		capabilities.setCapability("acceptInsecureCerts", true);

		return capabilities;
	}

}
