/**
 * 
 */
package com.yethi.tenjin.appium.sdk.bot.actions.models;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.yethi.tenjin.ApplicationUnderTest;
import com.yethi.tenjin.Device;
import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.executor.TestStep;

import lombok.Data;

/**
 * @author yethi
 *
 */

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TestBotActions {
	
	private long testBotId;
	
	private ApplicationUnderTest application;
	
	private Device device;
	
	private List<ExecutorAction> actions;
	
	private TestStep testStep;
	
	private String periodId;

}
