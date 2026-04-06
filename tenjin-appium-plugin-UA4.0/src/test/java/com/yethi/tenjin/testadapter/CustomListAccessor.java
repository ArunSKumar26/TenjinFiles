package com.yethi.tenjin.testadapter;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.yethi.tenjin.appium.sdk.adapter.accessor.DefaultElementAccessor;
import com.yethi.tenjin.appium.sdk.adapter.learner.MobileElementObject;

public class CustomListAccessor extends DefaultElementAccessor {

	@Override
	public List<String> getAllowedValues(MobileElementObject eleObj, WebElement element) {

		element.click();

		WebDriverWait wait = new WebDriverWait(getDriver(), Duration.ofSeconds(2000));

		WebElement list = wait.until(ExpectedConditions.elementToBeClickable(By.className("android.widget.ListView")));

		List<WebElement> texts = list.findElements(By.className("android.widget.TextView"));

		return texts.stream().map(t -> t.getText()).collect(Collectors.toList());
	}

}
