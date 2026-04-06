package com.yethi.tenjin.selenium.executor.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import com.yethi.tenjin.ApplicationUnderTest;
import com.yethi.tenjin.executor.ExecutorActionOutput;
import com.yethi.tenjin.executor.ExecutorBlock;
import com.yethi.tenjin.executor.ExecutorBlockOutput;
import com.yethi.tenjin.executor.TestData;
import com.yethi.tenjin.sdk.adapter.Application;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskRequest;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskResponse;
import com.yethi.tenjin.selenium.TenjinSeleniumPlugin;
import com.yethi.tenjin.selenium.executor.ActionExecutor;
import com.yethi.tenjin.selenium.tasks.SeleniumTaskFactory;
import com.yethi.tenjin.selenium.utils.ActionControlStatus;
import com.yethi.tenjin.selenium.utils.Launcher;

import com.yethi.tenjin.utilities.JsonUtils;

public class BotActionsExecutorImplTest {

	// private WebDriver driver;
	@InjectMocks
	private BotActionsExecutorImpl botActionsExecutor;

	@InjectMocks
	private Launcher launcher;

	@Mock
	private ExecutorBlock mockBlock;
	@InjectMocks
	TenjinSeleniumPlugin tenjinplugin;
	@Mock
	private ActionExecutor mockActionExecutor;

	@Disabled
	public void setupdriver() {
	}

	@InjectMocks
	private ApplicationUnderTest aut;

	String jsonrequest = "{\n" + "  \"commandId\": 15610,\n" + "  \"taskId\": 24542,\n"
			+ "  \"type\": \"botexecute\",\n" + "  \"plugin\": \"com.yethi.tenjin.selenium.TenjinSeleniumPlugin\",\n"
			+ "  \"data\": \"{testBotId:187271}\",\n" + "  \"host\": {\n"
			+ "    \"callBackUri\": \"http://192.168.17.178:8080/api/public/24542/execution/response\",\n"
			+ "    \"token\": \"\"\n" + "  }\n" + "}\n" + "";

	String onloineRequest = "{\"taskId\":402,\"type\":\"botexecute\",\"plugin\":\"com.yethi.tenjin.selenium.TenjinSeleniumPlugin\",\"data\":\"{\\\"testBotId\\\":0,\\\"application\\\":{\\\"appId\\\":\\\"56789\\\",\\\"name\\\":\\\"WEB TEST DEV\\\",\\\"createdBy\\\":\\\"22b01a1b-9e2c-46db-8348-0e48e6564c92\\\",\\\"platformId\\\":\\\"web\\\",\\\"url\\\":\\\"https://demotenjinonline.tenjinonline.com/\\\",\\\"webApp\\\":false,\\\"browser\\\":\\\"EDGE\\\"},\\\"blocks\\\":[{\\\"actions\\\":[{\\\"actionId\\\":\\\"45c2681a-068f-4b24-9205-2917fec0e4ca\\\",\\\"action\\\":\\\"click\\\",\\\"sequence\\\":1,\\\"element\\\":{\\\"elementId\\\":\\\"5c74ec1e-134f-49ea-a2b0-a88b4456da9d\\\",\\\"label\\\":\\\"username\\\",\\\"primaryLocator\\\":{\\\"type\\\":\\\"cssSelector\\\",\\\"value\\\":\\\"html body div#root div.MuiGrid-root.jss2.MuiGrid-container div.MuiGrid-root.jss3.MuiGrid-item.MuiGrid-grid-xs-12.MuiGrid-grid-md-7 div.jss4.jss3 div.MuiGrid-root.jss5.MuiGrid-container.MuiGrid-justify-content-xs-center div.MuiGrid-root.MuiGrid-item.MuiGrid-grid-xs-12.MuiGrid-grid-sm-12.MuiGrid-grid-md-6.MuiGrid-grid-lg-6.MuiGrid-grid-xl-4 div.MuiGrid-root.MuiGrid-container div.MuiGrid-root.jss15.MuiGrid-item.MuiGrid-grid-xs-12 form div.MuiGrid-root.MuiGrid-container.MuiGrid-spacing-xs-2 div.MuiGrid-root.MuiGrid-item.MuiGrid-grid-xs-12 div.MuiFormControl-root.MuiTextField-root..jss21.jss27.undefined.MuiFormControl-fullWidth div.MuiInputBase-root.MuiOutlinedInput-root.MuiInputBase-fullWidth.Mui-focused.Mui-focused.MuiInputBase-formControl input.MuiInputBase-input.MuiOutlinedInput-input\\\"},\\\"locators\\\":[{\\\"type\\\":\\\"xpath\\\",\\\"value\\\":\\\"/html/body/div/div/div[1]/div/div[2]/div/div/div[3]/form/div/div[1]/div/div/input\\\"},{\\\"type\\\":\\\"absoluteXpath\\\",\\\"value\\\":\\\"/html/body/div/div/div[1]/div/div[2]/div/div/div[3]/form/div/div[1]/div/div/input\\\"},{\\\"type\\\":\\\"coordinates\\\",\\\"value\\\":\\\"(195,238)\\\"},{\\\"type\\\":\\\"dimension\\\",\\\"value\\\":\\\"(359,49)\\\"}],\\\"elementClass\\\":\\\"TEXTBOX\\\",\\\"xpath\\\":\\\"/html/body/div/div/div[1]/div/div[2]/div/div/div[3]/form/div/div[1]/div/div/input\\\",\\\"password\\\":false,\\\"tag\\\":\\\"INPUT\\\",\\\"sequence\\\":1,\\\"screen\\\":{\\\"screenId\\\":\\\"66d70d2498f76553897d50f4\\\",\\\"logicalName\\\":\\\"Sign in | TenjinOnline\\\",\\\"title\\\":\\\"Sign in | TenjinOnline\\\",\\\"root\\\":true,\\\"identifier\\\":\\\"root\\\",\\\"type\\\":\\\"Document\\\",\\\"locator\\\":{\\\"type\\\":\\\"uri\\\",\\\"value\\\":\\\"https://demotenjinonline.tenjinonline.com/signin\\\"},\\\"path\\\":\\\"\\\",\\\"uri\\\":\\\"https://demotenjinonline.tenjinonline.com/signin\\\",\\\"dimension\\\":\\\"(696,1296)\\\"}},\\\"testStepRunActionId\\\":\\\"41b7fcbc-2f58-4234-be95-a4c7c073b5c9\\\",\\\"executionControl\\\":\\\"STOP_ON_FAIL\\\",\\\"isDisabled\\\":false,\\\"actionTimeout\\\":0,\\\"implicitWait\\\":0,\\\"index\\\":1}]}]}\",\"host\":{\"callBackUri\":\"/api/public/402/execution/response\",\"token\":\"\"},\"aesKey\":\"TGJ9N95wA7dEMZb5IBTBwqqhz9hHrvT/uymhF1mg18VpL+G5rB+Zly5Bk+oEcblDqOwmySRfGKUgrTxhaYjHuOQ3wmM5I8xctQLo8Nf18G8A/dqbWXom+t7zAz7mBvqOSrdDtWNqK71MbhD3f1DIwbjGX/0T8VN3QgZNmO0HCWoK7VlkvQe0eP/Qt2dUvccDU6aoVHu2RjcLe+4niYoEe6eupmhAQ/KIuF785yFCSy9Y9EImooSB/kOs9qCgfWQhor26vw1wEjs64MbEA8WkkamsCWXvWZmDLUFCPEpj+COXMWv34Lbva2Y60EQd0zqVFkGWHwy75wLqI26uVxIWsQ\\u003d\\u003d\"}";
	/*
	 * String data11 = "{\"application\":{\n" +
	 * "    \"id\":1043,\"name\":\"TENJINONLINE WEN 4.2\",\"type\":\"WEB\",\"adapter\":\"flexcube12\",\"browser\":\"MICROSOFT EDGE\",\"url\":\"https://yethi-test.tenjinonline.com/login\",\"pauseTime\":0,\"launchPlatform\":\"LOCAL\"},\"testBotId\":\"187271\",\"blocks\":[{\"actions\": [\n"
	 * + "    {\n" +
	 * "      \"actionId\": \"8123623c-776d-4785-a331-8e4f3c62569b\",\n" +
	 * "      \"action\": \"CLICK\",\n" + "      \"sequence\": 1,\n" +
	 * "      \"element\": {\n" +
	 * "        \"elementId\": \"de0b90c2-63fb-40e2-b302-c34098c68b10\",\n" +
	 * "        \"label\": \"username\",\n" + "        \"primaryLocator\": {\n" +
	 * "          \"type\": \"cssSelector\",\n" +
	 * "          \"value\": \"html body div#root div.MuiGrid-root.jss2.MuiGrid-container div.MuiGrid-root.jss3.MuiGrid-item.MuiGrid-grid-xs-12.MuiGrid-grid-md-7 div.jss4.jss3 div.MuiGrid-root.jss5.MuiGrid-container.MuiGrid-justify-content-xs-center div.MuiGrid-root.MuiGrid-item.MuiGrid-grid-xs-12.MuiGrid-grid-sm-12.MuiGrid-grid-md-6.MuiGrid-grid-lg-6.MuiGrid-grid-xl-4 div.MuiGrid-root.MuiGrid-container div.MuiGrid-root.jss15.MuiGrid-item.MuiGrid-grid-xs-12 form div.MuiGrid-root.MuiGrid-container.MuiGrid-spacing-xs-2 div.MuiGrid-root.MuiGrid-item.MuiGrid-grid-xs-12 div.MuiFormControl-root.MuiTextField-root..jss21.jss27.undefined.MuiFormControl-fullWidth div.MuiInputBase-root.MuiOutlinedInput-root.MuiInputBase-fullWidth.Mui-focused.Mui-focused.MuiInputBase-formControl input.MuiInputBase-input.MuiOutlinedInput-input\"\n"
	 * + "        },\n" + "        \"locators\": [\n" + "          {\n" +
	 * "            \"type\": \"XPATH\",\n" +
	 * "            \"value\": \"/html/body/div/div/div[1]/div/div[2]/div/div/div[3]/form/div/div[1]/div/div/input\"\n"
	 * + "          },\n" + "          {\n" +
	 * "            \"type\": \"coordinates\",\n" +
	 * "            \"value\": \"(202,231)\"\n" + "          },\n" + "          {\n"
	 * + "            \"type\": \"dimension\",\n" +
	 * "            \"value\": \"(373,49)\"\n" + "          }\n" + "        ],\n" +
	 * "        \"elementClass\": \"TEXTBOX\",\n" +
	 * "        \"XPATH\": \"/html/body/div/div/div[1]/div/div[2]/div/div/div[3]/form/div/div[1]/div/div/input\",\n"
	 * + "        \"password\": false,\n" + "        \"tag\": \"INPUT\",\n" +
	 * "        \"sequence\": 1,\n" + "        \"screen\": {\n" +
	 * "          \"screenId\": \"668685bbbb0f863bbd114976\",\n" +
	 * "          \"logicalName\": \"Sign in | TenjinOnline\",\n" +
	 * "          \"title\": \"Sign in | TenjinOnline\",\n" +
	 * "          \"root\": true,\n" + "          \"identifier\": \"root\",\n" +
	 * "          \"type\": \"Document\",\n" + "          \"locator\": {\n" +
	 * "            \"type\": \"uri\",\n" +
	 * "            \"value\": \"https://yethi-test.tenjinonline.com/signin\"\n" +
	 * "          },\n" + "          \"path\": \"\",\n" +
	 * "          \"uri\": \"https://yethi-test.tenjinonline.com/signin\"\n" +
	 * "        }\n" + "      },\n" +
	 * "      \"testStepRunActionId\": \"a7f5c1a1-b457-4148-b37e-29ffa6a226d1\",\n"
	 * + "      \"executionControl\": \"STOP_ON_FAIL\",\n" +
	 * "      \"isDisabled\": false,\n" + "      \"actionTimeout\": 0,\n" +
	 * "      \"implicitWait\": 0\n" + "    },\n" + "    {\n" +
	 * "      \"actionId\": \"e810e954-9267-468d-9b2a-3b00ffd726a4\",\n" +
	 * "      \"action\": \"SETVALUE\",\n" +
	 * "      \"data\": \"GrUsS89ZcYlBDZ6f+xpmbQtcilhbUvJGDFfusoPQHv0=\",\n" +
	 * "      \"sequence\": 2,\n" + "      \"element\": {\n" +
	 * "        \"elementId\": \"de0b90c2-63fb-40e2-b302-c34098c68b10\",\n" +
	 * "        \"label\": \"username\",\n" + "        \"primaryLocator\": {\n" +
	 * "          \"type\": \"cssSelector\",\n" +
	 * "          \"value\": \"html body div#root div.MuiGrid-root.jss2.MuiGrid-container div.MuiGrid-root.jss3.MuiGrid-item.MuiGrid-grid-xs-12.MuiGrid-grid-md-7 div.jss4.jss3 div.MuiGrid-root.jss5.MuiGrid-container.MuiGrid-justify-content-xs-center div.MuiGrid-root.MuiGrid-item.MuiGrid-grid-xs-12.MuiGrid-grid-sm-12.MuiGrid-grid-md-6.MuiGrid-grid-lg-6.MuiGrid-grid-xl-4 div.MuiGrid-root.MuiGrid-container div.MuiGrid-root.jss15.MuiGrid-item.MuiGrid-grid-xs-12 form div.MuiGrid-root.MuiGrid-container.MuiGrid-spacing-xs-2 div.MuiGrid-root.MuiGrid-item.MuiGrid-grid-xs-12 div.MuiFormControl-root.MuiTextField-root..jss21.jss27.undefined.MuiFormControl-fullWidth div.MuiInputBase-root.MuiOutlinedInput-root.MuiInputBase-fullWidth.Mui-focused.Mui-focused.MuiInputBase-formControl input.MuiInputBase-input.MuiOutlinedInput-input\"\n"
	 * + "        },\n" + "        \"locators\": [\n" + "          {\n" +
	 * "            \"type\": \"XPATH\",\n" +
	 * "            \"value\": \"/html/body/div/div/div[1]/div/div[2]/div/div/div[3]/form/div/div[1]/div/div/input\"\n"
	 * + "          },\n" + "          {\n" +
	 * "            \"type\": \"coordinates\",\n" +
	 * "            \"value\": \"(202,231)\"\n" + "          },\n" + "          {\n"
	 * + "            \"type\": \"dimension\",\n" +
	 * "            \"value\": \"(373,49)\"\n" + "          }\n" + "        ],\n" +
	 * "        \"elementClass\": \"TEXTBOX\",\n" +
	 * "        \"XPATH\": \"/html/body/div/div/div[1]/div/div[2]/div/div/div[3]/form/div/div[1]/div/div/input\",\n"
	 * + "        \"password\": false,\n" + "        \"tag\": \"INPUT\",\n" +
	 * "        \"sequence\": 1,\n" + "        \"screen\": {\n" +
	 * "          \"screenId\": \"668685bbbb0f863bbd114976\",\n" +
	 * "          \"logicalName\": \"Sign in | TenjinOnline\",\n" +
	 * "          \"title\": \"Sign in | TenjinOnline\",\n" +
	 * "          \"root\": true,\n" + "          \"identifier\": \"root\",\n" +
	 * "          \"type\": \"Document\",\n" + "          \"locator\": {\n" +
	 * "            \"type\": \"uri\",\n" +
	 * "            \"value\": \"https://yethi-test.tenjinonline.com/signin\"\n" +
	 * "          },\n" + "          \"path\": \"\",\n" +
	 * "          \"uri\": \"https://yethi-test.tenjinonline.com/signin\"\n" +
	 * "        }\n" + "      },\n" +
	 * "      \"testStepRunActionId\": \"a5932e48-01dd-48d1-aed0-5b0a43e88ea8\",\n"
	 * + "      \"executionControl\": \"STOP_ON_FAIL\",\n" +
	 * "      \"isDisabled\": false,\n" + "      \"actionTimeout\": 0,\n" +
	 * "      \"implicitWait\": 0\n" + "    },\n" + "    {\n" +
	 * "      \"actionId\": \"67f5c99f-cf2d-42e5-b3ac-dd6bc8e87f9c\",\n" +
	 * "      \"action\": \"CLICK\",\n" + "      \"sequence\": 3,\n" +
	 * "      \"element\": {\n" +
	 * "        \"elementId\": \"be4fc4be-0e7d-45ea-9cbb-5620771338dc\",\n" +
	 * "        \"label\": \"password\",\n" + "        \"primaryLocator\": {\n" +
	 * "          \"type\": \"cssSelector\",\n" +
	 * "          \"value\": \"html body div#root div.MuiGrid-root.jss2.MuiGrid-container div.MuiGrid-root.jss3.MuiGrid-item.MuiGrid-grid-xs-12.MuiGrid-grid-md-7 div.jss4.jss3 div.MuiGrid-root.jss5.MuiGrid-container.MuiGrid-justify-content-xs-center div.MuiGrid-root.MuiGrid-item.MuiGrid-grid-xs-12.MuiGrid-grid-sm-12.MuiGrid-grid-md-6.MuiGrid-grid-lg-6.MuiGrid-grid-xl-4 div.MuiGrid-root.MuiGrid-container div.MuiGrid-root.jss15.MuiGrid-item.MuiGrid-grid-xs-12 form div.MuiGrid-root.MuiGrid-container.MuiGrid-spacing-xs-2 div.MuiGrid-root.MuiGrid-item.MuiGrid-grid-xs-12 div.MuiFormControl-root.MuiTextField-root..jss21.jss33.undefined.MuiFormControl-fullWidth div.MuiInputBase-root.MuiOutlinedInput-root.MuiInputBase-fullWidth.Mui-focused.Mui-focused.MuiInputBase-formControl input.MuiInputBase-input.MuiOutlinedInput-input\"\n"
	 * + "        },\n" + "        \"locators\": [\n" + "          {\n" +
	 * "            \"type\": \"XPATH\",\n" +
	 * "            \"value\": \"/html/body/div/div/div[1]/div/div[2]/div/div/div[3]/form/div/div[2]/div/div/input\"\n"
	 * + "          },\n" + "          {\n" +
	 * "            \"type\": \"coordinates\",\n" +
	 * "            \"value\": \"(202,299)\"\n" + "          },\n" + "          {\n"
	 * + "            \"type\": \"dimension\",\n" +
	 * "            \"value\": \"(373,49)\"\n" + "          }\n" + "        ],\n" +
	 * "        \"elementClass\": \"PASSWORDINPUT\",\n" +
	 * "        \"XPATH\": \"/html/body/div/div/div[1]/div/div[2]/div/div/div[3]/form/div/div[2]/div/div/input\",\n"
	 * + "        \"password\": true,\n" + "        \"tag\": \"INPUT\",\n" +
	 * "        \"sequence\": 3,\n" + "        \"screen\": {\n" +
	 * "          \"screenId\": \"668685bbbb0f863bbd114976\",\n" +
	 * "          \"logicalName\": \"Sign in | TenjinOnline\",\n" +
	 * "          \"title\": \"Sign in | TenjinOnline\",\n" +
	 * "          \"root\": true,\n" + "          \"identifier\": \"root\",\n" +
	 * "          \"type\": \"Document\",\n" + "          \"locator\": {\n" +
	 * "            \"type\": \"uri\",\n" +
	 * "            \"value\": \"https://yethi-test.tenjinonline.com/signin\"\n" +
	 * "          },\n" + "          \"path\": \"\",\n" +
	 * "          \"uri\": \"https://yethi-test.tenjinonline.com/signin\"\n" +
	 * "        }\n" + "      },\n" +
	 * "      \"testStepRunActionId\": \"7e915483-fdb1-49f6-9476-2ca43cc330db\",\n"
	 * + "      \"executionControl\": \"STOP_ON_FAIL\",\n" +
	 * "      \"isDisabled\": false,\n" + "      \"actionTimeout\": 0,\n" +
	 * "      \"implicitWait\": 0\n" + "    },\n" + "    {\n" +
	 * "      \"actionId\": \"2273b62e-7c4f-40c0-ac2f-35a017900c9c\",\n" +
	 * "      \"action\": \"SETVALUE\",\n" +
	 * "      \"data\": \"OlK3Mc2KfxApIZy9OhKgsA==\",\n" +
	 * "      \"sequence\": 4,\n" + "      \"element\": {\n" +
	 * "        \"elementId\": \"be4fc4be-0e7d-45ea-9cbb-5620771338dc\",\n" +
	 * "        \"label\": \"password\",\n" + "        \"primaryLocator\": {\n" +
	 * "          \"type\": \"cssSelector\",\n" +
	 * "          \"value\": \"html body div#root div.MuiGrid-root.jss2.MuiGrid-container div.MuiGrid-root.jss3.MuiGrid-item.MuiGrid-grid-xs-12.MuiGrid-grid-md-7 div.jss4.jss3 div.MuiGrid-root.jss5.MuiGrid-container.MuiGrid-justify-content-xs-center div.MuiGrid-root.MuiGrid-item.MuiGrid-grid-xs-12.MuiGrid-grid-sm-12.MuiGrid-grid-md-6.MuiGrid-grid-lg-6.MuiGrid-grid-xl-4 div.MuiGrid-root.MuiGrid-container div.MuiGrid-root.jss15.MuiGrid-item.MuiGrid-grid-xs-12 form div.MuiGrid-root.MuiGrid-container.MuiGrid-spacing-xs-2 div.MuiGrid-root.MuiGrid-item.MuiGrid-grid-xs-12 div.MuiFormControl-root.MuiTextField-root..jss21.jss33.undefined.MuiFormControl-fullWidth div.MuiInputBase-root.MuiOutlinedInput-root.MuiInputBase-fullWidth.Mui-focused.Mui-focused.MuiInputBase-formControl input.MuiInputBase-input.MuiOutlinedInput-input\"\n"
	 * + "        },\n" + "        \"locators\": [\n" + "          {\n" +
	 * "            \"type\": \"XPATH\",\n" +
	 * "            \"value\": \"/html/body/div/div/div[1]/div/div[2]/div/div/div[3]/form/div/div[2]/div/div/input\"\n"
	 * + "          },\n" + "          {\n" +
	 * "            \"type\": \"coordinates\",\n" +
	 * "            \"value\": \"(202,299)\"\n" + "          },\n" + "          {\n"
	 * + "            \"type\": \"dimension\",\n" +
	 * "            \"value\": \"(373,49)\"\n" + "          }\n" + "        ],\n" +
	 * "        \"elementClass\": \"PASSWORDINPUT\",\n" +
	 * "        \"XPATH\": \"/html/body/div/div/div[1]/div/div[2]/div/div/div[3]/form/div/div[2]/div/div/input\",\n"
	 * + "        \"password\": true,\n" + "        \"tag\": \"INPUT\",\n" +
	 * "        \"sequence\": 3,\n" + "        \"screen\": {\n" +
	 * "          \"screenId\": \"668685bbbb0f863bbd114976\",\n" +
	 * "          \"logicalName\": \"Sign in | TenjinOnline\",\n" +
	 * "          \"title\": \"Sign in | TenjinOnline\",\n" +
	 * "          \"root\": true,\n" + "          \"identifier\": \"root\",\n" +
	 * "          \"type\": \"Document\",\n" + "          \"locator\": {\n" +
	 * "            \"type\": \"uri\",\n" +
	 * "            \"value\": \"https://yethi-test.tenjinonline.com/signin\"\n" +
	 * "          },\n" + "          \"path\": \"\",\n" +
	 * "          \"uri\": \"https://yethi-test.tenjinonline.com/signin\"\n" +
	 * "        }\n" + "      },\n" +
	 * "      \"testStepRunActionId\": \"2642573b-14d2-43d4-9a26-6278e5ed2326\",\n"
	 * + "      \"executionControl\": \"STOP_ON_FAIL\",\n" +
	 * "      \"isDisabled\": false,\n" + "      \"actionTimeout\": 0,\n" +
	 * "      \"implicitWait\": 0\n" + "    },\n" + "    {\n" +
	 * "      \"actionId\": \"368b0176-ce9b-46ab-9d8a-4550d8799ec4\",\n" +
	 * "      \"action\": \"CLICK\",\n" + "      \"sequence\": 5,\n" +
	 * "      \"element\": {\n" +
	 * "        \"elementId\": \"772458ac-2c2b-4c53-88c5-2d38be483867\",\n" +
	 * "        \"label\": \"Sign In\",\n" + "        \"primaryLocator\": {\n" +
	 * "          \"type\": \"cssSelector\",\n" +
	 * "          \"value\": \"html body div#root div.MuiGrid-root.jss2.MuiGrid-container div.MuiGrid-root.jss3.MuiGrid-item.MuiGrid-grid-xs-12.MuiGrid-grid-md-7 div.jss4.jss3 div.MuiGrid-root.jss5.MuiGrid-container.MuiGrid-justify-content-xs-center div.MuiGrid-root.MuiGrid-item.MuiGrid-grid-xs-12.MuiGrid-grid-sm-12.MuiGrid-grid-md-6.MuiGrid-grid-lg-6.MuiGrid-grid-xl-4 div.MuiGrid-root.MuiGrid-container div.MuiGrid-root.jss15.MuiGrid-item.MuiGrid-grid-xs-12 form div.MuiGrid-root.MuiGrid-container.MuiGrid-spacing-xs-2 div.MuiGrid-root.MuiGrid-item.MuiGrid-grid-xs-12 button.MuiButtonBase-root.MuiButton-root.MuiButton-contained.jss35.jss36..MuiButton-containedSizeLarge.MuiButton-sizeLarge.MuiButton-fullWidth span.MuiButton-label\"\n"
	 * + "        },\n" + "        \"locators\": [\n" + "          {\n" +
	 * "            \"type\": \"XPATH\",\n" +
	 * "            \"value\": \"/html/body/div/div/div[1]/div/div[2]/div/div/div[3]/form/div/div[4]/button/span\"\n"
	 * + "          },\n" + "          {\n" +
	 * "            \"type\": \"coordinates\",\n" +
	 * "            \"value\": \"(224,394)\"\n" + "          },\n" + "          {\n"
	 * + "            \"type\": \"dimension\",\n" +
	 * "            \"value\": \"(329,26)\"\n" + "          }\n" + "        ],\n" +
	 * "        \"elementClass\": \"GENERICWEBELEMENT\",\n" +
	 * "        \"XPATH\": \"/html/body/div/div/div[1]/div/div[2]/div/div/div[3]/form/div/div[4]/button/span\",\n"
	 * + "        \"password\": false,\n" + "        \"tag\": \"SPAN\",\n" +
	 * "        \"sequence\": 5,\n" + "        \"screen\": {\n" +
	 * "          \"screenId\": \"668685bbbb0f863bbd114976\",\n" +
	 * "          \"logicalName\": \"Sign in | TenjinOnline\",\n" +
	 * "          \"title\": \"Sign in | TenjinOnline\",\n" +
	 * "          \"root\": true,\n" + "          \"identifier\": \"root\",\n" +
	 * "          \"type\": \"Document\",\n" + "          \"locator\": {\n" +
	 * "            \"type\": \"uri\",\n" +
	 * "            \"value\": \"https://yethi-test.tenjinonline.com/signin\"\n" +
	 * "          },\n" + "          \"path\": \"\",\n" +
	 * "          \"uri\": \"https://yethi-test.tenjinonline.com/signin\"\n" +
	 * "        }\n" + "      },\n" +
	 * "      \"testStepRunActionId\": \"72881c33-6f82-4b24-9204-bdaa40e0dc23\",\n"
	 * + "      \"executionControl\": \"STOP_ON_FAIL\",\n" +
	 * "      \"isDisabled\": false,\n" + "      \"actionTimeout\": 0,\n" +
	 * "      \"implicitWait\": 0\n" + "    },\n" + "    {\n" +
	 * "      \"actionId\": \"af545fac-af15-4a47-8514-ebb18fd90d91\",\n" +
	 * "      \"action\": \"WHILE\",\n" +
	 * "      \"data\": \"GgCNOsJc1GBHvNJSECiADg==\",\n" +
	 * "      \"sequence\": 6,\n" + "      \"element\": {\n" +
	 * "        \"elementId\": \"\",\n" + "        \"password\": false,\n" +
	 * "        \"sequence\": 0\n" + "      },\n" +
	 * "      \"testStepRunActionId\": \"47f27cc9-14db-4297-94a0-ff8fc467dcda\",\n"
	 * + "      \"executionControl\": \"STOP_ON_FAIL\",\n" +
	 * "      \"isDisabled\": false,\n" + "      \"actionTimeout\": 30,\n" +
	 * "      \"implicitWait\": 0,\n" + "      \"conditionType\": \"ITERATION\",\n"
	 * + "      \"assertActual\": \"\",\n" +
	 * "      \"childTestStepRunActions\": [\n" + "        {\n" +
	 * "          \"actionId\": \"89ff9f98-bb3d-4678-aa7d-f3d5519b2f2a\",\n" +
	 * "          \"action\": \"SCREENSHOT\",\n" + "          \"sequence\": 1,\n" +
	 * "          \"testStepRunActionId\": \"b459f01d-1609-406a-b51d-86ae31695085\",\n"
	 * + "          \"executionControl\": \"STOP_ON_FAIL\",\n" +
	 * "          \"isDisabled\": false,\n" + "          \"actionTimeout\": 0,\n" +
	 * "          \"implicitWait\": 0,\n" +
	 * "          \"parentActionId\": \"af545fac-af15-4a47-8514-ebb18fd90d91\",\n" +
	 * "          \"assertActual\": \"\",\n" +
	 * "          \"parentTestStepRunActionId\": \"47f27cc9-14db-4297-94a0-ff8fc467dcda\"\n"
	 * + "        },\n" + "        {\n" +
	 * "          \"actionId\": \"f8825183-23b4-4a14-9a8c-f6de916db666\",\n" +
	 * "          \"action\": \"WAIT\",\n" +
	 * "          \"data\": \"GgCNOsJc1GBHvNJSECiADg==\",\n" +
	 * "          \"sequence\": 2,\n" +
	 * "          \"testStepRunActionId\": \"730dce34-7a64-4f85-814c-331ae03fda5e\",\n"
	 * + "          \"executionControl\": \"STOP_ON_FAIL\",\n" +
	 * "          \"isDisabled\": false,\n" + "          \"actionTimeout\": 0,\n" +
	 * "          \"implicitWait\": 0,\n" +
	 * "          \"parentActionId\": \"af545fac-af15-4a47-8514-ebb18fd90d91\",\n" +
	 * "          \"assertActual\": \"\",\n" +
	 * "          \"parentTestStepRunActionId\": \"47f27cc9-14db-4297-94a0-ff8fc467dcda\"\n"
	 * + "        },\n" + "        {\n" +
	 * "                  \"actionId\": \"1115170f-7fb1-47e4-95e2-616c5e189601\",\n"
	 * + "          \"action\": \"WHILE\",\n" +
	 * "          \"data\": \"GgCNOsJc1GBHvNJSECiADg==\",\n" +
	 * "          \"sequence\": 4,\n" + "          \"element\": {\n" +
	 * "            \"elementId\": \"\",\n" + "            \"password\": false,\n" +
	 * "            \"sequence\": 0\n" + "          },\n" +
	 * "          \"testStepRunActionId\": \"6e75fa88-f18a-45e7-b36f-cd26b93be349\",\n"
	 * + "          \"executionControl\": \"STOP_ON_FAIL\",\n" +
	 * "          \"isDisabled\": false,\n" + "          \"actionTimeout\": 30,\n" +
	 * "          \"implicitWait\": 0,\n" +
	 * "          \"parentActionId\": \"af545fac-af15-4a47-8514-ebb18fd90d91\",\n" +
	 * "          \"conditionType\": \"ITERATION\",\n" +
	 * "          \"assertActual\": \"\",\n" +
	 * "          \"parentTestStepRunActionId\": \"47f27cc9-14db-4297-94a0-ff8fc467dcda\"\n"
	 * + "        }\n" + "      ]\n" + "    }\n" + "  ]}]}";
	 */
	String data1 = "{\n" + "    \"application\": {\n" + "      \"id\": 1043,\n" + "      \"name\": \"IRCTCWEBAPP1\",\n"
			+ "      \"type\": \"WEB\",\n" + "      \"adapter\": \"flexcube12\",\n"
			+ "      \"browser\": \"MICROSOFT EDGE\",\n"
			+ "      \"url\": \"https://www.irctc.co.in/nget/train-search\",\n" + "      \"pauseTime\": 0,\n"
			+ "      \"launchPlatform\": \"LOCAL\"\n" + "    },\n" + "    \"testBotId\": \"187271\",\n"
			+ "    \"blocks\": [\n" + "      {\n" + "        \"actions\": [\n" + "          {\n"
			+ "            \"actionId\": \"ec0af02d-705e-4331-a3e1-fb697e58fcb1\",\n"
			+ "            \"action\": \"WAIT\",\n" + "            \"data\": \"HqkewUfp2VgzekX+wE40qA==\",\n"
			+ "            \"sequence\": 9,\n"
			+ "            \"testStepRunActionId\": \"3dd757c5-3877-4d95-815a-1f2b0d25088e\",\n"
			+ "            \"executionControl\": \"STOP_ON_FAIL\",\n" + "            \"isDisabled\": false,\n"
			+ "            \"actionTimeout\": 0,\n" + "            \"implicitWait\": 0,\n"
			+ "            \"index\": 1,\n" + "            \"assertActual\": \"\"\n" + "          },\n"
			+ "          {\n" + "            \"actionId\": \"bc563f54-a654-4722-b169-43b1474e9a07\",\n"
			+ "            \"action\": \"WHILE\",\n" + "            \"sequence\": 10,\n"
			+ "            \"element\": {\n"
			+ "              \"elementId\": \"c1bd669a-dfe1-462b-b258-9ff4bfea61a9\",\n"
			+ "              \"label\": \"FirstParent\",\n" + "              \"primaryLocator\": {},\n"
			+ "              \"locators\": [\n" + "                {\n" + "                  \"type\": \"XPATH\",\n"
			+ "                  \"value\": \"//div[@class='form-group no-pad col-xs-12 bull-back border-all']\"\n"
			+ "                }\n" + "              ],\n" + "              \"elementClass\": \"GENERICWEBELEMENT\",\n"
			+ "              \"XPATH\": \"FirstParent\",\n" + "              \"password\": false,\n"
			+ "              \"tag\": \"DIV\",\n" + "              \"sequence\": 1,\n" + "              \"screen\": {\n"
			+ "                \"screenId\": \"66d01afac81ac31dfe7b2b12\",\n"
			+ "                \"logicalName\": \"Chapters\",\n"
			+ "                \"title\": \"IRCTC Next Generation eTicketing System\",\n"
			+ "                \"root\": true,\n" + "                \"type\": \"Document\",\n"
			+ "                \"locator\": {\n" + "                  \"type\": \"uri\",\n"
			+ "                  \"value\": \"https://www.irctc.co.in/nget/\"\n" + "                },\n"
			+ "                \"path\": \"\",\n" + "                \"uri\": \"https://www.irctc.co.in/nget/\",\n"
			+ "                \"dimension\": \"(840,1552)\"\n" + "              }\n" + "            },\n"
			+ "            \"testStepRunActionId\": \"db144829-7808-40ce-96a9-fab2819ff9a2\",\n"
			+ "            \"executionControl\": \"STOP_ON_FAIL\",\n" + "            \"isDisabled\": false,\n"
			+ "            \"actionTimeout\": 0,\n" + "            \"implicitWait\": 0,\n"
			+ "            \"conditionType\": \"EVERY_ELEMENT\",\n" + "            \"index\": 1,\n"
			+ "            \"condition\": \"\",\n" + "            \"assertActual\": \"\",\n"
			+ "            \"childTestStepRunActions\": [\n" + "              {\n"
			+ "                \"actionId\": \"f6be560e-3a4f-4543-a9b3-8ae8f73fce5a\",\n"
			+ "                \"action\": \"WAIT\",\n" + "                \"data\": \"qGYl/0csAWShHRGwa8AJkA==\",\n"
			+ "                \"sequence\": 1,\n"
			+ "                \"testStepRunActionId\": \"d5270d77-240b-4bd5-80e0-6375864ec467\",\n"
			+ "                \"executionControl\": \"STOP_ON_FAIL\",\n" + "                \"isDisabled\": false,\n"
			+ "                \"actionTimeout\": 0,\n" + "                \"implicitWait\": 0,\n"
			+ "                \"parentActionId\": \"bc563f54-a654-4722-b169-43b1474e9a07\",\n"
			+ "                \"index\": 1,\n" + "                \"assertActual\": \"\",\n"
			+ "                \"parentTestStepRunActionId\": \"db144829-7808-40ce-96a9-fab2819ff9a2\"\n"
			+ "              },\n" + "              {\n"
			+ "                \"actionId\": \"d23b3c25-4de6-443a-bfce-07698055253e\",\n"
			+ "                \"action\": \"getValue\",\n"
			+ "                \"data\": \"iI5pa/uRfQTNBAJiPyjOkA==\",\n" + "                \"sequence\": 2,\n"
			+ "                \"element\": {\n"
			+ "                  \"elementId\": \"bc189ed9-370a-4fa3-855c-7e2172c4c05d\",\n"
			+ "                  \"label\": \"firstParChild\",\n" + "                  \"primaryLocator\": {},\n"
			+ "                  \"locators\": [\n" + "                    {\n"
			+ "                      \"type\": \"XPATH\",\n"
			+ "                      \"value\": \"//div[@class='dull-back no-pad col-xs-12']\"\n"
			+ "                    }\n" + "                  ],\n"
			+ "                  \"elementClass\": \"GENERICWEBELEMENT\",\n"
			+ "                  \"XPATH\": \"firstParChild\",\n" + "                  \"password\": false,\n"
			+ "                  \"tag\": \"DIV\",\n" + "                  \"sequence\": 1,\n"
			+ "                  \"screen\": {\n" + "                    \"screenId\": \"66d01afac81ac31dfe7b2b12\",\n"
			+ "                    \"logicalName\": \"Chapters\",\n"
			+ "                    \"title\": \"IRCTC Next Generation eTicketing System\",\n"
			+ "                    \"root\": true,\n" + "                    \"type\": \"Document\",\n"
			+ "                    \"locator\": {\n" + "                      \"type\": \"uri\",\n"
			+ "                      \"value\": \"https://www.irctc.co.in/nget/\"\n" + "                    },\n"
			+ "                    \"path\": \"\",\n"
			+ "                    \"uri\": \"https://www.irctc.co.in/nget/\",\n"
			+ "                    \"dimension\": \"(840,1552)\"\n" + "                  }\n" + "                },\n"
			+ "                \"testStepRunActionId\": \"396e01ac-52cd-4101-b25e-db19b513994c\",\n"
			+ "                \"executionControl\": \"STOP_ON_FAIL\",\n" + "                \"isDisabled\": false,\n"
			+ "                \"actionTimeout\": 0,\n" + "                \"implicitWait\": 0,\n"
			+ "                \"parentActionId\": \"bc563f54-a654-4722-b169-43b1474e9a07\",\n"
			+ "                \"index\": 1,\n" + "                \"assertActual\": \"\",\n"
			+ "                \"parentTestStepRunActionId\": \"db144829-7808-40ce-96a9-fab2819ff9a2\"\n"
			+ "              },\n" + "              {\n"
			+ "                \"actionId\": \"bcd89282-3a38-4f9a-bb7a-3b4995270c92\",\n"
			+ "                \"action\": \"SCREENSHOT\",\n" + "                \"sequence\": 3,\n"
			+ "                \"testStepRunActionId\": \"83d5149c-5098-4b91-b0be-8282d23449dd\",\n"
			+ "                \"executionControl\": \"STOP_ON_FAIL\",\n" + "                \"isDisabled\": false,\n"
			+ "                \"actionTimeout\": 0,\n" + "                \"implicitWait\": 0,\n"
			+ "                \"parentActionId\": \"bc563f54-a654-4722-b169-43b1474e9a07\",\n"
			+ "                \"index\": 1,\n" + "                \"assertActual\": \"\",\n"
			+ "                \"parentTestStepRunActionId\": \"db144829-7808-40ce-96a9-fab2819ff9a2\"\n"
			+ "              },\n" + "              {\n"
			+ "                \"actionId\": \"46f496ba-1736-4614-ad7d-342efed4d4c7\",\n"
			+ "                \"action\": \"WHILE\",\n" + "                \"sequence\": 4,\n"
			+ "                \"element\": {\n"
			+ "                  \"elementId\": \"f9f09376-f840-4de4-97fa-68768ca0c465\",\n"
			+ "                  \"label\": \"SecParent\",\n" + "                  \"primaryLocator\": {},\n"
			+ "                  \"locators\": [\n" + "                    {\n"
			+ "                      \"type\": \"XPATH\",\n" + "                      \"value\": \"//table[1]/tr/td\"\n"
			+ "                    }\n" + "                  ],\n"
			+ "                  \"elementClass\": \"GENERICWEBELEMENT\",\n"
			+ "                  \"XPATH\": \"SecParent\",\n" + "                  \"password\": false,\n"
			+ "                  \"tag\": \"DIV\",\n" + "                  \"sequence\": 1,\n"
			+ "                  \"screen\": {\n" + "                    \"screenId\": \"66d01afac81ac31dfe7b2b12\",\n"
			+ "                    \"logicalName\": \"Chapters\",\n"
			+ "                    \"title\": \"IRCTC Next Generation eTicketing System\",\n"
			+ "                    \"root\": true,\n" + "                    \"type\": \"Document\",\n"
			+ "                    \"locator\": {\n" + "                      \"type\": \"uri\",\n"
			+ "                      \"value\": \"https://www.irctc.co.in/nget/\"\n" + "                    },\n"
			+ "                    \"path\": \"\",\n"
			+ "                    \"uri\": \"https://www.irctc.co.in/nget/\",\n"
			+ "                    \"dimension\": \"(840,1552)\"\n" + "                  }\n" + "                },\n"
			+ "                \"testStepRunActionId\": \"b7e89f15-1396-4284-a60a-602a859e5d2b\",\n"
			+ "                \"executionControl\": \"STOP_ON_FAIL\",\n" + "                \"isDisabled\": false,\n"
			+ "                \"actionTimeout\": 0,\n" + "                \"implicitWait\": 0,\n"
			+ "                \"parentActionId\": \"bc563f54-a654-4722-b169-43b1474e9a07\",\n"
			+ "                \"conditionType\": \"EVERY_ELEMENT\",\n" + "                \"index\": 1,\n"
			+ "                \"condition\": \"\",\n" + "                \"assertActual\": \"\",\n"
			+ "                \"parentTestStepRunActionId\": \"db144829-7808-40ce-96a9-fab2819ff9a2\",\n"
			+ "                \"childTestStepRunActions\": [\n" + "                  {\n"
			+ "                    \"actionId\": \"75a03944-032a-4227-8610-1de5634d9099\",\n"
			+ "                    \"action\": \"WAIT\",\n"
			+ "                    \"data\": \"qGYl/0csAWShHRGwa8AJkA==\",\n" + "                    \"sequence\": 1,\n"
			+ "                    \"testStepRunActionId\": \"9ad91161-a5ad-414f-823d-a782d070a1fd\",\n"
			+ "                    \"executionControl\": \"STOP_ON_FAIL\",\n"
			+ "                    \"isDisabled\": false,\n" + "                    \"actionTimeout\": 0,\n"
			+ "                    \"implicitWait\": 0,\n"
			+ "                    \"parentActionId\": \"46f496ba-1736-4614-ad7d-342efed4d4c7\",\n"
			+ "                    \"index\": 1,\n" + "                    \"assertActual\": \"\",\n"
			+ "                    \"parentTestStepRunActionId\": \"b7e89f15-1396-4284-a60a-602a859e5d2b\"\n"
			+ "                  },\n" + "                  {\n"
			+ "                    \"actionId\": \"010bdb90-cdd4-48dd-a530-c4bd87dea9ba\",\n"
			+ "                    \"action\": \"CLICK\",\n"
			+ "                    \"data\": \"JDLoHudmsNXfInk8sfQftg==\",\n" + "                    \"sequence\": 2,\n"
			+ "                    \"element\": {\n"
			+ "                      \"elementId\": \"be9aae41-4b9a-47c0-9308-e7ed05cab527\",\n"
			+ "                      \"label\": \"RefreshButton\",\n"
			+ "                      \"primaryLocator\": {},\n" + "                      \"locators\": [\n"
			+ "                        {\n" + "                          \"type\": \"XPATH\",\n"
			+ "                          \"value\": \"//div[@class='col-xs-12 link']\"\n"
			+ "                        }\n" + "                      ],\n"
			+ "                      \"elementClass\": \"GENERICWEBELEMENT\",\n"
			+ "                      \"XPATH\": \"RefreshButton\",\n" + "                      \"password\": false,\n"
			+ "                      \"tag\": \"BUTTON\",\n" + "                      \"sequence\": 1,\n"
			+ "                      \"screen\": {\n"
			+ "                        \"screenId\": \"66d01afac81ac31dfe7b2b12\",\n"
			+ "                        \"logicalName\": \"Chapters\",\n"
			+ "                        \"title\": \"IRCTC Next Generation eTicketing System\",\n"
			+ "                        \"root\": true,\n" + "                        \"type\": \"Document\",\n"
			+ "                        \"locator\": {\n" + "                          \"type\": \"uri\",\n"
			+ "                          \"value\": \"https://www.irctc.co.in/nget/\"\n"
			+ "                        },\n" + "                        \"path\": \"\",\n"
			+ "                        \"uri\": \"https://www.irctc.co.in/nget/\",\n"
			+ "                        \"dimension\": \"(840,1552)\"\n" + "                      }\n"
			+ "                    },\n"
			+ "                    \"testStepRunActionId\": \"022db485-beff-4eed-882a-78ec96395aaf\",\n"
			+ "                    \"executionControl\": \"STOP_ON_FAIL\",\n"
			+ "                    \"isDisabled\": false,\n" + "                    \"actionTimeout\": 0,\n"
			+ "                    \"implicitWait\": 0,\n"
			+ "                    \"parentActionId\": \"46f496ba-1736-4614-ad7d-342efed4d4c7\",\n"
			+ "                    \"index\": 1,\n" + "                    \"assertActual\": \"\",\n"
			+ "                    \"parentTestStepRunActionId\": \"b7e89f15-1396-4284-a60a-602a859e5d2b\"\n"
			+ "                  },\n" + "                  {\n"
			+ "                    \"actionId\": \"d62cb3e7-fa9a-4ea1-9091-99e18139a99f\",\n"
			+ "                    \"action\": \"SCREENSHOT\",\n" + "                    \"sequence\": 3,\n"
			+ "                    \"testStepRunActionId\": \"6136fe4b-a528-4463-a56a-f3d4e8f17fb1\",\n"
			+ "                    \"executionControl\": \"STOP_ON_FAIL\",\n"
			+ "                    \"isDisabled\": false,\n" + "                    \"actionTimeout\": 0,\n"
			+ "                    \"implicitWait\": 0,\n"
			+ "                    \"parentActionId\": \"46f496ba-1736-4614-ad7d-342efed4d4c7\",\n"
			+ "                    \"index\": 1,\n" + "                    \"assertActual\": \"\",\n"
			+ "                    \"parentTestStepRunActionId\": \"b7e89f15-1396-4284-a60a-602a859e5d2b\"\n"
			+ "                  },\n" + "                  {\n"
			+ "                    \"actionId\": \"e076a7dc-f39b-4245-84c1-e17047376471\",\n"
			+ "                    \"action\": \"WHILE\",\n" + "                    \"sequence\": 4,\n"
			+ "                    \"element\": {\n"
			+ "                      \"elementId\": \"9b75e627-959a-45ca-8fce-5fb84893074c\",\n"
			+ "                      \"label\": \"ThirdParent\",\n" + "                      \"primaryLocator\": {},\n"
			+ "                      \"locators\": [\n" + "                        {\n"
			+ "                          \"type\": \"XPATH\",\n"
			+ "                          \"value\": \"//table[1]/tr/td[@class='link ng-star-inserted']\"\n"
			+ "                        }\n" + "                      ],\n"
			+ "                      \"elementClass\": \"GENERICWEBELEMENT\",\n"
			+ "                      \"XPATH\": \"ThirdParent\",\n" + "                      \"password\": false,\n"
			+ "                      \"tag\": \"DIV\",\n" + "                      \"sequence\": 1,\n"
			+ "                      \"screen\": {\n"
			+ "                        \"screenId\": \"66d01afac81ac31dfe7b2b12\",\n"
			+ "                        \"logicalName\": \"Chapters\",\n"
			+ "                        \"title\": \"IRCTC Next Generation eTicketing System\",\n"
			+ "                        \"root\": true,\n" + "                        \"type\": \"Document\",\n"
			+ "                        \"locator\": {\n" + "                          \"type\": \"uri\",\n"
			+ "                          \"value\": \"https://www.irctc.co.in/nget/\"\n"
			+ "                        },\n" + "                        \"path\": \"\",\n"
			+ "                        \"uri\": \"https://www.irctc.co.in/nget/\",\n"
			+ "                        \"dimension\": \"(840,1552)\"\n" + "                      }\n"
			+ "                    },\n"
			+ "                    \"testStepRunActionId\": \"908e30fe-80ba-454b-b192-55d61a591047\",\n"
			+ "                    \"executionControl\": \"STOP_ON_FAIL\",\n"
			+ "                    \"isDisabled\": false,\n" + "                    \"actionTimeout\": 0,\n"
			+ "                    \"implicitWait\": 0,\n"
			+ "                    \"parentActionId\": \"46f496ba-1736-4614-ad7d-342efed4d4c7\",\n"
			+ "                    \"conditionType\": \"EVERY_ELEMENT\",\n" + "                    \"index\": 1,\n"
			+ "                    \"condition\": \"\",\n" + "                    \"assertActual\": \"\",\n"
			+ "                    \"parentTestStepRunActionId\": \"b7e89f15-1396-4284-a60a-602a859e5d2b\",\n"
			+ "                    \"childTestStepRunActions\": [\n" + "                      {\n"
			+ "                        \"actionId\": \"5354dc1c-ba9e-441e-976e-df4491773183\",\n"
			+ "                        \"action\": \"WAIT\",\n"
			+ "                        \"data\": \"qGYl/0csAWShHRGwa8AJkA==\",\n"
			+ "                        \"sequence\": 1,\n"
			+ "                        \"testStepRunActionId\": \"b1b98439-89df-415d-bc97-d5a3b5aa4e5a\",\n"
			+ "                        \"executionControl\": \"STOP_ON_FAIL\",\n"
			+ "                        \"isDisabled\": false,\n" + "                        \"actionTimeout\": 0,\n"
			+ "                        \"implicitWait\": 0,\n"
			+ "                        \"parentActionId\": \"e076a7dc-f39b-4245-84c1-e17047376471\",\n"
			+ "                        \"index\": 1,\n" + "                        \"assertActual\": \"\",\n"
			+ "                        \"parentTestStepRunActionId\": \"908e30fe-80ba-454b-b192-55d61a591047\"\n"
			+ "                      },\n" + "                      {\n"
			+ "                        \"actionId\": \"1aa35732-58ff-41f5-8684-2dd35d263f7c\",\n"
			+ "                        \"action\": \"getValue\",\n"
			+ "                        \"data\": \"MCKd0OGHlejLe1APTubsEw==\",\n"
			+ "                        \"sequence\": 2,\n" + "                        \"element\": {\n"
			+ "                          \"elementId\": \"a70fdf09-2cfa-475a-9878-fe3f9ffbd7a0\",\n"
			+ "                          \"label\": \"ParentGetValue\",\n"
			+ "                          \"primaryLocator\": {},\n" + "                          \"locators\": [\n"
			+ "                            {\n" + "                              \"type\": \"XPATH\",\n"
			+ "                              \"value\": \"//div[2]/strong\"\n" + "                            }\n"
			+ "                          ],\n" + "                          \"elementClass\": \"GENERICWEBELEMENT\",\n"
			+ "                          \"XPATH\": \"ParentGetValue\",\n"
			+ "                          \"password\": false,\n" + "                          \"tag\": \"DIV\",\n"
			+ "                          \"sequence\": 1,\n" + "                          \"screen\": {\n"
			+ "                            \"screenId\": \"66d01afac81ac31dfe7b2b12\",\n"
			+ "                            \"logicalName\": \"Chapters\",\n"
			+ "                            \"title\": \"IRCTC Next Generation eTicketing System\",\n"
			+ "                            \"root\": true,\n" + "                            \"type\": \"Document\",\n"
			+ "                            \"locator\": {\n" + "                              \"type\": \"uri\",\n"
			+ "                              \"value\": \"https://www.irctc.co.in/nget/\"\n"
			+ "                            },\n" + "                            \"path\": \"\",\n"
			+ "                            \"uri\": \"https://www.irctc.co.in/nget/\",\n"
			+ "                            \"dimension\": \"(840,1552)\"\n" + "                          }\n"
			+ "                        },\n"
			+ "                        \"testStepRunActionId\": \"b34c0619-dde5-4c12-8f18-300785da7a6f\",\n"
			+ "                        \"executionControl\": \"STOP_ON_FAIL\",\n"
			+ "                        \"isDisabled\": false,\n" + "                        \"actionTimeout\": 0,\n"
			+ "                        \"implicitWait\": 0,\n"
			+ "                        \"parentActionId\": \"e076a7dc-f39b-4245-84c1-e17047376471\",\n"
			+ "                        \"index\": 1,\n" + "                        \"assertActual\": \"\",\n"
			+ "                        \"parentTestStepRunActionId\": \"908e30fe-80ba-454b-b192-55d61a591047\"\n"
			+ "                      },\n" + "                      {\n"
			+ "                        \"actionId\": \"edca33f5-4315-45f7-9a43-59372903de11\",\n"
			+ "                        \"action\": \"IF\",\n"
			+ "                        \"data\": \"BLq7QZ/UKhIAjKmeHKtKmw==\",\n"
			+ "                        \"sequence\": 3,\n" + "                        \"element\": {\n"
			+ "                          \"elementId\": \"\",\n" + "                          \"password\": false,\n"
			+ "                          \"sequence\": 0\n" + "                        },\n"
			+ "                        \"testStepRunActionId\": \"4b9eb6a4-9ef9-4a25-ae9d-3af842efe09b\",\n"
			+ "                        \"executionControl\": \"STOP_ON_FAIL\",\n"
			+ "                        \"isDisabled\": false,\n" + "                        \"actionTimeout\": 0,\n"
			+ "                        \"implicitWait\": 0,\n"
			+ "                        \"parentActionId\": \"e076a7dc-f39b-4245-84c1-e17047376471\",\n"
			+ "                        \"conditionType\": \"ASSERT\",\n" + "                        \"index\": 1,\n"
			+ "                        \"condition\": \"assertContains\",\n"
			+ "                        \"assertActual\": \"<<b>>\",\n"
			+ "                        \"parentTestStepRunActionId\": \"908e30fe-80ba-454b-b192-55d61a591047\",\n"
			+ "                        \"childTestStepRunActions\": [\n" + "                          {\n"
			+ "                            \"actionId\": \"28bd6c6c-f565-4d6e-892a-c99cccb4544c\",\n"
			+ "                            \"action\": \"WAIT\",\n"
			+ "                            \"data\": \"qGYl/0csAWShHRGwa8AJkA==\",\n"
			+ "                            \"sequence\": 1,\n"
			+ "                            \"testStepRunActionId\": \"4f0e4c0e-1c00-426b-8afb-3fa865d939c3\",\n"
			+ "                            \"executionControl\": \"STOP_ON_FAIL\",\n"
			+ "                            \"isDisabled\": false,\n"
			+ "                            \"actionTimeout\": 0,\n"
			+ "                            \"implicitWait\": 0,\n"
			+ "                            \"parentActionId\": \"edca33f5-4315-45f7-9a43-59372903de11\",\n"
			+ "                            \"index\": 1,\n" + "                            \"assertActual\": \"\",\n"
			+ "                            \"parentTestStepRunActionId\": \"4b9eb6a4-9ef9-4a25-ae9d-3af842efe09b\"\n"
			+ "                          },\n" + "                          {\n"
			+ "                            \"actionId\": \"0b5bdd02-f7ac-4f7f-868d-d8fa2bfcb360\",\n"
			+ "                            \"action\": \"CLICK\",\n" + "                            \"sequence\": 2,\n"
			+ "                            \"element\": {\n"
			+ "                              \"elementId\": \"9b75e627-959a-45ca-8fce-5fb84893074c\",\n"
			+ "                              \"label\": \"ThirdParent\",\n"
			+ "                              \"primaryLocator\": {},\n"
			+ "                              \"locators\": [\n" + "                                {\n"
			+ "                                  \"type\": \"XPATH\",\n"
			+ "                                  \"value\": \"//table[1]/tr/td[@class='link ng-star-inserted']\"\n"
			+ "                                }\n" + "                              ],\n"
			+ "                              \"elementClass\": \"GENERICWEBELEMENT\",\n"
			+ "                              \"XPATH\": \"ThirdParent\",\n"
			+ "                              \"password\": false,\n"
			+ "                              \"tag\": \"DIV\",\n" + "                              \"sequence\": 1,\n"
			+ "                              \"screen\": {\n"
			+ "                                \"screenId\": \"66d01afac81ac31dfe7b2b12\",\n"
			+ "                                \"logicalName\": \"Chapters\",\n"
			+ "                                \"title\": \"IRCTC Next Generation eTicketing System\",\n"
			+ "                                \"root\": true,\n"
			+ "                                \"type\": \"Document\",\n"
			+ "                                \"locator\": {\n"
			+ "                                  \"type\": \"uri\",\n"
			+ "                                  \"value\": \"https://www.irctc.co.in/nget/\"\n"
			+ "                                },\n" + "                                \"path\": \"\",\n"
			+ "                                \"uri\": \"https://www.irctc.co.in/nget/\",\n"
			+ "                                \"dimension\": \"(840,1552)\"\n" + "                              }\n"
			+ "                            },\n"
			+ "                            \"testStepRunActionId\": \"39841143-af3a-4942-bb64-10e8cb2c9365\",\n"
			+ "                            \"executionControl\": \"STOP_ON_FAIL\",\n"
			+ "                            \"isDisabled\": false,\n"
			+ "                            \"actionTimeout\": 0,\n"
			+ "                            \"implicitWait\": 0,\n"
			+ "                            \"parentActionId\": \"edca33f5-4315-45f7-9a43-59372903de11\",\n"
			+ "                            \"index\": 1,\n" + "                            \"assertActual\": \"\",\n"
			+ "                            \"parentTestStepRunActionId\": \"4b9eb6a4-9ef9-4a25-ae9d-3af842efe09b\"\n"
			+ "                          },\n" + "                          {\n"
			+ "                            \"actionId\": \"e43da696-862e-4ee6-9432-2de5ad21e063\",\n"
			+ "                            \"action\": \"SCREENSHOT\",\n"
			+ "                            \"sequence\": 3,\n"
			+ "                            \"testStepRunActionId\": \"7f028e98-9795-4ca2-a481-260345dfd28c\",\n"
			+ "                            \"executionControl\": \"STOP_ON_FAIL\",\n"
			+ "                            \"isDisabled\": false,\n"
			+ "                            \"actionTimeout\": 0,\n"
			+ "                            \"implicitWait\": 0,\n"
			+ "                            \"parentActionId\": \"edca33f5-4315-45f7-9a43-59372903de11\",\n"
			+ "                            \"index\": 1,\n" + "                            \"assertActual\": \"\",\n"
			+ "                            \"parentTestStepRunActionId\": \"4b9eb6a4-9ef9-4a25-ae9d-3af842efe09b\"\n"
			+ "                          },\n" + "                          {\n"
			+ "                            \"actionId\": \"221583ed-c824-413e-8455-7d5495571dc9\",\n"
			+ "                            \"action\": \"CLICK\",\n" + "                            \"sequence\": 4,\n"
			+ "                            \"element\": {\n"
			+ "                              \"elementId\": \"3c9ee6b8-fe31-43fc-ac68-78e313dabc43\",\n"
			+ "                              \"label\": \"BOOKBUTTON\",\n"
			+ "                              \"primaryLocator\": {},\n"
			+ "                              \"locators\": [\n" + "                                {\n"
			+ "                                  \"type\": \"XPATH\",\n"
			+ "                                  \"value\": \"//button[@class='btnDefault train_Search ng-star-inserted']\"\n"
			+ "                                }\n" + "                              ],\n"
			+ "                              \"elementClass\": \"BUTTON\",\n"
			+ "                              \"XPATH\": \"BOOKBUTTON\",\n"
			+ "                              \"password\": false,\n"
			+ "                              \"tag\": \"BUTTON\",\n"
			+ "                              \"sequence\": 1,\n" + "                              \"screen\": {\n"
			+ "                                \"screenId\": \"66d01afac81ac31dfe7b2b12\",\n"
			+ "                                \"logicalName\": \"Chapters\",\n"
			+ "                                \"title\": \"IRCTC Next Generation eTicketing System\",\n"
			+ "                                \"root\": true,\n"
			+ "                                \"type\": \"Document\",\n"
			+ "                                \"locator\": {\n"
			+ "                                  \"type\": \"uri\",\n"
			+ "                                  \"value\": \"https://www.irctc.co.in/nget/\"\n"
			+ "                                },\n" + "                                \"path\": \"\",\n"
			+ "                                \"uri\": \"https://www.irctc.co.in/nget/\",\n"
			+ "                                \"dimension\": \"(840,1552)\"\n" + "                              }\n"
			+ "                            },\n"
			+ "                            \"testStepRunActionId\": \"43e2e8a7-0d68-4b45-a058-99651f2db390\",\n"
			+ "                            \"executionControl\": \"STOP_ON_FAIL\",\n"
			+ "                            \"isDisabled\": false,\n"
			+ "                            \"actionTimeout\": 0,\n"
			+ "                            \"implicitWait\": 0,\n"
			+ "                            \"parentActionId\": \"edca33f5-4315-45f7-9a43-59372903de11\",\n"
			+ "                            \"index\": 1,\n" + "                            \"assertActual\": \"\",\n"
			+ "                            \"parentTestStepRunActionId\": \"4b9eb6a4-9ef9-4a25-ae9d-3af842efe09b\"\n"
			+ "                          },\n" + "                          {\n"
			+ "                            \"actionId\": \"e54e6313-6e15-4433-9e63-a5ad0e7ae356\",\n"
			+ "                            \"action\": \"CLICK\",\n" + "                            \"sequence\": 5,\n"
			+ "                            \"element\": {\n"
			+ "                              \"elementId\": \"72cc09e3-a6ed-420c-bf37-7bc366afb3dd\",\n"
			+ "                              \"label\": \"YESBUTTON\",\n"
			+ "                              \"primaryLocator\": {},\n"
			+ "                              \"locators\": [\n" + "                                {\n"
			+ "                                  \"type\": \"XPATH\",\n"
			+ "                                  \"value\": \"//button[normalize-space()='Yes']\"\n"
			+ "                                }\n" + "                              ],\n"
			+ "                              \"elementClass\": \"BUTTON\",\n"
			+ "                              \"XPATH\": \"YESBUTTON\",\n"
			+ "                              \"password\": false,\n"
			+ "                              \"tag\": \"BUTTON\",\n"
			+ "                              \"sequence\": 1,\n" + "                              \"screen\": {\n"
			+ "                                \"screenId\": \"66d01afac81ac31dfe7b2b12\",\n"
			+ "                                \"logicalName\": \"Chapters\",\n"
			+ "                                \"title\": \"IRCTC Next Generation eTicketing System\",\n"
			+ "                                \"root\": true,\n"
			+ "                                \"type\": \"Document\",\n"
			+ "                                \"locator\": {\n"
			+ "                                  \"type\": \"uri\",\n"
			+ "                                  \"value\": \"https://www.irctc.co.in/nget/\"\n"
			+ "                                },\n" + "                                \"path\": \"\",\n"
			+ "                                \"uri\": \"https://www.irctc.co.in/nget/\",\n"
			+ "                                \"dimension\": \"(840,1552)\"\n" + "                              }\n"
			+ "                            },\n"
			+ "                            \"testStepRunActionId\": \"8832dea2-f653-4576-9045-aa2bc007179c\",\n"
			+ "                            \"executionControl\": \"STOP_ON_FAIL\",\n"
			+ "                            \"isDisabled\": false,\n"
			+ "                            \"actionTimeout\": 0,\n"
			+ "                            \"implicitWait\": 0,\n"
			+ "                            \"parentActionId\": \"edca33f5-4315-45f7-9a43-59372903de11\",\n"
			+ "                            \"index\": 1,\n" + "                            \"assertActual\": \"\",\n"
			+ "                            \"parentTestStepRunActionId\": \"4b9eb6a4-9ef9-4a25-ae9d-3af842efe09b\"\n"
			+ "                          },\n" + "                          {\n"
			+ "                            \"actionId\": \"49cd072e-09ac-480e-8d7d-e38f6ff964d8\",\n"
			+ "                            \"action\": \"WAIT\",\n"
			+ "                            \"data\": \"nzIf63K8CGxpR93ryGTcyQ==\",\n"
			+ "                            \"sequence\": 6,\n"
			+ "                            \"testStepRunActionId\": \"47fcfedc-6897-4b9a-a50f-dab3ec9a0d0a\",\n"
			+ "                            \"executionControl\": \"STOP_ON_FAIL\",\n"
			+ "                            \"isDisabled\": false,\n"
			+ "                            \"actionTimeout\": 0,\n"
			+ "                            \"implicitWait\": 0,\n"
			+ "                            \"parentActionId\": \"edca33f5-4315-45f7-9a43-59372903de11\",\n"
			+ "                            \"index\": 1,\n" + "                            \"assertActual\": \"\",\n"
			+ "                            \"parentTestStepRunActionId\": \"4b9eb6a4-9ef9-4a25-ae9d-3af842efe09b\"\n"
			+ "                          },\n" + "                          {\n"
			+ "                            \"actionId\": \"d82daa64-1e75-4551-8c3f-11816bdf6716\",\n"
			+ "                            \"action\": \"CLICK\",\n" + "                            \"sequence\": 7,\n"
			+ "                            \"element\": {\n"
			+ "                              \"elementId\": \"877a7a06-39b2-4626-8843-161aae73db23\",\n"
			+ "                              \"label\": \"Passenger Name\",\n"
			+ "                              \"primaryLocator\": {\n"
			+ "                                \"type\": \"cssSelector\",\n"
			+ "                                \"value\": \"html body app-root app-home.ng-star-inserted div#divMain.header-top div app-passenger-input.ng-star-inserted div#psgn-form.col-xs-12 form.form-inline.ng-untouched.ng-pristine.ng-valid div.body_div div.col-lg-9.col-md-9.col-sm-12.remove-padding div.form-group.col-xs-12.border-all p-panel.ng-tns-c83-61 div#ui-panel-13.ng-tns-c83-61.ui-panel.ui-widget.ui-widget-content.ui-corner-all div#ui-panel-13-content.ui-panel-content-wrapper.ng-tns-c83-61.ng-trigger.ng-trigger-panelContent div.ui-panel-content.ui-widget-content.ng-tns-c83-61 div.ng-star-inserted div.col-sm-11.col-xs-12.remove-padding.pull-left div.ng-star-inserted app-passenger div.container-fluid.ng-pristine.ng-invalid.ng-touched div.row span.ng-star-inserted div.Layer_7.col-sm-3.col-xs-12 p-autocomplete.ng-tns-c57-67.ng-pristine.ng-invalid.ng-touched.ui-inputwrapper-focus span.ng-tns-c57-67.ui-autocomplete.ui-widget input.ng-tns-c57-67.ui-inputtext.ui-widget.ui-state-default.ui-corner-all.ui-autocomplete-input.ng-star-inserted\"\n"
			+ "                              },\n" + "                              \"locators\": [\n"
			+ "                                {\n" + "                                  \"type\": \"XPATH\",\n"
			+ "                                  \"value\": \"/html/body/app-root/app-home/div[3]/div/app-passenger-input/div[5]/form/div/div[1]/div[6]/p-panel/div/div[2]/div/div[1]/div[2]/div/app-passenger/div/div[1]/span/div[1]/p-autocomplete/span/input\"\n"
			+ "                                },\n" + "                                {\n"
			+ "                                  \"type\": \"XPATH\",\n"
			+ "                                  \"value\": \"//*[@id=\\\"ui-panel-13-content\\\"]/div/div[1]/div[2]/div/app-passenger/div/div[1]/span/div[1]/p-autocomplete/span/input\"\n"
			+ "                                },\n" + "                                {\n"
			+ "                                  \"type\": \"XPATH\",\n"
			+ "                                  \"value\": \"(//a[@id=\\\"ui-panel-13-label\\\"]//following::input)[1]\"\n"
			+ "                                },\n" + "                                {\n"
			+ "                                  \"type\": \"XPATH\",\n"
			+ "                                  \"value\": \"(//input[@name=\\\"loyalityOperationType\\\"]//following::input)[3]\"\n"
			+ "                                },\n" + "                                {\n"
			+ "                                  \"type\": \"XPATH\",\n"
			+ "                                  \"value\": \"(//input[@value=\\\"3\\\"]//following::input)[1]\"\n"
			+ "                                },\n" + "                                {\n"
			+ "                                  \"type\": \"XPATH\",\n"
			+ "                                  \"value\": \"(//input[@formcontrolname=\\\"passengerAge\\\"]//preceding::input)[36]\"\n"
			+ "                                },\n" + "                                {\n"
			+ "                                  \"type\": \"XPATH\",\n"
			+ "                                  \"value\": \"(//select[@formcontrolname=\\\"passengerGender\\\"]//preceding::input)[36]\"\n"
			+ "                                },\n" + "                                {\n"
			+ "                                  \"type\": \"XPATH\",\n"
			+ "                                  \"value\": \"(//input)[36]\"\n"
			+ "                                },\n" + "                                {\n"
			+ "                                  \"type\": \"coordinates\",\n"
			+ "                                  \"value\": \"(32,684)\"\n" + "                                },\n"
			+ "                                {\n" + "                                  \"type\": \"dimension\",\n"
			+ "                                  \"value\": \"(245,40)\"\n" + "                                }\n"
			+ "                              ],\n" + "                              \"elementClass\": \"TEXTBOX\",\n"
			+ "                              \"XPATH\": \"/html/body/app-root/app-home/div[3]/div/app-passenger-input/div[5]/form/div/div[1]/div[6]/p-panel/div/div[2]/div/div[1]/div[2]/div/app-passenger/div/div[1]/span/div[1]/p-autocomplete/span/input\",\n"
			+ "                              \"password\": false,\n"
			+ "                              \"tag\": \"INPUT\",\n" + "                              \"sequence\": 1,\n"
			+ "                              \"screen\": {\n"
			+ "                                \"screenId\": \"66eac357873aa06f2fc6cff4\",\n"
			+ "                                \"logicalName\": \"Fare Summary\",\n"
			+ "                                \"title\": \"IRCTC Next Generation eTicketing System\",\n"
			+ "                                \"root\": true,\n"
			+ "                                \"type\": \"Document\",\n"
			+ "                                \"locator\": {\n"
			+ "                                  \"type\": \"uri\",\n"
			+ "                                  \"value\": \"https://www.irctc.co.in/nget/\"\n"
			+ "                                },\n" + "                                \"path\": \"\",\n"
			+ "                                \"uri\": \"https://www.irctc.co.in/nget/\",\n"
			+ "                                \"dimension\": \"(840,1552)\"\n" + "                              }\n"
			+ "                            },\n"
			+ "                            \"testStepRunActionId\": \"23797b4f-c570-4780-9393-125b925b97e7\",\n"
			+ "                            \"executionControl\": \"STOP_ON_FAIL\",\n"
			+ "                            \"isDisabled\": false,\n"
			+ "                            \"actionTimeout\": 0,\n"
			+ "                            \"implicitWait\": 0,\n"
			+ "                            \"parentActionId\": \"edca33f5-4315-45f7-9a43-59372903de11\",\n"
			+ "                            \"index\": 1,\n" + "                            \"assertActual\": \"\",\n"
			+ "                            \"parentTestStepRunActionId\": \"4b9eb6a4-9ef9-4a25-ae9d-3af842efe09b\"\n"
			+ "                          },\n" + "                          {\n"
			+ "                            \"actionId\": \"2bed4fc0-0655-4ffd-b654-84d8cc6de87e\",\n"
			+ "                            \"action\": \"CLICK\",\n" + "                            \"sequence\": 8,\n"
			+ "                            \"element\": {\n"
			+ "                              \"elementId\": \"7722fa17-8813-4c61-adc4-dbfed59c0e0d\",\n"
			+ "                              \"label\": \"AMRIT KISHAN\",\n"
			+ "                              \"primaryLocator\": {\n"
			+ "                                \"type\": \"cssSelector\",\n"
			+ "                                \"value\": \"html body app-root app-home.ng-star-inserted div#divMain.header-top div app-passenger-input.ng-star-inserted div#psgn-form.col-xs-12 form.form-inline.ng-untouched.ng-pristine.ng-valid div.body_div div.col-lg-9.col-md-9.col-sm-12.remove-padding div.form-group.col-xs-12.border-all p-panel.ng-tns-c83-61 div#ui-panel-13.ng-tns-c83-61.ui-panel.ui-widget.ui-widget-content.ui-corner-all div#ui-panel-13-content.ui-panel-content-wrapper.ng-tns-c83-61.ng-trigger.ng-trigger-panelContent div.ui-panel-content.ui-widget-content.ng-tns-c83-61 div.ng-star-inserted div.col-sm-11.col-xs-12.remove-padding.pull-left div.ng-star-inserted app-passenger div.container-fluid.ng-pristine.ng-invalid.ng-touched div.row span.ng-star-inserted div.Layer_7.col-sm-3.col-xs-12 p-autocomplete.ng-tns-c57-67.ng-pristine.ng-invalid.ng-touched span.ng-tns-c57-67.ui-autocomplete.ui-widget div.ng-trigger.ng-trigger-overlayAnimation.ng-tns-c57-67.ui-autocomplete-panel.ui-widget.ui-widget-content.ui-corner-all.ui-shadow.ng-star-inserted ul#pr_id_7_list.ui-autocomplete-items.ui-autocomplete-list.ui-widget-content.ui-widget.ui-corner-all.ui-helper-reset.ng-tns-c57-67 li#p-highlighted-option.ng-tns-c57-67.ng-star-inserted.ui-autocomplete-list-item.ui-corner-all.ui-state-highlight strong.ng-star-inserted\"\n"
			+ "                              },\n" + "                              \"locators\": [\n"
			+ "                                {\n" + "                                  \"type\": \"XPATH\",\n"
			+ "                                  \"value\": \"//ul/li/span[text()='AMRIT KISHAN']\"\n"
			+ "                                },\n" + "                                {\n"
			+ "                                  \"type\": \"XPATH\",\n"
			+ "                                  \"value\": \"/html/body/app-root/app-home/div[3]/div/app-passenger-input/div[5]/form/div/div[1]/div[6]/p-panel/div/div[2]/div/div[1]/div[2]/div/app-passenger/div/div[1]/span/div[1]/p-autocomplete/span/div/ul/li[2]/strong\"\n"
			+ "                                },\n" + "                                {\n"
			+ "                                  \"type\": \"XPATH\",\n"
			+ "                                  \"value\": \"//*[@id=\\\"p-highlighted-option\\\"]/strong\"\n"
			+ "                                },\n" + "                                {\n"
			+ "                                  \"type\": \"XPATH\",\n"
			+ "                                  \"value\": \"(//a[@id=\\\"ui-panel-13-label\\\"]//following::strong)[2]\"\n"
			+ "                                },\n" + "                                {\n"
			+ "                                  \"type\": \"XPATH\",\n"
			+ "                                  \"value\": \"(//input[@name=\\\"loyalityOperationType\\\"]//following::strong)[2]\"\n"
			+ "                                },\n" + "                                {\n"
			+ "                                  \"type\": \"XPATH\",\n"
			+ "                                  \"value\": \"(//input[@value=\\\"3\\\"]//following::strong)[2]\"\n"
			+ "                                },\n" + "                                {\n"
			+ "                                  \"type\": \"XPATH\",\n"
			+ "                                  \"value\": \"(//input[@formcontrolname=\\\"passengerAge\\\"]//preceding::strong)[32]\"\n"
			+ "                                },\n" + "                                {\n"
			+ "                                  \"type\": \"XPATH\",\n"
			+ "                                  \"value\": \"(//select[@formcontrolname=\\\"passengerGender\\\"]//preceding::strong)[32]\"\n"
			+ "                                },\n" + "                                {\n"
			+ "                                  \"type\": \"XPATH\",\n"
			+ "                                  \"value\": \"(//strong)[32]\"\n"
			+ "                                }\n" + "                              ],\n"
			+ "                              \"elementClass\": \"GENERICWEBELEMENT\",\n"
			+ "                              \"XPATH\": \"/html/body/app-root/app-home/div[3]/div/app-passenger-input/div[5]/form/div/div[1]/div[6]/p-panel/div/div[2]/div/div[1]/div[2]/div/app-passenger/div/div[1]/span/div[1]/p-autocomplete/span/div/ul/li[2]/strong\",\n"
			+ "                              \"password\": false,\n"
			+ "                              \"tag\": \"STRONG\",\n"
			+ "                              \"sequence\": 2,\n" + "                              \"screen\": {\n"
			+ "                                \"screenId\": \"66eac357873aa06f2fc6cff4\",\n"
			+ "                                \"logicalName\": \"Fare Summary\",\n"
			+ "                                \"title\": \"IRCTC Next Generation eTicketing System\",\n"
			+ "                                \"root\": true,\n"
			+ "                                \"type\": \"Document\",\n"
			+ "                                \"locator\": {\n"
			+ "                                  \"type\": \"uri\",\n"
			+ "                                  \"value\": \"https://www.irctc.co.in/nget/\"\n"
			+ "                                },\n" + "                                \"path\": \"\",\n"
			+ "                                \"uri\": \"https://www.irctc.co.in/nget/\",\n"
			+ "                                \"dimension\": \"(840,1552)\"\n" + "                              }\n"
			+ "                            },\n"
			+ "                            \"testStepRunActionId\": \"65f31b41-27a5-4ad7-98da-8bbe8c824e5e\",\n"
			+ "                            \"executionControl\": \"STOP_ON_FAIL\",\n"
			+ "                            \"isDisabled\": false,\n"
			+ "                            \"actionTimeout\": 0,\n"
			+ "                            \"implicitWait\": 0,\n"
			+ "                            \"parentActionId\": \"edca33f5-4315-45f7-9a43-59372903de11\",\n"
			+ "                            \"index\": 1,\n" + "                            \"assertActual\": \"\",\n"
			+ "                            \"parentTestStepRunActionId\": \"4b9eb6a4-9ef9-4a25-ae9d-3af842efe09b\"\n"
			+ "                          },\n" + "                          {\n"
			+ "                            \"actionId\": \"62404439-8a10-4e66-bb3b-a17650446fdd\",\n"
			+ "                            \"action\": \"CLICK\",\n" + "                            \"sequence\": 9,\n"
			+ "                            \"element\": {\n"
			+ "                              \"elementId\": \"31c3d13f-0e8f-4d5c-a349-8c9bee3b0cb3\",\n"
			+ "                              \"label\": \"Continue\",\n"
			+ "                              \"primaryLocator\": {\n"
			+ "                                \"type\": \"cssSelector\",\n"
			+ "                                \"value\": \"html body app-root app-home.ng-star-inserted div#divMain.header-top div app-passenger-input.ng-star-inserted div#psgn-form.col-xs-12 form.form-inline.ng-untouched.ng-pristine.ng-valid div.body_div div.col-lg-9.col-md-9.col-sm-12.remove-padding div.col-xs-12.hidden-xs div button.train_Search.btnDefault\"\n"
			+ "                              },\n" + "                              \"locators\": [\n"
			+ "                                {\n" + "                                  \"type\": \"XPATH\",\n"
			+ "                                  \"value\": \"/html/body/app-root/app-home/div[3]/div/app-passenger-input/div[5]/form/div/div[1]/div[16]/div/button[2]\"\n"
			+ "                                },\n" + "                                {\n"
			+ "                                  \"type\": \"XPATH\",\n"
			+ "                                  \"value\": \"//*[@id=\\\"psgn-form\\\"]/form/div/div[1]/div[16]/div/button[2]\"\n"
			+ "                                },\n" + "                                {\n"
			+ "                                  \"type\": \"XPATH\",\n"
			+ "                                  \"value\": \"((//button[contains(normalize-space(),\\\"Back\\\")])[1]//following::button)[1]\"\n"
			+ "                                },\n" + "                                {\n"
			+ "                                  \"type\": \"XPATH\",\n"
			+ "                                  \"value\": \"(//input[@name=\\\"paymentType\\\"]//following::button)[2]\"\n"
			+ "                                },\n" + "                                {\n"
			+ "                                  \"type\": \"XPATH\",\n"
			+ "                                  \"value\": \"(//input[@value=\\\"2\\\"]//following::button)[2]\"\n"
			+ "                                },\n" + "                                {\n"
			+ "                                  \"type\": \"XPATH\",\n"
			+ "                                  \"value\": \"(//button)[3]\"\n"
			+ "                                },\n" + "                                {\n"
			+ "                                  \"type\": \"coordinates\",\n"
			+ "                                  \"value\": \"(96,1713)\"\n" + "                                },\n"
			+ "                                {\n" + "                                  \"type\": \"dimension\",\n"
			+ "                                  \"value\": \"(87,43)\"\n" + "                                }\n"
			+ "                              ],\n" + "                              \"elementClass\": \"BUTTON\",\n"
			+ "                              \"XPATH\": \"/html/body/app-root/app-home/div[3]/div/app-passenger-input/div[5]/form/div/div[1]/div[16]/div/button[2]\",\n"
			+ "                              \"password\": false,\n"
			+ "                              \"tag\": \"BUTTON\",\n"
			+ "                              \"sequence\": 3,\n" + "                              \"screen\": {\n"
			+ "                                \"screenId\": \"66eac357873aa06f2fc6cff4\",\n"
			+ "                                \"logicalName\": \"Fare Summary\",\n"
			+ "                                \"title\": \"IRCTC Next Generation eTicketing System\",\n"
			+ "                                \"root\": true,\n"
			+ "                                \"type\": \"Document\",\n"
			+ "                                \"locator\": {\n"
			+ "                                  \"type\": \"uri\",\n"
			+ "                                  \"value\": \"https://www.irctc.co.in/nget/\"\n"
			+ "                                },\n" + "                                \"path\": \"\",\n"
			+ "                                \"uri\": \"https://www.irctc.co.in/nget/\",\n"
			+ "                                \"dimension\": \"(840,1552)\"\n" + "                              }\n"
			+ "                            },\n"
			+ "                            \"testStepRunActionId\": \"c7da71fa-b644-4e2e-b3e1-deee482054bc\",\n"
			+ "                            \"executionControl\": \"STOP_ON_FAIL\",\n"
			+ "                            \"isDisabled\": false,\n"
			+ "                            \"actionTimeout\": 0,\n"
			+ "                            \"implicitWait\": 0,\n"
			+ "                            \"parentActionId\": \"edca33f5-4315-45f7-9a43-59372903de11\",\n"
			+ "                            \"index\": 1,\n" + "                            \"assertActual\": \"\",\n"
			+ "                            \"parentTestStepRunActionId\": \"4b9eb6a4-9ef9-4a25-ae9d-3af842efe09b\"\n"
			+ "                          }\n" + "                        ]\n" + "                      }\n"
			+ "                    ]\n" + "                  },\n" + "                  {\n"
			+ "                    \"actionId\": \"70b2ad92-6856-4da8-9260-32be1129e28c\",\n"
			+ "                    \"action\": \"CLICK\",\n"
			+ "                    \"data\": \"JDLoHudmsNXfInk8sfQftg==\",\n" + "                    \"sequence\": 5,\n"
			+ "                    \"element\": {\n"
			+ "                      \"elementId\": \"6f60bb7a-162a-4193-9f07-6c1c14a70bcf\",\n"
			+ "                      \"label\": \"CrossButton\",\n" + "                      \"primaryLocator\": {},\n"
			+ "                      \"locators\": [\n" + "                        {\n"
			+ "                          \"type\": \"XPATH\",\n"
			+ "                          \"value\": \"//span[@class='fa fa-close']\"\n" + "                        }\n"
			+ "                      ],\n" + "                      \"elementClass\": \"GENERICWEBELEMENT\",\n"
			+ "                      \"XPATH\": \"CrossButton\",\n" + "                      \"password\": false,\n"
			+ "                      \"tag\": \"BUTTON\",\n" + "                      \"sequence\": 1,\n"
			+ "                      \"screen\": {\n"
			+ "                        \"screenId\": \"66d01afac81ac31dfe7b2b12\",\n"
			+ "                        \"logicalName\": \"Chapters\",\n"
			+ "                        \"title\": \"IRCTC Next Generation eTicketing System\",\n"
			+ "                        \"root\": true,\n" + "                        \"type\": \"Document\",\n"
			+ "                        \"locator\": {\n" + "                          \"type\": \"uri\",\n"
			+ "                          \"value\": \"https://www.irctc.co.in/nget/\"\n"
			+ "                        },\n" + "                        \"path\": \"\",\n"
			+ "                        \"uri\": \"https://www.irctc.co.in/nget/\",\n"
			+ "                        \"dimension\": \"(840,1552)\"\n" + "                      }\n"
			+ "                    },\n"
			+ "                    \"testStepRunActionId\": \"8e39f080-5ebc-4469-a766-30463c1aa9bf\",\n"
			+ "                    \"executionControl\": \"STOP_ON_FAIL\",\n"
			+ "                    \"isDisabled\": false,\n" + "                    \"actionTimeout\": 0,\n"
			+ "                    \"implicitWait\": 0,\n"
			+ "                    \"parentActionId\": \"46f496ba-1736-4614-ad7d-342efed4d4c7\",\n"
			+ "                    \"index\": 1,\n" + "                    \"assertActual\": \"\",\n"
			+ "                    \"parentTestStepRunActionId\": \"b7e89f15-1396-4284-a60a-602a859e5d2b\"\n"
			+ "                  }\n" + "                ]\n" + "              },\n" + "              {\n"
			+ "                \"actionId\": \"8d3c2fcb-d2fb-4c50-82cd-fd0988778fb3\",\n"
			+ "                \"action\": \"WAIT\",\n" + "                \"data\": \"48d/1YuqDwWW9R1j3mdDvA==\",\n"
			+ "                \"sequence\": 5,\n"
			+ "                \"testStepRunActionId\": \"720e1bc0-9ca3-4bed-b1fe-af48517586c3\",\n"
			+ "                \"executionControl\": \"STOP_ON_FAIL\",\n" + "                \"isDisabled\": false,\n"
			+ "                \"actionTimeout\": 0,\n" + "                \"implicitWait\": 0,\n"
			+ "                \"parentActionId\": \"bc563f54-a654-4722-b169-43b1474e9a07\",\n"
			+ "                \"index\": 1,\n" + "                \"assertActual\": \"\",\n"
			+ "                \"parentTestStepRunActionId\": \"db144829-7808-40ce-96a9-fab2819ff9a2\"\n"
			+ "              }\n" + "            ]\n" + "          }\n" + "        ]\n" + "      }\n" + "    ]}\n"
			+ "  ";
	ExecuteTaskRequest request = JsonUtils.fromJson(onloineRequest, ExecuteTaskRequest.class);

	// TestData bot = JsonUtils.fromJson(data1, TestData.class);

	String data2 = "{\n" + "    \"testBotId\": 0,\n" + "    \"application\": {\n" + "        \"appId\": \"23456\",\n"
			+ "        \"name\": \"NEW APPLICATION\",\n"
			+ "        \"createdBy\": \"22b01a1b-9e2c-46db-8348-0e48e6564c92\",\n"
			+ "        \"platformId\": \"web\",\n"
			+ "        \"url\": \"http://192.168.16.137/applications/new?platform\\u003dweb\",\n"
			+ "        \"webApp\": false,\n" + "        \"browser\": \"EDGE\"\n" + "    },\n" + "    \"blocks\": [\n"
			+ "        {\n" + "            \"actions\": [\n" + "                {\n"
			+ "                    \"actionId\": \"5330235f-037a-4c22-a6bd-9966f3803cbe\",\n"
			+ "                    \"action\": \"click\",\n" + "                    \"sequence\": 1,\n"
			+ "                    \"element\": {\n"
			+ "                        \"elementId\": \"0e08b3a1-96ec-4e36-a32a-41995431d3b1\",\n"
			+ "                        \"label\": \"username\",\n" + "                        \"primaryLocator\": {\n"
			+ "                            \"type\": \"cssSelector\",\n"
			+ "                            \"value\": \"html body div#root div.MuiGrid-root.jss2.MuiGrid-container div.MuiGrid-root.jss3.MuiGrid-item.MuiGrid-grid-xs-12.MuiGrid-grid-md-7 div.jss4.jss3 div.MuiGrid-root.jss5.MuiGrid-container.MuiGrid-justify-content-xs-center div.MuiGrid-root.MuiGrid-item.MuiGrid-grid-xs-12.MuiGrid-grid-sm-12.MuiGrid-grid-md-6.MuiGrid-grid-lg-6.MuiGrid-grid-xl-4 div.MuiGrid-root.MuiGrid-container div.MuiGrid-root.jss15.MuiGrid-item.MuiGrid-grid-xs-12 form div.MuiGrid-root.MuiGrid-container.MuiGrid-spacing-xs-2 div.MuiGrid-root.MuiGrid-item.MuiGrid-grid-xs-12 div.MuiFormControl-root.MuiTextField-root..jss21.jss27.undefined.MuiFormControl-fullWidth div.MuiInputBase-root.MuiOutlinedInput-root.MuiInputBase-fullWidth.Mui-focused.Mui-focused.MuiInputBase-formControl input.MuiInputBase-input.MuiOutlinedInput-input\"\n"
			+ "                        },\n" + "                        \"locators\": [\n"
			+ "                            {\n" + "                                \"type\": \"xpath\",\n"
			+ "                                \"value\": \"/html/body/div/div/div[1]/div/div[2]/div/div/div[3]/form/div/div[1]/div/div/input\"\n"
			+ "                            },\n" + "                            {\n"
			+ "                                \"type\": \"absoluteXpath\",\n"
			+ "                                \"value\": \"/html/body/div/div/div[1]/div/div[2]/div/div/div[3]/form/div/div[1]/div/div/input\"\n"
			+ "                            },\n" + "                            {\n"
			+ "                                \"type\": \"coordinates\",\n"
			+ "                                \"value\": \"(195,238)\"\n" + "                            },\n"
			+ "                            {\n" + "                                \"type\": \"dimension\",\n"
			+ "                                \"value\": \"(359,49)\"\n" + "                            }\n"
			+ "                        ],\n" + "                        \"elementClass\": \"TEXTBOX\",\n"
			+ "                        \"xpath\": \"/html/body/div/div/div[1]/div/div[2]/div/div/div[3]/form/div/div[1]/div/div/input\",\n"
			+ "                        \"password\": false,\n" + "                        \"tag\": \"INPUT\",\n"
			+ "                        \"sequence\": 1,\n" + "                        \"screen\": {\n"
			+ "                            \"logicalName\": \"Sign in | TenjinOnline\",\n"
			+ "                            \"title\": \"Sign in | TenjinOnline\",\n"
			+ "                            \"root\": true,\n"
			+ "                            \"identifier\": \"root\",\n"
			+ "                            \"type\": \"Document\",\n" + "                            \"locator\": {\n"
			+ "                                \"type\": \"uri\",\n"
			+ "                                \"value\": \"http://192.168.16.137/signin\"\n"
			+ "                            },\n" + "                            \"path\": \"\",\n"
			+ "                            \"uri\": \"http://192.168.16.137/signin\",\n"
			+ "                            \"dimension\": \"(696,1296)\"\n" + "                        }\n"
			+ "                    },\n"
			+ "                    \"testStepRunActionId\": \"b6a772f4-2911-4bdb-9e2b-5cbfacd568ef\",\n"
			+ "                    \"executionControl\": \"STOP_ON_FAIL\",\n"
			+ "                    \"isDisabled\": false,\n" + "                    \"actionTimeout\": 0,\n"
			+ "                    \"implicitWait\": 0,\n" + "                    \"index\": 1\n"
			+ "                }\n" + "            ]\n" + "        }\n" + "    ]\n" + "}";
	private Application mockApplication = SeleniumTaskFactory.createLauncherInstance("burgan");

	String data3 = "{\n" + "    \"testBotId\": 0,\n" + "    \"application\": {\n" + "      \"appId\": \"1234567\",\n"
			+ "      \"name\": \"NEW APPLICATION\",\n"
			+ "      \"createdBy\": \"22b01a1b-9e2c-46db-8348-0e48e6564c92\",\n" + "      \"platformId\": \"web\",\n"
			+ "      \"url\": \"http://192.168.16.137/applications/new?platform=web\",\n" + "      \"webApp\": false,\n"
			+ "      \"browser\": \"EDGE\"\n" + "    },\n" + "    \"blocks\": [\n" + "      {\n"
			+ "        \"actions\": [\n" + "          {\n"
			+ "            \"actionId\": \"5330235f-037a-4c22-a6bd-9966f3803cbe\",\n"
			+ "            \"action\": \"click\",\n" + "            \"sequence\": 1,\n" + "            \"element\": {\n"
			+ "              \"elementId\": \"0e08b3a1-96ec-4e36-a32a-41995431d3b1\",\n"
			+ "              \"label\": \"username\",\n" + "              \"primaryLocator\": {\n"
			+ "                \"type\": \"cssSelector\",\n"
			+ "                \"value\": \"html body div#root div.MuiGrid-root.jss2.MuiGrid-container div.MuiGrid-root.jss3.MuiGrid-item.MuiGrid-grid-xs-12.MuiGrid-grid-md-7 div.jss4.jss3 div.MuiGrid-root.jss5.MuiGrid-container.MuiGrid-justify-content-xs-center div.MuiGrid-root.MuiGrid-item.MuiGrid-grid-xs-12.MuiGrid-grid-sm-12.MuiGrid-grid-md-6.MuiGrid-grid-lg-6.MuiGrid-grid-xl-4 div.MuiGrid-root.MuiGrid-container div.MuiGrid-root.jss15.MuiGrid-item.MuiGrid-grid-xs-12 form div.MuiGrid-root.MuiGrid-container.MuiGrid-spacing-xs-2 div.MuiGrid-root.MuiGrid-item.MuiGrid-grid-xs-12 div.MuiFormControl-root.MuiTextField-root..jss21.jss27.undefined.MuiFormControl-fullWidth div.MuiInputBase-root.MuiOutlinedInput-root.MuiInputBase-fullWidth.Mui-focused.Mui-focused.MuiInputBase-formControl input.MuiInputBase-input.MuiOutlinedInput-input\"\n"
			+ "              },\n" + "              \"locators\": [\n" + "                {\n"
			+ "                  \"type\": \"xpath\",\n"
			+ "                  \"value\": \"/html/body/div/div/div[1]/div/div[2]/div/div/div[3]/form/div/div[1]/div/div/input\"\n"
			+ "                },\n" + "                {\n" + "                  \"type\": \"absoluteXpath\",\n"
			+ "                  \"value\": \"/html/body/div/div/div[1]/div/div[2]/div/div/div[3]/form/div/div[1]/div/div/input\"\n"
			+ "                },\n" + "                {\n" + "                  \"type\": \"coordinates\",\n"
			+ "                  \"value\": \"(195,238)\"\n" + "                },\n" + "                {\n"
			+ "                  \"type\": \"dimension\",\n" + "                  \"value\": \"(359,49)\"\n"
			+ "                }\n" + "              ],\n" + "              \"elementClass\": \"TEXTBOX\",\n"
			+ "              \"xpath\": \"/html/body/div/div/div[1]/div/div[2]/div/div/div[3]/form/div/div[1]/div/div/input\",\n"
			+ "              \"password\": false,\n" + "              \"tag\": \"INPUT\",\n"
			+ "              \"sequence\": 1,\n" + "              \"screen\": {\n"
			+ "                \"logicalName\": \"Sign in | TenjinOnline\",\n"
			+ "                \"title\": \"Sign in | TenjinOnline\",\n" + "                \"root\": true,\n"
			+ "                \"identifier\": \"root\",\n" + "                \"type\": \"Document\",\n"
			+ "                \"locator\": {\n" + "                  \"type\": \"uri\",\n"
			+ "                  \"value\": \"http://192.168.16.137/signin\"\n" + "                },\n"
			+ "                \"path\": \"\",\n" + "                \"uri\": \"http://192.168.16.137/signin\",\n"
			+ "                \"dimension\": \"(696,1296)\"\n" + "              }\n" + "            },\n"
			+ "            \"testStepRunActionId\": \"b6a772f4-2911-4bdb-9e2b-5cbfacd568ef\",\n"
			+ "            \"executionControl\": \"STOP_ON_FAIL\",\n" + "            \"isDisabled\": false,\n"
			+ "            \"actionTimeout\": 0,\n" + "            \"implicitWait\": 0,\n"
			+ "            \"index\": 1\n" + "          }\n" + "        ]\n" + "      }\n" + "    ]\n" + "  }" + "  ";

	@BeforeEach
	public void setup() {
		MockitoAnnotations.openMocks(this);
		System.err.println(jsonrequest);
		/*
		 * WebDriverManager.chromedriver().setup(); driver = new ChromeDriver(new
		 * ChromeOptions());
		 * 
		 * driver.get("http://192.168.2.13:7001/FCJNeoWeb/LoginServlet");
		 * driver.manage().window().maximize();
		 * driver.manage().timeouts().implicitlyWait(Duration.of(10,
		 * ChronoUnit.SECONDS));
		 */

		// mockApplication.launch("http://192.168.2.13:7001/FCJNeoWeb/LoginServlet",
		// BrowserType.CHROME);
	}

	@AfterEach

	public void destroy() {
		// driver.quit();
	}

	@Test
	@Order(1)
	void testExecuteActionSequence_EmptyActionList() {

		when(mockBlock.getActions()).thenReturn(new ArrayList<>());

		ExecutorBlockOutput result = botActionsExecutor.executeActionSequence(mockApplication, mockBlock);

		assertNotNull(result);
		assertTrue(result.getActions().isEmpty());

	}

	@Test
	@Order(2)
	void testExecuteActionSequence_NullActionList() {

		when(mockBlock.getActions()).thenReturn(null);

		ExecutorBlockOutput result = botActionsExecutor.executeActionSequence(mockApplication, mockBlock);

		assertNotNull(result);
		assertTrue(result.getActions().isEmpty());

	}

	@Test
	@Order(3)
	void testExecuteActionSequence_ValidActionSequence() {
		/*
		 * // request.setData(data3); request.setAesKey(
		 * "Hc+MNLLAWSvV0s5oKMoSxf6zKrtOrHs3AGH32eVb41V6pSDc6OZd1o47A2MqJ8QOpO8hV+LNDeEzvkEWIU65tDHqI/upDNm4X8/HK5vU6cB/HpombQy49PiIU4QkYXKqAi66b5eDjv5bNaeXnN0elK1S5LLCN1panBJeymodl4/j2vMOVGWB9wAKAPbYcYpgfyXsAkHZ8BOOkce5v9S0wi/0eXCWq2yIuoMsUzkbm0O1dXf9ChMU8ZGitp+WV39QR5zPjo8vDnBwnsRxzrwMeS3ZJtKdUlKKNuUBo52sobPZaApyfr6RWRf96E+OKJodFhC6WbJaW7mNiYe9mZPedg=="
		 * ); //
		 * "TsjscgVOPwbMfYL6Q1w359Ja5ySaxGh2c59BgKGLOcuP3IF5e7d0340vh7hUHdjHrSQqK+l7Gtq2w6QH85+pr1v49hBbpzLFPvI+3p8yUk6yx4yG/0I/CP6EJhSeCr08MBP8E4ATfyO/CiCf9GEs8kUQNVj2J8jjCWY/3II2hOdf1Yut3WZ6aHKjR7x3SVWgbG3rsgg6Xce4m+LTIUFFOowcix5ouMsNg1jAzJcxdShmblKKmMjPUTKhJinTQi4kzH7YUjBWS08CIUX884KLEcoQvnoBMBVmIRas6Ur2IRlyQJ3b4ToOwD2ozRNq0bFYvQN4YZ4/O47d8xdt/JHQqw=="
		 * ); TestData bot = JsonUtils.fromJson(request.getData(), TestData.class);
		 * ExecuteTaskResponse response = tenjinplugin.execute(request);
		 * System.err.println(JsonUtils.toJson(response)); assertNotNull(response);
		 * 
		 * 
		 * String json =
		 * "{\"blocks\":[{\\\"actions\\\":[{\\\"guiId\\\":\\\"11e6a213-4761-47fb-98c0-c2809def9370\\\",\\\"element\\\":{\\\"id\\\":478600,\\\"appId\\\":3915,\\\"functionId\\\":\\\"COMMON\\\",\\\"title\\\":\\\"Oracle FLEXCUBE UBS12.0.3.5.2Login\\\",\\\"label\\\":\\\"User ID\\\",\\\"name\\\":\\\"User ID\\\",\\\"type\\\":\\\"Textbox\\\",\\\"locators\\\":[{\\\"id\\\":2755424,\\\"type\\\":\\\"CSSSELECTOR\\\",\\\"value\\\":\\\"#USERID\\\",\\\"altered\\\":false},{\\\"id\\\":2755425,\\\"type\\\":\\\"ID\\\",\\\"value\\\":\\\"USERID\\\",\\\"altered\\\":false},{\\\"id\\\":2755426,\\\"type\\\":\\\"NAME\\\",\\\"value\\\":\\\"USERID\\\",\\\"altered\\\":false},{\\\"id\\\":2755427,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"//input[@name\\\\u003d\\\\u0027USERID\\\\u0027]\\\",\\\"altered\\\":false},{\\\"id\\\":2755428,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"//*[@id\\\\u003d\\\\\\\"USERID\\\\\\\"]\\\",\\\"altered\\\":false},{\\\"id\\\":2755429,\\\"type\\\":\\\"CSSSELECTOR\\\",\\\"value\\\":\\\"input#USERID\\\",\\\"altered\\\":false},{\\\"id\\\":2755430,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027User ID\\\\u0027]/following::input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755431,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//h5[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027Login\\\\u0027]/following::input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755432,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027null\\\\u0027]/following::input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755433,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027Password\\\\u0027]/preceding::input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755434,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"]/preceding::input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755435,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027Theme\\\\u0027]/preceding::input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755436,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"//tr[2]//input\\\",\\\"altered\\\":false},{\\\"id\\\":2755437,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"/html/body/div[2]/div/form/table/tbody/tr[2]/td/div/input\\\",\\\"altered\\\":false}],\\\"htmlId\\\":\\\"USERID\\\",\\\"htmlName\\\":\\\"USERID\\\",\\\"sequence\\\":2,\\\"tag\\\":\\\"INPUT\\\",\\\"isMandatory\\\":false,\\\"isMRBElement\\\":false,\\\"password\\\":false,\\\"parentFrame\\\":\\\"\\\"},\\\"action\\\":\\\"CLICK\\\",\\\"data\\\":\\\"\\\",\\\"terminateOnError\\\":false,\\\"onFail\\\":false,\\\"onError\\\":false},{\\\"guiId\\\":\\\"727aece4-d6a2-4f09-8bf7-133e7f2e014b\\\",\\\"element\\\":{\\\"id\\\":478600,\\\"appId\\\":3915,\\\"functionId\\\":\\\"COMMON\\\",\\\"title\\\":\\\"Oracle FLEXCUBE UBS12.0.3.5.2Login\\\",\\\"label\\\":\\\"User ID\\\",\\\"name\\\":\\\"User ID\\\",\\\"type\\\":\\\"Textbox\\\",\\\"locators\\\":[{\\\"id\\\":2755424,\\\"type\\\":\\\"CSSSELECTOR\\\",\\\"value\\\":\\\"#USERID\\\",\\\"altered\\\":false},{\\\"id\\\":2755425,\\\"type\\\":\\\"ID\\\",\\\"value\\\":\\\"USERID\\\",\\\"altered\\\":false},{\\\"id\\\":2755426,\\\"type\\\":\\\"NAME\\\",\\\"value\\\":\\\"USERID\\\",\\\"altered\\\":false},{\\\"id\\\":2755427,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"//input[@name\\\\u003d\\\\u0027USERID\\\\u0027]\\\",\\\"altered\\\":false},{\\\"id\\\":2755428,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"//*[@id\\\\u003d\\\\\\\"USERID\\\\\\\"]\\\",\\\"altered\\\":false},{\\\"id\\\":2755429,\\\"type\\\":\\\"CSSSELECTOR\\\",\\\"value\\\":\\\"input#USERID\\\",\\\"altered\\\":false},{\\\"id\\\":2755430,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027User ID\\\\u0027]/following::input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755431,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//h5[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027Login\\\\u0027]/following::input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755432,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027null\\\\u0027]/following::input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755433,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027Password\\\\u0027]/preceding::input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755434,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"]/preceding::input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755435,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027Theme\\\\u0027]/preceding::input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755436,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"//tr[2]//input\\\",\\\"altered\\\":false},{\\\"id\\\":2755437,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"/html/body/div[2]/div/form/table/tbody/tr[2]/td/div/input\\\",\\\"altered\\\":false}],\\\"htmlId\\\":\\\"USERID\\\",\\\"htmlName\\\":\\\"USERID\\\",\\\"sequence\\\":2,\\\"tag\\\":\\\"INPUT\\\",\\\"isMandatory\\\":false,\\\"isMRBElement\\\":false,\\\"password\\\":false,\\\"parentFrame\\\":\\\"\\\"},\\\"action\\\":\\\"SETVALUE\\\",\\\"data\\\":\\\"USER\\\",\\\"terminateOnError\\\":false,\\\"onFail\\\":false,\\\"onError\\\":false},{\\\"guiId\\\":\\\"cbf92471-0f63-43b5-8b5a-2ee65690eae5\\\",\\\"element\\\":{\\\"id\\\":478601,\\\"appId\\\":3915,\\\"functionId\\\":\\\"COMMON\\\",\\\"title\\\":\\\"Oracle FLEXCUBE UBS12.0.3.5.2Login\\\",\\\"label\\\":\\\"Password\\\",\\\"name\\\":\\\"Password\\\",\\\"type\\\":\\\"PasswordInput\\\",\\\"locators\\\":[{\\\"id\\\":2755438,\\\"type\\\":\\\"CSSSELECTOR\\\",\\\"value\\\":\\\"#user_pwd\\\",\\\"altered\\\":false},{\\\"id\\\":2755439,\\\"type\\\":\\\"ID\\\",\\\"value\\\":\\\"user_pwd\\\",\\\"altered\\\":false},{\\\"id\\\":2755440,\\\"type\\\":\\\"NAME\\\",\\\"value\\\":\\\"user_pwd\\\",\\\"altered\\\":false},{\\\"id\\\":2755441,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"//input[@name\\\\u003d\\\\u0027user_pwd\\\\u0027]\\\",\\\"altered\\\":false},{\\\"id\\\":2755442,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"//*[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\"]\\\",\\\"altered\\\":false},{\\\"id\\\":2755443,\\\"type\\\":\\\"CSSSELECTOR\\\",\\\"value\\\":\\\"input#user_pwd\\\",\\\"altered\\\":false},{\\\"id\\\":2755444,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027Password\\\\u0027]/following::input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755445,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"]/following::input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755446,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027User ID\\\\u0027]/following::input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755447,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027Theme\\\\u0027]/preceding::input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755448,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//select[@id\\\\u003d\\\\\\\"IDCSS\\\\\\\" or @name\\\\u003d\\\\\\\"IDCSS1\\\\\\\"]/preceding::input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755449,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//input[@id\\\\u003d\\\\\\\"fc_sbmit\\\\\\\" or @name\\\\u003d\\\\\\\"submit\\\\\\\"]/preceding::input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755450,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"//tr[3]//input\\\",\\\"altered\\\":false},{\\\"id\\\":2755451,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"/html/body/div[2]/div/form/table/tbody/tr[3]/td/div/input\\\",\\\"altered\\\":false}],\\\"htmlId\\\":\\\"user_pwd\\\",\\\"htmlName\\\":\\\"user_pwd\\\",\\\"sequence\\\":3,\\\"tag\\\":\\\"INPUT\\\",\\\"isMandatory\\\":false,\\\"isMRBElement\\\":false,\\\"password\\\":false,\\\"parentFrame\\\":\\\"\\\"},\\\"action\\\":\\\"CLICK\\\",\\\"data\\\":\\\"\\\",\\\"terminateOnError\\\":false,\\\"onFail\\\":false,\\\"onError\\\":false},{\\\"guiId\\\":\\\"ce3b2ee7-81c1-45c5-afe0-03b7032faca8\\\",\\\"element\\\":{\\\"id\\\":478601,\\\"appId\\\":3915,\\\"functionId\\\":\\\"COMMON\\\",\\\"title\\\":\\\"Oracle FLEXCUBE UBS12.0.3.5.2Login\\\",\\\"label\\\":\\\"Password\\\",\\\"name\\\":\\\"Password\\\",\\\"type\\\":\\\"PasswordInput\\\",\\\"locators\\\":[{\\\"id\\\":2755438,\\\"type\\\":\\\"CSSSELECTOR\\\",\\\"value\\\":\\\"#user_pwd\\\",\\\"altered\\\":false},{\\\"id\\\":2755439,\\\"type\\\":\\\"ID\\\",\\\"value\\\":\\\"user_pwd\\\",\\\"altered\\\":false},{\\\"id\\\":2755440,\\\"type\\\":\\\"NAME\\\",\\\"value\\\":\\\"user_pwd\\\",\\\"altered\\\":false},{\\\"id\\\":2755441,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"//input[@name\\\\u003d\\\\u0027user_pwd\\\\u0027]\\\",\\\"altered\\\":false},{\\\"id\\\":2755442,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"//*[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\"]\\\",\\\"altered\\\":false},{\\\"id\\\":2755443,\\\"type\\\":\\\"CSSSELECTOR\\\",\\\"value\\\":\\\"input#user_pwd\\\",\\\"altered\\\":false},{\\\"id\\\":2755444,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027Password\\\\u0027]/following::input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755445,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"]/following::input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755446,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027User ID\\\\u0027]/following::input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755447,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027Theme\\\\u0027]/preceding::input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755448,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//select[@id\\\\u003d\\\\\\\"IDCSS\\\\\\\" or @name\\\\u003d\\\\\\\"IDCSS1\\\\\\\"]/preceding::input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755449,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//input[@id\\\\u003d\\\\\\\"fc_sbmit\\\\\\\" or @name\\\\u003d\\\\\\\"submit\\\\\\\"]/preceding::input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755450,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"//tr[3]//input\\\",\\\"altered\\\":false},{\\\"id\\\":2755451,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"/html/body/div[2]/div/form/table/tbody/tr[3]/td/div/input\\\",\\\"altered\\\":false}],\\\"htmlId\\\":\\\"user_pwd\\\",\\\"htmlName\\\":\\\"user_pwd\\\",\\\"sequence\\\":3,\\\"tag\\\":\\\"INPUT\\\",\\\"isMandatory\\\":false,\\\"isMRBElement\\\":false,\\\"password\\\":false,\\\"parentFrame\\\":\\\"\\\"},\\\"action\\\":\\\"SETVALUE\\\",\\\"data\\\":\\\"user0\\\",\\\"terminateOnError\\\":false,\\\"onFail\\\":false,\\\"onError\\\":false}]}]}"
		 * ;
		 * 
		 * String jsonrequest = "{\n" + "  \"commandId\": 17358,\n" +
		 * "  \"taskId\": 25020,\n" + "  \"type\": \"botexecute\",\n" +
		 * "  \"plugin\": \"com.yethi.tenjin.selenium.TenjinSeleniumPlugin\",\n" +
		 * "  \"data\": \"{\\\"utilityActioens\\\":{\\\"LogOut\\\":[],\\\"Login\\\":[],\\\"Recover\\\":[]},\\\"testBotId\\\":\\\"187868\\\",\\\"application\\\":{\\\"id\\\":3915,\\\"name\\\":\\\"Flexcube\\\",\\\"type\\\":\\\"WEB\\\",\\\"adapter\\\":\\\"flexcube12\\\",\\\"browser\\\":\\\"GOOGLE CHROME\\\",\\\"url\\\":\\\"http://192.168.2.13:7001/FCJNeoWeb/LoginServlet\\\",\\\"pauseTime\\\":0,\\\"launchPlatform\\\":\\\"LOCAL\\\"},\\\"credentials\\\":{\\\"userName\\\":\\\"YETHIUSER170\\\",\\\"password\\\":\\\"Tenjin@123\\\",\\\"autLoginType\\\":\\\"maker\\\"},\\\"function\\\":{\\\"id\\\":7187,\\\"name\\\":\\\"COMMON\\\",\\\"code\\\":\\\"COMMON\\\",\\\"menuPath\\\":\\\"COMMON\\\",\\\"loginRequired\\\":true},\\\"blocks\\\":[{\\\"actions\\\":[{\\\"guiId\\\":\\\"11e6a213-4761-47fb-98c0-c2809def9370\\\",\\\"element\\\":{\\\"id\\\":478600,\\\"appId\\\":3915,\\\"functionId\\\":\\\"COMMON\\\",\\\"title\\\":\\\"Oracle FLEXCUBE UBS12.0.3.5.2Login\\\",\\\"label\\\":\\\"User ID\\\",\\\"name\\\":\\\"User ID\\\",\\\"type\\\":\\\"Textbox\\\",\\\"locators\\\":[{\\\"id\\\":2755424,\\\"type\\\":\\\"CSSSELECTOR\\\",\\\"value\\\":\\\"#USERID\\\",\\\"altered\\\":false},{\\\"id\\\":2755425,\\\"type\\\":\\\"ID\\\",\\\"value\\\":\\\"USERID\\\",\\\"altered\\\":false},{\\\"id\\\":2755426,\\\"type\\\":\\\"NAME\\\",\\\"value\\\":\\\"USERID\\\",\\\"altered\\\":false},{\\\"id\\\":2755427,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"//input[@name\\\\u003d\\\\u0027USERID\\\\u0027]\\\",\\\"altered\\\":false},{\\\"id\\\":2755428,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"//*[@id\\\\u003d\\\\\\\"USERID\\\\\\\"]\\\",\\\"altered\\\":false},{\\\"id\\\":2755429,\\\"type\\\":\\\"CSSSELECTOR\\\",\\\"value\\\":\\\"input#USERID\\\",\\\"altered\\\":false},{\\\"id\\\":2755430,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027User ID\\\\u0027]/following::input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755431,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//h5[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027Login\\\\u0027]/following::input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755432,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027null\\\\u0027]/following::input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755433,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027Password\\\\u0027]/preceding::input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755434,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"]/preceding::input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755435,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027Theme\\\\u0027]/preceding::input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755436,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"//tr[2]//input\\\",\\\"altered\\\":false},{\\\"id\\\":2755437,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"/html/body/div[2]/div/form/table/tbody/tr[2]/td/div/input\\\",\\\"altered\\\":false}],\\\"htmlId\\\":\\\"USERID\\\",\\\"htmlName\\\":\\\"USERID\\\",\\\"sequence\\\":2,\\\"tag\\\":\\\"INPUT\\\",\\\"isMandatory\\\":false,\\\"isMRBElement\\\":false,\\\"password\\\":false,\\\"parentFrame\\\":\\\"\\\"},\\\"action\\\":\\\"CLICK\\\",\\\"data\\\":\\\"\\\",\\\"terminateOnError\\\":false,\\\"onFail\\\":false,\\\"onError\\\":false},{\\\"guiId\\\":\\\"727aece4-d6a2-4f09-8bf7-133e7f2e014b\\\",\\\"element\\\":{\\\"id\\\":478600,\\\"appId\\\":3915,\\\"functionId\\\":\\\"COMMON\\\",\\\"title\\\":\\\"Oracle FLEXCUBE UBS12.0.3.5.2Login\\\",\\\"label\\\":\\\"User ID\\\",\\\"name\\\":\\\"User ID\\\",\\\"type\\\":\\\"Textbox\\\",\\\"locators\\\":[{\\\"id\\\":2755424,\\\"type\\\":\\\"CSSSELECTOR\\\",\\\"value\\\":\\\"#USERID\\\",\\\"altered\\\":false},{\\\"id\\\":2755425,\\\"type\\\":\\\"ID\\\",\\\"value\\\":\\\"USERID\\\",\\\"altered\\\":false},{\\\"id\\\":2755426,\\\"type\\\":\\\"NAME\\\",\\\"value\\\":\\\"USERID\\\",\\\"altered\\\":false},{\\\"id\\\":2755427,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"//input[@name\\\\u003d\\\\u0027USERID\\\\u0027]\\\",\\\"altered\\\":false},{\\\"id\\\":2755428,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"//*[@id\\\\u003d\\\\\\\"USERID\\\\\\\"]\\\",\\\"altered\\\":false},{\\\"id\\\":2755429,\\\"type\\\":\\\"CSSSELECTOR\\\",\\\"value\\\":\\\"input#USERID\\\",\\\"altered\\\":false},{\\\"id\\\":2755430,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027User ID\\\\u0027]/following::input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755431,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//h5[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027Login\\\\u0027]/following::input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755432,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027null\\\\u0027]/following::input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755433,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027Password\\\\u0027]/preceding::input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755434,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"]/preceding::input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755435,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027Theme\\\\u0027]/preceding::input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755436,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"//tr[2]//input\\\",\\\"altered\\\":false},{\\\"id\\\":2755437,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"/html/body/div[2]/div/form/table/tbody/tr[2]/td/div/input\\\",\\\"altered\\\":false}],\\\"htmlId\\\":\\\"USERID\\\",\\\"htmlName\\\":\\\"USERID\\\",\\\"sequence\\\":2,\\\"tag\\\":\\\"INPUT\\\",\\\"isMandatory\\\":false,\\\"isMRBElement\\\":false,\\\"password\\\":false,\\\"parentFrame\\\":\\\"\\\"},\\\"action\\\":\\\"SETVALUE\\\",\\\"data\\\":\\\"USER\\\",\\\"terminateOnError\\\":false,\\\"onFail\\\":false,\\\"onError\\\":false},{\\\"guiId\\\":\\\"cbf92471-0f63-43b5-8b5a-2ee65690eae5\\\",\\\"element\\\":{\\\"id\\\":478601,\\\"appId\\\":3915,\\\"functionId\\\":\\\"COMMON\\\",\\\"title\\\":\\\"Oracle FLEXCUBE UBS12.0.3.5.2Login\\\",\\\"label\\\":\\\"Password\\\",\\\"name\\\":\\\"Password\\\",\\\"type\\\":\\\"PasswordInput\\\",\\\"locators\\\":[{\\\"id\\\":2755438,\\\"type\\\":\\\"CSSSELECTOR\\\",\\\"value\\\":\\\"#user_pwd\\\",\\\"altered\\\":false},{\\\"id\\\":2755439,\\\"type\\\":\\\"ID\\\",\\\"value\\\":\\\"user_pwd\\\",\\\"altered\\\":false},{\\\"id\\\":2755440,\\\"type\\\":\\\"NAME\\\",\\\"value\\\":\\\"user_pwd\\\",\\\"altered\\\":false},{\\\"id\\\":2755441,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"//input[@name\\\\u003d\\\\u0027user_pwd\\\\u0027]\\\",\\\"altered\\\":false},{\\\"id\\\":2755442,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"//*[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\"]\\\",\\\"altered\\\":false},{\\\"id\\\":2755443,\\\"type\\\":\\\"CSSSELECTOR\\\",\\\"value\\\":\\\"input#user_pwd\\\",\\\"altered\\\":false},{\\\"id\\\":2755444,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027Password\\\\u0027]/following::input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755445,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"]/following::input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755446,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027User ID\\\\u0027]/following::input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755447,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027Theme\\\\u0027]/preceding::input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755448,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//select[@id\\\\u003d\\\\\\\"IDCSS\\\\\\\" or @name\\\\u003d\\\\\\\"IDCSS1\\\\\\\"]/preceding::input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755449,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//input[@id\\\\u003d\\\\\\\"fc_sbmit\\\\\\\" or @name\\\\u003d\\\\\\\"submit\\\\\\\"]/preceding::input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755450,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"//tr[3]//input\\\",\\\"altered\\\":false},{\\\"id\\\":2755451,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"/html/body/div[2]/div/form/table/tbody/tr[3]/td/div/input\\\",\\\"altered\\\":false}],\\\"htmlId\\\":\\\"user_pwd\\\",\\\"htmlName\\\":\\\"user_pwd\\\",\\\"sequence\\\":3,\\\"tag\\\":\\\"INPUT\\\",\\\"isMandatory\\\":false,\\\"isMRBElement\\\":false,\\\"password\\\":false,\\\"parentFrame\\\":\\\"\\\"},\\\"action\\\":\\\"CLICK\\\",\\\"data\\\":\\\"\\\",\\\"terminateOnError\\\":false,\\\"onFail\\\":false,\\\"onError\\\":false},{\\\"guiId\\\":\\\"ce3b2ee7-81c1-45c5-afe0-03b7032faca8\\\",\\\"element\\\":{\\\"id\\\":478601,\\\"appId\\\":3915,\\\"functionId\\\":\\\"COMMON\\\",\\\"title\\\":\\\"Oracle FLEXCUBE UBS12.0.3.5.2Login\\\",\\\"label\\\":\\\"Password\\\",\\\"name\\\":\\\"Password\\\",\\\"type\\\":\\\"PasswordInput\\\",\\\"locators\\\":[{\\\"id\\\":2755438,\\\"type\\\":\\\"CSSSELECTOR\\\",\\\"value\\\":\\\"#user_pwd\\\",\\\"altered\\\":false},{\\\"id\\\":2755439,\\\"type\\\":\\\"ID\\\",\\\"value\\\":\\\"user_pwd\\\",\\\"altered\\\":false},{\\\"id\\\":2755440,\\\"type\\\":\\\"NAME\\\",\\\"value\\\":\\\"user_pwd\\\",\\\"altered\\\":false},{\\\"id\\\":2755441,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"//input[@name\\\\u003d\\\\u0027user_pwd\\\\u0027]\\\",\\\"altered\\\":false},{\\\"id\\\":2755442,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"//*[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\"]\\\",\\\"altered\\\":false},{\\\"id\\\":2755443,\\\"type\\\":\\\"CSSSELECTOR\\\",\\\"value\\\":\\\"input#user_pwd\\\",\\\"altered\\\":false},{\\\"id\\\":2755444,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027Password\\\\u0027]/following::input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755445,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"]/following::input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755446,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027User ID\\\\u0027]/following::input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755447,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027Theme\\\\u0027]/preceding::input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755448,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//select[@id\\\\u003d\\\\\\\"IDCSS\\\\\\\" or @name\\\\u003d\\\\\\\"IDCSS1\\\\\\\"]/preceding::input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755449,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//input[@id\\\\u003d\\\\\\\"fc_sbmit\\\\\\\" or @name\\\\u003d\\\\\\\"submit\\\\\\\"]/preceding::input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755450,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"//tr[3]//input\\\",\\\"altered\\\":false},{\\\"id\\\":2755451,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"/html/body/div[2]/div/form/table/tbody/tr[3]/td/div/input\\\",\\\"altered\\\":false}],\\\"htmlId\\\":\\\"user_pwd\\\",\\\"htmlName\\\":\\\"user_pwd\\\",\\\"sequence\\\":3,\\\"tag\\\":\\\"INPUT\\\",\\\"isMandatory\\\":false,\\\"isMRBElement\\\":false,\\\"password\\\":false,\\\"parentFrame\\\":\\\"\\\"},\\\"action\\\":\\\"SETVALUE\\\",\\\"data\\\":\\\"user0\\\",\\\"terminateOnError\\\":false,\\\"onFail\\\":false,\\\"onError\\\":false}]}],\\\"testStep\\\":{\\\"testBotId\\\":\\\"11371\\\",\\\"testRunId\\\":25020,\\\"testDataGroupId\\\":\\\"testbot_02759\\\",\\\"sequence\\\":1,\\\"mode\\\":\\\"GUI\\\",\\\"stepIteration\\\":1,\\\"screenShotOption\\\":1,\\\"clearSession\\\":true}}\",\n"
		 * + "  \"host\": {\n" +
		 * "    \"callBackUri\": \"http://192.168.17.178:8080/api/public/25020/execution/response\",\n"
		 * + "    \"token\": \"\"\n" + "  }\n" + "}";
		 * 
		 * ExecuteTaskRequest request = JsonUtils.fromJson(jsonrequest,
		 * ExecuteTaskRequest.class); String data = request.getData(); TestData bot =
		 * JsonUtils.fromJson(data, TestData.class); // When ExecutorBlockOutput result
		 * = botActionsExecutor.executeActionSequence(mockApplication,
		 * bot.getBlocks().get(0));
		 * 
		 * // Then assertNotNull(result); assertFalse(result.getActions().isEmpty());
		 * assertEquals(1, result.getActions().size());
		 * 
		 * 
		 */}

	@Disabled
	@Order(4)
	void testExecute_ConditionalAction() {
		/*
		 * 
		 * String jsonrequest = "{\n" + "  \"commandId\": 15610,\n" +
		 * "  \"taskId\": 24542,\n" + "  \"type\": \"botexecute\",\n" +
		 * "  \"plugin\": \"com.yethi.tenjin.selenium.TenjinSeleniumPlugin\",\n" +
		 * "  \"data\": \"{\\\"utilityActions\\\":{\\\"LogOut\\\":[],\\\"Login\\\":[],\\\"Recover\\\":[]},\\\"testBotId\\\":\\\"187271\\\",\\\"application\\\":{\\\"id\\\":1043,\\\"name\\\":\\\"FlexCube12Demo\\\",\\\"type\\\":\\\"WEB\\\",\\\"adapter\\\":\\\"flexcube12\\\",\\\"browser\\\":\\\"MICROSOFT EDGE\\\",\\\"url\\\":\\\"http://192.168.2.13:7001/FCJNeoWeb/LoginServlet\\\",\\\"pauseTime\\\":0,\\\"launchPlatform\\\":\\\"LOCAL\\\"},\\\"credentials\\\":{\\\"userName\\\":\\\"YETHIUSER170\\\",\\\"password\\\":\\\"Tenjin@123\\\",\\\"autLoginType\\\":\\\"maker\\\"},\\\"function\\\":{\\\"id\\\":6373,\\\"name\\\":\\\"Clear_User\\\",\\\"code\\\":\\\"CLRU\\\",\\\"menuPath\\\":\\\"CLRU\\\",\\\"loginRequired\\\":true},\\\"blocks\\\":[{\\\"actions\\\":[{\\\"guiId\\\":\\\"e58ada75-3626-4419-912f-3c22f3859f3d\\\",\\\"element\\\":{},\\\"action\\\":\\\"WHILE\\\",\\\"conditionType\\\":\\\"ITERATION\\\",\\\"actionType\\\":\\\"CONDITIONAL\\\",\\\"data\\\":\\\"4\\\",\\\"testStepRunActionId\\\":\\\"e58ada75-3626-4419-912f-3c22f3859f323\\\",\\\"childTestStepRunActions\\\":[{\\\"guiId\\\":\\\"11e6a213-4761-47fb-98c0-c2809def9370\\\",\\\"element\\\":{\\\"id\\\":478600,\\\"appId\\\":3915,\\\"functionId\\\":\\\"COMMON\\\",\\\"title\\\":\\\"Oracle FLEXCUBE UBS12.0.3.5.2Login\\\",\\\"label\\\":\\\"User ID\\\",\\\"name\\\":\\\"User ID\\\",\\\"type\\\":\\\"Textbox\\\",\\\"locators\\\":[{\\\"id\\\":2755424,\\\"type\\\":\\\"CSSSELECTOR\\\",\\\"value\\\":\\\"#USERID\\\",\\\"altered\\\":false},{\\\"id\\\":2755425,\\\"type\\\":\\\"ID\\\",\\\"value\\\":\\\"USERID\\\",\\\"altered\\\":false},{\\\"id\\\":2755426,\\\"type\\\":\\\"NAME\\\",\\\"value\\\":\\\"USERID\\\",\\\"altered\\\":false},{\\\"id\\\":2755427,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"//input[@name\\\\u003d\\\\u0027USERID\\\\u0027]\\\",\\\"altered\\\":false},{\\\"id\\\":2755428,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"//*[@id\\\\u003d\\\\\\\"USERID\\\\\\\"]\\\",\\\"altered\\\":false},{\\\"id\\\":2755429,\\\"type\\\":\\\"CSSSELECTOR\\\",\\\"value\\\":\\\"input#USERID\\\",\\\"altered\\\":false},{\\\"id\\\":2755430,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027User ID\\\\u0027]/following::input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755431,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//h5[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027Login\\\\u0027]/following::input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755432,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027null\\\\u0027]/following::input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755433,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027Password\\\\u0027]/preceding::input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755434,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"]/preceding::input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755435,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027Theme\\\\u0027]/preceding::input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755436,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"//tr[2]//input\\\",\\\"altered\\\":false},{\\\"id\\\":2755437,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"/html/body/div[2]/div/form/table/tbody/tr[2]/td/div/input\\\",\\\"altered\\\":false}],\\\"htmlId\\\":\\\"USERID\\\",\\\"htmlName\\\":\\\"USERID\\\",\\\"sequence\\\":2,\\\"tag\\\":\\\"INPUT\\\",\\\"isMandatory\\\":false,\\\"isMRBElement\\\":false,\\\"password\\\":false,\\\"parentFrame\\\":\\\"\\\"},\\\"action\\\":\\\"CLICK\\\",\\\"data\\\":\\\"\\\",\\\"terminateOnError\\\":false,\\\"onFail\\\":false,\\\"onError\\\":false},{\\\"guiId\\\":\\\"727aece4-d6a2-4f09-8bf7-133e7f2e014b\\\",\\\"element\\\":{\\\"id\\\":478600,\\\"appId\\\":3915,\\\"functionId\\\":\\\"COMMON\\\",\\\"title\\\":\\\"Oracle FLEXCUBE UBS12.0.3.5.2Login\\\",\\\"label\\\":\\\"User ID\\\",\\\"name\\\":\\\"User ID\\\",\\\"type\\\":\\\"Textbox\\\",\\\"locators\\\":[{\\\"id\\\":2755424,\\\"type\\\":\\\"CSSSELECTOR\\\",\\\"value\\\":\\\"#USERID\\\",\\\"altered\\\":false},{\\\"id\\\":2755425,\\\"type\\\":\\\"ID\\\",\\\"value\\\":\\\"USERID\\\",\\\"altered\\\":false},{\\\"id\\\":2755426,\\\"type\\\":\\\"NAME\\\",\\\"value\\\":\\\"USERID\\\",\\\"altered\\\":false},{\\\"id\\\":2755427,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"//input[@name\\\\u003d\\\\u0027USERID\\\\u0027]\\\",\\\"altered\\\":false},{\\\"id\\\":2755428,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"//*[@id\\\\u003d\\\\\\\"USERID\\\\\\\"]\\\",\\\"altered\\\":false},{\\\"id\\\":2755429,\\\"type\\\":\\\"CSSSELECTOR\\\",\\\"value\\\":\\\"input#USERID\\\",\\\"altered\\\":false},{\\\"id\\\":2755430,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027User ID\\\\u0027]/following::input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755431,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//h5[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027Login\\\\u0027]/following::input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755432,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027null\\\\u0027]/following::input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755433,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027Password\\\\u0027]/preceding::input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755434,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"]/preceding::input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755435,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027Theme\\\\u0027]/preceding::input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755436,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"//tr[2]//input\\\",\\\"altered\\\":false},{\\\"id\\\":2755437,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"/html/body/div[2]/div/form/table/tbody/tr[2]/td/div/input\\\",\\\"altered\\\":false}],\\\"htmlId\\\":\\\"USERID\\\",\\\"htmlName\\\":\\\"USERID\\\",\\\"sequence\\\":2,\\\"tag\\\":\\\"INPUT\\\",\\\"isMandatory\\\":false,\\\"isMRBElement\\\":false,\\\"password\\\":false,\\\"parentFrame\\\":\\\"\\\"},\\\"action\\\":\\\"SETVALUE\\\",\\\"data\\\":\\\"USER\\\",\\\"terminateOnError\\\":false,\\\"onFail\\\":false,\\\"onError\\\":false},{\\\"guiId\\\":\\\"cbf92471-0f63-43b5-8b5a-2ee65690eae5\\\",\\\"element\\\":{\\\"id\\\":478601,\\\"appId\\\":3915,\\\"functionId\\\":\\\"COMMON\\\",\\\"title\\\":\\\"Oracle FLEXCUBE UBS12.0.3.5.2Login\\\",\\\"label\\\":\\\"Password\\\",\\\"name\\\":\\\"Password\\\",\\\"type\\\":\\\"PasswordInput\\\",\\\"locators\\\":[{\\\"id\\\":2755438,\\\"type\\\":\\\"CSSSELECTOR\\\",\\\"value\\\":\\\"#user_pwd\\\",\\\"altered\\\":false},{\\\"id\\\":2755439,\\\"type\\\":\\\"ID\\\",\\\"value\\\":\\\"user_pwd\\\",\\\"altered\\\":false},{\\\"id\\\":2755440,\\\"type\\\":\\\"NAME\\\",\\\"value\\\":\\\"user_pwd\\\",\\\"altered\\\":false},{\\\"id\\\":2755441,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"//input[@name\\\\u003d\\\\u0027user_pwd\\\\u0027]\\\",\\\"altered\\\":false},{\\\"id\\\":2755442,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"//*[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\"]\\\",\\\"altered\\\":false},{\\\"id\\\":2755443,\\\"type\\\":\\\"CSSSELECTOR\\\",\\\"value\\\":\\\"input#user_pwd\\\",\\\"altered\\\":false},{\\\"id\\\":2755444,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027Password\\\\u0027]/following::input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755445,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"]/following::input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755446,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027User ID\\\\u0027]/following::input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755447,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027Theme\\\\u0027]/preceding::input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755448,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//select[@id\\\\u003d\\\\\\\"IDCSS\\\\\\\" or @name\\\\u003d\\\\\\\"IDCSS1\\\\\\\"]/preceding::input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755449,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//input[@id\\\\u003d\\\\\\\"fc_sbmit\\\\\\\" or @name\\\\u003d\\\\\\\"submit\\\\\\\"]/preceding::input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755450,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"//tr[3]//input\\\",\\\"altered\\\":false},{\\\"id\\\":2755451,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"/html/body/div[2]/div/form/table/tbody/tr[3]/td/div/input\\\",\\\"altered\\\":false}],\\\"htmlId\\\":\\\"user_pwd\\\",\\\"htmlName\\\":\\\"user_pwd\\\",\\\"sequence\\\":3,\\\"tag\\\":\\\"INPUT\\\",\\\"isMandatory\\\":false,\\\"isMRBElement\\\":false,\\\"password\\\":false,\\\"parentFrame\\\":\\\"\\\"},\\\"action\\\":\\\"CLICK\\\",\\\"data\\\":\\\"\\\",\\\"terminateOnError\\\":false,\\\"onFail\\\":false,\\\"onError\\\":false},{\\\"guiId\\\":\\\"ce3b2ee7-81c1-45c5-afe0-03b7032faca8\\\",\\\"element\\\":{\\\"id\\\":478601,\\\"appId\\\":3915,\\\"functionId\\\":\\\"COMMON\\\",\\\"title\\\":\\\"Oracle FLEXCUBE UBS12.0.3.5.2Login\\\",\\\"label\\\":\\\"Password\\\",\\\"name\\\":\\\"Password\\\",\\\"type\\\":\\\"PasswordInput\\\",\\\"locators\\\":[{\\\"id\\\":2755438,\\\"type\\\":\\\"CSSSELECTOR\\\",\\\"value\\\":\\\"#user_pwd\\\",\\\"altered\\\":false},{\\\"id\\\":2755439,\\\"type\\\":\\\"ID\\\",\\\"value\\\":\\\"user_pwd\\\",\\\"altered\\\":false},{\\\"id\\\":2755440,\\\"type\\\":\\\"NAME\\\",\\\"value\\\":\\\"user_pwd\\\",\\\"altered\\\":false},{\\\"id\\\":2755441,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"//input[@name\\\\u003d\\\\u0027user_pwd\\\\u0027]\\\",\\\"altered\\\":false},{\\\"id\\\":2755442,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"//*[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\"]\\\",\\\"altered\\\":false},{\\\"id\\\":2755443,\\\"type\\\":\\\"CSSSELECTOR\\\",\\\"value\\\":\\\"input#user_pwd\\\",\\\"altered\\\":false},{\\\"id\\\":2755444,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027Password\\\\u0027]/following::input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755445,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//input[@id\\\\u003d\\\\\\\"USERID\\\\\\\" or @name\\\\u003d\\\\\\\"USERID\\\\\\\" or @title\\\\u003d\\\\\\\"User ID\\\\\\\"]/following::input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755446,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027User ID\\\\u0027]/following::input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755447,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//label[normalize-space(text()) and normalize-space(.)\\\\u003d\\\\u0027Theme\\\\u0027]/preceding::input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755448,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//select[@id\\\\u003d\\\\\\\"IDCSS\\\\\\\" or @name\\\\u003d\\\\\\\"IDCSS1\\\\\\\"]/preceding::input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755449,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\".//input[@id\\\\u003d\\\\\\\"fc_sbmit\\\\\\\" or @name\\\\u003d\\\\\\\"submit\\\\\\\"]/preceding::input[@id\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @name\\\\u003d\\\\\\\"user_pwd\\\\\\\" or @title\\\\u003d\\\\\\\"Password\\\\\\\"][1]\\\",\\\"altered\\\":false},{\\\"id\\\":2755450,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"//tr[3]//input\\\",\\\"altered\\\":false},{\\\"id\\\":2755451,\\\"type\\\":\\\"XPATH\\\",\\\"value\\\":\\\"/html/body/div[2]/div/form/table/tbody/tr[3]/td/div/input\\\",\\\"altered\\\":false}],\\\"htmlId\\\":\\\"user_pwd\\\",\\\"htmlName\\\":\\\"user_pwd\\\",\\\"sequence\\\":3,\\\"tag\\\":\\\"INPUT\\\",\\\"isMandatory\\\":false,\\\"isMRBElement\\\":false,\\\"password\\\":false,\\\"parentFrame\\\":\\\"\\\"},\\\"action\\\":\\\"SETVALUE\\\",\\\"data\\\":\\\"user0\\\",\\\"terminateOnError\\\":false,\\\"onFail\\\":false,\\\"onError\\\":false}],\\\"element\\\":{},\\\"action\\\":\\\"WHILE\\\",\\\"data\\\":\\\"2\\\",\\\"terminateOnError\\\":false,\\\"onFail\\\":false,\\\"onError\\\":false}]}],\\\"testStep\\\":{\\\"testBotId\\\":\\\"9302\\\",\\\"testRunId\\\":24542,\\\"testDataGroupId\\\":\\\"testbot_02097\\\",\\\"sequence\\\":1,\\\"mode\\\":\\\"GUI\\\",\\\"stepIteration\\\":1,\\\"screenShotOption\\\":1,\\\"clearSession\\\":true}}\",\n"
		 * + "  \"host\": {\n" +
		 * "    \"callBackUri\": \"http://192.168.17.178:8080/api/public/24542/execution/response\",\n"
		 * + "    \"token\": \"\"\n" + "  }\n" + "}";
		 * 
		 * ExecuteTaskRequest request = JsonUtils.fromJson(jsonrequest,
		 * ExecuteTaskRequest.class); String data = request.getData(); TestData bot =
		 * JsonUtils.fromJson(data, TestData.class);
		 * 
		 * ActionControlStatus controlStatus = new ActionControlStatus();
		 * 
		 * List<ExecutorActionOutput> outputs = new ArrayList<>(); ExecutorBlockOutput
		 * blockOutput = new ExecutorBlockOutput();
		 * 
		 * ExecutorBlockOutput result =
		 * botActionsExecutor.processActions(bot.getBlocks().get(0).getActions(),
		 * outputs, blockOutput, mockApplication, mockBlock, mockActionExecutor,
		 * controlStatus, request.getAesKey());
		 * 
		 * assertNotNull(result); assertEquals(1, result.getActions().size());
		 * 
		 */}

}
