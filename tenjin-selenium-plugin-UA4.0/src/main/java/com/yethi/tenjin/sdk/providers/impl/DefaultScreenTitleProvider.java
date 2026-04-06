package com.yethi.tenjin.sdk.providers.impl;

import java.util.Optional;

import org.openqa.selenium.WebDriver;

import com.yethi.tenjin.Location;
import com.yethi.tenjin.sdk.providers.ScreenTitleProvider;

import lombok.extern.slf4j.Slf4j;


@Slf4j
public class DefaultScreenTitleProvider implements ScreenTitleProvider {

	@Override
	public Optional<String> getScreenTitle(WebDriver driver, Location location) {
		if (driver == null) {
			log.warn("Cannot get screen title --> driver is null");
			return Optional.empty();
		}

		return Optional.of(driver.getTitle());
	}

}
