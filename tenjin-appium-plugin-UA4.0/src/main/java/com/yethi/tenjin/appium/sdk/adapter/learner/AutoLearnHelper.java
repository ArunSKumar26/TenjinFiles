package com.yethi.tenjin.appium.sdk.adapter.learner;

import java.util.List;
import java.util.Optional;

import com.yethi.tenjin.TestObject;
import com.yethi.tenjin.executor.ExecutorAction;

/**
 * This interface defined to initialize learner method like to get the all learnt element.
 * @author yethi
 *
 */
public interface AutoLearnHelper {

	public Optional<ExecutorAction> getLearntElement(ExecutorAction action, List<TestObject> elements, String stage);

}
