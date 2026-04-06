package com.yethi.tenjin.finacle.accessors;

import com.yethi.tenjin.sdk.accessors.DefaultElementAccessor;
import com.yethi.tenjin.sdk.accessors.ElementAccessor;

import java.awt.Robot;
import java.awt.event.KeyEvent;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.finacle.generic.GenericMethods;
import com.yethi.tenjin.sdk.exceptions.AutException;
import com.yethi.tenjin.selenium.executor.impl.DataActionsExecutorImpl;

import lombok.extern.slf4j.Slf4j;

public class ListAccessors extends DefaultElementAccessor implements ElementAccessor {

	GenericMethods gn = new GenericMethods();

	@Override
	public void input(WebElement element, String data) {
	
		WebElement	option=null;
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
		try {
			option = wait.until(ExpectedConditions.visibilityOfAllElements(element.findElement(By.xpath(".//option[text()='" + data + "']|.//option[contains(text(),'"+data+"')]")))).get(0);
		} catch (Exception e) {
			option=element.findElement(By.xpath(".//option[text()='" + data + "']|.//option[contains(text(),'"+data+"')]"));
		}
		if(data.equalsIgnoreCase("A - Add") || data.equalsIgnoreCase("I - Inquire") || data.equalsIgnoreCase("M - Modify")) {
			element.click();
			element.sendKeys(option.getAttribute("value"));
			element.sendKeys(Keys.ENTER);
			element.sendKeys(Keys.TAB);
		}
		else {
			try {
				
				
				JavascriptExecutor js=(JavascriptExecutor)driver;
				js.executeScript(
					    "arguments[0].value = arguments[1]; " +
					    "if (document.createEvent) { " +
					    "    var changeEvent = document.createEvent('HTMLEvents'); " +
					    "    changeEvent.initEvent('change', true, false); " +
					    "    arguments[0].dispatchEvent(changeEvent); " +
					    "    var blurEvent = document.createEvent('HTMLEvents'); " +
					    "    blurEvent.initEvent('blur', true, false); " +
					    "    arguments[0].dispatchEvent(blurEvent); " +
					    "} else { " +
					    "    var event = document.createEventObject(); " +
					    "    arguments[0].fireEvent('onchange', event); " +
					    "    arguments[0].fireEvent('onblur', event); " +
					    "} " +
					    "var next = arguments[0].nextElementSibling; " +
					    "if (next) next.focus();",
					    element,option.getAttribute("value")
					);
				 
			}catch(Exception e) {
                e.printStackTrace();
			}
		}
		
	}

	@Override
	public List<String> getAllowedValues(WebElement element) {
		List<String> values = new ArrayList<String>();
		Select s = new Select(element);
		List<WebElement> options = s.getOptions();
		for (WebElement option : options) {
			String value = option.getText();
			values.add(value);
		}
		return values;
	}

	@Override
	public Optional<String> getValue(ExecutorAction elementAction, WebElement element) {
		String returnValue = "";
		try {
			Select s = new Select(element);
			WebElement selectedOption = s.getFirstSelectedOption();
			returnValue = selectedOption.getText();
		} catch (Exception e) {

		}
		return Optional.ofNullable(returnValue);

	}
	
	
}
