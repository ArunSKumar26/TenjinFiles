/**
 * 
 */
package com.yethi.tenjin.selenium.element.recorder.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

/**
 * @author Virupaksha.VT
 *
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class RecordedElement {

	private String cssSelector;
	private String id;
	private String name;
	private String xpath;
	private String absoluteXpath;
	private String minXpath;
	private String tag;
	private String elementClass;
	private String label;
	private String password;
	private RecorderScreen screen;

}
