package com.yethi.tenjin.tasks.exception;


/**
 * @author Virupaksha.VT
 *
 */
public class InternalServerException extends RuntimeException{

	
	private static final long serialVersionUID = 5559125044066359540L;
	
	public InternalServerException(String msg) {
		super(msg);
	}

}
