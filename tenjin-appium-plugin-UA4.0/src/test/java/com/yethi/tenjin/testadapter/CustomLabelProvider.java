package com.yethi.tenjin.testadapter;

import org.openqa.selenium.By;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.remote.RemoteWebElement;

import com.yethi.tenjin.appium.sdk.adapter.learner.MobileElementObject;
import com.yethi.tenjin.appium.sdk.adapter.provider.impl.DefaultLabelProvider;

/**
 * @author Virupaksha.VT
 *
 */
public class CustomLabelProvider extends DefaultLabelProvider{
	
	@Override
	public String getLabel(RemoteWebDriver driver, RemoteWebElement element, MobileElementObject eleObject) {
		
		try {
			String label =  driver.findElement(By.xpath(".//*[@resource-id='" + eleObject.getId() + "Label']"))
					.getText();
			
			return label;
			
		} catch (Exception e) {}
		
		return super.getLabel(driver, element, eleObject);
	}

}
