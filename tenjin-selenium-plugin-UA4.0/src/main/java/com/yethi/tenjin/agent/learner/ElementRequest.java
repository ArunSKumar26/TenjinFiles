package com.yethi.tenjin.agent.learner;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.yethi.tenjin.Attribute;
import com.yethi.tenjin.Locator;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ElementRequest {
	private String label;
	private Locator primaryLocator;
	private LinkedHashSet<Locator> locators;
	private String elementClass;
	private String xpath;
	private boolean password;
	private boolean mandatory;
	private String tag;
	private int sequence;
	private Set<Attribute> attributes;
	private String dropValues;
	private String screenshot;
	private List<String> anchorXpath;

}
