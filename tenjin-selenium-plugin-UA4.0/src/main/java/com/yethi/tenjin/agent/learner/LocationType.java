package com.yethi.tenjin.agent.learner;

import com.yethi.tenjin.sdk.providers.ScreenTitleProvider;
import com.yethi.tenjin.sdk.providers.WrapperProvider;

import lombok.Data;

@Data
public class LocationType {
	private String type;
	private ScreenTitleProvider titleProvider;
	private WrapperProvider wrapperProvider;
}
