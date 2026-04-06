package com.yethi.tenjin.finacle.providers;

import java.util.List;
import java.util.Optional;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import lombok.extern.slf4j.Slf4j;
import com.yethi.tenjin.Location;
import com.yethi.tenjin.Locator;
import com.yethi.tenjin.LocatorType;
import com.yethi.tenjin.sdk.exceptions.LearnerException;
import com.yethi.tenjin.sdk.providers.WrapperProvider;
import com.yethi.tenjin.sdk.providers.impl.DefaultWrapperProvider;
import com.yethi.tenjin.agent.learner.StandardLocationType;

@Slf4j
public class WrapperProviderImpl extends DefaultWrapperProvider implements WrapperProvider{

	@Override
	public Optional<WebElement> getWrapper(WebDriver driver) {
		try {
			WebElement wrapper = driver.findElement(By.xpath(".//table[@class='innertable']"));
			return Optional.of(wrapper);
		} catch (Exception e) {
			log.error("Error occurred while getting wrapper");
			throw new LearnerException("Could not identify wrapper");
		}
	}
	
	@Override
	public Optional<WebElement> getWrapper(WebDriver driver, Location location) {
		WebElement wrapper = null;
		Locator locator = new Locator();
		locator.setType(LocatorType.XPATH);
		if (location.getType().equals(StandardLocationType.PAGE.toString())) {
			wrapper = driver.findElement(By.xpath(".//form"));
			locator.setValue(".//form");
			}
		else if (location.getType().equalsIgnoreCase(StandardLocationType.TAB.toString())) {
		//	 wrapper = driver.findElement(By.xpath(".//table[@class='innertable']"));
			wrapper = driver.findElement(By.xpath(".//body[@class='cbody']"));
		//	 locator.setValue(".//table[@class='innertable']");
			locator.setValue(".//body[@class='cbody']");
		}
		
		else if(location.getType().equals(StandardLocationType.TABLE.toString())) {
				List<WebElement> mrb = driver.findElements(By.xpath(".//td[starts-with(@class,'searcheader')]/parent::tr/parent::tbody/parent::table"));
				for(WebElement wrap: mrb) {
					if(wrap.isDisplayed()) {
					wrapper = wrap;
					break;
					}
				}
			}
		else {
			wrapper = driver.findElement(By.xpath(".//body[@class='cbody']"));
			return Optional.of(wrapper);
		}
		location.setLocator(locator);
		return Optional.ofNullable(wrapper);
		//return getWrapper(driver);
	}
}
