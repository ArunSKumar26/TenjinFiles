package com.yethi.tenjin.appium.sdk.adapter.executor;

import com.yethi.tenjin.Location;
import com.yethi.tenjin.executor.ExecutorBlock;
import com.yethi.tenjin.sdk.exceptions.BridgeException;


/**
 * This interface defines for navigation to page(screens).
 * @author Virupaksha.VT
 *
 */
public interface CommonMethods {

	/** This method is used to navigate to page based on location as parameter typically in learning task. */
	public void navigateToPage(Location location) throws BridgeException;
	
	/** This method is used to navigate to page based on block as parameter typically in execution task. */
	public void navigateToPage(ExecutorBlock block) throws BridgeException;
	
}
