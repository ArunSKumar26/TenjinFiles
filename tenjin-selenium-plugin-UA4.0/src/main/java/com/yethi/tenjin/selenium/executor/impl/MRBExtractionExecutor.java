package com.yethi.tenjin.selenium.executor.impl;

import java.util.List;
import java.util.Optional;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.yethi.tenjin.agent.learner.ElementType;
import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.executor.ExecutorActionOutput;
import com.yethi.tenjin.executor.ExecutorBlock;
import com.yethi.tenjin.sdk.accessors.DefaultMRBElementAccessor;
import com.yethi.tenjin.sdk.accessors.SeleniumElementAccessor;

import lombok.extern.slf4j.Slf4j;

/**
 * @author Virupaksha.VT
 *
 */
@Slf4j
public class MRBExtractionExecutor {

	private DefaultMRBElementAccessor accessor = null;
	private WebElement table;

	public MRBExtractionExecutor(WebElement table) {
		this.table = table;
	}

	public List<WebElement> findMRBTargetRows(ExecutorBlock block) {

		return this.accessor.queryTargetRowsForExtraction(this.table, block);

	}

	public void findAccessor(WebDriver driver, List<ElementType> elementTypes, String elementType) {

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

	public ExecutorActionOutput executeElementAction(WebElement targetMRBRow, ExecutorAction action) {

		ExecutorActionOutput actionOutput = null;

		if (action == null) {
			log.error("Error executing action --> action is null");
			return new ExecutorActionOutput(action, null, ActionResult.E, "Action is null");
		}

		try {

			Optional<WebElement> webElement = this.accessor.findTargetElement(targetMRBRow, action);

			if (webElement.isPresent()) {
				log.info("Performing {} action on element {}", action.getAction().name(),
						action.getElement().getLabel());
				return this.performAction(action, this.accessor, webElement.get());
			}

			actionOutput = new ExecutorActionOutput();
			actionOutput.setAction(action);
			actionOutput.setRemarks("Target " + action.getElement().getLabel() + " element not found.");
			actionOutput.setResult(ActionResult.F);

		} catch (Exception e) {
			log.error(e.getMessage());
			actionOutput = new ExecutorActionOutput();
			actionOutput.setAction(action);
			actionOutput.setRemarks(action.getAction() + " action not performed on element.");
			actionOutput.setResult(ActionResult.F);
		}

		return actionOutput;
	}

	private ExecutorActionOutput performAction(ExecutorAction elementAction, DefaultMRBElementAccessor accessor,
			WebElement webElement) {

		ExecutorActionOutput actionOutput = new ExecutorActionOutput();

		try {

			switch (elementAction.getAction()) {

			case OUTPUT:
				Optional<String> value = Optional.empty();
				try {
					value = accessor.getValue(elementAction, webElement);
					actionOutput.setResult(ActionResult.S);
					actionOutput.setOutput(value.isPresent() ? value.get() : "Not captured value");
				} catch (Exception e) {
					log.warn("Couldn't capture output from {} beacuse--> {}", elementAction.getElement().getLabel(),
							e.getMessage());
					actionOutput.setResult(ActionResult.F);
					actionOutput.setRemarks("Failed to capture data");
				}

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
			actionOutput.setRemarks("Not able to perform action on element.");
			actionOutput.setResult(ActionResult.F);
		}

		return actionOutput;
	}

}
