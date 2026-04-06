package com.yethi.tenjin.agent.learner;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebDriver;

import com.yethi.tenjin.TestObject;
import com.yethi.tenjin.agent.selenium.utils.ElementLocatorScripts;
import com.yethi.tenjin.agent.selenium.utils.ElementUtils;
import com.yethi.tenjin.agent.selenium.utils.IEBrowserElementUtils;
import com.yethi.tenjin.agent.selenium.utils.OtherBrowsersElementUtils;
import com.yethi.tenjin.sdk.accessors.DefaultElementAccessor;
import com.yethi.tenjin.sdk.accessors.ElementAccessor;
import com.yethi.tenjin.sdk.accessors.SeleniumElementAccessor;
import com.yethi.tenjin.sdk.adapter.Application;
import com.yethi.tenjin.sdk.adapter.GuiApplication;
import com.yethi.tenjin.sdk.exceptions.BridgeException;
import com.yethi.tenjin.sdk.providers.ClassificationProvider;
import com.yethi.tenjin.sdk.providers.LabelProvider;
import com.yethi.tenjin.sdk.providers.LocatorProvider;
import com.yethi.tenjin.sdk.providers.impl.DefaultElementProvider;
import com.yethi.tenjin.selenium.utils.SwitchToLatestWindow;
import com.yethi.tenjin.sessions.BrowserType;

import lombok.extern.slf4j.Slf4j;

/**
 * Learns a specified wrapper
 * 
 * @author Sriram Sridharan
 * @author Virupaksha.VT
 *
 */
@Slf4j
public class Learner implements GuiLearner {

	private LabelProvider labelProvider;
	private LocatorProvider locatorProvider;
	private List<ElementType> elementTypes;
	private ClassificationProvider classifier;
	private Application application;
	private ElementUtils elementutil = null;

	public Learner(Application application) {
		this.application = application;
		this.labelProvider = this.application.getLabelProvider();
		this.locatorProvider = this.application.getLocatorProvider();
		this.elementTypes = this.application.getElementTypes();
		this.classifier = this.application.getClassificatioProvider();

		if (((GuiApplication) application).getBrowser() != null
				&& ((GuiApplication) application).getBrowser().equals(BrowserType.IE)) {
			elementutil = new IEBrowserElementUtils();
			((JavascriptExecutor) this.application.getDriver())
					.executeScript(ElementLocatorScripts.LOAD_ABSOLUTE_XPATH_CLASSES_FOR_IE, new Object[] {});

		} else {
			elementutil = new OtherBrowsersElementUtils();
			((JavascriptExecutor) this.application.getDriver())
					.executeScript(ElementLocatorScripts.LOAD_ABSOLUTE_XPATH_CLASSES, new Object[] {});

		}
	}

	@Override
	public List<TestObject> learn(String parentFrame, WebElement wrapper) {

		String compositeXpath = elementutil.buildCompositeXpath(this.application.getElementTypes());

		List<WebElement> rawElements = wrapper.findElements(By.xpath(compositeXpath));

		return this.getTestObjects(parentFrame, rawElements);

	}

	public List<TestObject> getTestObjects(String parentFrame, List<WebElement> rawElements) {

		this.application.getDriver().manage().timeouts().implicitlyWait(Duration.of(0, ChronoUnit.SECONDS));

		List<TestObject> processedElements = new LinkedList<>();
		Map<String, Integer> elementCountByTag = new HashMap<>();

		int index = 1;
		int totalSize = rawElements.size();

		log.info("Processing {} elements", totalSize);

		for (WebElement element : rawElements) {

			if (!application.validateElement(element)) {
				log.warn("Element will be skipped for learning.");
				continue;
			}

			String tag = element.getTagName().toLowerCase();

			if (elementCountByTag.get(tag) != null) {
				elementCountByTag.put(tag, elementCountByTag.get(tag) + 1);
			} else {
				elementCountByTag.put(tag, 1);
			}

			TestObject ele = transform(element, elementCountByTag.get(tag));
			ele.setSequence(index);
			ele.setParentFrame(parentFrame);

			int duplicate = processedElements.stream().filter(e -> e.getName().equals(ele.getName())).toArray().length;

			if (duplicate > 0) {
				ele.setLabel(ele.getLabel() + "_0" + duplicate);
			}

			index++;
			processedElements.add(ele);
			log.info("Element learnt {} ---> {}", index, ele.getLabel());
		}

		return processedElements;
	}

	private TestObject captureElement(WebElement targetElement) {

		return transform(targetElement, 1);
	}

	private TestObject transform(WebElement element, int elementTagSequence) {

		Map<String, String> attributes = elementutil.getHTMLAttributesOfElement(this.application.getDriver(), element);

		TestObject ele = new TestObject();
		(classifier.classify(element, attributes, this.elementTypes)).ifPresent(ele::setType);

		(this.labelProvider.getLabel(element, this.application.getDriver(), ele.getType())).ifPresent(ele::setLabel);

		ele.setTag(element.getTagName().toLowerCase());
		ele.setHtmlId(element.getDomAttribute("id"));
		ele.setHtmlName(element.getDomAttribute("name"));

		/* Modified by Vishnu for TE4UAT-908 starts */
		if (ele.getLabel() == null || StringUtils.isEmpty(ele.getLabel().trim())) {
			this.setDefaultLabel(ele, elementTagSequence);
		}
		/* Modified by Vishnu for TE4UAT-908 ends */

		ele.setName(ele.getLabel());
		ele.setMandatory(this.labelProvider.isMandatory(this.application.getDriver(), ele, element));

		Optional<ElementType> elementType = this.elementTypes.stream()
				.filter(t -> t.getType().equalsIgnoreCase(ele.getType())).findFirst();

		if (elementType.isPresent()) {

			ele.setLocators(this.locatorProvider.getLocators(element, this.application.getDriver(), elementType.get()));

			ele.setMRBElement(elementType.get().isMRBElement());

			List<String> list = this.getAccessor(elementType.get()).getAllowedValues(element);

			if (list != null && !list.isEmpty()) {
				String values = list.stream().collect(Collectors.joining(";"));
				ele.setDropValues(values);
			}
		}

		return ele;
	}

	private TestObject transform(String absXpath, WebElement element, int elementTagSequence) {

		Map<String, String> attributes = elementutil.getHTMLAttributesOfElement(this.application.getDriver(), element);

		TestObject ele = new TestObject();
		(classifier.classify(element, attributes, this.elementTypes)).ifPresent(ele::setType);
		(this.labelProvider.getLabel(element, this.application.getDriver(), ele.getType())).ifPresent(ele::setLabel);

		ele.setTag(element.getTagName().toLowerCase());
		ele.setHtmlId(element.getDomAttribute("id"));
		ele.setHtmlName(element.getDomAttribute("name"));

		if (ele.getLabel() == null || StringUtils.isEmpty(ele.getLabel().trim())) {
			this.setDefaultLabel(ele, elementTagSequence);
		}

		ele.setName(ele.getLabel());
		ele.setMandatory(this.labelProvider.isMandatory(this.application.getDriver(), ele, element));
		ele.setLocators(this.locatorProvider.getLocators(absXpath, element, this.application.getDriver()));

		Optional<ElementType> elementType = this.elementTypes.stream()
				.filter(t -> t.getType().equalsIgnoreCase(ele.getType())).findFirst();

		if (elementType.isPresent()) {

			ele.setMRBElement(elementType.get().isMRBElement());

			List<String> list = this.getAccessor(elementType.get()).getAllowedValues(element);

			if (list != null && !list.isEmpty()) {
				String values = list.stream().collect(Collectors.joining(";"));
				ele.setDropValues(values);
			}
		}

		return ele;
	}

	private void setDefaultLabel(TestObject ele, int elementTagSequence) {
		// set the label to <tag>-<elementTagSequence>
		ele.setLabel(ele.getTag() + "-" + elementTagSequence);
		ele.setName(ele.getTag() + "-" + elementTagSequence);
	}

	private ElementAccessor getAccessor(ElementType elementType) {

		if (elementType.getAccessor() != null) {
			elementType.getAccessor().setDriver(application.getDriver());
			return elementType.getAccessor();
		}

		SeleniumElementAccessor accessor = new DefaultElementAccessor();
		accessor.setDriver(application.getDriver());

		return accessor;

	}

	@Override
	public List<TestObject> learn(String parentFrame, String wrapper) {
		WebElement ele;
		application.getDriver().manage().timeouts().implicitlyWait(Duration.of(5, ChronoUnit.SECONDS));

//		modified for finding elements in nested iframes starts

		try {
			DefaultElementProvider elementProvider = new DefaultElementProvider();
//			ele = this.application.getDriver().findElement(By.xpath(wrapper));
			if (wrapper.contains(">")) {
				ele = elementProvider.locateElementByPath(application.getDriver(), wrapper, null);
			} else {
				ele = elementProvider.findElementInAllFrames(application.getDriver(), wrapper);
			}
			if (ele == null) {
				throw new NoSuchElementException("Element not found.");
			}
		} catch (Exception e) {
			ele = SwitchToLatestWindow.switchToAlternateWindowToFindElement(this.application.getDriver(), wrapper);
			if (ele == null)
				throw new BridgeException("Failed to identify wrapper for screen");
		}

//		modified for finding elements in nested iframes ends

		application.getDriver().manage().timeouts().implicitlyWait(Duration.of(0, ChronoUnit.SECONDS));
		return this.learn(ele);
	}

	@Override
	public TestObject captureElement(String parentFrame, String element) {
		WebElement ele;
		application.getDriver().manage().timeouts().implicitlyWait(Duration.of(5, ChronoUnit.SECONDS));
		try {
			ele = this.application.getDriver().findElement(By.xpath(element));
		} catch (Exception e) {
			ele = SwitchToLatestWindow.switchToAlternateWindowToFindElement(this.application.getDriver(), element);
			if (ele == null)
				throw new BridgeException("Failed to identify wrapper for screen");
		}
		application.getDriver().manage().timeouts().implicitlyWait(Duration.of(0, ChronoUnit.SECONDS));
		TestObject obj = this.captureElement(ele);
		obj.setParentFrame(parentFrame);
		return obj;
	}

	@Override
	public List<TestObject> learn(String parentFrame, String wrapper, List<String> elementsXpath) {

		application.getDriver().manage().timeouts().implicitlyWait(Duration.of(7, ChronoUnit.SECONDS));

//		modified for finding element in nested frames starts
		DefaultElementProvider elementProvider = new DefaultElementProvider();
		try {
			WebElement ele;
			if (wrapper.contains(">")) {
				ele = elementProvider.locateElementByPath(application.getDriver(), wrapper, null);
			} else {
				ele = elementProvider.findElementInAllFrames(application.getDriver(), wrapper);
			}
			if (ele == null) {
				throw new NoSuchElementException("Element not found.");
			}
		} catch (Exception e) {
			SwitchToLatestWindow.switchToAlternateWindowToFindElement(this.application.getDriver(), wrapper);
		}

//		modified for finding element in nested frames ends

		application.getDriver().manage().timeouts().implicitlyWait(Duration.of(0, ChronoUnit.SECONDS));
		return this.learnElements(parentFrame, elementsXpath);
	}

	private List<TestObject> learnElements(String parentFrame, List<String> elementsXpath) {

		this.application.getDriver().manage().timeouts().implicitlyWait(Duration.of(0, ChronoUnit.SECONDS));

		List<TestObject> processedElements = new LinkedList<>();
		Map<String, Integer> elementCountByTag = new HashMap<>();

		int index = 1;
		int totalSize = elementsXpath.size();

		for (String elementXpath : elementsXpath) {

			WebElement element = null;
			DefaultElementProvider elementProvider = new DefaultElementProvider();

			if (!elementXpath.contains(">")) {

//				element = application.getDriver().findElement(By.xpath(elementXpath));
				element = elementProvider.findElementInAllFrames(application.getDriver(), elementXpath);

			} else {

				element = elementProvider.locateElementByPath(application.getDriver(), elementXpath.split("@")[0], null);

			}

			log.info("Processing element {} out of {}", index, totalSize);

			if (element == null)
				continue;

			if (!application.validateElement(element)) {
				log.warn("Element will be skipped.");
				continue;
			}

			String tag = element.getTagName().toLowerCase();

			if (elementCountByTag.get(tag) != null) {

				elementCountByTag.put(tag, elementCountByTag.get(tag) + 1);

			} else {

				elementCountByTag.put(tag, 1);

			}

			TestObject ele = transform(elementXpath, element, elementCountByTag.get(tag));
			ele.setSequence(index);
			ele.setParentFrame(parentFrame);
			if (ele.getLabel().startsWith("oe-i18n-msg")) {

				ele.setLabel(element.getText());

			}

			int duplicate = processedElements.stream().filter(e -> e.getName().equals(ele.getName())).toArray().length;

			if (duplicate > 0) {
				ele.setLabel(ele.getLabel() + "_0" + duplicate);
			}

			index++;
			processedElements.add(ele);
		}

		return processedElements;
	}

	@Override
	public List<TestObject> learn(String wrapper) {

		return this.learn(null, wrapper);
	}

	@Override
	public List<TestObject> learn(String wrapper, List<String> elementsXpath) {

		return this.learn(null, wrapper, elementsXpath);
	}

	@Override
	public TestObject captureElement(String element) {

		return this.captureElement(null, element);
	}

	@Override
	public List<TestObject> learn(WebElement wrapper) {

		return this.learn(null, wrapper);
	}

}
