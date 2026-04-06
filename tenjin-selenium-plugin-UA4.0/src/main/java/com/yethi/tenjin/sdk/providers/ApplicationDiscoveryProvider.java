package com.yethi.tenjin.sdk.providers;

import java.util.List;

import com.yethi.tenjin.Location;
import com.yethi.tenjin.sdk.exceptions.LearnerException;
import com.yethi.tenjin.selenium.adapter.autolearner.legacy.LocationLearningResult;

public interface ApplicationDiscoveryProvider {

	public void preLearning();

	public void postLearning(List<LocationLearningResult> learntLocations);

	public void preLocationLearning(Location location);

	public void postLocationLearning(Location location);

	public boolean shouldSkipLocation(Location location);

	public void preAssistedLearning() throws LearnerException;

	public void postAssistedLearning() throws LearnerException;

}
