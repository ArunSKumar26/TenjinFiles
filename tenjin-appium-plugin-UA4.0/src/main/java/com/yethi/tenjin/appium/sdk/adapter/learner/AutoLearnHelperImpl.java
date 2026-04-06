package com.yethi.tenjin.appium.sdk.adapter.learner;

import java.util.List;
import java.util.Optional;

import com.yethi.tenjin.Action;
import com.yethi.tenjin.Locator;
import com.yethi.tenjin.TestObject;
import com.yethi.tenjin.executor.ActionType;
import com.yethi.tenjin.executor.ExecutorAction;

import lombok.extern.slf4j.Slf4j;

/**
 * This class provides the implementation for auto learning helper methods like
 * implementation to get the learnt element.
 * 
 * @author yethi
 *
 */
@Slf4j
public class AutoLearnHelperImpl implements AutoLearnHelper {

	@Override
	public Optional<ExecutorAction> getLearntElement(ExecutorAction action, List<TestObject> elements, String stage) {

		try {

//			Added by Vishnu for TAS3-324 starts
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
//			Added by Vishnu for TAS3-324 ends

			if (type != null && type.equalsIgnoreCase("button"))
				return Optional.of(action);

			Optional<TestObject> ele;

			if (stage.equals("pre_")) {

				ele = findElementByLocator(action.getElement(), elements);

			} else {

				ele = findElementByLabel(action.getElement(), elements);
			}

			if (ele.isPresent())
				buildAction(action, ele.get());

		} catch (Exception e) {

			log.error(e.getMessage());

		}

		return Optional.of(action);
	}

	/**
	 * 
	 * @param action
	 * @param testObj
	 */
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

//			Added by Vishnu starts
		case "list":

			action.setAction(Action.INPUT);

			break;

		default:

			action.setAction(Action.CUSTOM);

			break;
//			Added by Vishnu ends
		}

	}

	/**
	 * 
	 * @param field
	 * @param elements
	 * @return
	 */
	protected Optional<TestObject> findElementByLabel(TestObject field, List<TestObject> elements) {

		return elements.stream().filter(e -> e.getLabel().equals(field.getLabel())).findAny();

	}

	/**
	 * 
	 * @param field
	 * @param elements
	 * @return
	 */
	protected Optional<TestObject> findElementByLocator(TestObject field, List<TestObject> elements) {

		return elements.stream().filter(e -> findLocator(field.getLocators(), e.getLocators())).findAny();
	}

	/**
	 * 
	 * @param l1
	 * @param l2
	 * @return
	 */
	private boolean findLocator(List<Locator> l1, List<Locator> l2) {

		boolean found = false;

		for (Locator assiLoc : l1) {

			found = l2.stream().anyMatch(l -> l.getType().equals(assiLoc.getType()));

			if (found)
				break;
		}

		return found;
	}

}
