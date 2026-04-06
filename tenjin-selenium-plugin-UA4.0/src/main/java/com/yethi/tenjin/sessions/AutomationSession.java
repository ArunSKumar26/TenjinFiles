package com.yethi.tenjin.sessions;

import java.net.URL;

import org.openqa.selenium.Capabilities;
import org.openqa.selenium.remote.Dialect;
import org.openqa.selenium.remote.SessionId;

import lombok.Data;

@Data
public class AutomationSession {
	private SessionId sessionId;
	private URL remoteHostAddr;
	private Capabilities capabilities;
	private Dialect dialect;
	private BrowserType browser;
	private boolean isLoggedIn;
}
