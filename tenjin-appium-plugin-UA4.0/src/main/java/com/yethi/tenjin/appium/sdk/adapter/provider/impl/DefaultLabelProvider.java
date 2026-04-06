package com.yethi.tenjin.appium.sdk.adapter.provider.impl;

import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.remote.RemoteWebElement;

import com.yethi.tenjin.appium.sdk.adapter.learner.MobileElementObject;
import com.yethi.tenjin.appium.sdk.adapter.provider.LabelProvider;

/**
 * This class is to provide the possible default label for the element.
 * */

public class DefaultLabelProvider implements LabelProvider {

//	Modified by Vishnu starts
	@Override
	public String getLabel(RemoteWebDriver driver,RemoteWebElement element, MobileElementObject eleObject) {
		
		if (eleObject.getLabel() != null)
			return eleObject.getLabel();
		
		if(eleObject.getName()!=null)
			return eleObject.getName();

		return eleObject.getType();
	}

	@Override
	public boolean isMandatory(RemoteWebDriver driver, RemoteWebElement element, MobileElementObject eleObject) {
		// TODO Auto-generated method stub
		return false;
	}
//	Modified by Vishnu ends

}
