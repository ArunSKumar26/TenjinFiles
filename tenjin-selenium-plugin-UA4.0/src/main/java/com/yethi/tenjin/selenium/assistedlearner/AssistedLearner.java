package com.yethi.tenjin.selenium.assistedlearner;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.openqa.selenium.By;

import com.yethi.tenjin.Location;
import com.yethi.tenjin.Locator;
import com.yethi.tenjin.LocatorType;
import com.yethi.tenjin.TestObject;
import com.yethi.tenjin.agent.learner.GuiLearner;
import com.yethi.tenjin.agent.learner.Learner;
import com.yethi.tenjin.agent.learner.MRBLearner;
import com.yethi.tenjin.agent.selenium.utils.CommonUtils;
import com.yethi.tenjin.automation.sessions.SessionRegistry;
import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.sdk.adapter.Application;
import com.yethi.tenjin.sdk.exceptions.BridgeException;
import com.yethi.tenjin.sdk.providers.impl.DefaultElementProvider;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskResponse;
import com.yethi.tenjin.selenium.tasks.TaskHelper;
import com.yethi.tenjin.selenium.utils.SwitchToTargetContext;
import com.yethi.tenjin.utilities.JsonUtils;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class AssistedLearner {

	private TaskHelper helper;

	public ExecuteTaskResponse learn(String data) {

		AssistedLearnerRequest request = JsonUtils.fromJson(data, AssistedLearnerRequest.class);

		ExecuteTaskResponse response;
		try {
			List<Location> locations = new ArrayList<>();

			if (!CommonUtils.hasLength(request.getXpath())) {
				throw new IllegalArgumentException("Please provide valid data!");
			}

			helper = (TaskHelper) SessionRegistry.getRegisteredObject();

			log.info("Started learning {} screen.", request.getScreenName());

			List<TestObject> elements = null;

			if (request.getElementsXpathList() == null || request.getElementsXpathList().isEmpty()) {

				elements = this.learnScreen(request.getPagePath(), request.getXpath(), helper.getApplication(),
						request.getCommand());
			} else {

				elements = this.learnScreen(request.getPagePath(), request.getXpath(), request.getElementsXpathList(),
						helper.getApplication());
			}

			List<TestObject> learnedElements = elements.stream().filter(t -> !(t.isMRBElement()))
					.collect(Collectors.toList());

			Location location = new Location();
			location.setTitle(request.getScreenName());
			location.setPath(request.getPagePath());
			Locator locator = new Locator();
			
			if (request.getXpath().contains("shadow-root")) {
				
				locator.setType(LocatorType.CSSSELECTOR);
				
				locator.setValue(request.getXpath());
				
			} else {
				
				locator.setType(LocatorType.XPATH);
				
				locator.setValue(request.getXpath());
				
			}
			
			location.setLocator(locator);
			location.setElements(learnedElements);
			String functionId = helper.getFunction().getId() != null ? helper.getFunction().getId()
					: helper.getFunction().getFunctionId();
			location.setFunctionId(functionId);
			location.setAppId(helper.getAut().getAppId());
			location.setType("page");
			locations.add(location);

			List<TestObject> tableElements = elements.stream().filter(t -> (t.isMRBElement()))
					.collect(Collectors.toList());

			if (!tableElements.isEmpty()) {

				MRBLearner tableLearner = new MRBLearner();

				for (TestObject testObject : tableElements) {

					Location loc = tableLearner.learn(helper.getApplication(), testObject);

					if (loc == null)
						continue;

					loc.setPath(request.getPagePath());
					String functionId1 = helper.getFunction().getId() != null ? helper.getFunction().getId()
							: helper.getFunction().getFunctionId();
					loc.setFunctionId(functionId1);
					loc.setAppId(helper.getAut().getAppId());
					loc.setSequence(locations.size() - 1);
					loc.setType(testObject.getType());
					locations.add(loc);
				}
			}

			response = new ExecuteTaskResponse();
			response.setResult(ActionResult.S);

			String outputData = JsonUtils.toJson(locations);
			response.setData(outputData);
			response.setTaskId(helper.getTaskId());

		} catch (Exception e) {
			log.error(e.getMessage());
			response = new ExecuteTaskResponse();
			response.setResult(ActionResult.F);
			response.setRemarks("Internal error please contact Tenjin support.");
			response.setTaskId(helper.getTaskId());
		}

		return response;
	}

	private List<TestObject> learnScreen(String parentFrame, String wrapper, Application application,
			String learnerType) throws BridgeException {

		SwitchToTargetContext switchToContext = new SwitchToTargetContext();
		switchToContext.switchToContext(application.getDriver(), parentFrame);

		GuiLearner learner = new Learner(application);

		if (learnerType.equalsIgnoreCase("LEARN_WRAPPER")) {
			return learner.learn(parentFrame, wrapper);
		} else {
			List<TestObject> ele = new ArrayList<>();
			TestObject obj = learner.captureElement(parentFrame, wrapper);
			ele.add(obj);
			return ele;
		}
	}

	private List<TestObject> learnScreen(String parentFrame, String wrapper, List<String> elementsXpath,
			Application application) throws BridgeException {
		
//		modified for finding element before/after switching to frame ends
		
		SwitchToTargetContext switchToContext = new SwitchToTargetContext();
		application.getDriver().switchTo().defaultContent();
		try {
			if(wrapper.contains(">")) {
				new DefaultElementProvider().locateElementByPath(application.getDriver(), wrapper, null);
			} else {
				application.getDriver().findElement(By.xpath(wrapper));
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			switchToContext.switchToContext(application.getDriver(), parentFrame);
		}
	
//		modified for finding element before/after switching to frame ends
		
		GuiLearner learner = new Learner(application);

		return learner.learn(parentFrame, wrapper, elementsXpath);

	}

}
