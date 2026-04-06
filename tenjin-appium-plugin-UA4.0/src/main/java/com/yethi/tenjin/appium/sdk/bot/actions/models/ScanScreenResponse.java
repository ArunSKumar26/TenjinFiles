/**
 * 
 */
package com.yethi.tenjin.appium.sdk.bot.actions.models;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 
 * @author yethi
 *
 */
@Data
@AllArgsConstructor
public class ScanScreenResponse {

	private String pageSource;

	private String screenshot;

	private String currentActivity;
	
	private boolean isWebView;

}
