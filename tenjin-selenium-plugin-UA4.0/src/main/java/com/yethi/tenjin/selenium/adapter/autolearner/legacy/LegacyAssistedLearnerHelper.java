package com.yethi.tenjin.selenium.adapter.autolearner.legacy;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import com.yethi.tenjin.Action;
import com.yethi.tenjin.Location;
import com.yethi.tenjin.Locator;
import com.yethi.tenjin.TestObject;
import com.yethi.tenjin.agent.learner.Learner;
import com.yethi.tenjin.agent.selenium.utils.ElementUtils;
import com.yethi.tenjin.agent.selenium.utils.IEBrowserElementUtils;
import com.yethi.tenjin.agent.selenium.utils.OtherBrowsersElementUtils;
import com.yethi.tenjin.executor.ActionType;
import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.executor.ExecutorActionOutput;
import com.yethi.tenjin.sdk.adapter.Application;
import com.yethi.tenjin.sdk.adapter.GuiApplication;
import com.yethi.tenjin.sdk.exceptions.AutException;
import com.yethi.tenjin.sdk.exceptions.LearnerException;
import com.yethi.tenjin.sdk.exceptions.LocationLearningSkippedException;
import com.yethi.tenjin.selenium.executor.ActionExecutor;
import com.yethi.tenjin.selenium.executor.impl.ActionExecutorImpl;
import com.yethi.tenjin.sessions.BrowserType;

import lombok.extern.slf4j.Slf4j;

/**
 * This is the helper class to handle assisted learning actions on screen for
 * Legacy Autolearn.
 * 
 * @author Virupaksha.VT
 *
 */

@Slf4j
public abstract class LegacyAssistedLearnerHelper extends FunctionLearner {

	private Application application;

	protected LegacyAssistedLearnerHelper(Application application) {
		super(application);
		this.application = application;
	}

	/**
	 * Handles the assisted learning by identifying element based on element pre_
	 * learning or post_ learning of screen and also elements will be identify based
	 * on attributes.
	 * 
	 * @param Location
	 * @param String   (Stage 'pre_' or 'post_')
	 */
	public final void performAssistedLearning(Location currentLocation, String stage,
			List<LocationLearningResult> learntLocations) {

		try {

			this.preAssistedLearning();

			if (assistedLearningData != null && !assistedLearningData.isEmpty()) {

				List<ExecutorAction> actions = null;

				actions = ((stage.equals("pre_")) || (stage.equals("eol_")))
						? assistedLearningData.get(stage + currentLocation.getTitle())
						: assistedLearningData.get(currentLocation.getTitle());

				if (actions != null && !actions.isEmpty()) {

					log.info("Found {} fields to input on this screen", actions.size());

					List<TestObject> testObjects = this
							.getElements(stage, this.application, currentLocation, learntLocations)
							.orElseThrow(LearnerException::new);

					this.performActions(this.application, currentLocation, actions, testObjects, stage);
				}
			}

			this.postAssistedLearning();

		} catch (LocationLearningSkippedException e) {

			log.error("Assisted action of location {} is skipped beacuse of {}", currentLocation.getTitle(),
					e.getMessage());
			throw new LocationLearningSkippedException(e.getMessage());

		} catch (Exception e) {
			log.error("Assisted action of location {} is failed beacuse of {}", currentLocation.getTitle(),
					e.getMessage());
			currentLocation.setElements(new ArrayList<>());
			throw new LearnerException("Assisted action of location " + currentLocation.getTitle() + " is failed");
		}
	}

	private Optional<List<TestObject>> getElements(String stage, Application application, Location currentLocation,
			List<LocationLearningResult> learntLocations) {

		if (stage.equals("pre_")) {

			return Optional.of(getAllTestObjectsForScreen(application));

		} else {

			if (!currentLocation.isIndexLocation()) {

				Optional<LocationLearningResult> location = learntLocations.stream()
						.filter(l -> l.getLocation().getTitle().equals(currentLocation.getTitle())).findAny();

				if (location.isPresent()) {
					return Optional.of(location.get().getLocation().getElements());
				}

			} else {
				return Optional.of(currentLocation.getElements());
			}
		}
		return Optional.empty();
	}

	private Optional<ExecutorAction> findExecutorActionElement(ExecutorAction action, List<TestObject> elements,
			String stage) {

		try {
//			Modified by Vishnu for TAS3-320 starts
			String type = action.getElement().getType();
			if (type != null) {
				switch (type.toLowerCase()) {

				case "custom":
					action.setActionType(ActionType.CUSTOM);
					break;

				case "generic":
					action.setActionType(ActionType.GENERIC);
					break;

				default:
					action.setActionType(ActionType.ELEMENT);
					break;
				}
			} else {
				action.setActionType(ActionType.ELEMENT);
			}
//			Modified by Vishnu for TAS3-320 ends

			if (type != null && type.equalsIgnoreCase("button"))
				return Optional.of(action);

			if (stage.equals("pre_")) {

				Optional<TestObject> ele = findElementByLocator(action.getElement(), elements);
				if (ele.isPresent())
					buildAction(action, ele.get());

			} else {

				Optional<TestObject> ele = findElementByLabel(action.getElement(), elements);
				if (ele.isPresent())
					buildAction(action, ele.get());
			}

		} catch (Exception e) {
			log.error(e.getMessage());
			throw new LearnerException(e.getMessage());
		}

		return Optional.of(action);
	}

	private Optional<TestObject> findElementByLabel(TestObject field, List<TestObject> elements) {

		return elements.stream().filter(e -> e.getLabel().equals(field.getLabel())).findAny();

	}

	protected Optional<TestObject> findElementByLocator(TestObject field, List<TestObject> elements) {

		return elements.stream().filter(e -> findLocator(field.getLocators(), e.getLocators())).findAny();
	}

	private boolean findLocator(List<Locator> l1, List<Locator> l2) {

		boolean found = false;

		for (Locator assiLoc : l1) {

			found = l2.stream().anyMatch(l -> l.getType().equals(assiLoc.getType()));

			if (found)
				break;
		}

		return found;
	}

	private void buildAction(ExecutorAction action, TestObject testObj) {

		action.setElement(testObj);

		switch (testObj.getType().toLowerCase()) {

		case "textbox":
			action.setAction(Action.INPUT);
			break;

		case "textarea":
			action.setAction(Action.INPUT);
			break;

		case "radio":
			action.setAction(Action.CLICK);
			break;

		case "checkbox":
			action.setAction(Action.CLICK);
			break;

		case "button":
			action.setAction(Action.CLICK);
			break;

		case "select":
			action.setAction(Action.CLICK);
			break;
//			Added by Vishnu for TAS3-321 starts
		case "list":
			action.setAction(Action.INPUT);
			break;

		default:
			action.setAction(Action.CUSTOM);
			break;
//			Added by Vishnu for TAS3-321 ends
		}
	}

	public final void performActions(Application application, Location currentLocation, List<ExecutorAction> actions,
			List<TestObject> testObjects, String stage) {

		ActionExecutor actionExecutor = new ActionExecutorImpl();

		for (ExecutorAction action : actions) {

			ExecutorActionOutput actionOutput = null;

			try {

				/* Added by Vishnu for reLearn location starts */
				if (action.getElement().getType() != null
						&& action.getElement().getType().equalsIgnoreCase("@@LEARN")) {
					testObjects = reLearnLocation(application, currentLocation, testObjects);
					currentLocation.setElements(testObjects);
					continue;
				}
				/* Added by Vishnu for reLearn location ends */

				Optional<ExecutorAction> executingAction = this.findExecutorActionElement(action, testObjects, stage);

				actionOutput = actionExecutor.executeAction(application, executingAction.get());

				if (actionOutput.getResult().toString().equals("F")) {
					log.error("Failed to perform assisted learning {} {} action",
							actionOutput.getAction().getElement().getLabel(), actionOutput.getAction().getAction());
					throw new LearnerException(actionOutput.getRemarks());
				}

			} catch (Exception ex) {
				log.error("Failed to perform assisted learning action becuase {}", ex.getMessage());
				throw new LearnerException(ex.getMessage());
			}
		}
	}

	/* Added by Vishnu for reLearn location starts */
	public List<TestObject> reLearnLocation(Application application, Location curentLocation,
			List<TestObject> testObjects) {

		Optional<WebElement> wrapper = null;

		try {
			wrapper = application.getWrapperProvider().getWrapper(application.getDriver(), curentLocation);
		} catch (Exception e) {
			throw new AutException("Error occured while locating wrapper for location : " + curentLocation.getTitle());
		}

		if (wrapper.isPresent()) {

			List<TestObject> testobjectsListNew = new Learner(application).learn(wrapper.get());

			return processDuplicateTestObjects(testObjects, testobjectsListNew);

		} else {
			throw new AutException("No wrapper found for the current location : " + curentLocation.getTitle());
		}

	}

	public List<TestObject> processDuplicateTestObjects(List<TestObject> testobjectsListOld,
			List<TestObject> testobjectsListNew) {

		List<TestObject> finalList = new LinkedList<>(testobjectsListOld);

		for (int i = 0; i < testobjectsListNew.size(); i++) {

			TestObject tObjNew = testobjectsListNew.get(i);

			List<TestObject> sameNamedOldTobjList = testobjectsListOld.stream()
					.filter(t -> t.getLabel().equals(tObjNew.getLabel())).collect(Collectors.toList());

			int count = sameNamedOldTobjList.size();

			if (count == 0) {
				finalList.add(tObjNew);
				continue;
			}

			for (int j = 0; j < tObjNew.getLocators().size(); j++) {
				Locator newTObjlocator = tObjNew.getLocators().get(j);

				if (newTObjlocator.getType().toString().equalsIgnoreCase("ID")
						|| newTObjlocator.getType().toString().equalsIgnoreCase("CSSSELECTOR")) {

					for (int k = 0; k < sameNamedOldTobjList.size(); k++) {
						TestObject namedOldTObj = sameNamedOldTobjList.get(k);

						for (Locator oldTObjlocator : namedOldTObj.getLocators()) {
							if ((oldTObjlocator.getType().toString().equalsIgnoreCase("ID")
									|| oldTObjlocator.getType().toString().equalsIgnoreCase("CSSSELECTOR"))) {

								if (oldTObjlocator.getValue().equals(newTObjlocator.getValue())) {
									break;
								} else {
									tObjNew.setLabel(tObjNew.getLabel() + "_" + count);
									finalList.add(tObjNew);
								}
							}
						}
					}
				}
			}
		}
		return finalList;
	}

	/* Added by Vishnu for reLearn location ends */

	private List<TestObject> getAllTestObjectsForScreen(Application application) {

		List<WebElement> elements = null;

		ElementUtils elementutil = null;
		if (((GuiApplication) application).getBrowser().equals(BrowserType.IE)) {
			elementutil = new IEBrowserElementUtils();
		} else {
			elementutil = new OtherBrowsersElementUtils();
		}

		String compositeXpath = elementutil.buildCompositeXpath(application.getElementTypes());

		elements = application.getDriver().findElements(By.xpath(compositeXpath));

		return this.getAllVisibleElement(application, elements);
	}

	/**
	 * Add Required logic to get all visible elements that are required to be added
	 * for current page. <br>
	 * <br>
	 * By default list of elements are coming from composite path, if you don't want
	 * to use that composite path and add new logic to get list of elements,
	 * override 'elements' parameter.
	 */
	public List<TestObject> getAllVisibleElement(Application application, List<WebElement> elements)
			throws LearnerException {

		Learner learn = new Learner(application);
		return learn.getTestObjects(null, elements);

	}

	@Override
	public void preLearning() {
		// TODO Auto-generated method stub

	}

	@Override
	public void postLearning(List<LocationLearningResult> learntLocations) {
		// TODO Auto-generated method stub

	}

}
