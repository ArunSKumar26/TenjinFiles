package com.yethi.tenjin;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.URL;
import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.Command;
import org.openqa.selenium.remote.CommandExecutor;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.HttpCommandExecutor;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.remote.Response;
import org.openqa.selenium.remote.SessionId;
import org.openqa.selenium.remote.codec.w3c.W3CHttpCommandCodec;
import org.openqa.selenium.remote.codec.w3c.W3CHttpResponseCodec;

import com.yethi.tenjin.sessions.AutomationSession;
import com.yethi.tenjin.sessions.CreateSessionRequest;
import com.yethi.tenjin.sessions.WebSessionService;

import io.github.bonigarcia.wdm.WebDriverManager;

public class WebSessionServiceTest {
	
	@Test
	void testCreateSession() {
		
		WebDriverManager.chromedriver().setup();
		
		WebSessionService service = new WebSessionService();
		
		CreateSessionRequest request = new CreateSessionRequest();
		request.setCapabilities(new ChromeOptions().asMap());
		
		AutomationSession session = service.createSession(request);
		assertNotNull(session);
		
		System.out.println("Session ID: " + session.getSessionId());
		System.out.println("Remote Addr: " + session.getRemoteHostAddr());
		
		RemoteWebDriver driver = createDriverFromSession(session.getSessionId(), session.getRemoteHostAddr());
		driver.get("http://demo.borland.com/gmopost");
		
		driver.findElement(By.name("bSubmit")).click();
		
		driver.quit();
	
	}
	
	public static RemoteWebDriver createDriverFromSession(final SessionId sessionId, URL command_executor){
	    CommandExecutor executor = new HttpCommandExecutor(command_executor) {

	    @Override
	    public Response execute(Command command) throws IOException {
	        Response response = null;
	        if (command.getName() == "newSession") {
	            response = new Response();
	            response.setSessionId(sessionId.toString());
	            response.setStatus(0);
	            response.setValue(Collections.<String, String>emptyMap());

	            try {
	                Field commandCodec = null;
	                commandCodec = this.getClass().getSuperclass().getDeclaredField("commandCodec");
	                commandCodec.setAccessible(true);
	                commandCodec.set(this, new W3CHttpCommandCodec());

	                Field responseCodec = null;
	                responseCodec = this.getClass().getSuperclass().getDeclaredField("responseCodec");
	                responseCodec.setAccessible(true);
	                responseCodec.set(this, new W3CHttpResponseCodec());
	            } catch (NoSuchFieldException e) {
	                e.printStackTrace();
	            } catch (IllegalAccessException e) {
	                e.printStackTrace();
	            }

	        } else {
	            response = super.execute(command);
	        }
	        return response;
	    }
	    };

	    return new RemoteWebDriver(executor, new DesiredCapabilities());
	}
	
}
