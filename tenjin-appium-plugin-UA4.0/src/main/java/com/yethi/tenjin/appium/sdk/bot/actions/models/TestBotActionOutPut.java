/**
 * 
 */
package com.yethi.tenjin.appium.sdk.bot.actions.models;

import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.executor.ExecutorAction;

import lombok.NoArgsConstructor;

/**
 * @author yethi
 *
 */


@NoArgsConstructor
public class TestBotActionOutPut {

	private String guiId;
	
	private ExecutorAction action;
	
	private String output;
	
	private ActionResult result;
	
	private String remarks;
	
	private String screenshot;

	public TestBotActionOutPut(String guiId, ExecutorAction action, String output, ActionResult result,
			String remarks) {
		super();
		this.guiId = guiId;
		this.action = action;
		this.output = output;
		this.result = result;
		this.remarks = remarks;
	}
	
	public TestBotActionOutPut(String guiId, ExecutorAction action, String output, ActionResult result, String remarks,
			String screenshot) {
		super();
		this.guiId = guiId;
		this.action = action;
		this.output = output;
		this.result = result;
		this.remarks = remarks;
		this.screenshot = screenshot;
	}

	public String getGuiId() {
		return guiId;
	}

	public void setGuiId(String guiId) {
		this.guiId = guiId;
	}

	public ExecutorAction getAction() {
		return action;
	}

	public void setAction(ExecutorAction action) {
		this.action = action;
	}

	public String getOutput() {
		return output;
	}

	public void setOutput(String output) {
		this.output = output;
	}

	public ActionResult getResult() {
		return result;
	}

	public void setResult(ActionResult result) {
		this.result = result;
	}

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}

	public String getScreenshot() {
		return screenshot;
	}

	public void setScreenshot(String screenshot) {
		this.screenshot = screenshot;
	}
	
	
}
