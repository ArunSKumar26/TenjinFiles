package com.yethi.tenjin;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;


public class CommonUtils {
	
	private static final Logger logger = LoggerFactory.getLogger(CommonUtils.class);
	
	private CommonUtils() {
		
	}
	
	public static String generateUUID() {
		return UUID.randomUUID().toString();
	}
	
	

	
	public static String getRequestHeaderValueAsString(String headerName) {
		String authHeader = null;
		Boolean authFlag = false;
		try {
			ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) RequestContextHolder
					.currentRequestAttributes();
			authHeader = servletRequestAttributes.getRequest().getHeader(headerName);

			return authHeader;
		} catch (IllegalStateException e) {
			logger.error("Error getting header [{}].", headerName, e);
			authFlag = true;
		}
		catch(Exception e) {
			logger.error("Error getting header [{}].", headerName, e);
			
		}
		/*
		 * if (authFlag) { authHeader = AuthorizationContext.getCurrentAuthorization();
		 * }
		 */
		return authHeader;
	}
	
	public static String getAuthorizationHeaderValue() {
		//return getRequestHeaderValueAsString("Authorization");
		return getRequestHeaderValueAsString("X-AUTH-TOKEN");
		
	}
	public static String getAuthorizationToken() {
		return getRequestHeaderValueAsString("Authorization");
	}
	

}
