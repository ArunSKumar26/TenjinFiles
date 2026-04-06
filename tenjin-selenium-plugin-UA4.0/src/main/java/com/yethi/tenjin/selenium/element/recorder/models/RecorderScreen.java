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
public class RecorderScreen {

	private String logicalName;
	private boolean embedded;
	private String path;
	private boolean isRoot;
	private String uri;
	private String type;
	private String identifier;
	private String title;
	private String domain;
	private String visisble;

}
