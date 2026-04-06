package com.yethi.tenjin.finacle.accessors;

import java.util.List;
import java.util.Optional;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.WebElement;
import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.sdk.accessors.DefaultMRBElementAccessor;
import com.yethi.tenjin.sdk.accessors.ElementAccessor;

import lombok.extern.slf4j.Slf4j;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.By;

@Slf4j
public class CustomTableAccessor extends DefaultMRBElementAccessor implements ElementAccessor{

	@Override
	public Optional<WebElement> addRow(WebElement table) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void deleteRow(WebElement table) {
		// TODO Auto-generated method stub
	}
	
	@Override
	public void doubleClick(WebElement element) {
		((JavascriptExecutor)driver).executeScript("arguments[0].dispatchEvent(new MouseEvent('dblclick', { bubbles: true }));", element);
	}
	
	@Override
	public void click(WebElement element,String data) {
		try {
			 Actions a = new Actions(driver);
		      a.moveToElement(element);
		      a.perform();
		      element.click();
		} catch (Exception e) {
			 ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
		}
	}
	
	

	@Override
	public Optional<WebElement> findTargetElement(WebElement targetRow, ExecutorAction executorAction) {
		WebElement td = null;
		WebElement targetEle = null;
		
		int n = executorAction.getElement().getSequence() + 1;
		try {
			try {
				td = targetRow.findElement(By.xpath(".//th[" + (n - 1) + "]"));
				
			} catch (Exception e) {
				try {
					if(executorAction.getAction().toString().equalsIgnoreCase("CLICK"))
						try {
							td=targetRow.findElement(By.xpath(".//th[@data-label='"+executorAction.getElement().getLabel()+"']"));
						} catch (Exception e1) {
							td = targetRow.findElement(By.xpath(".//td[" + n + "]"));
						}				
				} catch (Exception e1) {
					td = targetRow.findElement(By.xpath(".//td[" +  (n - 1) + "]"));
				}
			}
			if(executorAction.getAction().toString().equalsIgnoreCase("CLICK"))
				targetEle = td.findElement(By.xpath(".//a[1]|.//button[1]|.//input[@type='radio']"));

		} catch (Exception e) {
			log.error("Could not locate table element target");
			//throw new ExecutorException("Could not locate table element target");
		}
		return Optional.ofNullable(targetEle);
	}

	@Override
	public Optional<WebElement> queryTargetRow(WebElement tableElement, List<ExecutorAction> executorActions) {
		WebElement targetRow = null;

		try {
			targetRow = tableElement.findElement(By.xpath(".//following::*[text()='"+executorActions.get(0).getData()+"']/ancestor::tr[1]"));
		} catch (Exception e) {
			List<WebElement> tables = driver.findElements(By.xpath(".//table[@role='grid']"));
			for (WebElement table : tables) {
				if(table.isDisplayed()) {
					try {
						targetRow = table.findElement(By.xpath(".//following::*[text()='"+executorActions.get(0).getData()+"']/ancestor::tr[1]"));
						break;
					} catch (Exception e1) {
						log.error("Could not query the target Row ");
					}
				}
			}
		}
		if(targetRow==null && tableElement==null) {
			try {
				targetRow = driver.findElement(By.xpath(".//*[text()='CV | EXP 25 Lacs | DP L1 | VC 1']/ancestor::tr[1]"));
			} catch (Exception e) {}
		}
		
		//if(targetRow==null)
			//throw new ExecutorAction("Could not locate target Row in the table");
		return Optional.ofNullable(targetRow);
		//return Optional.empty();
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
