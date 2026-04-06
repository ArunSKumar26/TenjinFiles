package com.yethi.tenjin.tasks.model;

import java.util.List;

import com.yethi.tenjin.ApplicationUnderTest;
import com.yethi.tenjin.executor.ExecutorAction;

import lombok.Data;

@Data
public class WebCommandRequest {

	private String instanceId;

	private String command;

	private String commandId;

	private String commandData;

	private String sessionId;

	private String browser;

	private ApplicationUnderTest app;

	private String testBotId;

	private String testBotName;

	private List<ExecutorAction> webActions;

	private String functionId;

	private boolean launchBrowser;

}
