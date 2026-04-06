package com.yethi.tenjin.appium.util;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 
 * @author yethi
 *
 */
public final class StepRuntimeValues {

	private static final Map<String, String> values = Collections.synchronizedMap(new LinkedHashMap<>());

	private StepRuntimeValues() {

	}

	/**
	 * 
	 * @param key
	 * @return
	 */
	public static String getRunTimeValue(String key) {

		synchronized (values) {

			return values.get(key);

		}

	}

	/**
	 * 
	 * @param key
	 * @return
	 */
	public static String removeRunTimeValue(String key) {

		synchronized (values) {

			return values.remove(key);

		}

	}

	/**
	 * 
	 */
	public static void setRunTimeValue(String label, String value) {

		synchronized (values) {

			values.put(label, value);

		}

	}

	/**
	 * 
	 * @return
	 */
	public static Map<String, String> clearAndGetRunTimeValues() {

		synchronized (values) {

			Map<String, String> copy = new LinkedHashMap<>(values);

			values.clear();

			return copy;

		}
	}
}
