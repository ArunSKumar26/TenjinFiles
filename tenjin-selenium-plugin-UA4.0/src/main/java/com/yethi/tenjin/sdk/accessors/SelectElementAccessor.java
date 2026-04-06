package com.yethi.tenjin.sdk.accessors;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import com.yethi.tenjin.executor.ExecutorAction;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class SelectElementAccessor extends DefaultElementAccessor {

	@Override
	public List<String> getAllowedValues(WebElement element) {
		List<String> values = new ArrayList<>();

		List<WebElement> options = element.findElements(By.tagName("option"));
		for (WebElement option : options) {

			String value = option.getText();
			if (value.isEmpty())
				continue;

			values.add(value);
		}

		return values;

	}

	@Override
	public void input(WebElement element, String data) {
		log.debug("Attempting to select by visibletext");
		Select select = new Select(element);
		try {
			select.selectByVisibleText(data);
		} catch (NoSuchElementException e) {
			log.error("Unable to select by visible text. Using value...");
			select.selectByValue(data);
		}
	}

	@Override
	public Optional<String> getValue(ExecutorAction elementAction, WebElement element) {
		String returnValue = null;
		Select select = new Select(element);
		WebElement option = select.getFirstSelectedOption();
		returnValue = option.getText();
		return Optional.ofNullable(returnValue);
	}

}
