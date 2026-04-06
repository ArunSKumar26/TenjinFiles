package com.yethi.tenjin.agent.learner;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.yethi.tenjin.Location;
import com.yethi.tenjin.Locator;
import com.yethi.tenjin.TestObject;
import com.yethi.tenjin.sdk.adapter.Application;
import com.yethi.tenjin.sdk.providers.LocatorProvider;
import com.yethi.tenjin.sdk.providers.MRBHeaderProvider;
import com.yethi.tenjin.selenium.executor.impl.FindElementByLocatorsImpl;

import lombok.extern.slf4j.Slf4j;

/**
 * @author Virupaksha.VT
 *
 */

@Slf4j
public class MRBLearner {

	public Location learn(Application application, TestObject table) {

		List<Locator> locators = table.getLocators();

		List<TestObject> elements = this.learnTheTable(application, locators, table.getType());
		Locator lastLocator = table.getLocators().get(locators.size() - 1);
		Location location = new Location();
		location.setTitle(table.getLabel());
		Locator locator = new Locator();
		locator.setType(lastLocator.getType());
		locator.setValue(lastLocator.getValue());
		location.setLocator(locator);
		location.setMultiRecordBlock(true);
		location.setElements(elements);

		return location;
	}

	public List<TestObject> learnTheTable(Application application, List<Locator> locators, String type) {

		LocatorProvider locatorProvider = application.getLocatorProvider();

		MRBHeaderProvider defaultHeaderProvider = application.getMRBHeaderProvider();

		Optional<WebElement> tableWebElement = FindElementByLocatorsImpl.getInstance().findElement(application.getDriver(), locators);

		if (!tableWebElement.isPresent())
			return Collections.emptyList();

		List<WebElement> headerElements = defaultHeaderProvider.getHeaderElements(application.getDriver(),
				tableWebElement.get());

		List<TestObject> elements = new ArrayList<>();

		for (int i = 0; i < headerElements.size(); i++) {
			try {
				TestObject t = new TestObject();
				WebElement ele = headerElements.get(i);
				Optional<String> label = defaultHeaderProvider.getHeaderLabel(application.getDriver(), ele);
				t.setTag(ele.getTagName());

				/* Modified by Vishnu for TE4UAT-908 starts */
				if (label.isPresent() && !label.get().trim().isEmpty()) {
					/* Modified by Vishnu for TE4UAT-908 ends */
					t.setLabel(label.get());
					t.setName(label.get());
				} else {
					t.setLabel(t.getTag() + "-" + i);
					t.setName(t.getTag() + "-" + i);
				}

				t.setMandatory(defaultHeaderProvider.isMandatory(application.getDriver(), ele));

				t.setSequence(i);
				t.setLocators(locatorProvider.getLocators(ele, application.getDriver(), null));
				t.setHtmlId(ele.getDomAttribute("id"));
				t.setHtmlName(ele.getDomAttribute("name"));
				t.setType(type);
				elements.add(t);
				log.info("MRB element learnt " + i + " --> {}", t.getLabel());
			} catch (Exception e) {
				log.error("Error learning multi record block", e);
			}
		}

		return elements;
	}

}
