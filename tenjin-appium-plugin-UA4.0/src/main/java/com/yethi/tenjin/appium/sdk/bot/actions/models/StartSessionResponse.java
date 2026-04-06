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
public class StartSessionResponse {

	private String sessionId;

	private DeviceDimensions deviceDimensions;
}
