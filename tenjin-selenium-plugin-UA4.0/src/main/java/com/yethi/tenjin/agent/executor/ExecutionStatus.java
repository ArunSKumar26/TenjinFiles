package com.yethi.tenjin.agent.executor;

import com.yethi.tenjin.executor.ActionResult;

import lombok.Data;



/**
 * Represents the message and status of execution.
 * 
 * @see ActionResult
 *
 */
@Data
public class ExecutionStatus {
	private String message;
	private ActionResult status;
	
}
