package com.yethi.tenjin.selenium.adapter.autolearner;

import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.JavascriptExecutor;

import com.yethi.tenjin.Location;
import com.yethi.tenjin.Locator;
import com.yethi.tenjin.TestObject;
import com.yethi.tenjin.agent.learner.GuiLearner;
import com.yethi.tenjin.agent.learner.Learner;
import com.yethi.tenjin.agent.learner.MRBLearner;
import com.yethi.tenjin.agent.selenium.utils.ElementLocatorScripts;
import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.executor.ActionType;
import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.executor.ExecutorActionOutput;
import com.yethi.tenjin.executor.ExecutorLocation;
import com.yethi.tenjin.sdk.adapter.Application;
import com.yethi.tenjin.sdk.exceptions.AutException;
import com.yethi.tenjin.sdk.exceptions.BridgeException;
import com.yethi.tenjin.sdk.exceptions.ExecutorException;
import com.yethi.tenjin.selenium.executor.ActionExecutor;
import com.yethi.tenjin.selenium.executor.impl.ActionExecutorImpl;
import com.yethi.tenjin.selenium.utils.SwitchToTargetContext;

import lombok.extern.slf4j.Slf4j;

/**
 * @author Virupaksha.VT
 *
 */
@Slf4j
public class AutoLearnActionExecutor {

	public Location executeAction(Application application, AutoLearningBlocks block) {

		if (Application.abortRun.get()) {
			throw new AutException();
		}

		if (block.getScreen() != null) {

			try {
				SwitchToTargetContext contextSwitcher = new SwitchToTargetContext();
				contextSwitcher.switchToContext(application.getDriver(), block.getScreen().getPath());
			} catch (ExecutorException e) {
				log.error("Error switching to the correct context", e);
			}
		}

		ActionExecutor actionExecutor = new ActionExecutorImpl();

		for (ExecutorAction action : block.getActions()) {

			if (action.getActionType().equals(ActionType.LEARN)) {
				return this.learn(block.getScreen(), application);
			} else {

				ExecutorActionOutput actionOutput = actionExecutor.executeAction(application, action);

				if (shouldTerminate(actionOutput)) {
					log.error(
							"Terminating action sequence execution as result of current action is {} and terminate on error flag is set to true",
							ActionResult.E.toString());
				}
			}
		}

		return null;
	}

	private boolean shouldTerminate(ExecutorActionOutput output) {
		return output == null || ActionResult.E.equals(output.getResult()) && output.getAction().isTerminateOnError();
	}

	private Location learn(ExecutorLocation location, Application application) {

		List<TestObject> elements = null;

		elements = (location.isMultiRecordBlock())
				? this.learnMRBScreen(location.getLocator(), application, location.getType())
				: this.learnScreen(location.getLocator().getValue(), application);

		Location loc = new Location();
		loc.setTitle(location.getTitle());
		loc.setPath(location.getPath());
		loc.setLocator(location.getLocator());
		loc.setFunctionId(location.getFunctionId());
		loc.setElements(elements);
		return loc;
	}

	private List<TestObject> learnMRBScreen(Locator locator, Application application, String type) {

		MRBLearner tableLearner = new MRBLearner();
		((JavascriptExecutor) application.getDriver()).executeScript(ElementLocatorScripts.LOAD_ABSOLUTE_XPATH_CLASSES,
				new Object());
		List<Locator> locators = new ArrayList<>(1);
		locators.add(locator);

		return tableLearner.learnTheTable(application, locators, type);

	}

	private List<TestObject> learnScreen(String wrapper, Application application) throws BridgeException {
		GuiLearner learner = new Learner(application);
		return learner.learn(wrapper);

	}

}
