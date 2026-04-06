package com.yethi.tenjin.appium.sdk.adapter.model;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * This class provides Java Bean for native element attributes.
*/

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Classification {

	private String tag;
	
	private Map<String, String[]> attributes;
}

