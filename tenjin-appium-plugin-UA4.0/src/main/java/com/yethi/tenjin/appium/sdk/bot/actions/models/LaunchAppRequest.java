/**
 * 
 */
package com.yethi.tenjin.appium.sdk.bot.actions.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.yethi.tenjin.ApplicationUnderTest;
import com.yethi.tenjin.Device;

import lombok.Data;

/**
 * @author yethi
 *
 */

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LaunchAppRequest {

	private ApplicationUnderTest application;
	
	private Device device;

}
