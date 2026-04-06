package com.yethi.tenjin.appium.sdk.adapter.learner;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.joox.JOOX;
import org.joox.Match;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.remote.RemoteWebElement;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.SAXException;

import com.yethi.tenjin.Function;
import com.yethi.tenjin.Location;
import com.yethi.tenjin.TestObject;
import com.yethi.tenjin.appium.device.model.MobileDevice;
import com.yethi.tenjin.appium.sdk.adapter.AppiumApplication;
import com.yethi.tenjin.appium.sdk.adapter.Application;
import com.yethi.tenjin.appium.sdk.adapter.accessor.DefaultElementAccessor;
import com.yethi.tenjin.appium.sdk.adapter.accessor.ElementAccessor;
import com.yethi.tenjin.appium.sdk.adapter.accessor.MobileElementAccessor;
import com.yethi.tenjin.appium.sdk.adapter.exception.AutoLearnHelperException;
import com.yethi.tenjin.appium.sdk.adapter.exception.LearnerException;
import com.yethi.tenjin.appium.sdk.adapter.executor.ActionExecutor;
import com.yethi.tenjin.appium.sdk.adapter.executor.CommonMethods;
import com.yethi.tenjin.appium.sdk.adapter.executor.impl.ActionExecutorImpl;
import com.yethi.tenjin.appium.sdk.adapter.model.ElementType;
import com.yethi.tenjin.appium.sdk.adapter.model.LocationType;
import com.yethi.tenjin.appium.sdk.adapter.provider.ClassificationProvider;
import com.yethi.tenjin.appium.sdk.adapter.provider.LabelProvider;
import com.yethi.tenjin.appium.sdk.adapter.provider.LocatorProvider;
import com.yethi.tenjin.appium.sdk.adapter.provider.impl.DefaultLabelProvider;
import com.yethi.tenjin.appium.sdk.adapter.provider.impl.DefaultLocatorProvider;
import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.executor.ExecutorActionOutput;
import com.yethi.tenjin.sdk.exceptions.ExecutorException;

import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

/**
 * This class is defined for define and execute the all tasks which are required
 * for learning.
 * 
 * @author yethi
 *
 */
@Slf4j
public abstract class LearnerTaskAbstract {

	protected RemoteWebDriver driver;

	protected MobileDevice mobileDevice;

	protected CommonMethods commonMethods;

	protected int pageSequence = 0;

	@Setter
	@Getter
	private Function function;

	@Setter
	@Getter
	private long appId;

	protected Map<String, List<ExecutorAction>> assistedLearningData = null;

	private ClassificationProvider classifier;

	private AppiumApplication application;

	@Setter
	private AutoLearnHelper autoLearnHelper;

	protected Map<String, Location> learntLocations;

	@Setter
	private ActionExecutor actionExecutor;

	/**
	 * 
	 * @param application
	 * @param device
	 * @param assistedLearn
	 * @return
	 */
	public final List<Location> learn(AppiumApplication application, MobileDevice device,
			Map<String, List<ExecutorAction>> assistedLearn) {

		this.application = application;

		this.classifier = this.application.getClassicationProvider();

		this.assistedLearningData = assistedLearn;

		this.mobileDevice = device;

		this.driver = device.getDriver();

		learntLocations = new LinkedHashMap<>();

		this.initialize();

		preLearning();

		Location location = new Location();

		location.setType(LocationType.MAIN.name());

		location.setTitle(this.getScreenTitle(location));

		location.setAppId(getAppId());

		location.setFunctionId(getFunction().getId());

		try {

			this.addLocationMap(location);

			this.navigateAndLearn(location);

		} catch (SAXException | IOException | ParserConfigurationException e) {

			log.error(e.getMessage());

		}

		postLearning();

		return learntLocations.values().stream().collect(Collectors.toList());
	}

	/**
	 * 
	 * @param currentLocation
	 * @throws SAXException
	 * @throws IOException
	 * @throws ParserConfigurationException
	 */
	private void navigateAndLearn(Location currentLocation)
			throws SAXException, IOException, ParserConfigurationException {

		/* Added by Vishnu starts */
		if (Application.abortRun.get())
			throw new LearnerException("Learning aborted by user.");
		/* Added by Vishnu ends */

		prePageLearning(currentLocation);

		performAssistedLearning(currentLocation, "pre_");

		learnScreenElements(currentLocation);

		this.performAssistedLearning(currentLocation, "");

		List<Location> listLocationsToTraverse = this.getAllPageAreas(currentLocation);

		if (listLocationsToTraverse == null)
			return;

		for (Location objLocation : listLocationsToTraverse) {

			this.commonMethods.navigateToPage(objLocation);

			String screenTitle = (objLocation.getTitle() != null || !objLocation.getTitle().isEmpty())
					? objLocation.getTitle()
					: this.getScreenTitle(objLocation);

			if (objLocation.getType() == null || objLocation.getType().equals("")) {
				throw new LearnerException("Location Type not set in adapter.");
			}

			Location location = new Location();
			location.setType(objLocation.getType());
			location.setTitle(screenTitle);
			location.setSequence(this.pageSequence++);
			location.setLocator(objLocation.getLocator());
			location.setAppId(getAppId());
			location.setFunctionId(getFunction().getId());

			this.addLocationMap(location);

			this.navigateAndLearn(location);
		}
	}

	/**
	 * 
	 * @param location
	 */
	private void addLocationMap(Location location) {

		int duplicate = this.learntLocations.keySet().stream().filter(l -> l.equals(location.getTitle()))
				.toArray().length;

		if (duplicate > 0) {

			location.setTitle(location.getTitle() + "_0" + duplicate);

		}

		if (!this.shouldSkipLocation(location)) {

			this.learntLocations.put(location.getTitle(), location);

		} else {

			log.info("Learning of location {} is skipped based on adapter configuration. This will not be learnt.",
					location.getTitle());
		}

	}

	/**
	 * 
	 * @param currentLocation
	 */
	private void learnScreenElements(Location currentLocation) {

		log.info("Learning screen {}", currentLocation);

		try {

			List<TestObject> testObjects = getAllTestObjectsForScreen(currentLocation);

			if (testObjects.isEmpty())
				return;

			currentLocation.setElements(testObjects);

		} catch (Exception ex) {

			log.error("Could not get all visible elements on {}", currentLocation);

		}
	}

	/**
	 * 
	 * @param xpath
	 * @return
	 * @throws SAXException
	 * @throws IOException
	 * @throws ParserConfigurationException
	 */
	private List<Element> getElements(String xpath) throws SAXException, IOException, ParserConfigurationException {

		String pageSource = driver.getPageSource();

		log.debug("Page source fetched: " + pageSource);

		DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();

		// to be compliant, completely disable DOCTYPE declaration:
		documentBuilderFactory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);

		// or completely disable external entities declarations:
		documentBuilderFactory.setFeature("http://xml.org/sax/features/external-general-entities", false);

		documentBuilderFactory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);

		// or prohibit the use of all protocols by external entities:
		documentBuilderFactory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");

		documentBuilderFactory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");

		/**
		 * or disable entity expansion but keep in mind that this doesn't prevent
		 * fetching external entities and this solution is not correct for OpenJDK < 13
		 * due to a bug: https://bugs.openjdk.java.net/browse/JDK-8206132
		 **/
		documentBuilderFactory.setExpandEntityReferences(false);

		DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();

		Document document = documentBuilder
				.parse(new ByteArrayInputStream(pageSource.getBytes(StandardCharsets.UTF_8)));

		Match match = JOOX.$(document).xpath(xpath);

		return match.get();

	}

	/**
	 * 
	 * @param currentLocation
	 * @return
	 */
	private List<TestObject> getAllTestObjectsForScreen(Location currentLocation) {

		List<Element> elements = null;

		String compositeXpath = new ElementUtils().buildCompositeXpath(application.getElementTypes());

		try {

			elements = getElements(compositeXpath);

		} catch (Exception e) {

			log.error("Failed to identify elements due to : {}", e.getMessage());

		}

		return this.getAllVisibleElement(currentLocation, elements);

	}

	/**
	 * 
	 * @param currentLocation
	 * @param stage
	 */
	public void reLearnLocation(Location currentLocation, String stage) {

		List<TestObject> testobjectsListOld = currentLocation.getElements();

		List<TestObject> testobjectsListNew = this.getAllTestObjectsForScreen(currentLocation);

		HashMap<String, TestObject> mapTestObjectsOld = new HashMap<String, TestObject>();

		if (testobjectsListOld != null) {

			for (TestObject testobj1 : testobjectsListOld) {

				mapTestObjectsOld.put(testobj1.getLabel(), testobj1);

			}
		}

		for (int j = 0; j < testobjectsListNew.size(); j++) {

			TestObject testobj2 = testobjectsListNew.get(j);

			if (!mapTestObjectsOld.toString().contains(testobj2.getLocators().get(0).getValue())) {

				testobjectsListOld.add(testobj2);

			}
		}

		currentLocation.setElements(testobjectsListOld);
	}

	/**
	 * 
	 * @param currentLocation
	 * @param stage
	 * @throws LearnerException
	 */
	protected void performAssistedLearning(Location currentLocation, String stage) throws LearnerException {

		this.preAssistedLearning();

		if (assistedLearningData != null && !assistedLearningData.isEmpty()) {

			List<ExecutorAction> actions = assistedLearningData.get(stage + currentLocation.getTitle());

			if (actions != null) {

				log.info("Found {} fields to input on this screen", actions.size());

				List<TestObject> testObjects = null;

				if (autoLearnHelper == null)
					autoLearnHelper = new AutoLearnHelperImpl();

//				Added by Vishnu for TAS3-324 starts
				if (actionExecutor == null)
					actionExecutor = new ActionExecutorImpl();
//				Added by Vishnu for TAS3-324 ends

				if (stage.equals("pre_")) {

					testObjects = getAllTestObjectsForScreen(currentLocation);

				} else {

					Optional<Location> location = learntLocations.values().stream()
							.filter(l -> l.getTitle().equals(currentLocation.getTitle())).findAny();

					if (location.isPresent()) {

						testObjects = location.get().getElements();

					}
				}

				for (ExecutorAction action : actions) {

//					Added by Vishnu starts
					if (action.getElement().getType() != null
							&& action.getElement().getType().toLowerCase().contains("@@learn")) {

						this.reLearnLocation(currentLocation, stage);

						continue;

					}
//					Added by Vishnu ends

					ExecutorActionOutput actionOutput = null;

					try {

						Optional<ExecutorAction> executingAction = autoLearnHelper.getLearntElement(action, testObjects,
								stage);

						if (executingAction.isPresent()) {

							actionOutput = actionExecutor.executeAction(application, executingAction.get());

							if (actionOutput.getResult().toString().equals("F")) {

								log.error(actionOutput.getRemarks());

								throw new ExecutorException(actionOutput.getRemarks());

							}
						}

					} catch (AutoLearnHelperException ex) {

						log.error(ex.getMessage());

					}
				}
			}
		}

		this.postAssistedLearning();
	}

	/**
	 * Add Required logic to get all visible elements that are required to be added
	 * for current page. <br>
	 * <br>
	 * By default list of elements are coming from composite path, if you don't want
	 * to use that composite path and add new logic to get list of elements,
	 * override 'elements' parameter.
	 */
	public List<TestObject> getAllVisibleElement(Location currentLocation, List<Element> elements)
			throws LearnerException {

		log.info("Learning {} screen", currentLocation.getName());

		List<TestObject> processedElements = new ArrayList<>();

		int index = 1;

		for (Element element : elements) {

//			Modified by Vishnu starts
			MobileElementObject ele = new MobileElementObject(element, mobileDevice.getPlatform());

			WebElement remoteWebElement = driver.findElement(By.xpath(ele.getAbsoluteXpath()));

			if (!this.application.validateElement(remoteWebElement)) {

				continue;

			}
//			Modified by Vishnu ends

			TestObject obj = new TestObject();

			obj.setSequence(index);

			obj.setId(ele.getId());

			String type = this.classifier.classify(ele, application.getElementTypes());

			ele.setType(type);

			obj.setType(type);

			obj.setLocators(this.getLocatorProvider().getLocators(ele, driver));

			obj.setTag((ele.getTagName() == null) ? ele.getType() : ele.getTagName());

			try {

				String label = this.getLabel(ele, remoteWebElement, obj);

				if (label != null && !label.equals("")) {

					obj.setLabel(label);

				} else {

					obj.setLabel(obj.getType().toUpperCase());

				}

			} catch (Exception e) {

				obj.setLabel(obj.getType().toUpperCase());

			}

			obj.setName(obj.getLabel());

			obj.setMandatory(this.isMandatory(ele, remoteWebElement, obj));

			index++;

			int duplicate = processedElements.stream().filter(e -> e.getName().equals(obj.getName())).toArray().length;

			if (duplicate > 0) {

				obj.setLabel(obj.getLabel() + "_0" + duplicate);

			}

			Optional<ElementType> elementType = application.getElementTypes().stream()
					.filter(t -> t.getType().equalsIgnoreCase(ele.getType())).findFirst();

			if (elementType.isPresent()) {

				obj.setMRBElement(elementType.get().isMRBElement());

				List<String> list = this.getAccessor(elementType.get()).getAllowedValues(ele, remoteWebElement);

				if (list != null && !list.isEmpty()) {

					String values = list.stream().collect(Collectors.joining(";"));

					obj.setDropValues(values);

				}
			}

			processedElements.add(obj);
		}

		return processedElements;
	}

	/**
	 * 
	 * @param elementObj
	 * @param ele
	 * @param obj
	 * @return
	 */
	private String getLabel(MobileElementObject elementObj, WebElement ele, TestObject obj) {

		return this.getLabelProvider().getLabel(application.getDriver(), (RemoteWebElement) ele, elementObj);
	}

	/**
	 * 
	 * @param elementObj
	 * @param ele
	 * @param obj
	 * @return
	 */
	private boolean isMandatory(MobileElementObject elementObj, WebElement ele, TestObject obj) {

		return this.getLabelProvider().isMandatory(application.getDriver(), (RemoteWebElement) ele, elementObj);
	}

	/**
	 * 
	 * @param elementType
	 * @return
	 */
	private ElementAccessor getAccessor(ElementType elementType) {

		if (elementType.getAccessor() != null) {
			elementType.getAccessor().setDriver(application.getDriver());
			return elementType.getAccessor();
		}

		MobileElementAccessor accessor = new DefaultElementAccessor();
		accessor.setDriver(application.getDriver());

		return accessor;

	}

	/**
	 * 
	 * @return
	 */
	public LabelProvider getLabelProvider() {
		return new DefaultLabelProvider();
	}

	/**
	 * 
	 * @return
	 */
	public LocatorProvider getLocatorProvider() {
		return new DefaultLocatorProvider();
	}

	/**
	 * Initialize the classes here. There is difference here as for execution
	 * application value doesn't come while constructor but during method call.
	 * Following classes needs to be initialized here:-<br>
	 * this.commonMethods = new CommonMethodsImpl(driverContext);<br>
	 * this.executionMethods = new IosExecutionMethodsImpl(this.driverContext); <br>
	 */
	public abstract void initialize() throws ExecutorException;

	/**
	 * Add Required Logic before starting with learning.
	 */
	public abstract void preLearning() throws LearnerException;

	/**
	 * Add Required Logic after completing learning.
	 */
	public abstract void postLearning() throws LearnerException;

	/**
	 * Add Required Logic before learning the page.
	 */
	public abstract void prePageLearning(Location currentLocation) throws LearnerException;

	/**
	 * Add Required Logic after learning the page.
	 */
	public abstract void postPageLearning(Location currentLocation) throws LearnerException;

	/**
	 * Add Required Logic before starting with Assisted learning.
	 */
	public abstract void preAssistedLearning() throws LearnerException;

	/**
	 * Add Required Logic after completing Assisted learning.
	 */
	public abstract void postAssistedLearning() throws LearnerException;

	/**
	 * Get list of all pages in current location. <br>
	 * <br>
	 * Set location type and way in here for all locations.
	 */
	public abstract List<Location> getAllPageAreas(Location currentLocation) throws LearnerException;

	/**
	 * This method is called just before adding the location to map, so if you need
	 * to validate or change any property of location do it here.<br>
	 * <br>
	 * Mostly name and labels are validated here.
	 */
	public abstract boolean shouldSkipLocation(Location location) throws LearnerException;

	/**
	 * Get title of current page.
	 */
	public abstract String getScreenTitle(Location objLocation) throws LearnerException;

}
