package com.yethi.tenjin.sdk.accessors;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.executor.ExecutorBlock;

/**
 * @author Virupaksha.VT
 *
 */
public abstract class DefaultMRBElementAccessor extends SeleniumElementAccessor {

	@Override
	public void click(WebElement element, String data) {
		element.click();
	}

	@Override
	public void checkboxClick(WebElement element, String data) {

		if ((data.equalsIgnoreCase("check") && !element.isSelected())
				|| (data.equalsIgnoreCase("uncheck") && element.isSelected()))
			element.click();

	}

	@Override
	public void doubleClick(WebElement element) {
		Actions actions = new Actions(driver);
		actions.doubleClick(element).perform();
	}

	@Override
	public void rightClick(WebElement element) {
		Actions actions = new Actions(driver);
		actions.contextClick(element).perform();

	}

	@Override
	public void input(WebElement element, String data) {
		element.sendKeys(data);
	}

	@Override
	public Optional<String> getValue(ExecutorAction elementAction, WebElement element) {
		String returnValue = null;
		returnValue = element.getAttribute("value");
		if (returnValue == null || StringUtils.isEmpty(returnValue)) {
			returnValue = element.getText();
		}
		return Optional.ofNullable(returnValue);
	}

	@Override
	public List<String> getAllowedValues(WebElement element) {
		return new ArrayList<>();
	}

	public List<WebElement> queryTargetRowsForExtraction(WebElement table, ExecutorBlock block) {

		WebElement tbody = table.findElement(By.tagName("tbody"));
		return tbody.findElements(By.tagName("tr"));

	}

	public abstract Optional<WebElement> queryTargetRow(WebElement tableElement, List<ExecutorAction> executorActions);

	public abstract Optional<WebElement> addRow(WebElement table);

	public abstract void deleteRow(WebElement table);

	public abstract Optional<WebElement> findTargetElement(WebElement targetRow, ExecutorAction executorAction);

}
