package com.yethi.tenjin.tasks.exception;


/**
 * @author Virupaksha.VT
 *
 */
public class BadRequestException extends IllegalArgumentException{

	private static final long serialVersionUID = 1L;
	
		public BadRequestException(String msg) {
			super(msg);
		}
}
