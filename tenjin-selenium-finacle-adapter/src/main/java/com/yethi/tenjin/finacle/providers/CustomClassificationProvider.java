package com.yethi.tenjin.finacle.providers;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;

import com.yethi.tenjin.agent.learner.Classification;
import com.yethi.tenjin.agent.learner.ElementType;
import com.yethi.tenjin.sdk.providers.impl.DefaultClassificationProvider;

import lombok.extern.slf4j.Slf4j;

import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
@Slf4j
public class CustomClassificationProvider extends DefaultClassificationProvider {
	
	private static final String DEFAULT_CLASSIFICATION = "WebElement";

	@Override
	public Optional<String> classify( WebElement element,Map<String, String> elementAttributes, List<ElementType> availableElementTypes) {
		if (availableElementTypes == null || availableElementTypes.isEmpty()) {
			log.warn("No available element types specified. Default classification will be assigned");
			return Optional.of(DEFAULT_CLASSIFICATION);
		}
		for (int i = availableElementTypes.size() - 1; i >= 0; i--) {
			ElementType type = availableElementTypes.get(i);
			if (match(elementAttributes, type.getClassifiers(), element)) {
				log.debug("Classified element as {}", type.getType());
				return Optional.of(type.getType());
			}
		}
        log.warn("Could not classify element using available classifiers. Default classification will be assigned");
		return Optional.of(DEFAULT_CLASSIFICATION);
	}

	private boolean match(Map<String, String> attributes, List<Classification> classifiers, WebElement element) {
		if (attributes == null || attributes.entrySet().isEmpty()) {
			log.error("Error classifying element --> Attributes is empty");
			return false;
		}

		boolean matched = false;
		
		for (Classification classifier : classifiers) {
			if (match(attributes, classifier, element)) {
				matched = true;
				break;
			}
		}

		return matched;
	}

	private boolean match(Map<String, String> attributes, Classification classifier, WebElement element) {
		String tagName = classifier.getTag();

		boolean tagMatch = false;

		if (tagName == null || (attributes.get("tag") != null
				&& StringUtils.trim(tagName).equalsIgnoreCase(attributes.get("tag")))) {
			tagMatch = true;
		}
		
		if (!tagMatch) {
			// Match by tag name failed. So no use trying to match by attributes
			return false;
		}
		
		if(isTableElement(attributes, classifier, element)) {
			return true;
		}

		return (classifier.getAttributes() == null || classifier.getAttributes().isEmpty())
				|| matchByAttributes(attributes, classifier.getAttributes());
	}

	private boolean matchByAttributes(Map<String, String> elementAttributes,
			Map<String, String[]> classifierAttributes) {
		if (classifierAttributes == null || classifierAttributes.entrySet().isEmpty()) {
			log.error("Error matching element by attributes. Classifier attributes are not specified");
			return false;
		}

		boolean matchFound = false;

		for (Entry<String, String[]> entry : classifierAttributes.entrySet()) {
			for (String value : entry.getValue()) {
				log.debug("Checking match for element attribute ({}={})", entry.getKey(), value);

				String actualMatchValue = elementAttributes.get(entry.getKey());
				if (actualMatchValue == null)
					actualMatchValue = "";
				matchFound = match(value, actualMatchValue);
				if (matchFound) {
					log.debug("Successfully matched attribute ({}={})", entry.getKey(), value);
					break;
				}

			}

			if (matchFound) {
				break;
			}
		}

		return matchFound;
	}
	
	
	private boolean match(String expectedValue, String actualValue) {

		expectedValue = expectedValue != null ? expectedValue.toLowerCase() : "";
		actualValue = actualValue != null ? actualValue.toLowerCase() : "";
		String trimmedExpectedValue = expectedValue.replace("*", "");
		if (expectedValue.startsWith("*") && expectedValue.endsWith("*")) {
			return actualValue.contains(trimmedExpectedValue);
		} else if (expectedValue.startsWith("*")) {
			return actualValue.endsWith(trimmedExpectedValue);
		} else if (expectedValue.endsWith("*")) {
			return actualValue.startsWith(trimmedExpectedValue);
		} else {
			return actualValue.equalsIgnoreCase(trimmedExpectedValue);
		}

	}

public boolean isTableElement(Map<String, String> attributes, Classification classifier, WebElement element) {
		
		List<WebElement> refTableEle = element.findElements(By.xpath(".//td[starts-with(@class,'searcheader')]/parent::tr/parent::tbody/parent::table"));
		
		if(refTableEle != null && refTableEle.size()>0) {
			return true;
		}
		
		return false;
	}

}
