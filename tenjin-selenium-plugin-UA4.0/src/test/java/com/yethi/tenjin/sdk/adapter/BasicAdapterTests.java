package com.yethi.tenjin.sdk.adapter;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.junit.jupiter.api.TestMethodOrder;

import com.yethi.tenjin.sdk.exceptions.BridgeException;
import com.yethi.tenjin.sdk.tests.adapters.burgan.BurganInternetBanking;
import com.yethi.tenjin.sessions.AutomationSession;
import com.yethi.tenjin.sessions.BrowserType;

import io.github.bonigarcia.wdm.WebDriverManager;

@TestMethodOrder(value = OrderAnnotation.class)
@TestInstance(Lifecycle.PER_CLASS)
class BasicAdapterTests {

	private static final String FLEXCUBE_URL = "https://ibswebtest.burgan.com/ib-retail-web/tenant/index";
	BurganInternetBanking application = new BurganInternetBanking();

	@BeforeAll
	void setup() {
		WebDriverManager.chromedriver().setup();
	}

	@Test
	@Order(1)
	void testLaunchWithoutBrowser() {
		BridgeException exception = Assertions.assertThrows(BridgeException.class, () -> {
			application.launch(FLEXCUBE_URL, null);
		});

		Assertions.assertEquals(ErrorMessages.NO_BROWSER_SPECIFIED, exception.getMessage());
	}

	@Test
	@Order(2)
	void testLaunchWithoutURL() {
		BridgeException exception = Assertions.assertThrows(BridgeException.class, () -> {
			application.launch(null, BrowserType.CHROME);
		});

		Assertions.assertEquals(ErrorMessages.NO_URL_SPECIFIED, exception.getMessage());
	}

	@Test
	@Order(3)
	void testLaunchWithEmptyURL() {
		BridgeException exception = Assertions.assertThrows(BridgeException.class, () -> {
			application.launch("", BrowserType.CHROME);
		});

		Assertions.assertEquals(ErrorMessages.NO_URL_SPECIFIED, exception.getMessage());
	}

	@Test
	@Order(4)
	void testLaunchWithBasicCapabilities() {
		AutomationSession session = application.launch(FLEXCUBE_URL, BrowserType.CHROME);
		Assertions.assertNotNull(session);
		Assertions.assertNotNull(session.getSessionId());

		Assertions.assertEquals(BrowserType.CHROME, session.getBrowser());

		application.destroy();
	}

//	@Test
//	@Order(5)
//	void testLogin() {
//		application.login("Burgan_sit1", "Burgan@2021");
//		Assertions.assertTrue(true);
//	}
//
//	@Test
//	@Order(6)
//	void testLogout() {
//		application.logout();
//		Assertions.assertTrue(true);
//	}

	@Test
	@Order(7)
	void testDestroy() {
		application.destroy();

		Assertions.assertTrue(true);
	}
}
