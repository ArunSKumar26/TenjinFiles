package com.yethi.tenjin.sdk.providers.impl;

import java.util.ArrayList;
import java.util.List;

import com.yethi.tenjin.Location;
import com.yethi.tenjin.sdk.adapter.Application;
import com.yethi.tenjin.sdk.providers.PathProvider;

public class DefaultPathProvider implements PathProvider {
	
	protected Application application;
	
	public DefaultPathProvider(Application application) {
		this.application = application;
	}
	
	@Override
	public List<Location> getPathsFrom(Location currentLocation) {
		return new ArrayList<>();
	}

	@Override
	public void navigateToPath(Location path) {
		// Empty default implementation. Do nothing.
	}
}
