package com.yethi.tenjin.finacle.providers;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import com.yethi.tenjin.finacle.generic.GenericMethods;
import com.yethi.tenjin.sdk.providers.MRBHeaderProvider;
import com.yethi.tenjin.sdk.providers.impl.DefaultMRBHeaderProvider;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CustomMrbHeaderProvider extends DefaultMRBHeaderProvider implements MRBHeaderProvider{

//	private static final Logger logger = LoggerFactory.getLogger(CustomMrbHeaderProvider.class);
	
	@Override
	public List<WebElement> getHeaderElements(WebDriver driver, WebElement element) {
		List<WebElement> rows= new ArrayList<>();
		List<WebElement> tables= driver.findElements(By.xpath(".//td[starts-with(@class,'searcheader')]/parent::tr/parent::tbody/parent::table"));
		for(WebElement table:tables) {
			if(table.isDisplayed()) {
				rows.add(table);
			}
		}
		WebElement ele=null;
		try {
			ele = rows.get(GenericMethods.MRBNumber);
			if(element.getAttribute("class").equalsIgnoreCase("searcheader")) {
			GenericMethods.MRBNumber=GenericMethods.MRBNumber+1;
			}
			
		} catch (Exception e) {
			log.error("unable to locate the mrb");
			
			return element.findElements(By.xpath(".//tbody//tr//th"));
		}
		
		//return ele.findElements(By.xpath("./tbody/tr/td"));
		return ele.findElements(By.xpath("./tbody/tr/td[contains(@class,'header')]"));
	}

	@Override
	public Optional<String> getHeaderLabel(WebDriver driver, WebElement element) {
		return Optional.of(element.getText());
	}

	
}
