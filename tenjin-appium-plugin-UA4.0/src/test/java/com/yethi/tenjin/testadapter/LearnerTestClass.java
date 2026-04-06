package com.yethi.tenjin.testadapter;

import java.util.ArrayList;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import com.yethi.tenjin.Location;
import com.yethi.tenjin.appium.sdk.adapter.exception.LearnerException;
import com.yethi.tenjin.appium.sdk.adapter.learner.LearnerTaskAbstract;
import com.yethi.tenjin.appium.sdk.adapter.provider.LabelProvider;
import com.yethi.tenjin.sdk.exceptions.ExecutorException;

/**
 * @author Virupaksha.VT
 *
 */

public class LearnerTestClass extends LearnerTaskAbstract {

	@Override
	public void initialize() throws ExecutorException {
		// TODO Auto-generated method stub

	}

	@Override
	public void preLearning() throws LearnerException {
		// TODO Auto-generated method stub

	}

	@Override
	public void postLearning() throws LearnerException {
		// TODO Auto-generated method stub

	}

	@Override
	public void prePageLearning(Location currentLocation) throws LearnerException {

	}

	@Override
	public void postPageLearning(Location currentLocation) throws LearnerException {
		// TODO Auto-generated method stub

	}

	@Override
	public void preAssistedLearning() throws LearnerException {
		// TODO Auto-generated method stub

	}

	@Override
	public void postAssistedLearning() throws LearnerException {
		// TODO Auto-generated method stub

	}

	@Override
	public ArrayList<Location> getAllPageAreas(Location currentLocation) throws LearnerException {
		// TODO Auto-generated method stub
		return null;
	}


	@Override
	public String getScreenTitle(Location objLocation) throws LearnerException {

		WebElement ele = driver.findElement(By.xpath(
				".//android.view.ViewGroup[@resource-id='com.example.vinayak.loan:id/action_bar']//android.widget.TextView"));

		return ele.getText();
	}

	@Override
	public LabelProvider getLabelProvider() {
		return new CustomLabelProvider();
	}

	@Override
	public boolean shouldSkipLocation(Location location) throws LearnerException {
		// TODO Auto-generated method stub
		return false;
	}

}
