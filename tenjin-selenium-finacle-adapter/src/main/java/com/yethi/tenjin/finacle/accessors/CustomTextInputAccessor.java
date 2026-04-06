package com.yethi.tenjin.finacle.accessors;

import java.awt.Robot;
import java.awt.event.KeyEvent;
import java.time.Duration;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Optional;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.sdk.accessors.DefaultElementAccessor;
import com.yethi.tenjin.sdk.accessors.ElementAccessor;

public class CustomTextInputAccessor extends DefaultElementAccessor implements ElementAccessor {
	
	@Override
	public void input(WebElement element, String data) {
		int i=0;
		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(60));
		wait.until(ExpectedConditions.visibilityOf(element));
		if (data.contains("@@DATE")) {
			if(data.contains(";;")) {
				try {
					element.clear();
				} catch (Exception e) {
				}
				if(data.contains("-")) {
					data=data.split(";;")[1].toString();
					data=data.replace("-","").trim();
					int digit=Integer.parseInt(data);
					LocalDate currendate=LocalDate.now();
					LocalDate Date = currendate.minusDays(digit);	
					DateTimeFormatter formatter=DateTimeFormatter.ofPattern("dd-MM-yyyy");
					String	pastDate=Date.format(formatter);
					 ((JavascriptExecutor) getDriver()).executeScript("arguments[0].innerText = arguments[1];",element,pastDate);
					element.sendKeys(Keys.TAB);		
					
				}else if(data.contains("+")) {
					data=data.split(";;")[1].toString();
					data=data.replace("+","").trim();
					int digit=Integer.parseInt(data);
					LocalDate currendate=LocalDate.now();
					LocalDate Date=currendate.plusDays(digit);
					DateTimeFormatter formatter=DateTimeFormatter.ofPattern("dd-MM-yyyy");
				   String futureDate=Date.format(formatter);
				   ((JavascriptExecutor) getDriver()).executeScript("arguments[0].innerText = arguments[1];",element,futureDate);
				   element.sendKeys(Keys.TAB);
				}
				
			}else  {
				try {
					element.clear();
				} catch (Exception e) {
				}
				LocalDate currendate=LocalDate.now();
				DateTimeFormatter formatter=DateTimeFormatter.ofPattern("dd-MM-yyyy");
				String Date=currendate.format(formatter);
				data=Date;
				element.sendKeys(data);
				element.sendKeys(Keys.TAB);
			}

		} else {
			try {
				try {
					element.clear();
				} catch (Exception e) {
				}

				if (!element.getAttribute("readOnly").isEmpty()) {
					try {
						((JavascriptExecutor) getDriver()).executeScript("arguments[0].scrollIntoView(true);", element);
						((JavascriptExecutor) getDriver()).executeScript("arguments[0].removeAttribute('readonly');",
								element);
						   ((JavascriptExecutor) getDriver()).executeScript("arguments[0].innerText = arguments[1];",element,data);
						element.sendKeys(Keys.TAB);
					} catch (Exception e) {
						e.printStackTrace();
					}
				}

			} catch (Exception e) {
				try {
				//	((JavascriptExecutor) getDriver()).executeScript("arguments[0].innerText = arguments[1];",element,data);
				//	element.sendKeys(data);
				//	element.sendKeys(Keys.TAB);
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
							    element,data
							);
						
						
						
					
					}catch(Exception e1) {
		                e.printStackTrace();
					}
				
					} catch (Exception e1) {
					try {
						     element = element.findElement(By.xpath(".//following::input"));
							((JavascriptExecutor) getDriver()).executeScript("arguments[0].innerText = arguments[1];",element,data);
						element.sendKeys(Keys.ENTER);
							
						

					} catch (Exception e2) {
					}

				}
				try {
					Thread.sleep(1000);
					driver.switchTo().alert().accept();
				} catch (Exception e1) {
				}
			}
		}

	}

	@Override
	public Optional<String> getValue(ExecutorAction elementAction, WebElement element) {
		String returnValue = "";
		try {
        	returnValue = element.getAttribute("value");
			
		} catch (Exception e) {
		}
		return Optional.ofNullable(returnValue);

	}

}
