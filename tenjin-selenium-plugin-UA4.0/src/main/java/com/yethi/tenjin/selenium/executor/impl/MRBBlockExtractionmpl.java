package com.yethi.tenjin.selenium.executor.impl;

import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.WebElement;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yethi.tenjin.Locator;
import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.executor.ExecutorActionOutput;
import com.yethi.tenjin.executor.ExecutorBlock;
import com.yethi.tenjin.executor.ExecutorBlockOutput;
import com.yethi.tenjin.executor.ExecutorLocation;
import com.yethi.tenjin.sdk.adapter.Application;
import com.yethi.tenjin.selenium.executor.MRBBlockExtractor;
import com.yethi.tenjin.selenium.utils.SwitchToTargetContext;

import lombok.extern.slf4j.Slf4j;

/**
 * @author Virupaksha.VT
 *
 */
@Slf4j
public class MRBBlockExtractionmpl implements MRBBlockExtractor {

	private WebElement table = null;
	private MRBExtractionExecutor extractionExecutor;

	@Override
	public List<ExecutorBlockOutput> execute(Application application, ExecutorBlock block) {

		SwitchToTargetContext contextSwitcher = new SwitchToTargetContext();
		contextSwitcher.switchToContext(application.getDriver(), block.getScreen().getPath());

		List<Locator> locators = new ArrayList<>(1);
		locators.add(block.getScreen().getLocator());
		this.table = FindElementByLocatorsImpl.getInstance().findElement(application.getDriver(), locators)
				.orElse(null);

		return this.extractMRBDataAction(application, block);
	}

	private List<ExecutorBlockOutput> extractMRBDataAction(Application application, ExecutorBlock block) {

		log.info("Extracting {} MRB table data...", block.getScreen().getTitle());

		extractionExecutor = new MRBExtractionExecutor(this.table);
		extractionExecutor.findAccessor(application.getDriver(), application.getElementTypes(),
				block.getScreen().getType());

		List<WebElement> targetRowsForExtraction = extractionExecutor.findMRBTargetRows(block);

		List<ExecutorBlockOutput> blockOutputList = new ArrayList<>(1);

		int i = 1;

		for (WebElement targetRow : targetRowsForExtraction) {

			ExecutorBlockOutput blockOutput = new ExecutorBlockOutput();

			try {
				List<ExecutorActionOutput> actionsOutput = this.extractTargetRowDataAction(targetRow,
						block.getActions());

				ObjectMapper objectMapper = new ObjectMapper();
				ExecutorLocation screen = objectMapper.convertValue(block.getScreen(), ExecutorLocation.class);

				blockOutput.setActions(actionsOutput);
				screen.setExtractionRow(i);
				blockOutput.setScreen(screen);
				blockOutput.setResult(ActionResult.S);

			} catch (Exception e) {
				log.error("Error while extracting {} row data in {} table", i, block.getScreen().getTitle());
				blockOutput.setScreen(block.getScreen());
				blockOutput.setResult(ActionResult.F);
			}

			blockOutputList.add(blockOutput);
			i++;
		}

		return blockOutputList;
	}

	private List<ExecutorActionOutput> extractTargetRowDataAction(WebElement targetRow, List<ExecutorAction> actions) {

		List<ExecutorActionOutput> actionsOutputList = new ArrayList<>(actions.size());

		for (ExecutorAction action : actions) {

			try {

				log.info("Extracting MRB data for {} element", action.getElement().getLabel());

				ExecutorActionOutput actionOutput = extractionExecutor.executeElementAction(targetRow, action);

				actionsOutputList.add(actionOutput);

			} catch (Exception e) {
				log.error("Error while extracting {} MRB element data...", action.getElement().getLabel());
			}
		}

		return actionsOutputList;
	}

}
