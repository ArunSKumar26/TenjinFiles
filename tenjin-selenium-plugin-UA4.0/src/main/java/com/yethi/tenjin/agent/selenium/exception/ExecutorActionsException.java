package com.yethi.tenjin.agent.selenium.exception;

public class ExecutorActionsException extends RuntimeException{


	private static final long serialVersionUID = 1L;

	public ExecutorActionsException(){
		super();
	}
	
	public ExecutorActionsException(String message){
		super(message);
	}
	
	public ExecutorActionsException(String message,Throwable cause){
		super(message,cause);
	}	
	
}
