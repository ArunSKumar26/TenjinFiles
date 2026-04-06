package com.yethi.tenjin.sdk.providers;

import java.util.Optional;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.yethi.tenjin.Location;

public interface WrapperProvider {
	
	public Optional<WebElement> getWrapper(WebDriver driver);
	
	public Optional<WebElement> getWrapper(WebDriver driver, Location location);
	
}
