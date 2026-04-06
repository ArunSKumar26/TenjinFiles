package com.yethi.tenjin.sdk.providers.impl;

import java.util.Optional;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.yethi.tenjin.Location;
import com.yethi.tenjin.sdk.exceptions.LearnerException;
import com.yethi.tenjin.sdk.providers.WrapperProvider;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DefaultWrapperProvider implements WrapperProvider {

	@Override
	public Optional<WebElement> getWrapper(WebDriver driver) {
		if(driver == null) {
			log.warn("Cannot find wrapper --> driver is null");
			return Optional.empty();
		}
		
		try {
			WebElement wrapper = driver.findElement(By.xpath("//body"));
			return Optional.of(wrapper);
		} catch (Exception e) {
			log.error("Error occurred while getting wrapper");
			log.error("Error message --> {}", e.getMessage());
			throw new LearnerException("Could not identify wrapper");
		}
	}

	@Override
	public Optional<WebElement> getWrapper(WebDriver driver, Location location) {
		return getWrapper(driver);
	}

}
