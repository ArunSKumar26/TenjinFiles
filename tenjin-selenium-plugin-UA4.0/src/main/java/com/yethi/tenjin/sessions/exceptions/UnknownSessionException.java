package com.yethi.tenjin.sessions.exceptions;

public class UnknownSessionException extends RuntimeException {
	private static final long serialVersionUID = 2297194499849661921L;

	public UnknownSessionException(String message) {
		super(message);
	}
	
	public UnknownSessionException(String message, Throwable cause) {
		super(message, cause);
	}
}
