package com.yethi.tenjin.sdk.providers.impl;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.yethi.tenjin.TestObject;
import com.yethi.tenjin.agent.selenium.utils.CommonUtils;
import com.yethi.tenjin.sdk.providers.LabelProvider;

import lombok.extern.slf4j.Slf4j;

/**
 * {@code DefaultLabelProvider} is the generic implementation of
 * {@code LabelProvider}
 * <p>
 * 
 * @author Virupaksha.VT
 *
 * @see {@link LabelProvider}
 */
@Slf4j
public class DefaultLabelProvider implements LabelProvider {

	@Override
	public Optional<String> getLabel(WebElement element, WebDriver driver, String elementType) {

		try {
			driver.manage().timeouts().implicitlyWait(Duration.of(0, ChronoUnit.SECONDS));

			return (elementType.equalsIgnoreCase("button") || elementType.equalsIgnoreCase("link"))
					? Optional.of(this.findLabelForButton(element))
					: this.getLabel(element, driver);
		} catch (Exception e) {
			log.debug("Error getting label of [{}] element --> {}", elementType, e.getMessage());
			return Optional.empty();
		}
	}

	@Override
	public Optional<String> getLabel(WebElement element, WebDriver driver) {

		String label = null;

		label = this.findLabelByLabelElement(element, driver);

		return Optional.of(label);

	}

	private String findLabelByLabelElement(WebElement element, WebDriver driver) {
		String label = null;
		driver.manage().timeouts().implicitlyWait(Duration.of(0, ChronoUnit.SECONDS));

		String id = CommonUtils.getOptionalValue(element.getDomAttribute("id")).orElse(null);
		String name = CommonUtils.getOptionalValue(element.getDomAttribute("name")).orElse(null);

		StringBuilder xpathBuilder = new StringBuilder();

		if (id != null && !StringUtils.isEmpty(id))
			xpathBuilder.append("." + CommonUtils.generateTranslatedXpath("label", "for", id)).append("|");

		if (name != null && !StringUtils.isEmpty(name))
			xpathBuilder.append("." + CommonUtils.generateTranslatedXpath("label", "for", name));

		try {
			if (xpathBuilder.length() != 0) {
				
				String finalXpath = xpathBuilder.toString();
				if (finalXpath.endsWith("|")) {
				    finalXpath = finalXpath.substring(0, finalXpath.length() - 1);
				}

				
				WebElement labelElement = driver.findElement(By.xpath(finalXpath));
				label = labelElement.getText();

				if (!labelElement.isDisplayed() && label.isEmpty()) {
					label = labelElement.getAttribute("innerText");
					label = label.replaceAll("\\s", "");
				}
			}

		} catch (NoSuchElementException e) {
			log.debug("Unable to find element label by label tag -- {}", e.getMessage());
		}

		return (label == null || label.isEmpty()) ? this.findLabelByAriaDescribedBy(element, driver) : label;
	}

	private String findLabelByAriaDescribedBy(WebElement element, WebDriver driver) {

		String label = null;

		try {

			String id = element.getDomAttribute("aria-describedby");

			label = (id != null && !id.isEmpty())
					? driver.findElement(By.xpath(CommonUtils.generateTranslatedXpath("*", "id", id))).getText()
					: null;

		} catch (NoSuchElementException e) {
			log.debug("Unable to find element label by aria-describedby -- {}", e.getMessage());
		}

		driver.manage().timeouts().implicitlyWait(Duration.of(10, ChronoUnit.SECONDS));

		return (label == null || label.isEmpty()) ? this.findLabelByAttributes(element) : label;
	}

	private String findLabelByAttributes(WebElement element) {

		String label = element.getAccessibleName();

		return (label == null || label.isEmpty())
				? CommonUtils.getOptionalValue(element.getDomAttribute("title")).orElse(element.getDomAttribute("name"))
				: label;

	}

	private String findLabelForButton(WebElement element) {

		String label = "";

		if (element.getTagName().equalsIgnoreCase("button")) {
			return element.getText();
		} else {
			return (label.isEmpty()) ? CommonUtils.getOptionalValue(element.getDomAttribute("value"))
					.orElse(element.getDomAttribute("alt")) : label;
		}

	}

	@Override
	public boolean isMandatory(WebDriver driver, TestObject testObject, WebElement element) {
		return false;
	}

}
