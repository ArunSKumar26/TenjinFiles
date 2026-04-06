package com.yethi.tenjin.selenium.adapter.autolearner.legacy;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.yethi.tenjin.AppCredentials;
import com.yethi.tenjin.ApplicationUnderTest;
import com.yethi.tenjin.Function;
import com.yethi.tenjin.executor.ExecutorAction;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LegacyLearnRequest {
	private ApplicationUnderTest application;
	private Function function;
	private Map<String, List<ExecutorAction>> assistedLearningData;
	private AppCredentials credentials;
}
