package com.yethi.tenjin.selenium.executor.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.yethi.tenjin.Action;
import com.yethi.tenjin.Locator;
import com.yethi.tenjin.agent.learner.ElementType;
import com.yethi.tenjin.agent.selenium.exception.CustomMethodException;
import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.executor.ExecutorActionOutput;
import com.yethi.tenjin.executor.screenshot.ExecutionScreenshots;
import com.yethi.tenjin.executor.screenshot.ScreenshotType;
import com.yethi.tenjin.sdk.accessors.DefaultMRBElementAccessor;
import com.yethi.tenjin.sdk.accessors.SeleniumElementAccessor;
import com.yethi.tenjin.sdk.adapter.Application;
import com.yethi.tenjin.sdk.exceptions.ExecutorException;
import com.yethi.tenjin.selenium.executor.ActionExecutor;
import com.yethi.tenjin.selenium.utils.StepRuntimeValues;
import com.yethi.tenjin.utilities.AgentCommonUtils;

import lombok.extern.slf4j.Slf4j;

/**
 * @author Virupaksha.VT
 *
 */
@Slf4j
public class MRBActionExecutorImpl implements ActionExecutor {

	private Optional<WebElement> targetMRBRow = Optional.empty();
	private DefaultMRBElementAccessor accessor = null;
	private Optional<WebElement> table = Optional.empty();

	public List<ExecutorAction> findMRBTargetRow(Application application, List<Locator> locators,
			List<ExecutorAction> actions) {

		table = FindElementByLocatorsImpl.getInstance().findElement(application.getDriver(), locators);

		List<ExecutorAction> queryRowActions = actions.stream().filter(q -> q.getAction().equals(Action.QUERY))
				.collect(Collectors.toList());
		queryRowActions = this.getStepValueForMrb(queryRowActions);
		if (!queryRowActions.isEmpty() && table.isPresent()) {
			this.targetMRBRow = this.accessor.queryTargetRow(table.get(), queryRowActions);
		} else {
			return actions;
		}

		return actions.stream().filter(q -> !(q.getAction().equals(Action.QUERY))).collect(Collectors.toList());
	}

	public final void getAccessor(WebDriver driver, List<ElementType> elementTypes, String elementType) {

		Optional<ElementType> eleType = elementTypes.stream().filter(t -> t.getType().equalsIgnoreCase(elementType))
				.findFirst();
		SeleniumElementAccessor elementAccessor = null;
		if (eleType.isPresent() && (eleType.get().getAccessor()) != null) {
			elementAccessor = eleType.get().getAccessor();
			elementAccessor.setDriver(driver);
		} else {
			log.error("Not able to find ElementAccessor for element type: {}", elementType);
		}

		this.accessor = (DefaultMRBElementAccessor) elementAccessor;
	}

	@Override
	public ExecutorActionOutput executeAction(Application application, ExecutorAction action) {

		if (action == null) {
			log.error("Error executing action --> action is null");
			return new ExecutorActionOutput(action, null, ActionResult.E, "Action is null");
		}

		switch (action.getActionType()) {
		case GENERIC:
			return executeGlobalAction(application.getDriver(), action);
		case ELEMENT:
			return executeElementAction(action);
		case CUSTOM:
			return executeCustomMethod(application, action);
		default:
			return new ExecutorActionOutput(action, null, ActionResult.E,
					"Unknown action type " + action.getActionType() != null ? action.getActionType().toString()
							: "null");
		}

	}

	private ExecutorActionOutput executeElementAction(ExecutorAction action) {

		ExecutorActionOutput actionOutput = new ExecutorActionOutput();
		Optional<WebElement> webElement = Optional.empty();

		try {

			if (!action.getAction().equals(Action.ADD) && !action.getAction().equals(Action.DELETE))
				webElement = this.accessor.findTargetElement(this.targetMRBRow.get(), action);

			return this.performAction(action, this.accessor, webElement);

		} catch (Exception e) {
			log.error(e.getMessage());
			actionOutput.setRemarks(action.getAction() + " action not performed on element.");
		}

		actionOutput.setRemarks("Target " + action.getElement().getLabel() + " element not found");
		action.setTerminateOnError(true);
		actionOutput.setAction(action);
		actionOutput.setResult(ActionResult.F);

		return actionOutput;
	}

	private ExecutorActionOutput executeGlobalAction(WebDriver driver, ExecutorAction action) {

		if (action.getAction().equals(Action.SCREENSHOT)) {

			action.getElement().setLabel(Action.SCREENSHOT.name());

			ExecutionScreenshots.captureScreenshot(driver, ScreenshotType.SUCCESS, null);
			return new ExecutorActionOutput(action, null, ActionResult.S, null);

		} else if (action.getAction().equals(Action.WAIT)) {

			action.getElement().setLabel(Action.WAIT.name());

			try {
				int wait = (Integer.parseInt(action.getData()) * 1000);
				Thread.sleep(wait);
				return new ExecutorActionOutput(action, null, ActionResult.S, null);
			} catch (NumberFormatException | InterruptedException e) {
				log.error("Error for wait action {}", e.getMessage());
				return new ExecutorActionOutput(action, null, ActionResult.F, e.getMessage());
			}
		}

		return new ExecutorActionOutput(action, null, ActionResult.E, "Action not implemented");
	}

	private ExecutorActionOutput executeCustomMethod(Application application, ExecutorAction action) {

		try {

			ExecutorActionOutput output = CustomMethodAction.getInstance().executeCustomMethod(application, action);
			output.setAction(action);
			return output;
		} catch (NullPointerException | ClassCastException n) {
			log.error("Error while executing custom method, method should return ExecutorActionOutput object.");
			action.setTerminateOnError(true);
			return new ExecutorActionOutput(action, null, ActionResult.F,
					"Error while executing custom method, method should return ExecutorActionOutput object.");
		} catch (CustomMethodException e) {
			log.error("Error while executing custom method --> {}", e.getMessage());
			action.setTerminateOnError(true);
			return new ExecutorActionOutput(action, null, ActionResult.F, e.getMessage());
		}

	}

	private ExecutorActionOutput performAction(ExecutorAction elementAction, DefaultMRBElementAccessor accessor,
			Optional<WebElement> webElement) {
		log.info("Performing {} action on element {}", elementAction.getAction().name(),
				elementAction.getElement().getLabel());
		ExecutorActionOutput actionOutput = new ExecutorActionOutput();

		WebElement element = webElement.orElse(null);

		Optional<String> isRunTimeKey;

		isRunTimeKey = AgentCommonUtils.isRunTimeKey(elementAction.getData());

		if (isRunTimeKey.isPresent()) {
			elementAction.setData(StepRuntimeValues.getRunTimeValue(isRunTimeKey.get()));
		}
		try {
			switch (elementAction.getAction()) {

			case INPUT:
				accessor.input(element, elementAction.getData());
				actionOutput.setResult(ActionResult.S);
				actionOutput.setAction(elementAction);
				break;

			case CLICK:
				accessor.click(element, elementAction.getData());
				actionOutput.setResult(ActionResult.S);
				actionOutput.setAction(elementAction);
				break;

			case DOUBLECLICK:
				accessor.doubleClick(element);
				actionOutput.setResult(ActionResult.S);
				actionOutput.setAction(elementAction);
				break;

			case OUTPUT:
				Optional<String> value = Optional.empty();
				try {
					value = accessor.getValue(elementAction, element);

					if (value.isPresent()) {
						actionOutput.setResult(ActionResult.S);
						actionOutput.setOutput(value.get());
					} else {
						actionOutput.setResult(ActionResult.F);
						actionOutput.setOutput("Not Captured");
					}

				} catch (Exception e) {
					log.warn("Couldn't capture output from {} beacuse--> {}", elementAction.getElement().getLabel(),
							e.getMessage());
					actionOutput.setResult(ActionResult.F);
					actionOutput.setOutput("Not Captured");
					actionOutput.setRemarks("Failed to capture data");
				}
				actionOutput.setAction(elementAction);
				break;

			case VALIDATE:
				Optional<String> val = accessor.getValue(elementAction, element);

				if (val.isPresent()) {

					if (AgentCommonUtils.validateForStringOrNumericallyEqual(elementAction.getData(), val.get())) {
						actionOutput.setResult(ActionResult.S);
					} else {
						actionOutput.setResult(ActionResult.F);
						actionOutput.setRemarks("Expected value not matched with actual value");
					}

					actionOutput.setOutput(val.get());

				} else {
					actionOutput.setResult(ActionResult.F);
					actionOutput.setRemarks("Expected data is empty or data is not captured.");
				}

				actionOutput.setAction(elementAction);

				break;

			case ADD:

				this.targetMRBRow = accessor.addRow(this.table.get());
				actionOutput.setAction(elementAction);
				element = this.accessor.findTargetElement(this.targetMRBRow.get(), elementAction)
						.orElseThrow(() -> new ExecutorException(
								"Couldn't find " + elementAction.getElement().getLabel() + " element"));
				elementAction.setAction(Action.INPUT);
				this.performAction(elementAction, accessor, Optional.of(element));
				actionOutput.setResult(ActionResult.S);
				break;

			case DELETE:
				accessor.deleteRow(this.table.get());
				actionOutput.setResult(ActionResult.S);
				actionOutput.setAction(elementAction);
				break;

			default:
				break;
			}
		} catch (Exception e) {
			log.error("Not able to perform action on element {} beacuase {}", elementAction.getElement().getLabel(),
					e.getMessage());
			elementAction.setTerminateOnError(true);
			actionOutput.setAction(elementAction);
			actionOutput.setRemarks("Not able to perform action on element because of " + e.getMessage());
			actionOutput.setResult(ActionResult.F);
		}

		return actionOutput;

	}

	public List<ExecutorAction> getStepValueForMrb(List<ExecutorAction> actions) {
		Optional<String> isRunTimeKey;
		List<ExecutorAction> updatedActions = new ArrayList<>();
		for (ExecutorAction action : actions) {
			isRunTimeKey = AgentCommonUtils.isRunTimeKey(action.getData());

			if (isRunTimeKey.isPresent()) {
				action.setData(StepRuntimeValues.getRunTimeValue(isRunTimeKey.get()));
			}
			updatedActions.add(action);

		}
		return updatedActions;
	}

}
