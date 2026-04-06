package com.yethi.tenjin.agent.learner;

import java.util.List;

import com.yethi.tenjin.Attribute;

import lombok.Data;

@Data
public class TestBotElement {
	private String elementId;
	private boolean password;
	private String xpath;
	private String label;
	private String locator;
	private String locatorValue;
	private String tag;
	private String text;
	private String dropValues;
	private String elementClass;
	private List<Attribute> attributes;
	private int sequence;
}
