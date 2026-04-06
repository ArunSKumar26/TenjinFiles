package com.yethi.tenjin.agent.learner;

import java.util.List;

import com.yethi.tenjin.Attribute;

import lombok.Data;

@Data
public class TestBotScreen {
	private String id;
    private List<TestBotElement> elements;
    private String logicalName;
	private String uri;
	private Boolean isRoot;
    private String path;
    private String title;
    private List<Attribute> attributes;
	private boolean embedded;
	private String identifier;
	private String type;
	private String locator;
	private String locatorValue;
}