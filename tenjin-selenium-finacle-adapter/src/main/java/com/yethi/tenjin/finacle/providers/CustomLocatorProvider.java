package com.yethi.tenjin.finacle.providers;


import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import com.yethi.tenjin.Locator;
import com.yethi.tenjin.LocatorType;
import com.yethi.tenjin.agent.learner.ElementType;
import com.yethi.tenjin.sdk.providers.impl.DefaultLocatorProvider;
import com.yethi.tenjin.sessions.BrowserType;

public class CustomLocatorProvider extends DefaultLocatorProvider{
	
	public CustomLocatorProvider(BrowserType browser) {
		super(browser);
		// TODO Auto-generated constructor stub
	}
	@Override
	public List<Locator> getLocators(WebElement element, WebDriver driver, ElementType elementType) {
		
		List<Locator> locators = new ArrayList<>();
		Locator loc = new Locator();
		if (elementType != null && elementType.getType().equalsIgnoreCase("table")) {
			loc.setType(LocatorType.CLASSNAME);
			loc.setValue(element.findElement(By.xpath(
					"./tbody/tr/td[starts-with(@class,'searcheader')]|./thead/tr/th[starts-with(@class,'searcheader')]"))
					.getAttribute("class"));
		} else {
			loc.setType(LocatorType.ID);
			loc.setValue(element.getAttribute("id"));
		}
		locators.add(loc);
		return locators;
	}
//	@Override
//	public List<Locator> getLocators(String absXpath, WebElement element, WebDriver driver) {
//		
//		
//		List<Locator> locators = new ArrayList<>();
//		
//		Locator loc = new Locator();
//		if(type.getType().equalsIgnoreCase("table")) {
//			try {
//				loc.setType(LocatorType.CLASSNAME);
//				loc.setValue(element.findElement(By.xpath("./tbody/tr/td[contains(@class,'searcheader')]")).getAttribute("class"));
//			} catch (Exception e) {
//				loc.setType(LocatorType.ID);
//				loc.setValue(element.getAttribute("id"));
//			}
//		}else {
//			
//		
//		loc.setType(LocatorType.ID);
//		loc.setValue(element.getAttribute("id"));
//		}
//		locators.add(loc);
//		
//		 return locators;
//	}

}
