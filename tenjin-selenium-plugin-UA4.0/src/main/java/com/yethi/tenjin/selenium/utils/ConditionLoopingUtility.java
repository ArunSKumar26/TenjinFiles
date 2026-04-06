package com.yethi.tenjin.selenium.utils;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import com.yethi.tenjin.Action;
import com.yethi.tenjin.ConditionType;
import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.executor.ExecutorActionOutput;
import com.yethi.tenjin.sdk.adapter.Application;
import com.yethi.tenjin.selenium.executor.impl.FindElementByLocatorsImpl;
import com.yethi.tenjin.utilities.AES;
import com.yethi.tenjin.utilities.AgentSingletonUtill;
import com.yethi.tenjin.utilities.JsonUtils;

public class ConditionLoopingUtility {

	/**
	 * 
	 * @param action
	 * @param application
	 * @param iterationSequence
	 * @param everyElementSequence
	 * @return
	 */
	static public Boolean conditionCheck(ExecutorAction action, Application application, int iterationSequence,
			int everyElementSequence) {

		boolean checkStatus = false;

		switch (action.getConditionType()) {

		case ITERATION, iteration: {

			if (iterationSequence <= Integer.parseInt(action.getData())) {
				checkStatus = true;
			}

			break;
		}

		case ELEMENT: {

			checkStatus = performElementConditionCheck(action, application);

			break;
		}

		case ASSERTION, ASSERT: {

			checkStatus = performAssertConditionCheck(action);
			break;
		}

		case EVERY_ELEMENT: {

			LinkedList<WebElement> eleLoc = FindElementByLocatorsImpl.getInstance()
					.findElements(application.getDriver(), action.getElement());

			if (eleLoc!=null&&!eleLoc.isEmpty() && iterationSequence <= everyElementSequence) {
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
	 * @return
	 */
	static private boolean performElementConditionCheck(ExecutorAction action, Application application) {

		Optional<WebElement> eleLoc = FindElementByLocatorsImpl.getInstance().findElement(application.getDriver(),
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

			if (elel != null && elel.isEnabled() && elel.isSelected()) {
				status = true;
			} else {
				status = false;
			}
			break;

		case assertElementNotSelected:

			if (elel != null && elel.isEnabled() && !elel.isSelected()) {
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

		String datafieldvalue = (botaction.getData().toString().split(">>")[0]).replace("<<", "");

		String assertfieldvalue = (botaction.getAssertActual().split(">>")[0]).replace("<<", "");

		boolean status = false;

		try {

			String assertactualValue = botaction.getAssertActual() != null
					? StepRuntimeValues.getRunTimeValue(assertfieldvalue)
					: botaction.getAssertActual();

			if (assertactualValue == null) {

				assertactualValue = botaction.getAssertActual();

			}

			// botaction.setAssertActual(datafieldvalue);

			String assertExpectedValue = botaction.getData() != null ? StepRuntimeValues.getRunTimeValue(datafieldvalue)
					: botaction.getData().toString();

			if (assertExpectedValue == null) {

				assertExpectedValue = botaction.getData().toString();
			}

			// botaction.setData(assertExpectedValue);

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
		} catch (Exception e) {
			status = false;
		}

		return status;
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
	 * Setting the iteration and the iteration sequence and parent iteration id for
	 * the conditional action processing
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
	 * Removing the elements from the list after processing the every element action
	 */

	public static boolean removeElementOfEveryElement(ExecutorAction action, int iterationSequence,
			Application application) {

		if (action.getConditionType().equals(ConditionType.EVERY_ELEMENT) && iterationSequence >= 1
				&& (!AgentSingletonUtill.getInstance().getParent().isEmpty() && AgentSingletonUtill.getInstance()
						.getParent().get(action.getTestStepRunActionId()).size() > 0)) {

			LinkedList<WebElement> eleLoc = FindElementByLocatorsImpl.getInstance()
					.findElements(application.getDriver(), action.getElement());
			try {

				// Remove processed element
				// Use JavascriptExecutor to execute isEqualNode between element1 and element2

				JavascriptExecutor js = (JavascriptExecutor) application.getDriver();

				/*
				 * if ((Boolean)
				 * js.executeScript("return arguments[0].isEqualNode(arguments[1]);",
				 * eleLoc.get(0),
				 * ConditionLoopingWhileParent.getInstance().getParent().get(action.
				 * getTestStepRunActionId()) .get(0))) {
				 */
				if (eleLoc.contains(
						AgentSingletonUtill.getInstance().getParent().get(action.getTestStepRunActionId()).get(0))) {

					AgentSingletonUtill.getInstance().getParent().get(action.getTestStepRunActionId()).remove(0);

				}
			} catch (Exception e) {

				AgentSingletonUtill.getInstance().getParent().put(action.getTestStepRunActionId(), eleLoc);

				return true;
			}
		}

		return false;
	}

	/**
	 * 
	 * @param aesKey
	 * @param action
	 * @param actionsResult
	 * @param aes
	 */
	public static ExecutorActionOutput addInitiatActionResponse(String aesKey, ExecutorAction action,
			List<ExecutorActionOutput> actionsResult, AES aes) {

		ExecutorAction actionLocal = JsonUtils.fromJson(JsonUtils.toJson(action), ExecutorAction.class);

		ConditionLoopingUtility.getRuntimValue(actionLocal);

		if (aesKey != null && !aesKey.isBlank()) {

			if (actionLocal.getData() != null && !actionLocal.getData().isBlank()) {

				actionLocal.setData(aes.encryptData(actionLocal.getData()));

			}
		}

		ExecutorActionOutput executorActionOutputinitiated = new ExecutorActionOutput(actionLocal, null, ActionResult.I,
				null);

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
	 * 
	 * @param aesKey
	 * @param action
	 * @param actionsResult
	 * @param aes
	 */
	public static ExecutorAction addCompletedActionResponse(String aesKey, ExecutorAction action,
			List<ExecutorActionOutput> actionsResult, AES aes) {

		ExecutorAction actionLocal = JsonUtils.fromJson(JsonUtils.toJson(action), ExecutorAction.class);

		if (aesKey != null && !aesKey.isBlank()) {

			if (action.getData() != null && !action.getData().isBlank()) {

				action.setData(aes.decryptData(action.getData()));

			}
		}

		ExecutorActionOutput executorActionOutputinitiated = new ExecutorActionOutput(actionLocal, null, ActionResult.S,
				null);

		actionsResult.add(executorActionOutputinitiated);

		return actionLocal;
	}

	/**
	 * Every element Action handling
	 */

	public static int handleEveryElement(Application application, ExecutorAction action) {

		// Find all elements matching the condition

		LinkedList<WebElement> eleLoc = FindElementByLocatorsImpl.getInstance().findElements(application.getDriver(),
				action.getElement());

		// Store elements for later use

		AgentSingletonUtill.getInstance().getParent().put(action.getTestStepRunActionId(), eleLoc);

		return eleLoc.size();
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
			// TODO: handle exception
		}
	}
}
