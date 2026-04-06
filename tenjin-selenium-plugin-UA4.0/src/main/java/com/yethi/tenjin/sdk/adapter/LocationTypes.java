package com.yethi.tenjin.sdk.adapter;

import java.util.Collections;
import java.util.List;

import com.yethi.tenjin.agent.learner.LocationType;
import com.yethi.tenjin.sdk.providers.impl.DefaultScreenTitleProvider;
import com.yethi.tenjin.sdk.providers.impl.DefaultWrapperProvider;

public class LocationTypes {
	public List<LocationType> getNativeLocationTypes() {
		LocationType defaultLocationType = new LocationType();
		defaultLocationType.setType("PAGE");
		defaultLocationType.setTitleProvider(new DefaultScreenTitleProvider());
		defaultLocationType.setWrapperProvider(new DefaultWrapperProvider());
		
		return Collections.singletonList(defaultLocationType);
	}
}
