/**
 * 
 */
package com.yethi.tenjin.appium.sdk.bot.action.executor;

import com.yethi.tenjin.AgentHost;
import com.yethi.tenjin.appium.sdk.bot.actions.models.TestBotActions;
import com.yethi.tenjin.appium.sdk.bot.actions.models.TestBotActionsOutPut;

/**
 * @author yethi
 *
 */

public interface TestBotActionsExecutor {

	public TestBotActionsOutPut execute(TestBotActions testBot, String taskType, AgentHost host);
	
	//public TestBotActionsOutPut execute(TestBotActions testBot, String taskType, AgentHost host,String aesKey);

}
