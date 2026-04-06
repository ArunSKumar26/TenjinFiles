package com.yethi.tenjin.appium.sdk.adapter.learner;

import java.util.List;
import java.util.Map;

import com.yethi.tenjin.appium.sdk.adapter.model.Classification;
import com.yethi.tenjin.appium.sdk.adapter.model.ElementType;

/**
 * This class is provided for basic utilities like to get the possible xpaths to
 * locate the element.
 * 
 * @author yethi
 *
 */
public class ElementUtils {

	/**
	 * 
	 * @param elementTypes
	 * @return
	 */
	public String buildCompositeXpath(List<ElementType> elementTypes) {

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

	/**
	 * 
	 * @param classifier
	 * @return
	 */
	public String buildXpath(Classification classifier) {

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

	/**
	 * 
	 * @param elementType
	 * @return
	 */
	public String buildXpath(ElementType elementType) {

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

	/**
	 * 
	 * @param tagName
	 * @param identifiedBy
	 * @param value
	 * @return
	 */
	private String generateXpath(String tagName, String identifiedBy, String value) {

		if (value != null && (value.startsWith("*") || value.endsWith("*"))) {
			
			value = value.replace("*", "");
			
			return "." + CommonElementUtils.generateTranslatedXpathForContains(tagName, identifiedBy, value);
		
		}

		if (identifiedBy == null) {
		
			return ".//" + tagName;
		
		}

		return identifiedBy.equalsIgnoreCase("class")
				? ("." + CommonElementUtils.generateTranslatedXpathForContains(tagName, identifiedBy, value))
				: ("." + CommonElementUtils.generateTranslatedXpath(tagName, identifiedBy, value));

	}

}
