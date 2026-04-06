package com.yethi.tenjin.tasks.service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;

import javax.annotation.Nonnull;

import org.apache.commons.lang3.RandomStringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import com.yethi.tenjin.Locator;
import com.yethi.tenjin.LocatorType;
import com.yethi.tenjin.ResolvedScreen;
import com.yethi.tenjin.sdk.tasks.models.BotActionRequest;
import com.yethi.tenjin.sdk.tasks.models.EventRequest;
import com.yethi.tenjin.sdk.tasks.models.ResolvedElement;
import com.yethi.tenjin.sdk.tasks.models.Screen;
import com.yethi.tenjin.sdk.tasks.models.TestBotActionRequest;
import com.yethi.tenjin.sdk.tasks.models.UnresolvedElement;
import com.yethi.tenjin.sdk.tasks.models.UnresolvedScreen;
import com.yethi.tenjin.utilities.AES;
import com.yethi.tenjin.utilities.AgentProperties;
import com.yethi.tenjin.utilities.AgentSingletonUtill;
import com.yethi.tenjin.utilities.JsonUtils;
import com.yethi.tenjin.utilities.RSA;

import lombok.extern.slf4j.Slf4j;

@Slf4j

@Service
public class ExtentionLearner {

	private RequestBuilder requestBuilder = new RequestBuilder();

	private ModelMapper modelMapper = new ModelMapper();

	AES aes = new AES();

	RSA rsa = new RSA();

	public String parentActionId;

	public String getParentActionId() {
		return parentActionId;
	}

	public void setParentActionId(String parentActionId) {
		this.parentActionId = parentActionId;
	}

	/**
	 * 
	 * @param UnresolvedElementRequestlist
	 * @param functionId
	 * @return
	 */

	@SuppressWarnings("unchecked")
	public JSONObject getResolveElementList(List<UnresolvedElement> UnresolvedElementRequestlist, String functionId) {

		/**
		 * calling Metadataservice to resolve the element
		 */

		String requestBody;

		String gatewayHostName = AgentSingletonUtill.getInstance().getGatewayHostName();

		String headerName = "X-INS-ID";
		String instanceId = AgentProperties.getProperty("tenjin.instanceid");
		// functionId = "1b00ba9f-de0b-4b62-ae0f-b9a1565c813d";

		String serverHostName = AgentProperties.getProperty("tenjin.host"); // AgentSingletonUtill.getInstance().getServerHostName();

		String url = serverHostName + "/api/public/functions/" + functionId + "/elements/resolve/bulkresolve";
		/**
		 * added for the encryption logic for the learnt data
		 */

		String aesKey = RandomStringUtils.randomAlphabetic(16);

		aes.setKey(aesKey);

		String strrsa = rsa.encryptData(aesKey);

		for (UnresolvedElement ele : UnresolvedElementRequestlist) {

			if (ele.getData() != null && !ele.getData().isEmpty()) {

				ele.setData(aes.encryptData(ele.getData()));

				// ele.setRsadata(strrsa);

			}

		}

		JSONArray response = null;

		/**
		 * Converting Request object to JSON format
		 */

		requestBody = JsonUtils.toJson(UnresolvedElementRequestlist);

		log.info("Sending Unresolved Element to MetadatService");

		try {
			// instanceId = "yeth-test";
			try {
				// url =
				// "https://ad4c0053919c942b68281b446d60094d-1520686732.ap-south-1.elb.amazonaws.com:8090";
				response = requestBuilder.postnew(url, requestBody, headerName, instanceId);
			} catch (Exception e) {

				e.printStackTrace();
			}

		} catch (ResourceAccessException e) {

			log.error("Failed while sending data to MetadataService");

			String message = "Gateway ip address is null or Agent is not registered. Error:" + e.getMessage();

			log.error(message);

		} catch (Exception e) {

			log.error("Failed while sending data to MetadataService");

			String message = "Gateway ip address is null or Agent is not registered. Error:" + e.getMessage();

			log.error(message);

		}

		List<ResolvedElement> resolvedElementRespList = new ArrayList<ResolvedElement>();

		try {

			for (int i = 0; i < response.length(); i++) {

				ResolvedElement resolvedElement = JsonUtils.fromJson(response.get(i).toString(), ResolvedElement.class);

				resolvedElement.setAction(UnresolvedElementRequestlist.get(i).getAction());

				resolvedElement.setData(UnresolvedElementRequestlist.get(i).getData());

				resolvedElementRespList.add(resolvedElement);
			}

		} catch (Exception e) {

		}

		return getBotActionsList(resolvedElementRespList, UnresolvedElementRequestlist);

	}

	/**
	 * 
	 * @param resolvedElementRespList
	 * @param unresolvedElementRequestlist
	 * @return
	 */

	public JSONObject getBotActionsList(List<ResolvedElement> resolvedElementRespList,
			List<UnresolvedElement> unresolvedElementRequestlist) {

		List<BotActionRequest> botActions = new ArrayList<BotActionRequest>();

		int i = 0;

		for (ResolvedElement resolveElement : resolvedElementRespList) {

			int sequence = unresolvedElementRequestlist.get(i).getSequence();

			BotActionRequest botAction = new BotActionRequest();

			UUID uuid = UUID.randomUUID();

			String actionId = uuid.toString();

			botAction.setActionId(actionId);
			// added for the parent action
			botAction.setParentActionId(this.getParentActionId());

			botAction.setAction(resolveElement.getAction().toLowerCase().equals("setvalue") ? "setValue"
					: resolveElement.getAction().toLowerCase());

			botAction.setData(resolveElement.getData());

			botAction.setSequence(sequence);

			botAction.setResolvedElement(resolveElement);

			botActions.add(botAction);

			i++;
		}

		return sendTestBot(botActions);
	}

	/**
	 * 
	 * @param botActionsRequest
	 * @return
	 */

	public JSONObject sendTestBot(List<BotActionRequest> botActionsRequest) {

		/*
		 * Sending data to TestBuilder Service
		 */

		String url, requestBody;

		TestBotActionRequest testBotActionRequest = new TestBotActionRequest();

		testBotActionRequest.setTestBotId(AgentSingletonUtill.getInstance().getBotId());

		testBotActionRequest.setTestBotName(AgentSingletonUtill.getInstance().getBotName());

		testBotActionRequest.setSessionId(AgentSingletonUtill.getInstance().getLearningSessionId());

		/**
		 * adding encryption logic
		 */
		String aesKey = rsa.getEncryptedAesKey();
		testBotActionRequest.setData(aesKey);

		testBotActionRequest.setActions(botActionsRequest);

		// String gatewayHostName =
		// AgentSingletonUtill.getInstance().getGatewayHostName();

		String headerName = "X-INS-ID";

		String instanceId = AgentProperties.getProperty("tenjin.instanceid");// AgentSingletonUtill.getInstance().getInstanceId();

		String serverHostName = AgentProperties.getProperty("tenjin.host");// AgentSingletonUtill.getInstance().getServerHostName();

		url = serverHostName + "/api/public/testbots/webactions";

		requestBody = JsonUtils.toJson(testBotActionRequest);

		log.debug("Request body for TestBotAction --> " + requestBody);

		JSONObject response = requestBuilder.post(url, requestBody, headerName, instanceId);

		log.debug("Response body for TestBotAction --> " + response);

		return response;

	}

	/**
	 * 
	 * @param eventsRequest
	 * @param functionId
	 * @return
	 */

	private List<BotActionRequest> getBotActions(List<EventRequest> eventsRequest, String functionId) {

		String url;

		String requestBody;

		List<BotActionRequest> botActions = new ArrayList<BotActionRequest>();

		BotActionRequest botAction = new BotActionRequest();

		String action, data;

		String recSessionId = AgentSingletonUtill.getInstance().getLearningSessionId();

		int sequence = 1;

		for (EventRequest request : eventsRequest) {

			UnresolvedElement req = modelMapper.map(request.getElement(), UnresolvedElement.class);

			if (req.getLabel() != null) {

				req.setLabel(req.getLabel().trim());

			}
			if (req.getText() != null) {

				req.setText(req.getText().trim());

			}
			if (req.getElementClass() != null) {

				req.setElementClass(req.getElementClass().toUpperCase());

			}

			req.setPrimaryLocator(new Locator(LocatorType.CSSSELECTOR, request.getElement().getCssSelector(), false));

			LinkedHashSet<Locator> locators = new LinkedHashSet<>();

			if (request.getElement().getId() != null && !request.getElement().getId().trim().isEmpty()) {

				locators.add(new Locator(LocatorType.ID, request.getElement().getId(), false));

			}
			if (request.getElement().getXpath() != null && !request.getElement().getXpath().trim().isEmpty()) {

				locators.add(new Locator(LocatorType.XPATH, request.getElement().getXpath(), false));

			}
			if (request.getElement().getAbsoluteXpath() != null
					&& !request.getElement().getAbsoluteXpath().trim().isEmpty()) {

				locators.add(new Locator(LocatorType.ABSOLUTEXPATH, request.getElement().getAbsoluteXpath(), false));

			}

			if (request.getElement().getIndicesXpath() != null
					&& !request.getElement().getIndicesXpath().trim().isEmpty()) {

				locators.add(new Locator(LocatorType.XPATH, request.getElement().getIndicesXpath(), false));

			}

			if (request.getElement().getXpaths() != null && !request.getElement().getXpaths().isEmpty()) {

				for (String val : request.getElement().getXpaths()) {

					locators.add(new Locator(LocatorType.XPATH, val, false));

				}
			}
			if (request.getElement().getCoordinates() != null
					&& !request.getElement().getCoordinates().trim().isEmpty()) {

				locators.add(new Locator(LocatorType.COORDINATES, request.getElement().getCoordinates(), false));

			}

			if (request.getElement().getDimension() != null && !request.getElement().getDimension().trim().isEmpty()) {

				locators.add(new Locator(LocatorType.DIMENSION, request.getElement().getDimension(), false));

			}

			req.setLocators(locators);

			String options = request.getElement().getOptions();

			req.setOptions(options);

			req.setSequence(sequence);

			Screen screenRequest = request.getElement().getScreen();

			UnresolvedScreen unresolvedScreen = modelMapper.map(screenRequest, UnresolvedScreen.class);

			if (screenRequest.getTitle().isEmpty()) {

				unresolvedScreen.setTitle(screenRequest.getLogicalName());

			}

			Locator screenLocator = new Locator(LocatorType.URI, screenRequest.getUri(), false);

			unresolvedScreen.setRoot(screenRequest.getIsRoot());

			unresolvedScreen.setLocator(screenLocator);

			unresolvedScreen.setFunctionId(functionId);

			req.setScreen(unresolvedScreen);

			/**
			 * calling Metadataservice to resolve the element
			 */

			String gatewayHostName = "";

			String headerName = "X-INS-ID";

			String instanceId = "";

			String serverHostName = "";

			url = requestBuilder.buildApiUrl("http://" + serverHostName,
					"/api/public/functions/" + functionId + "/elements/resolve");

			@Nonnull
			JSONObject response = null;

			/**
			 * Converting Request object to JSON format
			 */

			requestBody = JsonUtils.toJson(req);

			log.debug("Request body for unresolved Element --> " + requestBody);

			log.info("Sending Unresolved Element to MetadatService");

			try {

				response = requestBuilder.post(url, requestBody, headerName, instanceId);

			} catch (ResourceAccessException e) {

				log.error("Failed while sending data to MetadataService");

				String message = "Gateway ip address  console is null or Agent is not registered. Error:"
						+ e.getMessage();

				log.error(message);

			}
			ResolvedElement resolvedElementResp = new ResolvedElement();

			resolvedElementResp = JsonUtils.fromJson(response.toString(), ResolvedElement.class);

			UUID uuid = UUID.randomUUID();

			String actionId = uuid.toString();

			action = request.getAction();

			data = request.getData();

			botAction.setActionId(actionId);

			botAction.setAction(action);

			botAction.setData(data);

			botAction.setSequence(sequence);

			ResolvedElement resolvedElement = resolvedElementResp;

			ResolvedScreen resolvedScreen = modelMapper.map(resolvedElementResp.getScreen(), ResolvedScreen.class);

			resolvedElement.setScreen(resolvedScreen);

			botAction.setResolvedElement(resolvedElement);

			botActions.add(botAction);
		}

		return botActions;
	}

	/**
	 * 
	 * @param eventsRequestList
	 * @return
	 */

	public JSONObject getUnResolveElementList(List<EventRequest> eventsRequestList) {

		String functionName = AgentSingletonUtill.getInstance().getFunctionName();

		String recSessionId = AgentSingletonUtill.getInstance().getLearningSessionId();

		LinkedList<UnresolvedElement> UnresolvedElementRequestlist = new LinkedList<UnresolvedElement>();

		int sequence = 1;

		for (EventRequest eventRequest : eventsRequestList) {

			try {
				if (eventRequest.getElement().getElementClass() != null
						&& eventRequest.getElement().getElementClass().equalsIgnoreCase("select")) {

					eventRequest.getElement().setElementClass("LIST");

				}

			} catch (Exception e) {

				String msg = "Not able to get element's type of :: " + eventRequest.getElement().getLabel();

				log.error(msg);

			}

			UnresolvedElement unResolveElementRequest = modelMapper.map(eventRequest.getElement(),
					UnresolvedElement.class);

			if (unResolveElementRequest.getLabel() != null) {

				unResolveElementRequest.setLabel(unResolveElementRequest.getLabel().trim());

			}

			if (unResolveElementRequest.getText() != null) {

				unResolveElementRequest.setText(unResolveElementRequest.getText().trim());

			}

			if (unResolveElementRequest.getElementClass() != null) {

				unResolveElementRequest.setElementClass(unResolveElementRequest.getElementClass().toUpperCase());

			}
			unResolveElementRequest.setPrimaryLocator(
					new Locator(LocatorType.CSSSELECTOR, eventRequest.getElement().getCssSelector(), false));

			unResolveElementRequest.setAction(eventRequest.getAction());

			unResolveElementRequest.setData(eventRequest.getData());

			LinkedHashSet<Locator> locators = new LinkedHashSet<>();

			if (eventRequest.getElement().getListSelectPath() != null
					&& !eventRequest.getElement().getListSelectPath().trim().isEmpty()) {

				locators.add(new Locator(LocatorType.XPATH, eventRequest.getElement().getListSelectPath(), false));

			}

			if (eventRequest.getElement().getId() != null && !eventRequest.getElement().getId().trim().isEmpty()) {

				locators.add(new Locator(LocatorType.ID, eventRequest.getElement().getId(), false));

			}

			if (eventRequest.getElement().getXpath() != null
					&& !eventRequest.getElement().getXpath().trim().isEmpty()) {

				//locators.add(new Locator(LocatorType.XPATH, eventRequest.getElement().getXpath(), false));

			}

			if (eventRequest.getElement().getAbsoluteXpath() != null
					&& !eventRequest.getElement().getAbsoluteXpath().trim().isEmpty()) {

				locators.add(
						new Locator(LocatorType.ABSOLUTEXPATH, eventRequest.getElement().getAbsoluteXpath(), false));

			}

			if (eventRequest.getElement().getIndicesXpath() != null
					&& !eventRequest.getElement().getIndicesXpath().trim().isEmpty()) {

				locators.add(new Locator(LocatorType.XPATH, eventRequest.getElement().getIndicesXpath(), false));

			}

			if (eventRequest.getElement().getXpaths() != null && !eventRequest.getElement().getXpaths().isEmpty()) {

				for (String val : eventRequest.getElement().getXpaths()) {

					locators.add(new Locator(LocatorType.XPATH, val, false));
				}
			}

			if (eventRequest.getElement().getCoordinates() != null
					&& !eventRequest.getElement().getCoordinates().trim().isEmpty()) {

				locators.add(new Locator(LocatorType.COORDINATES, eventRequest.getElement().getCoordinates(), false));

			}

			if (eventRequest.getElement().getDimension() != null
					&& !eventRequest.getElement().getDimension().trim().isEmpty()) {

				locators.add(new Locator(LocatorType.DIMENSION, eventRequest.getElement().getDimension(), false));

			}

			unResolveElementRequest
					.setLocators(locators.isEmpty() ? eventRequest.getElement().getLocators() : locators);
			if (locators != null)
				locators.addAll(eventRequest.getElement().getLocators());

			String options = eventRequest.getElement().getOptions();

			unResolveElementRequest.setOptions(options);

			unResolveElementRequest.setSequence(sequence);

			Screen screenRequest = eventRequest.getElement().getScreen();

			UnresolvedScreen unresolvedScreen = modelMapper.map(screenRequest, UnresolvedScreen.class);
			unresolvedScreen.setScreenshot(eventRequest.getElement().getScreenshot());
			if (screenRequest.getTitle().isEmpty()) {

				unresolvedScreen.setTitle(screenRequest.getLogicalName());

			}
			
			Locator screenLocator = new Locator(LocatorType.URI, screenRequest.getUri(), false);

			unresolvedScreen.setRoot(screenRequest.getIsRoot()!=null?screenRequest.getIsRoot():false);

			unresolvedScreen.setLocator(screenLocator);

			unresolvedScreen.setFunctionId(functionName);

			unResolveElementRequest.setScreen(unresolvedScreen);

			/**
			 * added code to over come the issue of radio button element recording
			 */

			try {

				log.info("Adding the unresolved element to list");

				if (unResolveElementRequest.getElementClass().equalsIgnoreCase("GenericWebElement")
						&& unResolveElementRequest.getElementClass().toLowerCase().contains("radio")) {

					int size = eventsRequestList.size();

					for (int i = 0; i <= size; i++) {

						if (unResolveElementRequest.getAction().equals("click")) {

							UnresolvedElementRequestlist.add(unResolveElementRequest);

							break;

						}
					}

				} else if (unResolveElementRequest.getElementClass().toLowerCase().contains("radio")
						|| unResolveElementRequest.getElementClass().equalsIgnoreCase("Checkbox")) {

					int size = eventsRequestList.size();

					for (int i = 0; i <= size; i++) {

						if (unResolveElementRequest.getAction().equalsIgnoreCase("click")) {

							UnresolvedElementRequestlist.add(unResolveElementRequest);

							break;
						}
					}

				} else {

					UnresolvedElementRequestlist.add(unResolveElementRequest);

				}

			} catch (Exception e) {

				log.error("Unable to add the unresolved element to list");

			}

			sequence++;
		}
		return getResolveElementList(UnresolvedElementRequestlist, functionName);

	}

}
