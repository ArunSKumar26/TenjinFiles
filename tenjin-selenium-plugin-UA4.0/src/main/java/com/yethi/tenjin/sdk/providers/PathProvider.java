package com.yethi.tenjin.sdk.providers;

import java.util.List;

import com.yethi.tenjin.Location;

public interface PathProvider {
	
	public List<Location> getPathsFrom(Location currentLocation);

	public void navigateToPath(Location path);

}
