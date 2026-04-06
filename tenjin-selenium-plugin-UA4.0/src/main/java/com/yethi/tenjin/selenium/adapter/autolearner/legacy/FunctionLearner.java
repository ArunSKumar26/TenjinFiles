package com.yethi.tenjin.selenium.adapter.autolearner.legacy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.openqa.selenium.WebElement;

import com.yethi.tenjin.Function;
import com.yethi.tenjin.Location;
import com.yethi.tenjin.Locator;
import com.yethi.tenjin.LocatorType;
import com.yethi.tenjin.TestObject;
import com.yethi.tenjin.agent.learner.Learner;
import com.yethi.tenjin.agent.learner.MRBLearner;
import com.yethi.tenjin.agent.selenium.utils.ElementUtils;
import com.yethi.tenjin.agent.selenium.utils.IEBrowserElementUtils;
import com.yethi.tenjin.agent.selenium.utils.OtherBrowsersElementUtils;
import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.sdk.adapter.Application;
import com.yethi.tenjin.sdk.adapter.CommonAttributes;
import com.yethi.tenjin.sdk.adapter.GenericArguments;
import com.yethi.tenjin.sdk.adapter.GuiApplication;
import com.yethi.tenjin.sdk.exceptions.LearnerException;
import com.yethi.tenjin.sdk.exceptions.LocationLearningSkippedException;
import com.yethi.tenjin.sdk.providers.ApplicationDiscoveryProvider;
import com.yethi.tenjin.sessions.BrowserType;
import com.yethi.tenjin.utilities.AgentCommonUtils;

import lombok.extern.slf4j.Slf4j;

/**
 * 
 * @author Sriram Sridharan
 * @author Virupaksha.VT
 *
 */
@Slf4j
public abstract class FunctionLearner implements ApplicationDiscoveryProvider {

	private Application application;
	private Function function;
	private List<LocationLearningResult> locations;
	private int locationSequence;
	private long appId;
	private ElementUtils elementUtils;

	protected Map<String, List<ExecutorAction>> assistedLearningData = null;

	protected FunctionLearner(Application application) {
		this.application = application;
	}

	private void init() {

		this.locationSequence = 0;

		if (((GuiApplication) application).getBrowser().equals(BrowserType.IE)) {
			elementUtils = new IEBrowserElementUtils();
		} else {
			elementUtils = new OtherBrowsersElementUtils();
		}

	}

	public void setFunction(Function function) {
		this.function = function;
	}

	public void setAppId(long appId) {
		this.appId = appId;
	}

	private void navigateToFunction() {
		GenericArguments arguments = GenericArguments.create();
		arguments.set(CommonAttributes.FUNCTION_CODE, this.function.getCode());
		arguments.set(CommonAttributes.MENU_PATH, this.function.getMenuPath());
		if (function.getUserDefinedValues() != null && !function.getUserDefinedValues().isEmpty()) {
			arguments.set(CommonAttributes.USERDEFINED_VALUES,
					AgentCommonUtils.processUserDefinedListofValuesToMap(function.getUserDefinedValues()));
		}
		application.navigateToFunction(arguments);
		log.info("Navigated to {}", this.function.getCode());
	}

	public final List<LocationLearningResult> learnFunction(Map<String, List<ExecutorAction>> assistedLearningData) {

		this.init();

		this.assistedLearningData = assistedLearningData;

		log.info("Initiating legacy learning on Function {}", this.function.getCode());

		this.navigateToFunction();

		this.preLearning();

		Location location = buildIndexLocation("PAGE");
		this.locations = new ArrayList<>();

		navigateAndLearn(location);

		Optional<String> eol = assistedLearningData.entrySet().parallelStream().map(Map.Entry::getKey)
				.filter(key -> key.startsWith("eol_")).findFirst();

		if (eol.isPresent()) {

			final String eolLocationName = eol.get().split("eol_")[1];

			Optional<Location> eolLocation = this.locations.parallelStream()
					.filter(l -> l.getLocation().getTitle().equals(eolLocationName)).map(l1 -> l1.getLocation())
					.findFirst();

			if (eolLocation.isPresent()) {
				((LegacyAssistedLearnerHelper) this).performAssistedLearning(eolLocation.get(), "eol_", this.locations);
			} else {
				throw new LearnerException("Failed to obtain the EOL location specified by " + eol.get()
						+ ", for performing assisted learning.");
			}

		}

		this.postLearning(this.locations);

		Collections.sort(this.locations, (l1, l2) -> l1.getSequence() - l2.getSequence());

		return this.locations;
	}

	public final void navigateAndLearn(Location location) {

//		Added by Vishnu starts
		if (Application.abortRun.get())
			throw new LearnerException("Learning aborted by user.");
//		Added by Vishnu ends

		log.info("Learning location {}", location.getTitle());
		location.setSequence(locationSequence++);

		if (this.shouldSkipLocation(location)) {
			log.info("Learning of location {} is skipped. This will not be learnt", location.getTitle());
			location.setElements(new ArrayList<>());
			location.setName(location.getTitle());
			throw new LocationLearningSkippedException(location.getTitle());
		}

		if (!location.isIndexLocation()) {
			navigateTo(location);
		}

		Optional<WebElement> wrapper = application.getWrapperProvider().getWrapper(application.getDriver(), location);

		if (wrapper.isPresent() && location.getLocator() == null) {
			String xpath = elementUtils.getAbsoluteXPath(wrapper.get(), application.getDriver());
			location.setLocator(new Locator(LocatorType.XPATH, xpath, false));
		}

		// Identify Screen title
		String screenTitle = application.getScreenTitleProvider().getScreenTitle(application.getDriver(), location)
				.orElseThrow(() -> new LearnerException("Couldn't identify the title of " + location.getType()));

		location.setName(screenTitle);
		location.setTitle(this.verifyLocationName(screenTitle));

		try {

			this.preLocationLearning(location);

			((LegacyAssistedLearnerHelper) this).performAssistedLearning(location, "pre_", this.locations);

			this.learnLocation(wrapper, location);

			((LegacyAssistedLearnerHelper) this).performAssistedLearning(location, "post_", this.locations);

		} catch (LocationLearningSkippedException e) {
			this.locations.add(new LocationLearningResult(location, LearningResult.SKIPPED, e.getMessage(),
					location.getSequence()));
		} catch (Exception e) {
			log.error("Learning aborted due to an unexpected error --> {}", e.getMessage());
			this.locations.add(new LocationLearningResult(location, LearningResult.FAILURE, e.getMessage(),
					location.getSequence()));
		}

		// Find paths from this location
		List<Location> pathsFromThisLocation = application.getPathProvider().getPathsFrom(location);

		if (pathsFromThisLocation != null && !pathsFromThisLocation.isEmpty()) {
			for (Location path : pathsFromThisLocation) {

				path.setFunctionId(function.getId());
				path.setAppId(appId);

				try {

					navigateAndLearn(path);

				} catch (LocationLearningSkippedException e) {
					this.locations.add(new LocationLearningResult(path, LearningResult.SKIPPED, e.getMessage(),
							path.getSequence()));
				} catch (Exception e) {
					this.locations.add(new LocationLearningResult(path, LearningResult.FAILURE, e.getMessage(),
							path.getSequence()));
				}
			}
		}
		// Execute Post learning for this location
		this.postLocationLearning(location);

	}

	private void navigateTo(Location location) {
		try {
			application.getPathProvider().navigateToPath(location);
		} catch (Exception e) {
			log.error("Error occurred while navigating to location {}", location.getTitle());
			throw new LearnerException("Could not navigate to Location --> " + location.getTitle());
		}
	}

	private void learnLocation(Optional<WebElement> wrapper, Location location) {

		// Identify Wrapper

		if (wrapper.isPresent()) {

			List<TestObject> testObjects = null;

			testObjects = new Learner(application).learn(location.getPath(), wrapper.get());

			List<TestObject> learnedElements = testObjects.stream().filter(t -> !(t.isMRBElement()))
					.collect(Collectors.toList());

			location.setElements(learnedElements);

			/* Added by Vishnu for TAS3-364 starts */

			this.locations.add(new LocationLearningResult(location, LearningResult.SUCCESS,
					"Successfully learned elements for location " + location.getTitle(), location.getSequence()));

			List<TestObject> tableElements = testObjects.stream().filter(t -> (t.isMRBElement()))
					.collect(Collectors.toList());

			if (!tableElements.isEmpty())
				this.learnMRBScreen(location, tableElements);
		} else {
			this.locations.add(new LocationLearningResult(location, LearningResult.FAILURE,
					"Coundn't get wrapper for location " + location.getTitle(), location.getSequence()));
		}

	}

	private void learnMRBScreen(Location parentLocation, List<TestObject> tableElements) {

		if (!tableElements.isEmpty()) {

			MRBLearner tableLearner = new MRBLearner();

			for (TestObject testObject : tableElements) {

				Location location = null;

				try {

					location = tableLearner.learn(this.application, testObject);

					if (location == null)
						continue;

					if (this.shouldSkipLocation(location)) {
						log.info("Learning of location {} is skipped. This will not be learnt", location.getTitle());
						location.setElements(new ArrayList<>());
						throw new LocationLearningSkippedException(location.getTitle());
					}

					String functionId1 = this.function.getFunctionId();
					location.setFunctionId(functionId1);
					location.setAppId(appId);
					location.setFunctionId(function.getId());
					location.setSequence(locationSequence++);
					location.setType(testObject.getType());

					this.checkForMRBTitle(location);

					try {
						location.setPath(parentLocation.getPath());
					} catch (NullPointerException e) {
						log.error("{} MRB parent location path not found", location.getTitle());
					}

					this.locations.add(
							new LocationLearningResult(location, LearningResult.SUCCESS, null, location.getSequence()));
				} catch (LocationLearningSkippedException e) {
					this.locations.add(new LocationLearningResult(location, LearningResult.SKIPPED, e.getMessage(),
							location.getSequence()));
				} catch (Exception e) {
					log.error("Learning aborted due to an unexpected error --> {}", e.getMessage());
					this.locations.add(new LocationLearningResult(location, LearningResult.FAILURE, e.getMessage(),
							location.getSequence()));
				}

			}
		}
	}

	private void checkForMRBTitle(Location location) {

		Optional<String> screenTitle = Optional.empty();
		try {
			screenTitle = Optional.of(application.getScreenTitleProvider()
					.getScreenTitle(application.getDriver(), location).orElse(location.getTitle()));
		} catch (Exception e) {
			screenTitle = Optional.of(location.getTitle());
		}

		location.setName(screenTitle.get());
		location.setTitle(this.verifyLocationName(screenTitle.get()));
	}

	private Location buildIndexLocation(String type) {
		Location location = new Location();
		location.setAppId(appId);
		location.setFunctionId(function.getId());
		location.setType(type);
		location.setIndexLocation(true);
		return location;
	}

	private String verifyLocationName(String locationName) {

		int duplicate = this.locations.stream().filter(l -> l.getLocation().getName().equals(locationName))
				.toArray().length;

		if (duplicate > 0) {
			return locationName + "_0" + duplicate;
		}

		return locationName;
	}
}
