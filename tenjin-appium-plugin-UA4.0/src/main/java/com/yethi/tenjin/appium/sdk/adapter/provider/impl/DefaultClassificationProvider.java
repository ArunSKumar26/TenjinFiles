package com.yethi.tenjin.appium.sdk.adapter.provider.impl;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.lang3.StringUtils;

import com.yethi.tenjin.appium.sdk.adapter.learner.MobileElementObject;
import com.yethi.tenjin.appium.sdk.adapter.model.Classification;
import com.yethi.tenjin.appium.sdk.adapter.model.ElementType;
import com.yethi.tenjin.appium.sdk.adapter.provider.ClassificationProvider;

import lombok.extern.slf4j.Slf4j;

/**
 * This class provides implementation to classify the element types based on element properties.
 */
/**
 * 
 * @author yethi
 *
 */

@Slf4j
public class DefaultClassificationProvider implements ClassificationProvider {

	private static final String DEFAULT_CLASSIFICATION = "WebElement";

	/**
	 * 
	 */
	public String classify(MobileElementObject mobileElObject, List<ElementType> availableElementTypes) {

		if (availableElementTypes == null || availableElementTypes.isEmpty()) {

			log.warn("No available element types specified. Default classification will be assigned");

			return DEFAULT_CLASSIFICATION;

		}

		for (int i = availableElementTypes.size() - 1; i >= 0; i--) {

			ElementType type = availableElementTypes.get(i);

			if (match(mobileElObject, type.getClassifiers())) {

				log.debug("Classified element as {}", type.getType());

				mobileElObject.setType(type.getType());

				return type.getType();

			}
		}

		log.warn("Could not classify element using available classifiers. Default classification will be assigned");

		mobileElObject.setType(DEFAULT_CLASSIFICATION);

		return DEFAULT_CLASSIFICATION;

	}

	/**
	 * 
	 * @param mobileElObject
	 * @param classifiers
	 * @return
	 */
	private boolean match(MobileElementObject mobileElObject, List<Classification> classifiers) {

		boolean matched = false;

		for (Classification classifier : classifiers) {

			if (match(mobileElObject, classifier)) {

				matched = true;

				break;

			}

		}

		return matched;
	}

	/**
	 * Added by Vishnu for element classification with attributes match starts
	 * 
	 * @param mobileElObject
	 * @param classifier
	 * @return
	 */
	private boolean match(MobileElementObject mobileElObject, Classification classifier) {

		boolean tagMatch = false;

		String tagName = classifier.getTag();

		if (tagName == null || (mobileElObject.getType() != null
				&& (StringUtils.trim(tagName).equalsIgnoreCase(mobileElObject.getType())))) {

			tagMatch = true;

		}

		if (!tagMatch) {
//			Match by tagName failed. So no use trying to match by attributes
			return false;
		}

		if (classifier.getAttributes() != null && !classifier.getAttributes().isEmpty()) {

			return matchByAttributes(mobileElObject, classifier);

		}

		return true;
	}

	Map<String, String> elementAttributes;

	Map<String, String[]> EleClassifierAttributes;

	/**
	 * 
	 * @param mobileElObject
	 * @param classifier
	 * @return
	 */
	private boolean matchByAttributes(MobileElementObject mobileElObject, Classification classifier) {

		elementAttributes = mobileElObject.getAttributes();

		EleClassifierAttributes = classifier.getAttributes();

		if (EleClassifierAttributes == null || EleClassifierAttributes.entrySet().isEmpty()) {

			log.error("Error matching element by attributes. Classifier attributes are not specified");

			return false;

		}

		boolean matchFound = false;

		for (Entry<String, String[]> entry : EleClassifierAttributes.entrySet()) {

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

	/**
	 * 
	 * @param expectedValue
	 * @param actualValue
	 * @return
	 */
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

//		Added by Vishnu for element classification with attributes match ends

}
