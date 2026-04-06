package com.yethi.tenjin.appium.sdk.adapter.model;

import java.util.List;

import com.yethi.tenjin.appium.sdk.adapter.accessor.MobileElementAccessor;

import lombok.Data;

/**
 * This class provides Java Bean for native element properties with respect to automation.
*/

@Data
public class ElementType {
	
	private String type;
	
	private boolean isMRBElement;
	
	private List<Classification> classifiers;
	
	private MobileElementAccessor accessor;

}
