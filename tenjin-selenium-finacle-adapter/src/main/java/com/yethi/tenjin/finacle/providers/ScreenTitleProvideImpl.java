package com.yethi.tenjin.finacle.providers;

import java.util.Optional;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import com.yethi.tenjin.Location;
import com.yethi.tenjin.sdk.exceptions.LearnerException;
import com.yethi.tenjin.sdk.providers.ScreenTitleProvider;
import com.yethi.tenjin.sdk.providers.impl.DefaultScreenTitleProvider;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ScreenTitleProvideImpl extends DefaultScreenTitleProvider implements ScreenTitleProvider{
	@Override
	public Optional<String> getScreenTitle(WebDriver driver, Location location) {
		if (driver == null) {
			log.warn("Cannot get screen title --> driver is null");
			return Optional.empty();
		}
		try {
			if(location.getType().equalsIgnoreCase("tab")) {
			String	screenTitle=location.getTitle();
			return Optional.of(screenTitle);
			}else if(location.getType().equalsIgnoreCase("table")){
			 String	screenTitle=location.getTitle();
			 return Optional.of(screenTitle);
			}else {
			String  screenTitle  = driver.findElement(By.className("page-heading")).getText();
			
			if(screenTitle==null) {
				screenTitle=driver.getTitle();
			}
			return Optional.of(screenTitle.trim());
			}
		} catch (Exception e) {
			
			log.error("Error occurred while getting screenTitle");
			throw new LearnerException("Could not identify screenTitle");
		}

		//return Optional.of(driver.getTitle());
	}

}
