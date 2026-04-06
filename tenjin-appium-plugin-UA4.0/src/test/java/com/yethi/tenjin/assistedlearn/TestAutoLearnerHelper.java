package com.yethi.tenjin.assistedlearn;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.yethi.tenjin.Locator;
import com.yethi.tenjin.LocatorType;
import com.yethi.tenjin.TestObject;
import com.yethi.tenjin.appium.sdk.adapter.learner.AutoLearnHelperImpl;
import com.yethi.tenjin.executor.ExecutorAction;

/**
 * @author Virupaksha.VT
 *
 */
class TestAutoLearnerHelper {

	@Test
	void test() {

		TestObject testObj = new TestObject();
		Locator id = new Locator();
		id.setType(LocatorType.ID);
		id.setValue("Hi");
		testObj.setLocators(Arrays.asList(id));

		Locator xpath = new Locator();
		xpath.setType(LocatorType.XPATH);
		xpath.setValue("xpath");

		Locator id1 = new Locator();
		id1.setType(LocatorType.ID);
		id1.setValue("id");

		TestObject testObj1 = new TestObject();
		testObj1.setLocators(Arrays.asList(xpath, id1));
		testObj1.setType("textbox");

		AutoLearnHelperImpl helper = new AutoLearnHelperImpl();
		
		ExecutorAction action = new ExecutorAction();
		action.setElement(testObj);

		Optional<ExecutorAction> obj = helper.getLearntElement(action, Arrays.asList(testObj1),"");

		if (obj.isPresent()) {
			assertTrue(true);
		}else {
			assertTrue(false);
		}

	}

}
