package com.yethi.tenjin.sdk.providers;

import java.util.Optional;

import org.openqa.selenium.WebDriver;

import com.yethi.tenjin.Location;


public interface ScreenTitleProvider {

	public Optional<String> getScreenTitle(WebDriver driver, Location loaction);

}
