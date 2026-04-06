package com.yethi.tenjin.appium.util;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class RequestBuilder {

	public JSONObject post(String url, String requestBody, String action) {

		JSONObject json = null;

		RestTemplate restTemplate = new RestTemplate();

		HttpHeaders headers = new HttpHeaders();

		headers.setContentType(MediaType.APPLICATION_JSON);

		HttpEntity<String> request = null;

		if (requestBody != null) {
			request = new HttpEntity<>(requestBody, headers);
		} else {
			request = new HttpEntity<>(headers);
		}

		try {
			ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, request, String.class);

			json = new JSONObject(response.getBody());

			if (response.getStatusCode() == HttpStatus.OK) {
				json.put("status", "0");
				log.debug("{} : action performed successfully & fetched following data {} ", action, json);
			} else {
				log.error("Error while performing action {}.",
						action + ". Enable debug mode for more data and information.");
			}

		} catch (HttpServerErrorException e) {
			log.error("Error {} ", e.getMessage());
			json = new JSONObject();
			json.put("status", "12");
			json.put("message", getErrorMessageFromException(e));
			json.put("value", "Error while performing the action " + action);
		}

		return json;
	}

	public JSONObject put(String url, String requestBody, String action) {

		JSONObject json = null;

		RestTemplate restTemplate = new RestTemplate();

		HttpHeaders headers = new HttpHeaders();

		headers.setContentType(MediaType.APPLICATION_JSON);

		HttpEntity<String> request = null;

		if (requestBody != null) {
			request = new HttpEntity<>(requestBody, headers);
		} else {
			request = new HttpEntity<>(headers);
		}

		try {
			ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.PUT, request, String.class);

			json = new JSONObject(response.getBody());

			if (response.getStatusCode() == HttpStatus.OK) {
				json.put("status", "0");
				log.debug("{} : action performed successfully & fetched following data {} ", action, json);

			} else {
				log.error("Error while performing action {}.",
						action + ". Enable debug mode for more data and information.");
			}

		} catch (HttpServerErrorException e) {
			log.error("Error {} ", e.getMessage());
			json = new JSONObject();
			json.put("status", "12");
			json.put("message", getErrorMessageFromException(e));
			json.put("value", "Error while performing the action " + action);
		}

		return json;
	}

	public JSONObject post(String url, String requestBody, String headerName, String headerValue) {

		JSONObject json = null;

		RestTemplate restTemplate = new RestTemplate();

		HttpHeaders headers = new HttpHeaders();

		headers.setContentType(MediaType.APPLICATION_JSON);

		headers.set(headerName, headerValue);

		HttpEntity<String> request = null;

		if (requestBody != null) {
			request = new HttpEntity<>(requestBody, headers);
		} else {
			request = new HttpEntity<>(headers);
		}

		ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, request, String.class);

		json = new JSONObject(response.getBody());

		if (response.getStatusCode() == HttpStatus.OK) {
			log.debug("action performed successfully & fetched following data {} ", json);
		} else {
			log.error("Error while performing action {}. Enable debug mode for more data and information.");
		}

		return json;
	}

	public JSONArray postnew(String url, String requestBody, String headerName, String headerValue) {

		JSONArray json = null;

		RestTemplate restTemplate = new RestTemplate();

		HttpHeaders headers = new HttpHeaders();

		headers.setContentType(MediaType.APPLICATION_JSON);
		headers.set(headerName, headerValue);

		HttpEntity<String> request = null;

		if (requestBody != null) {
			request = new HttpEntity<>(requestBody, headers);
		} else {
			request = new HttpEntity<>(headers);
		}

		ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, request, String.class);

		json = new JSONArray(response.getBody());

		if (response.getStatusCode() == HttpStatus.OK) {
			log.debug("action performed successfully & fetched following data {} ", json);
		} else {
			log.error("Error while performing action {}. Enable debug mode for more data and information.");
		}

		return json;
	}

	public String getErrorMessageFromException(HttpServerErrorException e) {

		String message = null;

		@SuppressWarnings("deprecation")
		JsonParser parser = new JsonParser();

		String msg = e.getMessage().replace("500 Internal Server Error: ", "").trim();

		try {
			@SuppressWarnings("deprecation")
			JsonElement arr = parser.parse(msg);

			message = arr.getAsJsonArray().get(0).getAsJsonObject().get("value").getAsJsonObject().get("message")
					.toString();

			if (message.contains(
					"java.lang.IllegalArgumentException: SendKeysModel: The mandatory field 'text' is not present in JSON")
					|| message.contains("org.json.JSONException: No value for text")) {
				message = "Cannot input empty value";
			} else {
				message = "Issue while performign the action";
			}

		} catch (Exception ex) {
			message = "Issue while performing the action " + ex.getMessage();
		}

		return message;
	}

	public JSONObject get(String url, String action) {

		JSONObject json = null;

		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);

		HttpEntity<String> request = new HttpEntity<>(headers);

		RestTemplate restTemplate = new RestTemplate();

		ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, request, String.class);

		
		json = new JSONObject(response.getBody());
//		if (response.getStatusCode() == HttpStatus.OK) {
//			json = new JSONObject(response.getBody());
//			json.put("status", "0");
//			log.debug("{}", action, " : acton performed successfully & fetched the following data {}", json);
//
//		} else {
//			log.error("Error while performing action {}.",
//					action + ". Enable debug mode for more data and information.");
//		}

		return json;
	}

	public void delete(String url, String action) {

		JSONObject json = null;

		HttpHeaders headers = new HttpHeaders();

		headers.setContentType(MediaType.APPLICATION_JSON);

		HttpEntity<String> request = new HttpEntity<>(headers);

		RestTemplate restTemplate = new RestTemplate();

		ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.DELETE, request, String.class);

		if (response.getStatusCode() == HttpStatus.OK) {
			json = new JSONObject(response.getBody());
			log.info("{} : action perfomed successfully. Enable debug mode for more data and information.", action);
			log.debug("{}", action, " : Action performed successfully", json);

		} else {
			log.error("Error while performing action {}.",
					action + ". Enable debug mode for more data and information.");
		}
	}

	public String convertObjectJson(Object obj) {

		ObjectMapper mapper = new ObjectMapper();

		String json = null;

		try {
			json = mapper.writeValueAsString(obj);
			log.debug("Converted " + obj.getClass() + " to JSON format " + json);

		} catch (JsonProcessingException e) {
			log.error("Not able to convert " + obj.getClass() + " to the json format.");
		}

		return json;
	}

	public JSONObject postSource(String string, String seconContext) {

		JSONObject jsonResponse = null;

		RestTemplate restTemplate = new RestTemplate();

		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);

		HttpEntity<String> request = null;

		if (seconContext != null) {
			request = new HttpEntity<>(seconContext, headers);
		} else {
			request = new HttpEntity<>(headers);
		}

		ResponseEntity<String> response = restTemplate.exchange(string, HttpMethod.POST, request, String.class);

		jsonResponse = new JSONObject(response.getBody());

//		if (response.getStatusCode() == HttpStatus.OK) {
//			log.info("action perfomed successfully. Enable debug mode for more data and information.");
//			log.debug("action performed successfully & fetched following data {} ", jsonResponse);
//		} else {
//			log.error("Error while performing action {}. Enable debug mode for more data and information.");
//		}

		return jsonResponse;
	}

}
