package com.yethi.tenjin.objectmapper;

import org.json.JSONObject;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yethi.tenjin.CloudPlatform;
import com.yethi.tenjin.Device;

public class CloudObjectTestForOnline {

	public static void main(String[] args) {
		
		String data ="{\r\n"
				+ "  \"testBotId\": 0,\r\n"
				+ "  \"application\": {\r\n"
				+ "    \"appId\": \"15c98c89-731c-4ed3-8a28-1c5ecdfa69a0\",\r\n"
				+ "    \"name\": \"NEW APPLICATION\",\r\n"
				+ "    \"createdBy\": \"22b01a1b-9e2c-46db-8348-0e48e6564c92\",\r\n"
				+ "    \"platformId\": \"web\",\r\n"
				+ "    \"url\": \"http://192.168.16.137/applications/new?platform=web\",\r\n"
				+ "    \"webApp\": false,\r\n"
				+ "    \"browser\": \"edge-80.0\"\r\n"
				+ "  },\r\n"
				+ "  \"blocks\": [\r\n"
				+ "    {\r\n"
				+ "      \"actions\": [\r\n"
				+ "        {\r\n"
				+ "          \"actionId\": \"5330235f-037a-4c22-a6bd-9966f3803cbe\",\r\n"
				+ "          \"action\": \"click\",\r\n"
				+ "          \"sequence\": 1,\r\n"
				+ "          \"resolvedElement\": {\r\n"
				+ "            \"elementId\": \"0e08b3a1-96ec-4e36-a32a-41995431d3b1\",\r\n"
				+ "            \"label\": \"username\",\r\n"
				+ "            \"primaryLocator\": {\r\n"
				+ "              \"type\": \"cssSelector\",\r\n"
				+ "              \"value\": \"html body div#root div.MuiGrid-root.jss2.MuiGrid-container div.MuiGrid-root.jss3.MuiGrid-item.MuiGrid-grid-xs-12.MuiGrid-grid-md-7 div.jss4.jss3 div.MuiGrid-root.jss5.MuiGrid-container.MuiGrid-justify-content-xs-center div.MuiGrid-root.MuiGrid-item.MuiGrid-grid-xs-12.MuiGrid-grid-sm-12.MuiGrid-grid-md-6.MuiGrid-grid-lg-6.MuiGrid-grid-xl-4 div.MuiGrid-root.MuiGrid-container div.MuiGrid-root.jss15.MuiGrid-item.MuiGrid-grid-xs-12 form div.MuiGrid-root.MuiGrid-container.MuiGrid-spacing-xs-2 div.MuiGrid-root.MuiGrid-item.MuiGrid-grid-xs-12 div.MuiFormControl-root.MuiTextField-root..jss21.jss27.undefined.MuiFormControl-fullWidth div.MuiInputBase-root.MuiOutlinedInput-root.MuiInputBase-fullWidth.Mui-focused.Mui-focused.MuiInputBase-formControl input.MuiInputBase-input.MuiOutlinedInput-input\"\r\n"
				+ "            },\r\n"
				+ "            \"locators\": [\r\n"
				+ "              {\r\n"
				+ "                \"type\": \"xpath\",\r\n"
				+ "                \"value\": \"/html/body/div/div/div[1]/div/div[2]/div/div/div[3]/form/div/div[1]/div/div/input\"\r\n"
				+ "              },\r\n"
				+ "              {\r\n"
				+ "                \"type\": \"absoluteXpath\",\r\n"
				+ "                \"value\": \"/html/body/div/div/div[1]/div/div[2]/div/div/div[3]/form/div/div[1]/div/div/input\"\r\n"
				+ "              },\r\n"
				+ "              {\r\n"
				+ "                \"type\": \"coordinates\",\r\n"
				+ "                \"value\": \"(195,238)\"\r\n"
				+ "              },\r\n"
				+ "              {\r\n"
				+ "                \"type\": \"dimension\",\r\n"
				+ "                \"value\": \"(359,49)\"\r\n"
				+ "              }\r\n"
				+ "            ],\r\n"
				+ "            \"elementClass\": \"TEXTBOX\",\r\n"
				+ "            \"xpath\": \"/html/body/div/div/div[1]/div/div[2]/div/div/div[3]/form/div/div[1]/div/div/input\",\r\n"
				+ "            \"password\": false,\r\n"
				+ "            \"tag\": \"INPUT\",\r\n"
				+ "            \"sequence\": 1,\r\n"
				+ "            \"screen\": {\r\n"
				+ "              \"logicalName\": \"Sign in | TenjinOnline\",\r\n"
				+ "              \"title\": \"Sign in | TenjinOnline\",\r\n"
				+ "              \"root\": true,\r\n"
				+ "              \"identifier\": \"root\",\r\n"
				+ "              \"type\": \"Document\",\r\n"
				+ "              \"locator\": {\r\n"
				+ "                \"type\": \"uri\",\r\n"
				+ "                \"value\": \"http://192.168.16.137/signin\"\r\n"
				+ "              },\r\n"
				+ "              \"path\": \"\",\r\n"
				+ "              \"uri\": \"http://192.168.16.137/signin\",\r\n"
				+ "              \"dimension\": \"(696,1296)\"\r\n"
				+ "            }\r\n"
				+ "          },\r\n"
				+ "          \"testStepRunActionId\": \"771399ce-9857-4f90-ac5c-f9f3369c6055\",\r\n"
				+ "          \"executionControl\": \"STOP_ON_FAIL\",\r\n"
				+ "          \"isDisabled\": false,\r\n"
				+ "          \"actionTimeout\": 0,\r\n"
				+ "          \"implicitWait\": 0,\r\n"
				+ "          \"index\": 1\r\n"
				+ "        }\r\n"
				+ "      ]\r\n"
				+ "    }\r\n"
				+ "  ],\r\n"
				+ "  \"device\": {\r\n"
				+ "    \"platformName\": \"web\",\r\n"
				+ "    \"cloudDevice\": false,\r\n"
				+ "    \"cloudBrowser\": true,\r\n"
				+ "    \"cloudProviderName\": \"Browser Stack\",\r\n"
				+ "    \"os\": \"Windows 8.1\",\r\n"
				+ "    \"browser\": \"edge\",\r\n"
				+ "    \"browserVersion\": \"80.0\"\r\n"
				+ "  },\r\n"
				+ "  \"deviceFarm\": {\r\n"
				+ "    \"id\": 1902,\r\n"
				+ "    \"deviceFarmId\": \"b4420ccf-da13-46b4-a2e7-b93333509175\",\r\n"
				+ "    \"providerName\": \"Browser Stack\",\r\n"
				+ "    \"userName\": \"keerthi_X6C3TV\",\r\n"
				+ "    \"apiKey\": \"P9ZcKZz8vVR1AkWaVZjZ\",\r\n"
				+ "    \"projectId\": \"9ddd4ca7-db32-4700-9dd3-43bedfe56466\",\r\n"
				+ "    \"projectKey\": \"RS4\"\r\n"
				+ "  }\r\n"
				+ "}";
		
		ObjectMapper mapper=new ObjectMapper();
		try {
			JSONObject js=new JSONObject(data);
			Device pf1=mapper.readValue(js.get("device").toString(), Device.class);
			CloudPlatform pf=mapper.readValue(js.get("deviceFarm").toString(), CloudPlatform.class);
			System.err.println(pf);
		} catch (JsonMappingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (JsonProcessingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

}
