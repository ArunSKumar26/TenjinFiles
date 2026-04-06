package com.yethi.tenjin.sdk.tests.adapters.burgan.providers;

import java.util.Optional;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.yethi.tenjin.sdk.providers.LabelProvider;
import com.yethi.tenjin.sdk.providers.impl.DefaultLabelProvider;

public class BurganLabelProvider extends DefaultLabelProvider implements LabelProvider {
	@Override
	public Optional<String> getLabel(WebElement element, WebDriver driver, String elementType) {
		return super.getLabel(element, driver, elementType);
	}
}		
