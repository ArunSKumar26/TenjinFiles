package com.yethi.tenjin.sessions;

import java.util.UUID;

import org.openqa.selenium.Capabilities;
import org.openqa.selenium.MutableCapabilities;

import com.yethi.tenjin.sessions.exceptions.UnknownSessionException;

import lombok.Data;

@Data
public class SessionCache {
	private static SessionCache cachedSession = null;
	
	private AutomationSession automationSession;
	
	public static SessionCache getSession(Capabilities capabilities) {
		if(cachedSession == null) {
			throw new UnknownSessionException("The requested session was not found in cache.");
		}
		
	
		if(cachedSession.getAutomationSession().getCapabilities().getCapability("guid").equals(capabilities.getCapability("guid"))) {
			return cachedSession;
		}else {
			throw new UnknownSessionException("The requested session was not found in cache.");
		}
	}
	
	public static SessionCache createSession(Capabilities capabilities) {
		cachedSession = new SessionCache();
		AutomationSession automationSession = new WebSessionService().createSession(capabilities);
		MutableCapabilities caps = new MutableCapabilities();
		caps.setCapability("guid", UUID.randomUUID().toString());
		automationSession.setCapabilities(automationSession.getCapabilities().merge(caps));
		cachedSession.setAutomationSession(automationSession);
		return cachedSession;
	}
	
	public static SessionCache createSession(CreateSessionRequest request) {
		cachedSession = new SessionCache();
		AutomationSession automationSession = new WebSessionService().createSession(request);
		MutableCapabilities capabilities = new MutableCapabilities();
		capabilities.setCapability("guid", UUID.randomUUID().toString());
		automationSession.setCapabilities(automationSession.getCapabilities().merge(capabilities));
		cachedSession.setAutomationSession(automationSession);
		return cachedSession;
	}
}
