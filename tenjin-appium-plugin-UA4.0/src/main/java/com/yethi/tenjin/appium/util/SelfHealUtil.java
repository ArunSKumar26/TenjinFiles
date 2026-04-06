package com.yethi.tenjin.appium.util;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.json.JSONArray;
import org.json.JSONObject;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.Platform;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebElement;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.google.gson.JsonObject;
import com.yethi.tenjin.Locator;
import com.yethi.tenjin.LocatorType;
import com.yethi.tenjin.TestObject;
import com.yethi.tenjin.appium.util.XPathGenerator.XPathVariants;
import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.sdk.tasks.models.ElementRequest;
import com.yethi.tenjin.utilities.AgentProperties;
import com.yethi.tenjin.utilities.JsonUtils;

import io.appium.java_client.AppiumDriver;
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
	public static Optional<WebElement> selfHealingCall(TestObject resolvedEle, AppiumDriver driver,
			ExecutorAction elementAction) {

		int count = 3;

		boolean found = false;
		while (count >= 1 && found == false) {
			try {
				// Step 1: Capture the element screenshot and dimensions

				String metElement = getElementScreenshot(resolvedEle);

				if (metElement == null) {

					return Optional.empty(); // If no screenshot is captured, return empty

				}

				// Step 2: Set screenshot and dimension to the resolved element
				JSONObject json = new JSONObject(metElement);

				resolvedEle.setScreenshot(json.getString("screenshot"));
				resolvedEle.setDimension(json.getString("dimension"));
				// resolvedEle.setDimension(metElement.getDimension());

				// Step 3: Capture the current screen elements from the driver
				
				List<WebElement> currentScreenEleList = getCurrentScreenElements(driver);
				currentScreenEleList = getCurrentScreenElements(driver);
				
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

				//String serverHostName = "http://192.168.16.98:8013";

				String url = serverHostName + "/api/ai/self_heal";

				JSONObject response = selfHealingApiCall(url, currElement, learntElement, elementAction);
				if (response.getJSONObject("healed_elements").isEmpty()) {
					return Optional.empty();
				}
				String healedEleId = response.getJSONObject("healed_elements").getString(resolvedEle.getElementId());
				log.info("Response fromAi{}", response);
				WebElement healedEle = currentScreenEleMap.get(healedEleId);
			
				if (healedEle == null) {
					count--;

					log.info("Calling the Selfheal again ....{}", count - 2);
				} else {
					found = true;
					
					log.info("Response fromAi element {} ", healedEleId);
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

		RestTemplate restTemplate = new RestTemplate();

		HttpHeaders headers = new HttpHeaders();

		headers.setContentType(MediaType.APPLICATION_JSON);

		HttpEntity<String> request = new HttpEntity<>(requestBody, headers);

		try {

			log.info("Calling AI for self-healing...");

			ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, request, String.class);

			return new JSONObject(response.getBody());

		} catch (HttpServerErrorException e) {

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
			TestObject resolvedEle, String currentScreenShot, AppiumDriver driver,
			Map<String, WebElement> currentScreenEleMap) {

		Optional<WebElement> healedEleList = Optional.empty();

		String healedEleId = response.getJSONObject("healed_elements").getString(resolvedEle.getElementId());

		WebElement healedEle = currentScreenEleMap.get(healedEleId);
		try {
			if (healedEle == null)
				return healedEleList;
			updateHealedElementMetadata(resolvedEle, healedEle, currentScreenShot, driver);

			healedEleList = Optional.of(healedEle);

			log.info("Element located using AI SelfHealing: " + healedEle.getTagName());

		} catch (Exception e) {

			log.error("Error processing healed element", e);
			healedEleList = Optional.of(healedEle);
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
			AppiumDriver driver) { /*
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

		ElementRequest healedElementRequest = forHealedElement(healedEle, driver, resolvedEle);

		resolvedEle.setXpath(healedElementRequest.getXpath());

		// removing the old xpath otherthan the coordinates and dimension
		/*
		 * resolvedEle.getLocators() .retainAll(resolvedEle.getLocators().stream()
		 * .filter(a -> (a.getType() == LocatorType.BOUNDS) || (a.getType() ==
		 * LocatorType.BOUNDS)) .collect(Collectors.toList()));
		 */

		// removing the current coordinates and dimensions
		/*
		 * healedElementRequest.getLocators() .removeAll(new
		 * LinkedList<>(healedElementRequest.getLocators().stream() .filter(a ->
		 * (a.getType() == LocatorType.DIMENSION || a.getType() ==
		 * LocatorType.COORDINATES)) .collect(Collectors.toList())));
		 */
		resolvedEle.setDimension(driver.manage().window().getSize().toString());
		resolvedEle.getLocators().removeAll(resolvedEle.getLocators());
		resolvedEle.getLocators().addAll(healedElementRequest.getLocators());

		resolvedEle.setPrimaryLocator(healedElementRequest.getPrimaryLocator());

		// Convert resolved element to JSON and update metadata
		resolvedEle.setLocatorsInfo(JsonUtils.toJson(resolvedEle.getLocators()));
		resolvedEle.setLocators(null);
		String resolvedElementJson = JsonUtils.toJson(resolvedEle);

		// resolvedEle.setScreenshot(currentScreenShot); // Associate the screenshot

		// Send updated data to the metadata service

		sendUpdatedElementToMetadata(resolvedEle, resolvedElementJson);
	}

	private static ElementRequest forHealedElement(WebElement healedEle, AppiumDriver driver, TestObject resolvedEle) {
		ElementRequest elemeResquest = new ElementRequest();
		try {
			// get the pagesource and send as argumrnt for the xpath generation
			List<String> xpaths = new XPathGenerator().generateXPaths(driver.getPageSource(), healedEle, driver,
					resolvedEle.getDeviceContext());
			LinkedHashSet<Locator> locators = new LinkedHashSet<>();
			elemeResquest.setLocators(locators);

			for (String locator : xpaths) {
				locators.add(new Locator(LocatorType.XPATH, locator));
			}
			if (driver.getCapabilities().getPlatformName() == Platform.ANDROID) {
				locators.add(new Locator(LocatorType.BOUNDS, healedEle.getAttribute("bounds")));
			} else {
				Rectangle rect = healedEle.getRect();
				int x = rect.getX();
				int y = rect.getY();
				int width = rect.getWidth();
				int height = rect.getHeight();
				String iosBounds = "[" + x + "," + y + "][" + (x + width) + "," + (y + height) + "]";
				locators.add(new Locator(LocatorType.BOUNDS, iosBounds));
			}
		} catch (Exception e) {

			e.printStackTrace();
		}
		return elemeResquest;
	}

	/**
	 * Sends the updated healed element to the metadata service.
	 *
	 * @param resolvedEle         The resolved element.
	 * @param resolvedElementJson The JSON representation of the resolved element.
	 */
	private static void sendUpdatedElementToMetadata(TestObject resolvedEle, String resolvedElementJson) {

		String serverHostName = AgentProperties.getProperty("tenjin.host");
		String instanceid = AgentProperties.getProperty("tenjin.instanceid");

		String url = serverHostName + "/api/public/element/" + resolvedEle.getElementId();

		HttpHeaders headers = new HttpHeaders();
		headers.set("X-INS-ID", instanceid);

		headers.setContentType(MediaType.APPLICATION_JSON);

		HttpEntity<String> request = new HttpEntity<>(resolvedElementJson, headers);

		RestTemplate restTemplate = new RestTemplate();

		try {

			ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.PUT, request, String.class);

			if (response.getStatusCode() == HttpStatus.OK) {
				log.info("Healed element metadata updated successfully.. ");
			} else {
				log.error("Healed element metadata updated failed.. ");
			}

		} catch (RestClientException e) {

			log.error("Error while updating element metadata", e);

		}

	}

	/**
	 * Captures a screenshot for the resolved element.
	 *
	 * @param resolvedEle The resolved element whose screenshot is to be captured.
	 * @return The captured screenshot as an ElementScreenshot object.
	 */
	public static String getElementScreenshot(TestObject resolvedEle) {
		try {
			String serverHostName = AgentProperties.getProperty("tenjin.host");

			String url = serverHostName + "/api/public/screens/" + resolvedEle.getScreenId() + "/elements/"
					+ resolvedEle.getElementId() + "/screenshot?platform=mobile";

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
	public static String getScreenshot(String url) {

		RestTemplate restTemplate = new RestTemplate();

		HttpHeaders headers = new HttpHeaders();
		String instanceid = AgentProperties.getProperty("tenjin.instanceid");
		headers.add("X-INS-ID", instanceid);

		headers.setContentType(MediaType.APPLICATION_JSON);

		HttpEntity<String> request = new HttpEntity<>(headers);

		try {

			ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, request, String.class);

			return response.getStatusCode() == HttpStatus.OK ? response.getBody() : null;

		} catch (RestClientException e) {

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
	private static List<WebElement> getCurrentScreenElements(AppiumDriver driver) {

		// Get the current screen elements using the composite XPath

		List<WebElement> elements = driver.findElements(By.xpath(
				"//android.widget.TextView|.//android.widget.Button|.//android.widget.EditText|.//android.widget.ImageButton|.//android.widget.ToggleButton|.//ndroid.widget.Spinner|.//android.widget.SeekBar|.//android.view.View|.//android.widget.CheckBox |.//android.widget.ImageView|.//android.widget.RadioButton|.//android.widget.Switch| //XCUIElementTypeButton  | //XCUIElementTypeTextField | //XCUIElementTypeSecureTextField | //XCUIElementTypeImage | //XCUIElementTypeTable | //XCUIElementTypeSwitch | //XCUIElementTypeCell | //XCUIElementTypeSlider | //XCUIElementTypePickerWheel | //XCUIElementTypeStepper | //XCUIElementTypeDatePicker"));

		return elements;
	}

	/**
	 * 
	 * @param driver
	 * @return
	 */
	private static String captureScreenshot(AppiumDriver driver) {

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
	private static JSONObject prepareCurrentElementJson(AppiumDriver driver, List<WebElement> elements,
			String screenshot, Map<String, WebElement> currentScreenEleMap) {

		JSONObject json = new JSONObject();

		JSONArray elementArray = new JSONArray();

		currentScreenEleMap.entrySet().parallelStream().filter(a -> a.getValue().isDisplayed() == true)
				.forEach(s -> elementArray.put(new JSONObject().put("elementId", s.getKey())
						.put("coordinates",
								new JSONObject().put("x1", s.getValue().getRect().x).put("y1",
										s.getValue().getRect().y))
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
		Map<String, String[]> locatorValues = Map.of("coordinates", extractLocatorValue(resolvedEle, "coordinates"),
				"dimension", extractLocatorValue(resolvedEle, "dimension"));

		learntElementArray.put(new JSONObject().put("elementId", resolvedEle.getElementId())
				.put("coordinates",
						new JSONObject().put("x1", locatorValues.get("coordinates")[0]).put("y1",
								locatorValues.get("coordinates")[1]))
				.put("dimension", new JSONObject().put("height", locatorValues.get("dimension")[1]).put("width",
						locatorValues.get("dimension")[0]))
				.put("elementClass", resolvedEle.getElementClass()));

		String[] learntScreenDim = resolvedEle.getDimension().replaceAll("\\[|\\]", "").split(",");

		json.put("screenshot", resolvedEle.getScreenshot())
				.put("driver_size", new JSONObject().put("width", learntScreenDim[0]).put("height", learntScreenDim[1]))
				.put("dom_elements", learntElementArray);

		return json;
	}

	// Utility method to simplify locator value extraction
	private static String[] extractLocatorValue(TestObject resolvedEle, String locatorType) {
		Pattern pattern = Pattern.compile("\\d+");
		Matcher matcher = pattern.matcher(resolvedEle.getBounds());
		int[] coords = new int[4];
		int i = 0;
		while (matcher.find() && i < 4) {
			coords[i++] = Integer.parseInt(matcher.group());
		}
		int x1 = coords[0], y1 = coords[1], x2 = coords[2], y2 = coords[3];
		if (locatorType.equals("coordinates")) {
			return new String[] { String.valueOf(x1), String.valueOf(y1) };
		} else if (locatorType.equals("dimension")) {
			return new String[] { String.valueOf(x2 - x1), String.valueOf(y2 - y1) };
		}
		return null;

	}
}
