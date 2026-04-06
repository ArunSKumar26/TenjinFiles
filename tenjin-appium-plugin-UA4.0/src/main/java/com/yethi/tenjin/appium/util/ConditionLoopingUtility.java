package com.yethi.tenjin.appium.util;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import com.yethi.tenjin.Action;
import com.yethi.tenjin.ConditionType;
import com.yethi.tenjin.appium.sdk.adapter.AppiumApplication;
import com.yethi.tenjin.appium.sdk.adapter.Application;
import com.yethi.tenjin.appium.sdk.adapter.accessor.FindElementByLocatorsImpl;
import com.yethi.tenjin.appium.sdk.bot.actions.models.TestBotActionOutPut;
import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.utilities.AES;
import com.yethi.tenjin.utilities.AgentSingletonUtill;
import com.yethi.tenjin.utilities.JsonUtils;

import lombok.extern.slf4j.Slf4j;

/**
 * 
 * @author yethi
 *
 */
@Slf4j
public class ConditionLoopingUtility {

	/**
	 * 
	 * @param action
	 * @param application
	 * @param iterationSequence
	 * @param everyElementSequence
	 * @param application
	 * @return
	 */
	static public Boolean conditionCheck(ExecutorAction action, int iterationSequence, int everyElementSequence,
			Application application) {

		boolean checkStatus = false;

		switch (action.getConditionType()) {

		case ITERATION, iteration: {

			if (iterationSequence <= Integer.parseInt(action.getData())) {

				checkStatus = true;

			}

			break;
		}
		case ELEMENT: {

			checkStatus = performElementConditionCheck(action, (AppiumApplication) application);

			break;

		}

		case ASSERTION, ASSERT: {

			checkStatus = performAssertConditionCheck(action);

			break;
		}

		case EVERY_ELEMENT: {

			List<WebElement> eleLoc = FindElementByLocatorsImpl.getInstance()
					.findElements((AppiumApplication) application, action.getElement());

			if (!eleLoc.isEmpty() && iterationSequence <= everyElementSequence) {

				everyElementSequence = eleLoc.size();

				checkStatus = true;

			}

			break;

		}

		default:

		}

		return checkStatus;
	}

	/**
	 * 
	 * @param action
	 * @param application
	 * @param application
	 * @return
	 */
	static private boolean performElementConditionCheck(ExecutorAction action, AppiumApplication application) {

		Optional<WebElement> eleLoc = FindElementByLocatorsImpl.getInstance().findElement(application,
				action.getElement());

		WebElement elel = null;

		if (!eleLoc.isEmpty()) {

			elel = eleLoc.get();

		}
		boolean status;

		switch (action.getCondition()) {

		case assertElementPresent:

			try {

				if (elel != null && elel.isDisplayed() && elel.isEnabled()) {

					status = true;

				} else {

					status = false;

				}

			} catch (Exception e) {

				status = false;

			}
			break;

		case assertElementNotPresent:

			if (elel == null) {

				status = true;

			} else {

				status = false;

			}

			break;

		case assertElementClickable:

			try {

				if (elel != null && elel.isDisplayed() && elel.isEnabled()) {

					status = true;

				} else {

					status = false;

				}
			} catch (Exception e) {

				status = false;

			}

			break;

		case assertElementNotClickable:

			if (elel != null && elel.isDisplayed() && elel.isEnabled()) {

				status = false;

			} else {

				status = true;

			}
			break;

		case assertElementEnabled:

			if (elel != null && elel.isEnabled()) {

				status = true;

			} else {

				status = false;

			}

			break;

		case assertElementDisabled:

			try {
				if (elel != null && elel.isEnabled()) {

					elel.click();

					status = false;

				} else {

					status = true;

				}

			} catch (ElementClickInterceptedException e) {

				status = true;

			}

			break;

		case assertElementSelected:

			String eleCheckedAttribute = null;
			try {
				eleCheckedAttribute = elel.getAttribute("checked");
			} catch (Exception e) {
				log.debug("Error while get element attribute");
			}

			if (eleCheckedAttribute != null && eleCheckedAttribute.equalsIgnoreCase("true")) {
				status = true;
			} else {
				status = false;
			}
			break;

		case assertElementNotSelected:

			String eleCheckedAttr = null;
			try {
				eleCheckedAttr = elel.getAttribute("checked");
			} catch (Exception e) {
				log.debug("Error while get element attribute");
			}

			if (eleCheckedAttr != null && eleCheckedAttr.equalsIgnoreCase("false")) {
				status = true;
			} else {
				status = false;
			}
			break;

		default:

			status = true;

			break;

		}

		return status;

	}

	/**
	 * to perform the assert action condition
	 * 
	 * @param botaction
	 * @return
	 */
	static private boolean performAssertConditionCheck(ExecutorAction botaction) {

		String datafieldvalue = botaction.getData().toString();

		String assertfieldvalue = botaction.getAssertActual();

		boolean status = false;

		try {

			String assertactualValue = botaction.getAssertActual() != null ? botaction.getAssertActual()
					: botaction.getAssertActual();

			if (assertactualValue == null) {

				assertactualValue = botaction.getAssertActual();

			}

			botaction.setAssertActual(assertactualValue);

			String assertExpectedValue = botaction.getData() != null ? botaction.getData().toString()
					: botaction.getData().toString();

			if (assertExpectedValue == null) {

				assertExpectedValue = botaction.getData().toString();

			}

			botaction.setData(assertExpectedValue);

			switch (botaction.getCondition()) {

			case assertEquals:

				if (assertactualValue.equals(assertExpectedValue)) {

					status = true;

				}

				break;

			case assertNotEquals:

				if (!assertactualValue.equals(assertExpectedValue)) {

					status = true;

				}

				break;

			case assertContains:

				if (assertactualValue.contains(assertExpectedValue)) {

					status = true;

				}

				break;

			case assertDoesNotContain:

				if (!assertactualValue.contains(assertExpectedValue)) {

					status = true;

				}

				break;

			case assertGreaterThan:

				try {

					if (Double.parseDouble(assertactualValue) > Double.parseDouble(assertExpectedValue)) {

						status = true;

					}

				} catch (Exception e) {

					// TODO: handle exception
				}

				break;

			case assertGreaterThanOrEqualTo:

				try {

					if (Double.parseDouble(assertactualValue) >= Double.parseDouble(assertExpectedValue)) {

						status = true;

					}
				} catch (Exception e) {

					// TODO: handle exception
				}

				break;

			case assertLessThan:

				try {

					if (Double.parseDouble(assertactualValue) < Double.parseDouble(assertExpectedValue)) {

						status = true;

					}

				} catch (Exception e) {

					// TODO: handle exception
				}

				break;

			case assertLessThanOrEqualTo:

				try {

					if (Double.parseDouble(assertactualValue) <= Double.parseDouble(assertExpectedValue)) {

						status = true;

					}

				} catch (Exception e) {
					// TODO: handle exception
				}

				break;

			default:

				break;

			}

		} catch (Exception e)

		{

			status = false;

		}

		botaction.setData(datafieldvalue);

		botaction.setAssertActual(assertfieldvalue);

		return status;
	}

	/**
	 * Every element Action handling
	 * 
	 * @param application
	 * @param action
	 * @return
	 */

	public static int handleEveryElement(Application application, ExecutorAction action) {

		List<WebElement> eleLoc = FindElementByLocatorsImpl.getInstance().findElements((AppiumApplication) application,
				action.getElement());

		// Store elements for later use
		LinkedList<WebElement> listele = new LinkedList<WebElement>(eleLoc);

		AgentSingletonUtill.getInstance().getParent().put(action.getTestStepRunActionId(), listele);

		return eleLoc.size();
	}

	/**
	 * Removing the elements from the list after processing the every element action
	 * 
	 * @param action
	 * @param iterationSequence
	 * @param application
	 */

	public static boolean removeElementOfEveryElement(ExecutorAction action, int iterationSequence,
			AppiumApplication application) {

		if (action.getConditionType().equals(ConditionType.EVERY_ELEMENT) && iterationSequence >= 1
				&& (!AgentSingletonUtill.getInstance().getParent().isEmpty() && AgentSingletonUtill.getInstance()
						.getParent().get(action.getTestStepRunActionId()).size() > 0)) {

			List<WebElement> eleLoc = FindElementByLocatorsImpl.getInstance().findElements(application,
					action.getElement());

			try {

				if (eleLoc.contains(
						AgentSingletonUtill.getInstance().getParent().get(action.getTestStepRunActionId()).get(0))) {

					AgentSingletonUtill.getInstance().getParent().get(action.getTestStepRunActionId()).remove(0);

				}

			} catch (Exception e) {

				AgentSingletonUtill.getInstance().getParent().put(action.getTestStepRunActionId(),
						(LinkedList<WebElement>) eleLoc);

				return true;
			}
		}

		return false;

	}

	/**
	 * Setting the action control flag status to manage the conditional looping
	 * actions
	 *
	 * @param iterationSequence
	 */
	public static boolean settingActionControlStatus(ActionControlStatus actionstatus, ExecutorAction action,
			int iterationSequence) {

		boolean status = false;

		if (actionstatus.isBreakFlag()) {

			actionstatus.setBreakFlag(false);

			status = true;
		}

		if (actionstatus.isContinueFlag()) {

			actionstatus.setContinueFlag(false);

		}

		if (actionstatus.isBreakAllFlag() && (action.getParentTestStepRunActionId() != null || iterationSequence > 1)) {

			status = true;

		} else {

			actionstatus.setBreakAllFlag(false);

		}

		return status;
	}

	/**
	 * 
	 * @param aesKey
	 * @param action
	 * @param actionsResult
	 * @param aes
	 */
	public static TestBotActionOutPut addInitiatActionResponse(String aesKey, ExecutorAction action,
			List<TestBotActionOutPut> actionsResult, AES aes) {

		ExecutorAction actionLocal = JsonUtils.fromJson(JsonUtils.toJson(action), ExecutorAction.class);

		if (aesKey != null && !aesKey.isBlank()) {

			if (actionLocal.getData() != null && !actionLocal.getData().isBlank()) {

				actionLocal.setData(aes.encryptData(actionLocal.getData()));

			}
		}

		TestBotActionOutPut executorActionOutputinitiated = new TestBotActionOutPut(null, actionLocal, null,
				ActionResult.I, null);

		actionsResult.add(executorActionOutputinitiated);

		/*
		 * if (aesKey != null && !aesKey.isBlank()) {
		 * 
		 * if (action.getData() != null && !action.getData().isBlank()) {
		 * 
		 * action.setData(aes.decryptData(action.getData()));
		 * 
		 * } }
		 */

		return executorActionOutputinitiated;

	}

	/**
	 * Setting the iteration and the iteration sequence and parent iteration id for
	 * the conditional action processing
	 * 
	 * @param action
	 * @param iterationSequence
	 */

	public static void settingIterationIdandsequence(ExecutorAction action, int iterationSequence) {

		String iterationId = UUID.randomUUID().toString();

		for (ExecutorAction actionIf : action.getChildTestStepRunActions()) {

			try {

				if (action.getIterationId() != null) {

					actionIf.setParentIterationId(action.getIterationId());

				}

				if (action.getAction().equals(Action.whileAction) || action.getAction().equals(Action.WHILEACTION)) {

					actionIf.setIterationId(iterationId);

					actionIf.setIterationSequence(String.valueOf(iterationSequence));

				} else {

					if (action.getIterationId() != null && action.getParentTestStepRunActionId() != null) {

						actionIf.setIterationId(iterationId);

						actionIf.setIterationSequence(String.valueOf(iterationSequence));

					}
				}

			} catch (Exception e) {
				// TODO: handle exception
			}
		}
	}

	/**
	 * 
	 * @param botaction
	 */
	public static void getRuntimValue(ExecutorAction botaction) {

		try {

			String datafieldvalue = (botaction.getData().toString().split(">>")[0]).replace("<<", "");

			String assertfieldvalue = (botaction.getAssertActual().split(">>")[0]).replace("<<", "");

			String assertactualValue = botaction.getAssertActual() != null
					? StepRuntimeValues.getRunTimeValue(assertfieldvalue)
					: botaction.getAssertActual();

			if (assertactualValue == null) {

				assertactualValue = botaction.getAssertActual();

			}

			botaction.setAssertActual(assertactualValue);

			String assertExpectedValue = botaction.getData() != null ? StepRuntimeValues.getRunTimeValue(datafieldvalue)
					: botaction.getData().toString();

			if (assertExpectedValue == null) {

				assertExpectedValue = botaction.getData().toString();
			}

			botaction.setData(assertExpectedValue);

		} catch (Exception e) {

			log.error("Exception occured while processing the Runtime field value {}", e.getMessage());

		}
	}
}
