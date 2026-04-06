package com.yethi.tenjin.tasks.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.yethi.tenjin.sdk.exceptions.BridgeException;

/**
 * @author Virupaksha.VT
 *
 */
@ControllerAdvice
public class ExceptionController {

	@ExceptionHandler(value = BadRequestException.class)
	public ResponseEntity<Object> exception(BadRequestException e) {
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
	}

	@ExceptionHandler(value = InternalServerException.class)
	public ResponseEntity<Object> exception(InternalServerException e) {
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
	}

	@ExceptionHandler(value = RequestNotFoundException.class)
	public ResponseEntity<Object> exception(RequestNotFoundException e) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
	}

	@ExceptionHandler(value = WrapperException.class)
	public ResponseEntity<Object> exception(WrapperException e) {
		return ResponseEntity.status(HttpStatus.EXPECTATION_FAILED).body(e.getMessage());
	}

	@ExceptionHandler(value = SessionNotFoundException.class)
	public ResponseEntity<Object> exception(SessionNotFoundException e) {
		return ResponseEntity.status(HttpStatus.NO_CONTENT).body(e.getMessage());
	}

	@ExceptionHandler(value = PluginException.class)
	public ResponseEntity<Object> exception(PluginException e) {
		return ResponseEntity.status(HttpStatus.FAILED_DEPENDENCY).body(e.getMessage());
	}

	@ExceptionHandler(value = BridgeException.class)
	public ResponseEntity<Object> exception(BridgeException e) {
		return ResponseEntity.status(HttpStatus.FAILED_DEPENDENCY).body(e.getMessage());
	}

}
