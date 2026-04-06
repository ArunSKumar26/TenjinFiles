package com.yethi.tenjin.sessions;

import java.util.Map;

import org.openqa.selenium.chrome.ChromeOptions;

import lombok.Data;

@Data
public class CreateSessionRequest {
	private Map<String, Object> capabilities;
	
	public static CreateSessionRequest create() {
		Map<String, Object> capabilities = new ChromeOptions().asMap();
		CreateSessionRequest request =new CreateSessionRequest();
		request.setCapabilities(capabilities);
		return request;
	}
}
