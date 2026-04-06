package com.yethi.tenjin.appium.sdk.adapter.provider;

import java.util.List;

import com.yethi.tenjin.appium.sdk.adapter.learner.MobileElementObject;
import com.yethi.tenjin.appium.sdk.adapter.model.ElementType;

/**
This interface is defined to distinguish and set the element type like exa. element as Textbox, Radio, Checkbox, Button etc..
*/

public interface ClassificationProvider {
	
	public String classify(MobileElementObject mobileElObject, List<ElementType> elementTypes);
}
