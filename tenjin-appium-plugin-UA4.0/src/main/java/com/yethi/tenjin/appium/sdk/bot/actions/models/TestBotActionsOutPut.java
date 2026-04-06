/**
 * 
 */
package com.yethi.tenjin.appium.sdk.bot.actions.models;

import java.util.List;

import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.executor.screenshot.Screenshot;

import lombok.Data;

/**
 * @author yethi
 *
 */

@Data
public class TestBotActionsOutPut {

	private long testBotId;
	
	private List<TestBotActionOutPut> actions;
	
	private List<Screenshot> screenShots;
	
	private ActionResult result;
	
	private String remarks;

}
