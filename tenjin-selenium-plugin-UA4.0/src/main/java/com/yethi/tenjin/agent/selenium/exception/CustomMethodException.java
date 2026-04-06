package com.yethi.tenjin.agent.selenium.exception;

public class CustomMethodException extends RuntimeException{

	private static final long serialVersionUID = -8395000819825678620L;
	
	public CustomMethodException(String message){
		super(message);
	}
	
	public CustomMethodException(String message,Throwable cause){
		super(message,cause);
	}

}