package com.yethi.tenjin.sdk.drivers;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.URL;
import java.util.Collections;

import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.remote.Command;
import org.openqa.selenium.remote.Dialect;
import org.openqa.selenium.remote.HttpCommandExecutor;
import org.openqa.selenium.remote.Response;
import org.openqa.selenium.remote.codec.w3c.W3CHttpCommandCodec;
import org.openqa.selenium.remote.codec.w3c.W3CHttpResponseCodec;
import org.openqa.selenium.remote.http.ClientConfig;

import com.yethi.tenjin.sessions.SessionCache;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CustomHttpCommandExecutor extends HttpCommandExecutor{
	
	private String sessionId;
	
	static final String FIELD_COMMAND_CODEC = "commandCodec";
	
	static final String FIELD_RESPONSE_CODEC = "responseCodec";	
	public CustomHttpCommandExecutor(ClientConfig config) {
		super(config);
	}
	
	public CustomHttpCommandExecutor(SessionCache sessionCache) {
		super(sessionCache.getAutomationSession().getRemoteHostAddr());
		this.sessionId = sessionCache.getAutomationSession().getSessionId().toString();
		setPrivateFieldValue(this, FIELD_COMMAND_CODEC, Dialect.W3C.getCommandCodec());
		setPrivateFieldValue(this, FIELD_RESPONSE_CODEC, Dialect.W3C.getResponseCodec());
	}
	
	public CustomHttpCommandExecutor(String sessionId, URL remoteHostAddress) {
		super(remoteHostAddress);
		this.sessionId = sessionId;
		setPrivateFieldValue(this, FIELD_COMMAND_CODEC, Dialect.W3C.getCommandCodec());
		setPrivateFieldValue(this, FIELD_RESPONSE_CODEC, Dialect.W3C.getResponseCodec());
	}

	@Override
	public Response execute(Command command) throws IOException {
		log.debug("Executing command --> {}", command.getName());
		Response response= null;
		
		if (command.getName().equalsIgnoreCase("newSession")) {
            response = new Response();
            response.setSessionId(sessionId);
            response.setStatus(0);
            response.setValue(Collections.<String, String>emptyMap());

            try {
                Field commandCodec = null;
                commandCodec = this.getClass().getSuperclass().getDeclaredField(FIELD_COMMAND_CODEC);
                commandCodec.setAccessible(true);
                commandCodec.set(this, new W3CHttpCommandCodec());

                Field responseCodec = null;
                responseCodec = this.getClass().getSuperclass().getDeclaredField(FIELD_RESPONSE_CODEC);
                responseCodec.setAccessible(true);
                responseCodec.set(this, new W3CHttpResponseCodec());
            } catch (NoSuchFieldException e) {
               log.info(e.getMessage());
            } catch (IllegalAccessException e) {
            	 log.info(e.getMessage());
            }

        }else {
        	response = super.execute(command);
        }
		return response;		
	}
	
	static void setPrivateFieldValue(final Object object, final String fieldName, final Object value) {
        try {
            Field field = getPrivateField(object.getClass(), fieldName);
            field.setAccessible(true);
            field.set(object, value);
        } catch (IllegalAccessException e) {
            throw new WebDriverException(e);
        }
    }
	
	private static Field getPrivateField(final Class<?> clazz, final String fieldName) {
        Class<?> superclass = clazz.getSuperclass();
        Throwable recentException = null;
        while (superclass != Object.class) {
            try {
                return superclass.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                recentException = e;
            }
            superclass = superclass.getSuperclass();
        }
        throw new WebDriverException(recentException);
    }
}
