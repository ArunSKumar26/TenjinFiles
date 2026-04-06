package com.yethi.tenjin.appium.sdk.adapter.learner;

import java.util.Optional;

/**
 * This class provides generic utilities used like generateTranslatedXpath,
 * generateTranslatedXpathForContains methods.
 * 
 * @author yethi
 *
 */
public class CommonElementUtils {

	private CommonElementUtils() {

	}

	/**
	 * 
	 * @param value
	 * @return
	 */
	public static Optional<String> getOptionalValue(String value) {

		if (value != null && !value.isEmpty()) {

			return Optional.of(value);

		}

		return Optional.empty();

	}

	/**
	 * 
	 * @param tagName
	 * @param identifiedBy
	 * @param value
	 * @return
	 */
	public static String generateTranslatedXpath(String tagName, String identifiedBy, String value) {

		return ("//" + tagName + "[translate(@" + identifiedBy
				+ ",'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz')='" + value.toLowerCase() + "']");

	}

	/**
	 * 
	 * @param tagName
	 * @param identifiedBy
	 * @param value
	 * @return
	 */
	public static String generateTranslatedXpathForContains(String tagName, String identifiedBy, String value) {

		return ("//" + tagName + "[contains(translate(@" + identifiedBy
				+ ",'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'" + value.toLowerCase() + "')]");

	}

}
