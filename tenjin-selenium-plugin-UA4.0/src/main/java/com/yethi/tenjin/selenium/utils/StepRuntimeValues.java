package com.yethi.tenjin.selenium.utils;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * @author Virupaksha.VT
 *
 */
public final class StepRuntimeValues {

	private static final Map<String, String> values = Collections.synchronizedMap(new LinkedHashMap<>());

	private StepRuntimeValues() {
	}

	public static String getRunTimeValue(String key) {
		synchronized (values) {
			return values.get(key);
		}
	}

	public static String removeRunTimeValue(String key) {
		synchronized (values) {
			return values.remove(key);
		}
	}

	public static void setRunTimeValue(String label, String value) {
		synchronized (values) {
			values.put(label, value);
		}
	}

	public static Map<String, String> clearAndGetRunTimeValues() {
		synchronized (values) {
			Map<String, String> copy = new LinkedHashMap<>(values);
			values.clear();
			return copy;
		}
	}
}
