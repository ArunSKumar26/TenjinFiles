package com.yethi.tenjin.appium.sdk.adapter.model;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.yethi.tenjin.AppCredentials;
import com.yethi.tenjin.ApplicationUnderTest;
import com.yethi.tenjin.Device;
import com.yethi.tenjin.Function;
import com.yethi.tenjin.executor.ExecutorAction;

import lombok.Data;

/**
 * This class provides Java Bean for learning request
*/

/**
 * 
 * @author yethi
 *
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AutoLearnRequest {

	private ApplicationUnderTest application;
	
	private Device device;
	
	private Function function;
	
	private AppCredentials credentials;
	
	private Map<String, List<ExecutorAction>> assistedLearningData;

}
