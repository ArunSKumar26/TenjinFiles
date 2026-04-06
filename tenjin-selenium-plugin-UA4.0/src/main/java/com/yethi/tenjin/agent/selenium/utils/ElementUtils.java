package com.yethi.tenjin.agent.selenium.utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.yethi.tenjin.agent.learner.Classification;
import com.yethi.tenjin.agent.learner.ElementType;

/**
 * @author Virupaksha.VT
 *
 */

public interface ElementUtils {

	/**
	 * Returns the absolute Xpath of the specified {@link WebElement}
	 * 
	 * @param element the {@link WebElement}
	 * @param driver  the corresponding {@link WebDriver} instance
	 * @return absolute Xpath of the element
	 */
	public String getAbsoluteXPath(WebElement element, WebDriver driver);

	/**
	 * Returns the minimum absolute Xpath of the specified {@link WebElement}
	 * 
	 * @param element the {@link WebElement}
	 * @param driver  the corresponding {@link WebDriver} instance
	 * @return absolute Xpath of the element
	 */
	public String getMinAbsoluteXPath(String absXapth, WebDriver driver);

	/**
	 * Returns the cssselector of the specified {@link WebElement}
	 * 
	 * @param element the {@link WebElement}
	 * @param driver  the corresponding {@link WebDriver} instance
	 * @return {@code String}
	 */
	public String getCssSelector(WebElement element, WebDriver driver);

	/**
	 * Returns the optimized Xpath of the specified {@link WebElement}
	 * 
	 * @param element the {@link WebElement}
	 * @param driver  the corresponding {@link WebDriver} instance
	 * @return optimized Xpath of the element
	 */
	public String getOptimizedXpath(WebElement element, WebDriver driver);
	
	
	public List<String> getSmartLocators(WebElement element,WebDriver driver);

	default Map<String, String> getHTMLAttributesOfElement(WebDriver driver, WebElement element) {

		Map<String, String> attributesMap = new HashMap<>();
		if (driver == null || element == null) {
			return attributesMap;
		}

		@SuppressWarnings("unchecked")
		ArrayList<String> parentAttributes = (ArrayList<String>) ((JavascriptExecutor) driver)
				.executeScript(ElementLocatorScripts.ELEMENT_GET_ALL_ATTRIBUTES, element);

		StringBuilder allAttrs = new StringBuilder();
		String aValue = null;
		for (String s : parentAttributes) {
			String[] split = s.split(":");
			if (split.length >= 2) {
				if (split.length == 2) {
					attributesMap.put(split[0], split[1]);
				} else {
					aValue = s.replace(split[0] + ":", "");
					attributesMap.put(split[0], aValue);
				}
			} else {
				attributesMap.put(split[0], null);
			}

			allAttrs.append(s).append(",");
		}

		attributesMap.put("all", allAttrs.toString());
		attributesMap.put("tag", element.getTagName());

		return attributesMap;
	}

	default String buildCompositeXpath(List<ElementType> elementTypes) {
		StringBuilder builder = new StringBuilder();

		if (elementTypes != null && !elementTypes.isEmpty()) {
			for (ElementType type : elementTypes) {
				if (builder.length() > 0) {
					builder.append(" | ");
				}
				builder.append(buildXpath(type));
			}
		}

		return builder.toString();
	}

	default String buildXpath(ElementType elementType) {

		List<Classification> classifiers = elementType.getClassifiers();

		StringBuilder xpath = new StringBuilder();

		for (Classification classifier : classifiers) {
			if (xpath.length() > 0) {
				xpath.append(" | ");
			}

			xpath.append(buildXpath(classifier));
		}

		return xpath.toString();
	}

	default String buildXpath(Classification classifier) {

		String tagName = classifier.getTag();

		if (tagName == null)
			tagName = "*";

		if (classifier.getAttributes() == null || classifier.getAttributes().isEmpty()) {
			return generateXpath(tagName, null, null);
		}

		StringBuilder compositeXpath = new StringBuilder();

		for (Map.Entry<String, String[]> set : classifier.getAttributes().entrySet()) {

			String identifiedBy = set.getKey();

			for (String value : set.getValue()) {

				if (compositeXpath.length() > 0) {
					compositeXpath.append(" | ").append(generateXpath(tagName, identifiedBy, value));
				} else {
					compositeXpath.append(generateXpath(tagName, identifiedBy, value));
				}

			}
		}

		return compositeXpath.toString();
	}

	private String generateXpath(String tagName, String identifiedBy, String value) {

		if (value != null && (value.startsWith("*") || value.endsWith("*"))) {
			value = value.replace("*", "");
			return "." + CommonUtils.generateTranslatedXpathForContains(tagName, identifiedBy, value);
		}

		/* Modified by Vishnu for TAS3-367 starts */
		if (identifiedBy == null) {
			return ".//" + tagName;

		} else if (identifiedBy.equalsIgnoreCase("xpath") || identifiedBy.equalsIgnoreCase("cssselector")) {
			return value;
		}
		/* Modified by Vishnu for TAS3-367 starts */

		return identifiedBy.equalsIgnoreCase("class")
				? ("." + CommonUtils.generateTranslatedXpathForContains(tagName, identifiedBy, value))
				: ("." + CommonUtils.generateTranslatedXpath(tagName, identifiedBy, value));

	}

}
