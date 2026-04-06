package com.yethi.tenjin.sdk.providers.impl;

import java.util.List;
import java.util.Optional;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.yethi.tenjin.sdk.providers.MRBHeaderProvider;

/**
 * {@code DefaultMRBHeaderProvider} is default generic implementation of
 * {@link MRBHeaderProvider}.
 * 
 * @author Virupaksha.VT
 *
 */
public class DefaultMRBHeaderProvider implements MRBHeaderProvider {

	@Override
	public List<WebElement> getHeaderElements(WebDriver driver, WebElement element) {
		return element.findElements(By.xpath(".//thead//th"));
	}

	@Override
	public Optional<String> getHeaderLabel(WebDriver driver, WebElement element) {
		return Optional.of(element.getText());
	}

	@Override
	public boolean isMandatory(WebDriver driver, WebElement element) {
		return false;
	}

}
