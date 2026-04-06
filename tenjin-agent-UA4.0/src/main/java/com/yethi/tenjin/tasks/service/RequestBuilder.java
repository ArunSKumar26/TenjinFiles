package com.yethi.tenjin.tasks.service;

import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.yethi.tenjin.sdk.tasks.models.TestBotActionRequest;
import com.yethi.tenjin.sdk.tasks.models.UnresolvedElement;
import com.yethi.tenjin.utilities.AgentCommonUtils;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class RequestBuilder {

	public String buildApiUrl(String string, String string2) {
		// TODO Auto-generated method stub
		return null;
	}

	public String convertObjectJson(TestBotActionRequest testBotActionRequest) {
		// TODO Auto-generated method stub
		return null;
	}

	public JSONObject post(String url, String requestBody, String headerName, String instanceId) {
		JSONObject json = null;
		try {
			RestTemplate restTemplate = AgentCommonUtils.getRestTemplate();
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			headers.set(headerName, instanceId);
			HttpEntity<String> request = null;
			if (requestBody != null) {
				request = new HttpEntity<>(requestBody, headers);
			} else {
				request = new HttpEntity<>(headers);
			}
			System.err.println(requestBody);
			ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, request, String.class);
			json = new JSONObject(response.getBody());
			if (response.getStatusCode() == HttpStatus.OK) {
				log.info("action perfomed successfully. Enable debug mode for more data and information.");
				log.debug("action performed successfully & fetched following data {} ", json);
			} else {
				log.error("error while performing action on an element");
			}
		} catch (Exception e) {
			// TODO: handle exception
		}
		return json;
	}

	public String convertObjectJson(UnresolvedElement req) {

		return null;
	}

	public String convertObjectJson(List<UnresolvedElement> unresolvedElementRequestlist) {
		// TODO Auto-generated method stub
		return null;
	}

	public JSONArray postnew(String url, String requestBody, String headerName, String instanceId) {

		JSONArray json = null;

		try {

			RestTemplate restTemplate = AgentCommonUtils.getRestTemplate();

			HttpHeaders headers = new HttpHeaders();

			headers.setContentType(MediaType.APPLICATION_JSON);

			headers.set(headerName, instanceId);

			HttpEntity<String> request = null;

			if (requestBody != null) {

				request = new HttpEntity<>(requestBody, headers);

			} else {

				request = new HttpEntity<>(headers);

			}

			ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, request, String.class);

			json = new JSONArray(response.getBody());

			if (response.getStatusCode() == HttpStatus.OK) {

				log.info("action perfomed successfully. Enable debug mode for more data and information.");

				log.debug("action performed successfully & fetched following data {} ", json);

			} else {

				log.error("error while performing action on an element");

			}
		} catch (Exception e) {
			// TODO: handle exception
		}
		return json;
	}

}
