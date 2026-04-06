package com.yethi.tenjin.sdk.providers.impl;

import com.yethi.tenjin.Location;
import com.yethi.tenjin.sdk.adapter.Application;
import com.yethi.tenjin.sdk.exceptions.LearnerException;
import com.yethi.tenjin.selenium.adapter.autolearner.legacy.LegacyAssistedLearnerHelper;

public class DefaultWebApplicationDiscoveryProvider extends LegacyAssistedLearnerHelper {

	protected Application application;

	public DefaultWebApplicationDiscoveryProvider(Application application) {
		super(application);
		this.application = application;
	}

	@Override
	public void postLocationLearning(Location location) {
		// default empty implementation
	}

	@Override
	public void preLocationLearning(Location location) {
		// default empty implementation
	}

	@Override
	public boolean shouldSkipLocation(Location location) {
		return false;
	}

	@Override
	public void preAssistedLearning() throws LearnerException {
		// default empty implementation

	}

	@Override
	public void postAssistedLearning() throws LearnerException {
		// default empty implementation

	}

}
