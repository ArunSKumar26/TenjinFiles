/**
 * 
 */
package com.yethi.tenjin.appium.sdk.bot.http;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.ParseException;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;

import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskResponse;
import com.yethi.tenjin.utilities.JsonUtils;

import lombok.extern.slf4j.Slf4j;

/**
 * @author yethi
 *
 */

@Slf4j
public class HttpClientService {

	private CloseableHttpClient httpClient;

	private RequestConfig requestConfig;

	/**
	 * 
	 */
	public HttpClientService() {

		this.httpClient = HttpClients.createDefault();

		this.requestConfig = RequestConfig.custom().setConnectionRequestTimeout(1000, TimeUnit.SECONDS).build();

	}

	/**
	 * 
	 * @param apiUrl
	 * @param taskResponse
	 * @throws ParseException
	 * @throws IOException
	 */
	public synchronized void postActionResult(String apiUrl, ExecuteTaskResponse taskResponse)
			throws ParseException, IOException {

		String jsonPayload = JsonUtils.toJson(taskResponse);

		try {

			HttpPost httpPost = new HttpPost(apiUrl);

			httpPost.setConfig(this.requestConfig);

			httpPost.setHeader("Content-Type", "application/json");

			httpPost.setEntity(new StringEntity(jsonPayload));

			try (CloseableHttpResponse response = httpClient.execute(httpPost)) {

				HttpEntity entity = response.getEntity();

				String responseString = EntityUtils.toString(entity);

				log.info(responseString);

			}

		} catch (IOException e) {

			log.error("Error performing HTTP POST {}", e);

			throw new IOException(e);

		}
	}

	/**
	 * 
	 */
	public void close() {
		try {
		
			httpClient.close();
		
		} catch (IOException e) {
		
			log.error(e.getMessage());
			
			Thread.currentThread().interrupt();
		
		}
	}
}
