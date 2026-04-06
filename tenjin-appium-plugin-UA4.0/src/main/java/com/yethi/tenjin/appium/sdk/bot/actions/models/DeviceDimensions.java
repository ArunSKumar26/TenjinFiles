/**
 * 
 */
package com.yethi.tenjin.appium.sdk.bot.actions.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 
 * @author yethi
 *
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DeviceDimensions {

	private int width;

	private int height;

	private String left;
	
	private String top;
	
	private String deviceScreenSize;

}
