package com.yethi.tenjin.selenium.utils;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.StringJoiner;
import java.util.UUID;
import java.util.stream.Collectors;

import org.json.JSONArray;
import org.json.JSONObject;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.yethi.tenjin.Locator;
import com.yethi.tenjin.LocatorType;
import com.yethi.tenjin.TestObject;
import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.sdk.tasks.models.ElementRequest;
import com.yethi.tenjin.selenium.tasks.models.ElementScreenshot;
import com.yethi.tenjin.utilities.AgentCommonUtils;
import com.yethi.tenjin.utilities.AgentProperties;
import com.yethi.tenjin.utilities.JsonUtils;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class SelfHealUtil {

	/**
	 * Calls AI for self-healing based on resolved element and current driver.
	 *
	 * @param resolvedEle   The element that needs to be healed.
	 * @param driver        The WebDriver instance used for interacting with the
	 *                      browser.
	 * @param elementAction
	 * @return Optional containing the healed WebElement if found, otherwise empty.
	 */
	public static Optional<WebElement> selfHealingCall(TestObject resolvedEle, WebDriver driver,
			ExecutorAction elementAction) {

		int count = 3;

		boolean found = false;
		while (count >= 1 && found == false) {
			try {
				// Step 1: Capture the element screenshot and dimensions

				ElementScreenshot metElement = getElementScreenshot(resolvedEle);

				if (metElement == null) {

					return Optional.empty(); // If no screenshot is captured, return empty

				}

				// Step 2: Set screenshot and dimension to the resolved element

				resolvedEle.setScreenshot(metElement.getScreenshot());

				resolvedEle.setDimension(metElement.getDimension());

				// Step 3: Capture the current screen elements from the driver

				List<WebElement> currentScreenEleList = getCurrentScreenElements(driver);
				Map<String, WebElement> currentScreenEleMap = new LinkedHashMap<>();
				currentScreenEleList.stream().forEach(s -> currentScreenEleMap.put(UUID.randomUUID().toString(), s));
				
				// Step 4: Capture the current screen screenshot

				String currentScreenShot = captureScreenshot(driver);

				// Step 5: Prepare current and learnt element JSON objects for the AI call

				JSONObject currElement = prepareCurrentElementJson(driver, currentScreenEleList, currentScreenShot,
						currentScreenEleMap);

				JSONObject learntElement = prepareLearntElementJson(resolvedEle);

				// Step 6: Call the AI for self-healing

				String serverHostName = AgentProperties.getProperty("tenjin.host");

			// String serverHostName = "http://192.168.16.98:8013";

				String url = serverHostName + "/api/ai/self_heal";

				JSONObject response = selfHealingApiCall(url, currElement, learntElement, elementAction);

				String healedEleId = response.getJSONObject("healed_elements").getString(resolvedEle.getElementId());

				WebElement healedEle = currentScreenEleMap.get(healedEleId);

				if (healedEle == null) {
					count--;

					log.info("Calling the Selfheal again ....{}", count - 2);
				} else {
					found = true;
				}

				// Step 7: Process the healed element from AI response
				// response.getJSONObject("healed_elements").length();
				if (found) {
					return processHealedElement(response, currentScreenEleList, resolvedEle, currentScreenShot, driver,
							currentScreenEleMap);
				}
			} catch (Exception e) {
				e.printStackTrace();
				count--;
				log.error("Exception in the AI processing call {}", e.getCause());
			}
		}
		return null;
	}

	/**
	 * Makes an API call to get the healed element from the AI service.
	 *
	 * @param url           The URL of the AI service.
	 * @param currElement   The current element data in JSON format.
	 * @param learntElement The learnt element data in JSON format.
	 * @param elementAction
	 * @return The response JSON containing the healed element details.
	 */
	private static JSONObject selfHealingApiCall(String url, JSONObject currElement, JSONObject learntElement,
			ExecutorAction elementAction) {

		JSONObject jsonRequest = new JSONObject();

		jsonRequest.put("runtime_data", currElement);

		jsonRequest.put("meta_data", learntElement);

		jsonRequest.put("run_id", elementAction.getTestStepRunActionId());

		return callSelfHealingApi(url, jsonRequest.toString());

	}

	/**
	 * Makes a POST request to the AI self-healing API and retrieves the response.
	 *
	 * @param url         The API endpoint.
	 * @param requestBody The request body as a JSON string.
	 * @return The response JSON from the API.
	 */
	public static JSONObject callSelfHealingApi(String url, String requestBody) {

		try {
			RestTemplate restTemplate = AgentCommonUtils.getRestTemplate();

			HttpHeaders headers = new HttpHeaders();

			headers.setContentType(MediaType.APPLICATION_JSON);

			HttpEntity<String> request = new HttpEntity<>(requestBody, headers);

			log.info("Calling AI for self-healing...");

			ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, request, String.class);

			return new JSONObject(response.getBody());

		} catch (Exception e) {

			log.error("Error calling self-healing API: {}", e.getMessage());

			return new JSONObject(); // Return an empty JSON object in case of error

		}
	}

	/**
	 * Processes the healed element after receiving the response from the AI
	 * service.
	 *
	 * @param response             The AI response containing the healed element
	 *                             details.
	 * @param currentScreenEleList The list of current screen elements.
	 * @param resolvedEle          The resolved element that needs healing.
	 * @param currentScreenShot    The screenshot of the current screen.
	 * @param driver               The WebDriver instance.
	 * @param currentScreenEleMap
	 * @return The healed element wrapped in an Optional.
	 */
	private static Optional<WebElement> processHealedElement(JSONObject response, List<WebElement> currentScreenEleList,
			TestObject resolvedEle, String currentScreenShot, WebDriver driver,
			Map<String, WebElement> currentScreenEleMap) {

		Optional<WebElement> healedEleList = Optional.empty();

		try {

			String healedEleId = response.getJSONObject("healed_elements").getString(resolvedEle.getElementId());

			WebElement healedEle = currentScreenEleMap.get(healedEleId);
			if (healedEle == null)
				return healedEleList;
			updateHealedElementMetadata(resolvedEle, healedEle, currentScreenShot, driver);

			healedEleList = Optional.of(healedEle);

			log.info("Element located using AI SelfHealing: " + healedEle.getTagName());

		} catch (Exception e) {

			log.error("Error processing healed element", e);

		}

		return healedEleList;
	}

	/**
	 * Updates the metadata of the healed element in the database.
	 *
	 * @param resolvedEle       The resolved element.
	 * @param healedEle         The healed WebElement.
	 * @param currentScreenShot The current screenshot to associate with the healed
	 *                          element.
	 * @param driver            The WebDriver instance used for interactions.
	 */
	public static void updateHealedElementMetadata(TestObject resolvedEle, WebElement healedEle,
			String currentScreenShot,
			WebDriver driver) { /*
								 * StringJoiner coordinateJoiner = new StringJoiner(",", "(", ")");
								 * 
								 * StringJoiner dimensionJoiner = new StringJoiner(",", "(", ")");
								 * 
								 * Rectangle rect = healedEle.getRect();
								 * 
								 * coordinateJoiner.add(String.valueOf(rect.getX())).add(String.valueOf(rect.
								 * getY()));
								 * 
								 * dimensionJoiner.add(String.valueOf(rect.getHeight())).add(String.valueOf(rect
								 * .getWidth()));
								 */
		// Locator positionLocator = new Locator(LocatorType.coordinates,
		// coordinateJoiner.toString(), false);

		// Locator dimensionLocator = new Locator(LocatorType.dimension,
		// dimensionJoiner.toString(), false);

		ElementRequest healedElementRequest = SeleniumLernerUtil.forHealedElement(healedEle, driver);

		resolvedEle.setXpath(healedElementRequest.getXpath());

		// removing the old xpath otherthan the coordinates and dimension
		resolvedEle.getLocators()
				.retainAll(resolvedEle.getLocators().stream()
						.filter(a -> (a.getType() == LocatorType.DIMENSION) || (a.getType() == LocatorType.COORDINATES))
						.collect(Collectors.toList()));

		// removing the current coordinates and dimensions
		healedElementRequest.getLocators()
				.removeAll(new LinkedList<>(healedElementRequest.getLocators().stream()
						.filter(a -> (a.getType() == LocatorType.DIMENSION || a.getType() == LocatorType.COORDINATES))
						.collect(Collectors.toList())));

		resolvedEle.getLocators().addAll(healedElementRequest.getLocators());

		resolvedEle.setPrimaryLocator(healedElementRequest.getPrimaryLocator());

		// Convert resolved element to JSON and update metadata

		String resolvedElementJson = JsonUtils.toJson(resolvedEle);

		// resolvedEle.setScreenshot(currentScreenShot); // Associate the screenshot

		// Send updated data to the metadata service

		sendUpdatedElementToMetadata(resolvedEle, resolvedElementJson);
	}

	/**
	 * Sends the updated healed element to the metadata service.
	 *
	 * @param resolvedEle         The resolved element.
	 * @param resolvedElementJson The JSON representation of the resolved element.
	 */
	private static void sendUpdatedElementToMetadata(TestObject resolvedEle, String resolvedElementJson) {

		try {
			String serverHostName = AgentProperties.getProperty("tenjin.host");

			String url = serverHostName + "/api/public/screens/" + resolvedEle.getScreen().getScreenId() + "/elements/"
					+ resolvedEle.getElementId();

			HttpHeaders headers = new HttpHeaders();

			headers.setContentType(MediaType.APPLICATION_JSON);

			HttpEntity<String> request = new HttpEntity<>(resolvedElementJson, headers);

			RestTemplate restTemplate = AgentCommonUtils.getRestTemplate();

			ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.PUT, request, String.class);

			log.info("Healed element metadata updated successfully.. ");

		} catch (Exception e) {

			log.error("Error while updating element metadata", e);

		}

	}

	/**
	 * Captures a screenshot for the resolved element.
	 *
	 * @param resolvedEle The resolved element whose screenshot is to be captured.
	 * @return The captured screenshot as an ElementScreenshot object.
	 */
	public static ElementScreenshot getElementScreenshot(TestObject resolvedEle) {

		String serverHostName = AgentProperties.getProperty("tenjin.host");

		String url = serverHostName + "/api/public/screens/" + resolvedEle.getScreen().getScreenId() + "/elements/"
				+ resolvedEle.getElementId() + "/screenshot?platform=web";
		try {

			return getScreenshot(url);

		} catch (Exception e) {

			log.error("Error while getting screenshot for failed element.", e);

			return null;
		}
	}

	/**
	 * Retrieves the screenshot from the given URL.
	 *
	 * @param url The URL to fetch the screenshot from.
	 * @return The ElementScreenshot object containing the screenshot data.
	 */
	public static ElementScreenshot getScreenshot(String url) {

		try {
			RestTemplate restTemplate = AgentCommonUtils.getRestTemplate();

			HttpHeaders headers = new HttpHeaders();

			headers.setContentType(MediaType.APPLICATION_JSON);
			String instanceid = AgentProperties.getProperty("tenjin.instanceid");
			headers.add("X-INS-ID", instanceid);
			HttpEntity<String> request = new HttpEntity<>(headers);

			ResponseEntity<ElementScreenshot> response = restTemplate.exchange(url, HttpMethod.GET, request,
					ElementScreenshot.class);

			return response.getStatusCode() == HttpStatus.OK ? response.getBody() : null;

		} catch (Exception e) {

			log.error("Error occurred while fetching screenshot: {}", e.getMessage());

			return null;

		}
	}

	/**
	 * 
	 * @param driver
	 * @return
	 */
	// Helper methods for capturing current screen elements, preparing JSON, etc.
	private static List<WebElement> getCurrentScreenElements(WebDriver driver) {

		// Get the current screen elements using the composite XPath

		List<WebElement> elements = driver.findElements(By.xpath(webElementIdentifierConstants.compositeXpath));

		if (elements.isEmpty()) {

			driver.switchTo().parentFrame();

			elements = driver.findElements(By.xpath(webElementIdentifierConstants.compositeXpath));

		}

		return elements;
	}

	/**
	 * 
	 * @param driver
	 * @return
	 */
	private static String captureScreenshot(WebDriver driver) {

		try {

			return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);

		} catch (Exception e) {

			log.error("Error capturing screenshot", e);

			return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64); // Retry

		}
	}

	/**
	 * 
	 * @param driver
	 * @param elements
	 * @param screenshot
	 * @param currentScreenEleMap
	 * @return
	 */
	private static JSONObject prepareCurrentElementJson(WebDriver driver, List<WebElement> elements, String screenshot,
			Map<String, WebElement> currentScreenEleMap) {

		JSONObject json = new JSONObject();

		JSONArray elementArray = new JSONArray();

		JavascriptExecutor js = (JavascriptExecutor) driver;

		long y_offset = (Long) js.executeScript("return window.scrollY;");

		long x_offset = (Long) js.executeScript("return window.scrollX;");

		currentScreenEleMap.entrySet().parallelStream().filter(a -> (a.getValue().isDisplayed() == true||a.getValue().isEnabled()))
				.forEach(s -> elementArray.put(new JSONObject().put("elementId", s.getKey())
						.put("coordinates",
								new JSONObject().put("x1", s.getValue().getRect().x + x_offset).put("y1",
										s.getValue().getRect().y - y_offset))
						.put("dimension", new JSONObject().put("width", s.getValue().getRect().width).put("height",
								s.getValue().getRect().height))));

		Dimension screenSize = driver.manage().window().getSize();
		
		json.put("screenshot", screenshot);

		json.put("driver_size",
				new JSONObject().put("width", screenSize.getWidth()).put("height", screenSize.getHeight()));

		json.put("dom_elements", elementArray);

		return json;

	}

	/**
	 * 
	 * @param resolvedEle
	 * @return
	 */
	private static JSONObject prepareLearntElementJson(TestObject resolvedEle) {
		JSONObject json = new JSONObject();
		JSONArray learntElementArray = new JSONArray();

		// Extract coordinates and dimensions using utility method
		Map<String, String[]> locatorValues = Map.of("coordinates", extractLocatorValue(resolvedEle, "COORDINATES"),
				"dimension", extractLocatorValue(resolvedEle, "DIMENSION"));

		learntElementArray.put(new JSONObject().put("elementId", resolvedEle.getElementId())
				.put("coordinates",
						new JSONObject().put("x1", locatorValues.get("coordinates")[0]).put("y1",
								locatorValues.get("coordinates")[1]))
				.put("dimension", new JSONObject().put("height", locatorValues.get("dimension")[0]).put("width",
						locatorValues.get("dimension")[1]))
				.put("elementClass", resolvedEle.getElementClass()));

		String[] learntScreenDim = resolvedEle.getDimension().replaceAll("[()]", "").split(",");

		json.put("screenshot", resolvedEle.getScreenshot())
				.put("driver_size", new JSONObject().put("width", learntScreenDim[1]).put("height", learntScreenDim[0]))
				.put("dom_elements", learntElementArray);

		return json;
	}

	// Utility method to simplify locator value extraction
	private static String[] extractLocatorValue(TestObject resolvedEle, String locatorType) {
		return resolvedEle.getLocators().stream().filter(locator -> locator.getType().toString().equals(locatorType))
				.map(locator -> locator.getValue().replaceAll("[()]", "").split(",")).findFirst()
				.orElse(new String[] { "0", "0" }); // Default values for safety
	}
}
