package com.yethi.tenjin.selenium.utils;

import java.awt.AWTException;
import java.awt.Robot;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.StringJoiner;

import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.yethi.tenjin.Action;
import com.yethi.tenjin.Attribute;
import com.yethi.tenjin.FieldType;
import com.yethi.tenjin.Locator;
import com.yethi.tenjin.LocatorType;
import com.yethi.tenjin.ResolvedScreen;
import com.yethi.tenjin.TestObject;
import com.yethi.tenjin.agent.learner.TestBotScreen;
import com.yethi.tenjin.agent.learner.WebElementPropertyLearner;
import com.yethi.tenjin.agent.learner.WebWindowSwitcher;
import com.yethi.tenjin.agent.learner.WebelementLearnerHelper;
import com.yethi.tenjin.automation.sessions.SessionRegistry;
import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.sdk.tasks.models.ElementRequest;
import com.yethi.tenjin.sdk.tasks.models.UnresolvedScreen;
import com.yethi.tenjin.selenium.executor.impl.FindElementByLocatorsImpl;
import com.yethi.tenjin.selenium.tasks.TaskHelper;
import com.yethi.tenjin.utilities.AgentSingletonUtill;
import com.yethi.tenjin.utilities.JsonUtils;

import lombok.extern.slf4j.Slf4j;

/**
 * 
 * @author yethi
 *
 */

@Slf4j
public class SeleniumLernerUtil {

	/**
	 * To convert one object to other object
	 */
	static ModelMapper modelMapper = new ModelMapper();

	/**
	 * Sequence number for the action sequence
	 */
	private static int sequence = 1;

	/**
	 * To Learn the Webelement in the metada learning of the discover advance
	 * 
	 * @param baction
	 * @param testBotId
	 * @param testBotName
	 * @param functionId
	 */
	public static void learn(ExecutorAction baction, String testBotId, String testBotName, String functionId) {

		TaskHelper taskhelper = (TaskHelper) SessionRegistry.getRegisteredObject();

		WebDriver driver = taskhelper.getApplication().getDriver();

		/**
		 * To getting the Learned element data
		 */

		String testBotScreenData = getTestBotScreenDataResponse(baction, testBotId, testBotName, functionId, driver);

		/**
		 * Setting the learned data to the singleton class where we can access to send
		 * To the server
		 */
		AgentSingletonUtill.getInstance().setUnresolvedScreen(testBotScreenData);

	}

	/**
	 * To get the learned data screendetails
	 * 
	 * @param baction
	 * @param testBotId
	 * @param testBotName
	 * @param functionId
	 * @param driver
	 * @return
	 */
	private static String getTestBotScreenDataResponse(ExecutorAction baction, String testBotId, String testBotName,
			String functionId, WebDriver driver) {
		/**
		 * To get the screens of the learned web elements
		 */

		ArrayList<UnresolvedScreen> screen = getTestBotScreen(baction, functionId, driver);

		return JsonUtils.toJson(screen.get(0));

	}

	/**
	 * To get the unresolved screen of the learned web element
	 * 
	 * @param baction
	 * @param functionId
	 * @param driver
	 * @return
	 */
	private static ArrayList<UnresolvedScreen> getTestBotScreen(ExecutorAction baction, String functionId,
			WebDriver driver) {

		/**
		 * Declared to return the Array List fro the return
		 */
		ArrayList<UnresolvedScreen> unresolvedScreenList = new ArrayList<UnresolvedScreen>();

		UnresolvedScreen unresolvedScreen = new UnresolvedScreen();

		int size = 0;

		String pageId = "", pageName = "", uri = "", path = "";

		List<WebElement> frameList = driver.findElements(By.tagName("iframe"));

		for (WebElement element : frameList) {

			if (element != null && element.isDisplayed()) {

				try {

					pageId = element.getAttribute("id").toString();

					pageName = element.getAttribute("title").toString().trim();

					uri = element.getAttribute("src");

					path = ".//iframe[@id='" + pageId + "']";

					driver.switchTo().frame(element);

				} catch (Exception e) {

					log.error("Unable to get the Properties of The Frame");
				}
			}

		}

		log.info("Frame Id" + pageId + " title" + pageName + " uri" + uri + " name");

		/*
		 * ------------------Change for adding screen manually--------
		 */

		if (baction.getElement() != null) {

			log.info("Taking Screen Details from BotAction");

			ResolvedScreen elementScreen = baction.getElement().getScreen();

			pageName = elementScreen.getLogicalName();

			if (elementScreen.getUri() != null && !elementScreen.getUri().isEmpty()) {

				uri = elementScreen.getUri();

			} else {

				uri = driver.getCurrentUrl();

			}

			if (elementScreen.getIdentifier() != null && !elementScreen.getIdentifier().isEmpty()) {

				pageId = elementScreen.getIdentifier();

			} else {

				try {

					pageId = driver.findElements(By.xpath(".//div[@id!='']")).get(0).getAttribute("id");

				} catch (Exception e) {

					log.info("Page Id not found");

				}
			}

			if (elementScreen.getPath() != null && !elementScreen.getPath().isEmpty()) {

				path = elementScreen.getPath();

			} else {

				path = ".//div[@id='" + pageId + "']";

			}

		} else if (pageId == null || pageId.equalsIgnoreCase("")) {

			WebWindowSwitcher.switchDriverToLatestWindow(driver);

			pageName = driver.getTitle();

			uri = driver.getCurrentUrl();

			try {

				pageId = driver.findElements(By.xpath(".//div[@id!='']")).get(0).getAttribute("id");

			} catch (Exception e) {

				log.info("Page Id not found");
			}

			path = ".//div[@id='" + pageId + "']";
		}

		Locator locator;

		if (baction.getElement() != null && baction.getElement().getScreen() != null) {

			ResolvedScreen screen = baction.getElement().getScreen();

			screen.setLogicalName(pageName);

			screen.setUri(uri);

			screen.setIdentifier(pageId);

			screen.setPath(path);

			/**
			 * added the screen location start
			 */

			StringJoiner locationstr = new StringJoiner(",", "(", ")");

			Dimension screendime = driver.manage().window().getSize();

			locationstr.add(String.valueOf(screendime.getHeight()));

			locationstr.add(String.valueOf(screendime.getWidth()));

			screen.setDimension(locationstr.toString());

			try {

				String screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);

				screen.setScreenshot(screenshot);

			} catch (Exception e) {

				String screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);

				screen.setScreenshot(screenshot);

			}

			unresolvedScreen = modelMapper.map(screen, UnresolvedScreen.class);

			unresolvedScreen.setRoot(screen.isRoot());

			try {

				locator = new Locator(screen.getLocator().getType(), screen.getLocator().getValue());

				unresolvedScreen.setLocator(locator);

			} catch (Exception e) {

			}

			unresolvedScreen.setFunctionId(functionId);

		} else if (baction.getAction().equals(Action.learn)) {

			unresolvedScreen.setLogicalName(pageName);

			unresolvedScreen.setTitle(pageName);

			unresolvedScreen.setRoot(false);

			unresolvedScreen.setIdentifier(pageId);

			locator = new Locator(LocatorType.XPATH, path);

			unresolvedScreen.setLocator(locator);

			unresolvedScreen.setPath(path);

			unresolvedScreen.setUri(uri);

			unresolvedScreen.setFunctionId(functionId);

			/**
			 * added the screen location start
			 */

			StringJoiner locationstr = new StringJoiner(",", "(", ")");

			Dimension screendime = driver.manage().window().getSize();

			locationstr.add(String.valueOf(screendime.getHeight()));

			locationstr.add(String.valueOf(screendime.getWidth()));

			unresolvedScreen.setDimension(locationstr.toString());

			try {

				String screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);

				unresolvedScreen.setScreenshot(screenshot);

			} catch (Exception e) {

				String screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);

				unresolvedScreen.setScreenshot(screenshot);

			}

		}

		/**
		 * To get the All visible elements from the current screen
		 */

		Set<ElementRequest> elementsTobeAdded = WebelementLearnerHelper.getAllVisibleElements(driver);

		/**
		 * For element present outside the frame or window
		 */

		if (elementsTobeAdded.size() == 0) {

			driver.switchTo().defaultContent();

			elementsTobeAdded = WebelementLearnerHelper.getAllVisibleElements(driver);

		}

		unresolvedScreen.setElements(elementsTobeAdded);

		unresolvedScreenList.add(unresolvedScreen);

		return unresolvedScreenList;

	}

	/**
	 * 
	 * @param element
	 * @return
	 */
	private static boolean isMandatory(WebElement element) {

		try {

			/**
			 * for T24 application
			 */

			List<WebElement> checkMandatoryElements = element
					.findElements(By.xpath(".//ancestor::td/preceding-sibling::td/img[contains(@src,'required')]"));

			if (checkMandatoryElements.size() > 0) {

				return true;

			}
		} catch (Exception e) {

			log.info("Not mandatory");

		}

		return false;
	}

	public TestBotScreen screen(List<TestBotScreen> testBotScreens, String logicalName) {

		for (TestBotScreen item : testBotScreens) {

			if (item.getTitle().equals(logicalName)) {

				return item;

			}
		}

		return null;
	}

	private String getCompositeXpath() {

		return webElementIdentifierConstants.compositeXpath;

	}

	/**
	 * 
	 * @param element
	 * @return
	 */
	public static boolean validateElement(WebElement element) {

		boolean validElement = true;

		if (!element.isDisplayed()) {

			validElement = false;

		}

		/**
		 * added for ignoring check boxes to be included
		 */

		if (!validElement) {

			if (element.isEnabled() && element.getLocation().x > 0 && element.getLocation().y > 0) {

				validElement = true;

			}
		}

		return validElement;
	}

	/**
	 * 
	 * @param element
	 * @param driver
	 * @return
	 */
	public List<String> getRelationXpathList(WebElement element, WebDriver driver) {

		List<String> path = new ArrayList<String>();

		List<String> xpath = getRelationPath(element, driver);

		for (String xPath : xpath) {

			path.add(xPath);

		}

		System.out.println("xpath ::" + path);

		return path;
	}

	/**
	 * 
	 * @param element
	 * @param driver
	 * @return
	 */

	public List<String> getRelationPath(WebElement element, WebDriver driver) {

		List<String> EstablishRelationxpaths = getXpathList(element, driver);

		System.out.println("RelationshipXpath :" + EstablishRelationxpaths);

		List<String> allXpaths = new ArrayList<String>();

		for (String getEleXpath : EstablishRelationxpaths) {

			List<String> siblingXpath = getTargetXpath(getEleXpath, element, driver);

			if (siblingXpath.isEmpty()) {

				continue;

			}

			allXpaths.addAll(siblingXpath);
		}

		return allXpaths;
	}

	/**
	 * 
	 * @param xpath
	 * @param element
	 * @param driver
	 * @return
	 */
	public List<String> getTargetXpath(String xpath, WebElement element, WebDriver driver) {

		List<String> getXpathList = new ArrayList<String>();

		WebElement ele = null;

		if (element != null) {

			String followingXpath = xpath + "/following::" + element.getTagName() + "[1]";

			try {

				ele = getElement(followingXpath, driver);

				if (element.getLocation().getY() == ele.getLocation().getY()) {

					getXpathList.add(followingXpath);
				}

			} catch (Exception e1) {

			}

			String percedingXpath = xpath + "/preceding::" + element.getTagName() + "[1]";

			try {

				ele = getElement(percedingXpath, driver);

				if (element.getLocation().getY() == ele.getLocation().getY()) {

					getXpathList.add(percedingXpath);
				}

			} catch (Exception e) {

			}
		}

		return getXpathList;

	}

	/**
	 * 
	 * @param xpath
	 * @param dribver
	 * @return
	 */
	public WebElement getElement(String xpath, WebDriver dribver) {

		return dribver.findElement(By.xpath(xpath));
	}

	/**
	 * 
	 * @param element
	 * @param driver
	 * @return
	 */
	public static String getxPathwithAttributes(WebElement element, WebDriver driver) {

		StringBuilder xpathBuilder = new StringBuilder("//");

		String tagName = element.getTagName();

		String getText = element.getText();

		String id = element.getAttribute("id");

		String name = element.getAttribute("name");

		String forlabel = element.getAttribute("for");

		String value = element.getAttribute("value");

		try {

			if (tagName.equalsIgnoreCase("input") || tagName.equalsIgnoreCase("button")) {

				if (id != null && !id.isEmpty()) {

					return xpathBuilder.append(tagName).append("[@id='" + id + "']").toString();

				} else if (name != null && !name.isEmpty()) {

					return xpathBuilder.append(tagName).append("[@name='" + name + "']").toString();

				} else if (name != null && !name.isEmpty()) {

					return xpathBuilder.append(tagName).append("[@value='" + value + "']").toString();

				} else {

					String xpath = WebelementLearnerHelper.indexXpath(element, driver);

					return xpath;
				}

			} else if (tagName.equalsIgnoreCase("label")) {

				if (getText != null && !getText.isEmpty()) {

					if (getText.endsWith("*")) {

						getText = getText.replace("*", "");

					}

					return xpathBuilder.append(tagName).append("[contains(normalize-space(),'" + getText.trim() + "')]")
							.toString();

				} else if (forlabel != null && !forlabel.isEmpty()) {

					return xpathBuilder.append(tagName).append("[@for='" + forlabel + "']").toString();

				} else {

					String xpath = WebelementLearnerHelper.indexXpath(element, driver);

					return xpath;

				}

			} else {

				String xpath = WebelementLearnerHelper.indexXpath(element, driver);

				return xpath;

			}

		} catch (Exception e) {

			System.out.println("An error occurred while generating XPath: " + e.getMessage());

		}

		return null;
	}

	/**
	 * 
	 * @param element
	 * @param driver
	 * @return
	 */
	public List<String> getXpathList(WebElement element, WebDriver driver) {

		List<String> xpathList = new ArrayList<String>();

		String xpathBuilder = null;

		String eleXpath = null;

		if (element != null) {

			try {

				WebElement precInptEle = element.findElement(By.xpath("preceding::input[1]"));

				System.out.println("element tagname" + precInptEle.getTagName());

				eleXpath = getxPathwithAttributes(precInptEle, driver);

				if (eleXpath != null) {

					xpathList.add(eleXpath);

				}

			} catch (Exception e) {

			}
			try {

				WebElement folInpuEle = element.findElement(By.xpath("following::input[1]"));

				System.out.println("element tagname" + folInpuEle.getTagName());

				eleXpath = getxPathwithAttributes(folInpuEle, driver);

				if (eleXpath != null) {

					xpathList.add(eleXpath);

				}

			} catch (Exception e) {

			}
		}

		if (element != null) {

			try {

				WebElement precBtnEle = element.findElement(By.xpath("preceding::button[1]"));

				System.out.println("element tagname" + precBtnEle.getTagName());

				eleXpath = getxPathwithAttributes(precBtnEle, driver);

				if (eleXpath != null) {

					xpathList.add(eleXpath);

				}

			} catch (Exception e) {

			}

			try {

				WebElement folBtnEle = element.findElement(By.xpath("following::button[1]"));

				System.out.println("element tagname" + folBtnEle.getTagName());

				eleXpath = getxPathwithAttributes(folBtnEle, driver);

				if (eleXpath != null) {

					xpathList.add(eleXpath);

				}

			} catch (Exception e) {

			}
		}

		if (element != null) {

			try {

				WebElement precInptEle = element.findElement(By.xpath("preceding::img[1]"));

				System.out.println("element tagname" + precInptEle.getTagName());

				eleXpath = getxPathwithAttributes(precInptEle, driver);

				if (eleXpath != null) {

					xpathList.add(eleXpath);

				}

			} catch (Exception e) {

			}

			try {

				WebElement folImgEle = element.findElement(By.xpath("following::img[1]"));

				System.out.println("element tagname" + folImgEle.getTagName());

				eleXpath = getxPathwithAttributes(folImgEle, driver);

				if (eleXpath != null) {

					xpathList.add(eleXpath);

				}

			} catch (Exception e) {

			}
		}

		if (element != null) {

			try {

				WebElement precInptEle = element.findElement(By.xpath("preceding::p[1]"));

				System.out.println("element tagname" + precInptEle.getTagName());

				eleXpath = getxPathwithAttributes(precInptEle, driver);

				if (eleXpath != null) {

					xpathList.add(eleXpath);

				}

			} catch (Exception e) {

			}

			try {

				WebElement folParaEle = element.findElement(By.xpath("following::p[1]"));

				System.out.println("element tagname" + folParaEle.getTagName());

				eleXpath = getxPathwithAttributes(folParaEle, driver);

				if (eleXpath != null) {

					xpathList.add(eleXpath);

				}

			} catch (Exception e) {

			}
		}

		if (element != null) {

			try {

				WebElement precInptEle = element.findElement(By.xpath("preceding::a[1]"));

				System.out.println("element tagname" + precInptEle.getTagName());

				eleXpath = getxPathwithAttributes(precInptEle, driver);

				if (eleXpath != null) {

					xpathList.add(eleXpath);

				}

			} catch (Exception e) {

			}
			try {

				WebElement folAnchEle = element.findElement(By.xpath("following::a[1]"));

				System.out.println("element tagname :" + folAnchEle.getTagName());

				eleXpath = getxPathwithAttributes(folAnchEle, driver);

				xpathList.add(eleXpath);

			} catch (Exception e) {

			}
		}

		if (element != null) {

			try {

				WebElement precInptEle = element.findElement(By.xpath("preceding::label[1]"));

				System.out.println("element tagname" + precInptEle.getTagName());

				eleXpath = getxPathwithAttributes(precInptEle, driver);

				if (eleXpath != null) {

					xpathList.add(eleXpath);

				}

			} catch (Exception e) {

			}

			try {

				WebElement folParaEle = element.findElement(By.xpath("following::label[1]"));

				System.out.println("element tagname" + folParaEle.getTagName());

				eleXpath = getxPathwithAttributes(folParaEle, driver);

				if (eleXpath != null) {

					xpathList.add(eleXpath);

				}
			} catch (Exception e) {

			}
		}

		return xpathList;
	}

	/**
	 * To form the healed element to update the db.
	 * 
	 * @param ele
	 */

	public static ElementRequest forHealedElement(WebElement ele, WebDriver driver) {

		WebElement element = ele;

		boolean password = false;

		Map<String, String> attributesMap = null;

		Map<String, Object> attribumap = null;

		Set<Attribute> attributes = new HashSet<Attribute>();

		Map<String, String> uidMap = null;

		try {

			attribumap = WebelementLearnerHelper.getHTMLAttributesOfElement(element, driver);

			attributesMap = (Map<String, String>) attribumap.get("map");

			List<Attribute> attrList = (List<Attribute>) attribumap.get("list");

			attributes.addAll(attrList);

		} catch (Exception e) {

		}

		FieldType type = webElementIdentifierConstants.getTypeOfElement(attributesMap);

		try {

			uidMap = WebelementLearnerHelper.getUniqueIdOfElement(attributesMap, element, driver);

		} catch (Exception e) {

		}

		String identifiedBy = uidMap.get("uidType");

		String uid = uidMap.get("uid");

		String xPath = uidMap.get("xPath");

		String absoluteXpath = uidMap.get("absoluteXpath");

		String minabsoluteXpath = null;// uidMap.get("minabsoluteXpath");

		String label = WebElementPropertyLearner.getLabelOfElement(type, element, attributesMap, driver);

		try {

			if (!StringUtils.trim(label).equalsIgnoreCase("") && (StringUtils.trim(label).equalsIgnoreCase("password")
					|| StringUtils.trim(label).toLowerCase().contains("pwd")
					|| StringUtils.trim(label).toLowerCase().contains("password"))) {

				password = true;

			}

			if (StringUtils.trim(label).equalsIgnoreCase("") && identifiedBy.equalsIgnoreCase("id")) {

				log.warn("Label empty. So using UID as label");

				label = uid;

				log.debug("New Label --> {}", label);

			} else if (StringUtils.trim(label).equalsIgnoreCase("") && identifiedBy.equalsIgnoreCase("xpath")) {

				log.warn("Label empty. So using UID as label");

				label = type.toString() + "_" + Integer.toString(1);

			} else if (StringUtils.trim(label).equalsIgnoreCase("|")) {

				log.warn("Label is | . So no need of this element");

			}

			String dropValues = WebElementPropertyLearner.getDropdownValuesOfElement(type, element, attributesMap,
					driver);

			log.debug("Default Options --> {}", dropValues);

			boolean mandatory = isMandatory(element);

			ElementRequest testBotElement = WebelementLearnerHelper.getTestBotElement(attributesMap, type, label, uid,
					identifiedBy, xPath, password, dropValues, sequence, attributes, mandatory, absoluteXpath, driver);

			return testBotElement;

		} catch (Exception e) {
			// TODO: handle exception
		}

		return null;

	}

	public static void downloadPdf() {
		Robot robot;
		try {
			robot = new Robot();
			robot.keyPress(KeyEvent.VK_CONTROL);
			robot.keyPress(KeyEvent.VK_S);
			robot.keyRelease(KeyEvent.VK_CONTROL);
			robot.keyRelease(KeyEvent.VK_S);
			Thread.sleep(4000);
			robot.keyPress(KeyEvent.VK_ENTER);
			robot.keyRelease(KeyEvent.VK_ENTER);
		} catch (AWTException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

	public Optional<WebElement> getGenericElement(ExecutorAction botAction, TestObject element, WebDriver driver) {

		WebElement eleloca = null;

		if (element.getLabel() != null && element.getLabel().equalsIgnoreCase("Generic Element")
				&& element.getTag() != null && element.getTag().equalsIgnoreCase("Generic Element")
				&& element.getElementClass() != null && element.getElementClass().equalsIgnoreCase("Generic Element")) {
			eleloca = getExactEleFromList(botAction, botAction.getElementCondition(), botAction.getTextData(), driver);
			if (eleloca != null) {
				if (eleloca.getTagName().equals("span")) {
					eleloca = eleloca.findElement(By.xpath(".."));
				}
			}

		}

		if(eleloca !=null) {
			return Optional.of(eleloca);
		}
		return Optional.empty();
	}

	private WebElement getExactEleFromList(ExecutorAction botAction, String elementCondition, String textData,
			WebDriver driver) {

		String tagName = null;

		WebElement exactEle = null;

		Integer textIndex = botAction.getIndex();

		List<WebElement> filteredList = new ArrayList<WebElement>();

		List<WebElement> finalList = new ArrayList<WebElement>();

		List<WebElement> allElementsList = null;

		WebElement curParentElement = null;

		List<String> notAllowedTagName = new ArrayList<String>(
				Arrays.asList("style", "script", "title", "link", "head", "meta"));

		// CustomWebElemnt CurrParentEle = null;

		driver.switchTo().window(driver.getWindowHandle());
		// acceptAlerts();

		String xpathExpression = "//*[contains(translate(text(), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), '"
				+ textData.toLowerCase().replace("'", "\\'") + "') "
				+ "or contains(translate(@placeholder, 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), '"
				+ textData.toLowerCase().replace("'", "\\'") + "') "
				+ "or contains(translate(normalize-space(text()), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), '"
				+ textData.toLowerCase().replace("'", "\\'") + "') " + "or text()[contains(normalize-space() , '"
				+ textData.toString().replace("'", "\\'") + "')]]";

		Locator locator = new Locator(LocatorType.xpath, xpathExpression);

		List<Locator> locList = new ArrayList<>();

		locList.add(locator);

		botAction.getElement().setLocators(locList);

		allElementsList = FindElementByLocatorsImpl.getInstance().findElements(driver, botAction.getElement());

		List<WebElement> iframeList = driver.findElements(By.xpath(".//iframe"));

		for (WebElement eachEle : allElementsList) {
			boolean isElementAdded = false;

			try {

				if (eachEle.isDisplayed()) {
					String tagName1 = eachEle.getTagName();
					if (!notAllowedTagName.contains(tagName1)) {
						filteredList.add(eachEle);
						isElementAdded = true;
					}
				}
			} catch (NoSuchElementException e) {
				log.info("Element not found: " + e.getMessage());
			} catch (StaleElementReferenceException e) {
				log.info("Stale element reference: " + e.getMessage());
			}
			if (!isElementAdded) {
				for (WebElement iframe : iframeList) {
					try {
						driver.switchTo().frame(iframe); // Switch to the iframe
						if (eachEle.isDisplayed()) {
							String tagName2 = eachEle.getTagName();
							if (!notAllowedTagName.contains(tagName2)) {
								filteredList.add(eachEle);
								isElementAdded = true;

							}
						}
					} catch (NoSuchElementException e) {
						log.info("Element not found in iframe: " + e.getMessage());
					} catch (StaleElementReferenceException e) {
						log.info("Stale element reference in iframe: " + e.getMessage());
					} finally {
						driver.switchTo().defaultContent();
					}
				}
			}
		}

		for (WebElement wb : filteredList) {
			try {
				String text = wb.getText();
				text = (text != null) ? text.trim() : null;
				if (text.isBlank()) {
					text = wb.getAttribute("placeholder");
				}
				if (elementCondition.equalsIgnoreCase("containsText")) {
					if (text.contains(textData)) {
						finalList.add(wb);
					}
				} else if (elementCondition.equalsIgnoreCase("exactText")) {

					if (text.equals(textData)) {
						finalList.add(wb);
					}
				} else if (elementCondition.equalsIgnoreCase("startsWith")) {

					if (text.startsWith(textData)) {
						finalList.add(wb);
					}
				} else if (elementCondition.equalsIgnoreCase("endsWith")) {
					if (text.endsWith(textData)) {
						finalList.add(wb);
					}
				}

			} catch (Exception e) {
				log.info("Condition  didnot match: " + e.getMessage());
			}
		}

		if (finalList != null) {
			try {
				int totalTextIndex = 0, loopIndex = 0;

				for (WebElement we : finalList) {

					String eleText = we.getText();
					if (eleText == null || eleText.isBlank()) {
						eleText = we.getAttribute("placeholder");
					}
					totalTextIndex = StringUtils.countMatches(eleText, textData) + totalTextIndex;
					if (textIndex <= totalTextIndex) {
						break;
					}
					loopIndex++;
				}

				if (finalList != null && !finalList.isEmpty()) {
					exactEle = finalList.get(loopIndex);
				}

			} catch (ArrayIndexOutOfBoundsException e) {
				System.out.println("index number" + textIndex);
			}
		}
		return exactEle;
	}

	public List<WebElement> getExactParentEleFromList(ExecutorAction botaction, String elementCondition,
			String textData, WebDriver driver) {

		String tagName = null;
		List<WebElement> filteredList = new ArrayList<WebElement>();
		List<WebElement> finalList = new ArrayList<WebElement>();
		String xpathExpression = "//*[contains(translate(text(), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), '"
				+ textData.toLowerCase().replace("'", "\\'") + "') "
				+ "or contains(translate(@placeholder, 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), '"
				+ textData.toLowerCase().replace("'", "\\'") + "') "
				+ "or contains(translate(normalize-space(text()), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), '"
				+ textData.toLowerCase().replace("'", "\\'") + "') " + "or text()[normalize-space() = '"
				+ textData.replace("'", "\\'") + "']]";

		List<String> notAllowedTagName = new ArrayList<String>(
				Arrays.asList("style", "script", "title", "link", "head", "meta"));
		List<WebElement> allElementsList = driver.findElements(By.xpath(xpathExpression));
		List<WebElement> iframeList = driver.findElements(By.xpath(".//iframe"));
		for (WebElement eachEle : allElementsList) {
			boolean isElementAdded = false;

			try {

				if (eachEle.isDisplayed()) {
					String tagName1 = eachEle.getTagName();
					if (!notAllowedTagName.contains(tagName1)) {
						filteredList.add(eachEle);
						isElementAdded = true;
					}
				}
			} catch (NoSuchElementException e) {
				log.info("Element not found: " + e.getMessage());
			} catch (StaleElementReferenceException e) {
				log.info("Stale element reference: " + e.getMessage());
			}
			if (!isElementAdded) {
				for (WebElement iframe : iframeList) {
					try {
						driver.switchTo().frame(iframe); // Switch to the iframe
						if (eachEle.isDisplayed()) {
							String tagName2 = eachEle.getTagName();
							if (!notAllowedTagName.contains(tagName2)) {
								filteredList.add(eachEle);
								isElementAdded = true;

							}
						}
					} catch (NoSuchElementException e) {
						log.info("Element not found in iframe: " + e.getMessage());
					} catch (StaleElementReferenceException e) {
						log.info("Stale element reference in iframe: " + e.getMessage());
					} finally {
						driver.switchTo().defaultContent();
					}
				}
			}
		}
		for (WebElement wb : filteredList) {
			try {
				String text = wb.getText();
				text = (text != null) ? text.trim() : null;
				if (text == null || text.isBlank()) {
					text = wb.getAttribute("placeholder");
				}
				if (elementCondition.equalsIgnoreCase("containsText")) {
					if (text.contains(textData)) {
						finalList.add(wb);
					}
				} else if (elementCondition.equalsIgnoreCase("exactText")) {

					if (text.equals(textData)) {
						finalList.add(wb);
					}
				} else if (elementCondition.equalsIgnoreCase("startsWith")) {

					if (text.startsWith(textData)) {
						finalList.add(wb);
					}
				} else if (elementCondition.equalsIgnoreCase("endsWith")) {
					if (text.endsWith(textData)) {
						finalList.add(wb);
					}
				}

			} catch (Exception e) {
				System.out.println("Condtion didnot match: " + e.getMessage());
			}
		}
		return finalList;
	}

	public List<WebElement> getExactParentEleFromListWithInParent(ExecutorAction botaction, String elementCondition,
			String textData, WebElement element, String whileActionId, WebDriver driver) {

		String tagName = null;
		List<WebElement> filteredList = new ArrayList<WebElement>();
		List<WebElement> finalList = new ArrayList<WebElement>();
		String xpathExpression = "//*[contains(translate(text(), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), '"
				+ textData.toLowerCase().replace("'", "\\'") + "') "
				+ "or contains(translate(@placeholder, 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), '"
				+ textData.toLowerCase().replace("'", "\\'") + "') "
				+ "or contains(translate(normalize-space(text()), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), '"
				+ textData.toLowerCase().replace("'", "\\'") + "') " + "or text()[normalize-space() = '"
				+ textData.replace("'", "\\'") + "']]";

		List<String> notAllowedTagName = new ArrayList<String>(
				Arrays.asList("style", "script", "title", "link", "head", "meta"));
		List<WebElement> allElementsList = element.findElements(By.xpath(xpathExpression));
		List<WebElement> iframeList = driver.findElements(By.xpath(".//iframe"));
		for (WebElement eachEle : allElementsList) {
			boolean isElementAdded = false;

			try {

				if (eachEle.isDisplayed()) {
					String tagName1 = eachEle.getTagName();
					if (!notAllowedTagName.contains(tagName1)) {
						filteredList.add(eachEle);
						isElementAdded = true;
					}
				}
			} catch (NoSuchElementException e) {
				log.info("Element not found: " + e.getMessage());
			} catch (StaleElementReferenceException e) {
				log.info("Stale element reference: " + e.getMessage());
			}
			if (!isElementAdded) {
				for (WebElement iframe : iframeList) {
					try {
						driver.switchTo().frame(iframe); // Switch to the iframe
						if (eachEle.isDisplayed()) {
							String tagName2 = eachEle.getTagName();
							if (!notAllowedTagName.contains(tagName2)) {
								filteredList.add(eachEle);
								isElementAdded = true;
							}
						}
					} catch (NoSuchElementException e) {
						log.info("Element not found in iframe: " + e.getMessage());
					} catch (StaleElementReferenceException e) {
						log.info("Stale element reference in iframe: " + e.getMessage());
					} finally {
						driver.switchTo().defaultContent();
					}
				}
			}
		}
		for (WebElement wb : filteredList) {
			try {
				String text = wb.getText();
				text = (text != null) ? text.trim() : null;
				if (text == null || text.isBlank()) {
					text = wb.getAttribute("placeholder");
				}
				if (elementCondition.equalsIgnoreCase("containsText")) {
					if (text.contains(textData)) {
						finalList.add(wb);
					}
				} else if (elementCondition.equalsIgnoreCase("exactText")) {

					if (text.equals(textData)) {
						finalList.add(wb);
					}
				} else if (elementCondition.equalsIgnoreCase("startsWith")) {

					if (text.startsWith(textData)) {
						finalList.add(wb);
					}
				} else if (elementCondition.equalsIgnoreCase("endsWith")) {
					if (text.endsWith(textData)) {
						finalList.add(wb);
					}
				}

			} catch (Exception e) {
				System.out.println("Condtion didnot match: " + e.getMessage());
			}
		}
		return finalList;
	}

}
