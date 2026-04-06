/**
 * 
 */
package com.yethi.tenjin.selenium.element.recorder.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.yethi.tenjin.Action;
import com.yethi.tenjin.Location;

import lombok.Data;

/**
 * @author Virupaksha.VT
 *
 */

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ElementRecorderRequest {

	private Long botId;
	private Action action;
	private String data;
	private Location screen;

}
