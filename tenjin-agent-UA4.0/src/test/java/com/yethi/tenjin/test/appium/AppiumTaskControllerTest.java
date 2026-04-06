package com.yethi.tenjin.test.appium;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.RequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import com.yethi.tenjin.tasks.controller.AppiumTaskController;
import com.yethi.tenjin.tasks.service.AppiumAutomationService;

@ExtendWith(SpringExtension.class)
@WebMvcTest(value = AppiumTaskController.class)
@WithMockUser
class AppiumTaskControllerTest {

	@Autowired
	private MockMvc mockMvc;


	String body = "{\r\n" + "   \"taskID\":0,\r\n" + "   \"type\":\"devices\",\r\n"
			+ "   \"plugin\":\"com.yethi.tenjin.appium.TenjinAppiumPlugin\",\r\n" + "   \"data\":\"\"\r\n" + "}";

	@Test
	void getDevices() throws Exception {

		RequestBuilder requestBuilder = MockMvcRequestBuilders.get("/api/devices").accept(MediaType.APPLICATION_JSON);

		MvcResult result = mockMvc.perform(requestBuilder).andReturn();

		System.out.println(result.getResponse());

	}

}
