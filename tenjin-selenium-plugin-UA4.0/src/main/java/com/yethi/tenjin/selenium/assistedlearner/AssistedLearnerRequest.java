package com.yethi.tenjin.selenium.assistedlearner;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AssistedLearnerRequest {
	private String type;
	private String command;
	private String location;
	private boolean embedded;
	private String pagePath;
	private String screenName;
	private String xpath;
	private List<String> elementsXpathList;
	private int windowId;
}
