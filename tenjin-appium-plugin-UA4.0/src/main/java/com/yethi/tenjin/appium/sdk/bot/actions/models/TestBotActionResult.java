/**
 * 
 */
package com.yethi.tenjin.appium.sdk.bot.actions.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author yethi
 *
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TestBotActionResult {

	private long testBotId;
	
	private TestBotActionOutPut actionOutPut;

}
