package com.yethi.tenjin.finacle.accessors;

import java.util.List;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;

import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.finacle.generic.GenericMethods;
import com.yethi.tenjin.sdk.accessors.DefaultMRBElementAccessor;

public class MRBAccessor extends DefaultMRBElementAccessor{
	
	GenericMethods genericmethod = new GenericMethods();

	@Override
	public Optional<WebElement> queryTargetRow(WebElement tableElement, List<ExecutorAction> executorActions) {

		/*
		 * WebElement targetRow = null; String data = queryData.trim();
		 */
		/*
		 * try { targetRow = driver.findElement(By.xpath(
		 * "//tr[@class='searclist1a']//td[contains(text(),'"+data+"')]"));
		 * //tr[@class='searclist1a'] } catch (Exception e) {
		 * //td[contains(text(),'"+data+"') } // if(targetRow==null &&
		 * tableElement==null) { // try { // targetRow = driver.findElement(By.
		 * xpath(".//*[text()='CV | EXP 25 Lacs | DP L1 | VC 1']/ancestor::tr[1]")); //
		 * } catch (Exception e) {} // } //
		 */

		//String data = queryData.trim();
		String data = executorActions.get(0).getData();
		List<WebElement> rows = driver.findElements(By.xpath("//td[contains(text(),'" + data + "')]//parent::tr"));
		if (rows.isEmpty()) {
			rows = driver.findElements(By.xpath("//td//span[contains(text(),'" + data + "')]//parent::td//parent::tr"));
		}
		for (WebElement row : rows) {
			if (!row.isDisplayed()) {
				continue;
			}
			List<WebElement> tds = row.findElements(By.xpath(".//td"));
			WebElement TARGETCOLUMN = tds.get(executorActions.get(0).getElement().getSequence());
			String columnvalue = TARGETCOLUMN.getText().trim();
			if (columnvalue.equals(executorActions.get(0).getData())) {
				return Optional.ofNullable(row);
			}

		}
		return Optional.empty();
	}

	@Override
	public Optional<WebElement> addRow(WebElement table) {
		// TODO Auto-generated method stub
		return Optional.empty();
	}

	@Override
	public void deleteRow(WebElement table) {
		// TODO Auto-generated method stub

	}

	@Override
	public void click(WebElement element,String data) {

		WebElement click = null;
		try {
			click = element.findElement(By.xpath(".//input[@type='checkbox']"));
		} catch (Exception e) {

		}
		genericmethod.ecplicitWait(2);
		if (click.isDisplayed()) {

			((JavascriptExecutor) this.getDriver()).executeScript("arguments[0].click();", click);
		}
		((JavascriptExecutor) this.getDriver()).executeScript("arguments[0].click();", element);
	}

	@Override
	public Optional<WebElement> findTargetElement(WebElement targetRow, ExecutorAction executorAction) {
		/*
		 * int i=0; WebElement td = null; WebElement targetEle = null; int n =
		 * executorAction.getElement().getSequence()+1; try { try {
		 * targetEle=targetRow.findElement(By.xpath("/parent::tr/td["+n+"]/child::input"
		 * )); } catch (Exception e) { String data=targetRow.getText(); int n1 =
		 * executorAction.getElement().getSequence(); targetEle=
		 * this.driver.findElement(By.xpath(
		 * "//tr[@class='searclist1a']//td[contains(text(),'"+data.trim()+
		 * "')]/following-sibling::td["+n1+"]")); } } catch (Exception e) { } return
		 * Optional.ofNullable(targetEle);
		 */

		List<WebElement> cells = targetRow.findElements(By.xpath(".//td"));
		if (cells.isEmpty()) {
			return Optional.empty();
		}
		return Optional.ofNullable(cells.get(executorAction.getElement().getSequence()));
	}

	@Override
	public void input(WebElement element, String data) {

		try {
			element = element.findElement(By.xpath(".//input"));
			try {
				element.clear();
			} catch (Exception e) {
			}
			element.sendKeys(data);
		} catch (Exception e) {
			element.clear();
			element.sendKeys(data);
		}
	}

	@Override
	public Optional<String> getValue(ExecutorAction elementAction, WebElement element) {
		String returnValue = null;
		returnValue = element.getAttribute("value");
		if (returnValue == null || StringUtils.isEmpty(returnValue)) {
			returnValue = element.getText();
		}
		return Optional.ofNullable(returnValue.trim());
	}

	@Override
	public void mouseHover(WebElement element) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void dragAndDrop(WebElement sourceElement, WebElement targetElement) {
		// TODO Auto-generated method stub
		
	}

}
