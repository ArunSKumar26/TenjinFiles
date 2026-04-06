package com.yethi.tenjin.appium.sdk.adapter;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.ImmutableCapabilities;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebDriver;

import com.yethi.tenjin.appium.device.model.MobileDevice;
import com.yethi.tenjin.appium.sdk.adapter.exception.DriverException;
import com.yethi.tenjin.appium.sdk.adapter.executor.ExecutorTaskAbstract;
import com.yethi.tenjin.appium.sdk.adapter.learner.LearnerTaskAbstract;
import com.yethi.tenjin.appium.sdk.adapter.model.ElementType;
import com.yethi.tenjin.appium.sdk.adapter.provider.ClassificationProvider;
import com.yethi.tenjin.appium.sdk.adapter.provider.ElementProvider;
import com.yethi.tenjin.appium.sdk.adapter.provider.LabelProvider;
import com.yethi.tenjin.appium.sdk.adapter.provider.LocatorProvider;
import com.yethi.tenjin.appium.sdk.adapter.provider.impl.DefaultClassificationProvider;
import com.yethi.tenjin.appium.sdk.adapter.provider.impl.DefaultElementProvider;
import com.yethi.tenjin.appium.sdk.adapter.provider.impl.DefaultLabelProvider;
import com.yethi.tenjin.appium.sdk.adapter.provider.impl.DefaultLocatorProvider;
import com.yethi.tenjin.appium.sdk.adapter.session.MobileSessionService;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.InteractsWithApps;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

/**
 * @author yethi
 *
 */
@Slf4j
public abstract class AppiumApplication implements Application {

	protected RemoteWebDriver driver;

	protected Capabilities capabilities;

	@Getter
	protected MobileDevice mobileDevice;

	@Getter
	@Setter
	private List<ElementType> elementTypes;

	@Getter
	@Setter
	private String task;

	@Getter
	protected LearnerTaskAbstract learnerTaskAbstract;

	@Getter
	protected ExecutorTaskAbstract executorTaskAbstract;

	@Override
	public RemoteWebDriver getDriver() {

		return this.driver;

	}

	/**
	 * 
	 */
	public void init() {

		this.capabilities = new ImmutableCapabilities();

	}

	@Override
	public void launch(MobileDevice device) throws DriverException {

		MobileSessionService sessionService = new MobileSessionService();

		sessionService.createSession(device, this.capabilities);

		this.driver = device.getDriver();

		this.mobileDevice = device;

	}

	@Override
	public void launch(MobileDevice device, Capabilities capabilities) throws DriverException {

		MobileSessionService sessionService = new MobileSessionService();

		sessionService.createSession(device, capabilities);

		this.driver = device.getDriver();

		this.mobileDevice = device;

	}

	@Override
	public void destroy() {

		log.info("Closing application...........");

		try {

			if (driver instanceof AndroidDriver) {

				if (!StringUtils.isBlank(mobileDevice.getPackageName())) {
					((InteractsWithApps) ((AppiumDriver) driver)).terminateApp(mobileDevice.getPackageName());
				} else {
					String appPackage = driver.getCapabilities().getCapability("appPackage").toString();
					((InteractsWithApps) ((AppiumDriver) driver)).terminateApp(appPackage);
				}

			} else if (driver instanceof IOSDriver) {

				((InteractsWithApps) ((AppiumDriver) driver)).terminateApp(mobileDevice.getBundleId());

			}

		} catch (Exception e1) {

			log.error("Error while terminating the AUT application. -->{}", e1.getMessage());

		} finally {

			try {

				driver.quit();

			} catch (Exception e) {

				log.error("Error while destroying driver -->{}", e.getMessage());

			}
		}
	}

	@Override
	public ClassificationProvider getClassicationProvider() {

		return new DefaultClassificationProvider();

	}

	@Override
	public LabelProvider getLabelProvider() {

		return new DefaultLabelProvider();

	}

	@Override
	public LocatorProvider getLocatorProvider() {

		return new DefaultLocatorProvider();

	}

	@Override
	public ElementProvider getElementProvider() {

		return new DefaultElementProvider();

	}

	@Override
	public boolean validateElement(WebElement element) {

		return false;

	}

}
