package com.yethi.tenjin.agent.learner;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.yethi.tenjin.Attribute;
import com.yethi.tenjin.FieldType;
import com.yethi.tenjin.Locator;
import com.yethi.tenjin.LocatorType;
import com.yethi.tenjin.sdk.tasks.models.ElementRequest;
import com.yethi.tenjin.sdk.tasks.models.Screen;
import com.yethi.tenjin.selenium.utils.SeleniumLernerUtil;
import com.yethi.tenjin.selenium.utils.webElementAnchoringXpathGeneratorUtil;
import com.yethi.tenjin.selenium.utils.webElementIdentifierConstants;

import lombok.extern.slf4j.Slf4j;

/**
 * 
 * @author yethi
 *
 */

@Slf4j
public class WebelementLearnerHelper {

	ModelMapper modelMapper = new ModelMapper();

	static int sequence;

	@SuppressWarnings("unchecked")
		public static Map<String, String> getUniqueIdOfElement(Map<String, String> attributesMap, WebElement element,
				WebDriver driver) {
		    Map<String, String> uidMap = new HashMap<>();

		    String uid = "";
		    String identifiedBy = "";
		    String xPath = "";
		    String absoluteXpath = "";

		    String elemType = attributesMap.getOrDefault("elem_type", "");
		    String tag = attributesMap.getOrDefault("tag", "");

		    // Handle non-radio elements first
		    if (!elemType.equalsIgnoreCase(FieldType.RADIO.toString())) {
		        // Try ID attribute
		        uid = getAttributeIfNotBlank(attributesMap, "id");
		        if (uid != null) {
		            identifiedBy = "id";
		            xPath = buildXPathByAttribute(tag, "id", uid);
		        }
		        // Else try NAME attribute
		        else {
		            uid = getAttributeIfNotBlank(attributesMap, "name");
		            if (uid != null) {
		                identifiedBy = "name";
		                xPath = buildXPathByAttribute(tag, "name", uid);
		            }
		            // Else try CLASS or special case for span tags
		            else if (attributesMap.containsKey("class") || tag.equalsIgnoreCase("span")) {
		                xPath = "";
		                boolean xpathFound = false;
		                Map<String, String> currentAttributes = new HashMap<>(attributesMap);
		                WebElement currentElement = element;

		                while (!xpathFound) {
		                    xPath = getxPath(currentAttributes, xPath, currentElement);
		                    List<WebElement> elementsFound = driver.findElements(By.xpath(xPath));

		                    if (elementsFound.size() > 1) {
		                        // Try parent element for better uniqueness
		                        WebElement parent = currentElement.findElement(By.xpath("./.."));
		                        Map<String, Object> parentAttributesMap = getHTMLAttributesOfElement(parent, driver);
		                        currentAttributes = (Map<String, String>) parentAttributesMap.get("map");
		                        currentElement = parent;

		                        if (StringUtils.isNotBlank(parent.getAttribute("id")) || StringUtils.isNotBlank(parent.getAttribute("name"))) {
		                            xPath = getxPath(currentAttributes, xPath, parent);
		                            identifiedBy = "xpath";
		                            uid = xPath;
		                            xpathFound = true;
		                        }
		                    } else {
		                        identifiedBy = "xpath";
		                        uid = xPath;
		                        xpathFound = true;
		                    }
		                }
		            } else {
		                log.error("Could not identify UID of element. ID or Name not found");
		                log.error("All attrs --> {}", attributesMap.get("all"));
		            }
		        }
		    } else {
		        // Special handling for RADIO buttons
		        uid = getAttributeIfNotBlank(attributesMap, "name");
		        if (uid != null) {
		            identifiedBy = "name";
		        } else {
		            log.error("Could not identify UID for RADIO button. NAME attribute not defined");
		        }
		    }

		    // Get absolute XPath (fallback)
		    absoluteXpath = webElementIdentifierConstants.getAbsoluteXPath(element, driver);

		    // Fallback if UID or identifiedBy not set
		    if (StringUtils.isBlank(uid)) {
		        uid = absoluteXpath;
		    }
		    if (StringUtils.isBlank(identifiedBy)) {
		        xPath = absoluteXpath;
		        identifiedBy = "xpath";
		    }

		    // Populate return map
		    uidMap.put("uid", uid);
		    uidMap.put("uidType", identifiedBy);
		    uidMap.put("xPath", xPath);
		    uidMap.put("absoluteXpath", absoluteXpath);

		    return uidMap;
		}

		// Helper method to get attribute if not blank
		private static String getAttributeIfNotBlank(Map<String, String> map, String key) {
		    String val = map.get(key);
		    return StringUtils.isNotBlank(val) ? val.trim() : null;
		}  

		// Helper method to build XPath by attribute
		private static String buildXPathByAttribute(String tag, String attrName, String attrValue) {
		    return String.format(".//%s[@%s='%s']", tag, attrName, attrValue);
		}

		/*
		 * 
		 * Map<String, String> uidMap = new HashMap<String, String>();
		 * 
		 * String uid = "";
		 * 
		 * String identifiedBy = "";
		 * 
		 * String xPath = "";
		 * 
		 * String absoluteXpath = "";
		 * 
		 * String minabsoluteXpath = "";
		 * 
		 * if
		 * (!attributesMap.get("elem_type").toString().equalsIgnoreCase(FieldType.RADIO.
		 * toString())) {
		 * 
		 * if (attributesMap.get("id") != null) {
		 * 
		 * uid = StringUtils.trim(attributesMap.get("id").toString());
		 * 
		 * if (!uid.equalsIgnoreCase("")) {
		 * 
		 * identifiedBy = "id";
		 * 
		 * xPath = ".//" + attributesMap.get("tag").toString() + "[@id='" + uid + "']";
		 * 
		 * } } else if (attributesMap.get("name") != null) {
		 * 
		 * uid = StringUtils.trim(attributesMap.get("name").toString());
		 * 
		 * if (!uid.equalsIgnoreCase("")) {
		 * 
		 * identifiedBy = "name";
		 * 
		 * xPath = ".//" + attributesMap.get("tag").toString() + "[@name='" + uid +
		 * "']"; } } else if (attributesMap.get("class") != null ||
		 * attributesMap.get("tag").equalsIgnoreCase("span")) {
		 * 
		 *//**
			 * Added span for T24 button
			 */
		/*
		 * 
		 * boolean xpathfound = false;
		 * 
		 * while (!xpathfound) {
		 * 
		 * xPath = getxPath(attributesMap, xPath, element);
		 * 
		 * List<WebElement> eleCountcheck = driver.findElements(By.xpath(xPath));
		 * 
		 * if (eleCountcheck != null && eleCountcheck.size() > 1) {
		 * 
		 * WebElement parent = element.findElement(By.xpath("./.."));
		 * 
		 * Map<String, Object> map = new HashMap<String, Object>();
		 * 
		 * map = getHTMLAttributesOfElement(parent, driver);
		 * 
		 * attributesMap = (Map<String, String>) map.get("map");
		 * 
		 * if ((parent.getAttribute("id") != null) || (parent.getAttribute("name") !=
		 * null)) {
		 * 
		 * xPath = getxPath(attributesMap, xPath, parent);
		 * 
		 * identifiedBy = "xpath";
		 * 
		 * uid = xPath;
		 * 
		 * xpathfound = true;
		 * 
		 * break;
		 * 
		 * }
		 * 
		 * } else {
		 * 
		 * identifiedBy = "xpath";
		 * 
		 * uid = xPath;
		 * 
		 * xpathfound = true;
		 * 
		 * break; }
		 * 
		 * }
		 * 
		 * } else {
		 * 
		 * log.error("Could not identify UID of element. ID or Name not found");
		 * 
		 * log.error("All attrs --> {}", attributesMap.get("all"));
		 * 
		 * } } else {
		 * 
		 * if (attributesMap.get("name") != null) {
		 * 
		 * uid = StringUtils.trim(attributesMap.get("name").toString());
		 * 
		 * identifiedBy = "name";
		 * 
		 * } if (uid.equalsIgnoreCase("")) {
		 * 
		 * log.
		 * error("Could not identify UID for RADIO button. NAME attribute not defined");
		 * 
		 * } }
		 * 
		 * absoluteXpath = webElementIdentifierConstants.getAbsoluteXPath(element,
		 * driver);
		 * 
		 * if (uid.isEmpty()) { uid = absoluteXpath; } if (identifiedBy.isEmpty()) {
		 * xPath = absoluteXpath; identifiedBy = "xpath"; } uidMap.put("uid", uid);
		 * 
		 * uidMap.put("uidType", identifiedBy);
		 * 
		 * uidMap.put("xPath", xPath);
		 * 
		 * uidMap.put("absoluteXpath", absoluteXpath);
		 * 
		 * return uidMap;
		 *///}

	/**
	 * 
	 * @param element
	 * @param driver
	 * @return
	 */
	public static Map<String, Object> getHTMLAttributesOfElement(WebElement element, WebDriver driver) {

		try {
			// Execute JavaScript and get original (potentially immutable) map
			@SuppressWarnings("unchecked")
			Map<String, String> originalMap = (Map<String, String>) ((JavascriptExecutor) driver).executeScript(
					"var elem = arguments[0];\n" + "var obj = {};\n" + "if(elem.type) obj.type = elem.type;\n"
							+ "if(elem.tagName) obj.tag = elem.tagName.toLowerCase();\n"
							+ "var attrs = elem.attributes;\n" + "for(var i = 0; i < attrs.length; i++) {\n"
							+ "  var a = attrs[i];\n" + "  if(a.value) obj[a.name] = a.value;\n" + "}\n"
							+ "return obj;",
					element);

			// Create mutable copy
			Map<String, String> attributesMap = new HashMap<>(originalMap);

			// Rest of your code remains unchanged
			List<Attribute> attributeList = attributesMap.entrySet().stream()
					.map(e -> new Attribute(e.getKey(), e.getValue())).collect(Collectors.toList());

			String allAttributes = attributesMap.entrySet().stream().map(e -> e.getKey() + ";" + e.getValue())
					.collect(Collectors.joining(","));

			attributesMap.put("all", allAttributes);

			Map<String, Object> attrib = new HashMap<>();
			attrib.put("map", attributesMap);
			attrib.put("list", attributeList);

			return attrib;

		} catch (Exception e) {
			log.error("ERROR while getting HTML attributes of element", e);
			return null;
		}

		/*
		 * try { // Execute JavaScript to extract attributes and key properties as a
		 * plain JS // object
		 * 
		 * @SuppressWarnings("unchecked") Map<String, String> attributesMap =
		 * (Map<String, String>) ((JavascriptExecutor) driver)
		 * .executeScript("var elem = arguments[0];\n" + "var obj = {};\n" +
		 * "if(elem.type && elem.type.length > 0) obj['type'] = elem.type;\n" +
		 * "if(elem.tagName && elem.tagName.length > 0) obj['tag'] = elem.tagName.toLowerCase();\n"
		 * + "if(elem.id && elem.id.length > 0) obj['id'] = elem.id;\n" +
		 * "if(elem.className && elem.className.length > 0) obj['class'] = elem.className;\n"
		 * +
		 * "if(elem.innerText && elem.innerText.trim().length > 0) obj['innerText'] = elem.innerText.trim();\n"
		 * + "var attrs = elem.attributes;\n" +
		 * "for(var i = 0; i < attrs.length; i++) {\n" + "  var a = attrs[i];\n" +
		 * "  if(a.value && a.value.trim().length > 0) {\n" +
		 * "    obj[a.name] = a.value.trim();\n" + "  }\n" + "}\n" + "return obj;",
		 * element);
		 * 
		 * // Convert the map entries to a list of Attribute objects List<Attribute>
		 * attributeList = attributesMap.entrySet().stream() .map(e -> new
		 * Attribute(e.getKey(), e.getValue())).collect(Collectors.toList());
		 * 
		 * // Create a concatenated string of all attributes in
		 * "key;value,key;value,..." // format String allAttributes =
		 * attributesMap.entrySet().stream().map(e -> e.getKey() + ";" + e.getValue())
		 * .collect(Collectors.joining(",")); attributesMap.put(allAttributes,
		 * allAttributes); // Add the concatenated string to the attributes map under
		 * the key "all" attributesMap.put("all", allAttributes);
		 * 
		 * // Prepare the final map containing both the map and list representations
		 * Map<String, Object> attrib = new HashMap<>(); attrib.put("map",
		 * attributesMap); attrib.put("list", attributeList);
		 * 
		 * return attrib;
		 * 
		 * } catch (Exception e) {
		 * log.error("ERROR while getting HTML attributes of element", e); return null;
		 * }
		 */

		/*
		 * try {
		 * 
		 * @SuppressWarnings("unchecked") List<List<String>> mapEntries =
		 * (List<List<String>>) ((JavascriptExecutor) driver)
		 * .executeScript("var elem = arguments[0];\n" + "var s = new Map();\n" +
		 * "if(elem.type && elem.type.length > 0) s.set('type', elem.type);\n" +
		 * "if(elem.tagName && elem.tagName.length > 0) s.set('tag', elem.tagName.toLowerCase());\n"
		 * + "var attrs = elem.attributes;\n" +
		 * "for(var i = 0; i < attrs.length; i++) {\n" + "  var a = attrs[i];\n" +
		 * "  if(a.value && a.value.trim().length > 0) s.set(a.name, a.value.trim());\n"
		 * + "}\n" + "return Array.from(s.entries());", element);
		 * 
		 * List<Attribute> attributeList = mapEntries.stream().map(entry -> new
		 * Attribute(entry.get(0), entry.get(1))) .collect(Collectors.toList());
		 * 
		 * Map<String, String> attributesMap = mapEntries.stream()
		 * .collect(Collectors.toMap(entry -> entry.get(0), entry -> entry.get(1)));
		 * 
		 * // Create a concatenated string of all attributes like
		 * "key;value,key;value,..." String allAttributes =
		 * attributesMap.entrySet().stream().map(e -> e.getKey() + ";" + e.getValue())
		 * .collect(Collectors.joining(","));
		 * 
		 * attributesMap.put("all", allAttributes);
		 * 
		 * Map<String, Object> attrib = new HashMap<>(); attrib.put("map",
		 * attributesMap); attrib.put("list", attributeList);
		 * 
		 * return attrib;
		 * 
		 * } catch (Exception e) {
		 * log.error("ERROR while getting HTML attributes of element", e); return null;
		 * }
		 */
		/*
		 * 
		 * try {
		 * 
		 * @SuppressWarnings("unchecked") List<List<String>> mapEntries =
		 * (List<List<String>>) ((JavascriptExecutor) driver)
		 * .executeScript("const s = new Map(); \n" + "var arguments = arguments[0];\n"
		 * + " if(arguments.type.length > 0){\n" + "s.set('type', arguments.type);}\n" +
		 * " if(arguments.tagName.length > 0){\n" +
		 * "s.set('tag', arguments.tagName);}\n" +
		 * "var attrs = arguments.attributes; \n" +
		 * "for (var l = 0; l < attrs.length; ++l)\n" + "{ \n" +
		 * "    var a = attrs[l];\n" + "    if(a.value.length > 0){\n" +
		 * " s.set(a.name, a.value); }\n" + "} ; " + "return Array.from(s.entries());",
		 * element);
		 * 
		 * ArrayList<Attribute> attributList = new ArrayList<Attribute>();
		 * 
		 * Map<String, String> attributesMap = mapEntries.stream()
		 * .collect(Collectors.toMap(entry -> entry.get(0), entry -> entry.get(1)));
		 * 
		 * attributesMap.entrySet().stream().forEach(a -> {
		 * 
		 * attributList.add(new Attribute(a.getKey(), a.getValue()));
		 * 
		 * });
		 * 
		 * StringJoiner strJoin = new StringJoiner(",");
		 * 
		 * attributesMap.entrySet().stream().forEach(s -> {
		 * 
		 * strJoin.add(s.getKey() + ";" + s.getValue());
		 * 
		 * });
		 * 
		 * attributesMap.put("all", strJoin.toString());
		 * 
		 * Map<String, Object> attrib = new HashMap<String, Object>();
		 * 
		 * attrib.put("map", attributesMap);
		 * 
		 * attrib.put("list", attributList);
		 * 
		 * return attrib;
		 * 
		 * } catch (Exception e) {
		 * 
		 * log.error("ERROR while getting HTML attributes of element", e);
		 * 
		 * return null; }
		 */}

	/**
	 * 
	 * @param label
	 * @return
	 */

	private TestBotScreen getSreenDetails(String label, WebDriver driver) {

		TestBotScreen testBotScreen = new TestBotScreen();

		Screen page = WebWindowSwitcher.switchToLatestFrame(driver);

		if (page.getIdentifier() == null || page.getIdentifier().equalsIgnoreCase("")) {

			try {

				WebWindowSwitcher.switchDriverToLatestWindow(driver);

				page.setTitle(driver.getTitle());

				page.setUri(driver.getCurrentUrl());

				page.setIdentifier(driver.findElements(By.xpath(".//div[@id!='']")).get(0).getAttribute("id"));

				page.setPath(".//div[@id='" + page.getIdentifier() + "']");

			} catch (Exception e) {

				log.error("Unable to get oage details");

			}
		}
		testBotScreen = modelMapper.map(page, TestBotScreen.class);

		if (label != null && !label.equalsIgnoreCase("")) {

			testBotScreen.setLogicalName(label);

		} else {

			testBotScreen.setLogicalName(testBotScreen.getTitle());

		}
		return testBotScreen;
	}

	/**
	 * To get all the visible elements from the screen
	 * 
	 * @param driver
	 * @return
	 */

	public static Set<ElementRequest> getAllVisibleElements(WebDriver driver) {

		String compositeXpathonline = ".//input[@type='text' or @type='Text' or @type='TEXT']|.//textarea|.//input[@placeholder]|.//input[@type='tel'] |"
				+ ".//input[@type='password' or @type='Password' or @type='PASSWORD' or @type='passWord' or @type='PassWord']|"
				+ ".//button|.//input[@type='button' or @type='submit' or @type='Button' or @type='Submit' or @type='BUTTON' or @type='SUBMIT']|"
				+ ".//select|.//input[@type='radio' or @type='Radio' or @type='RADIO']|"
				+ ".//input[@type='Checkbox' or @type='CHECKBOX' or @type='checkbox' or @type='checkBox']|"
				+ ".//a[@href='#']|.//a[contains(href, '')]|.//td/a/span|" + ".//input[@type='email'] |"
				+ "//*[@role='combobox']|.//input";

		String pathXpath = ".//input[not(@disabled)]    | .//textarea[not(@disabled)]   | .//button   | .//select[not(@disabled)]   | .//a[       not(@disabled) and        @href and string-length(normalize-space(@href)) > 0     ]   | .//td/a/span   | .//*[@role='combobox' or @role='button' or @role='link' or @role='textbox' or @role='checkbox' or @role='radio' or @role='switch'][not(@disabled)] )";

		List<WebElement> elements = driver.findElements(By.xpath(compositeXpathonline));
		// List<WebElement> elements =
		// driver.findElements(By.xpath(webElementIdentifierConstants.compositeXpath));

		Set<ElementRequest> testBotElements = new HashSet<ElementRequest>();

		int counter = 0;

		for (WebElement element : elements) {
			try {
				counter++;

				boolean password = false;

				Map<String, String> attributesMap = null;

				Map<String, Object> attribumap = null;

				Set<Attribute> attributes = new HashSet<Attribute>();

				Map<String, String> uidMap = null;

				/**
				 * To check the element valid or not
				 */

				if (!SeleniumLernerUtil.validateElement(element)) {

					log.warn("Element {}/" + elements.size() + " is hidden. Will be skipped", counter);

					continue;

				}

				try {

					attribumap = getHTMLAttributesOfElement(element, driver);

					attributesMap = (Map<String, String>) attribumap.get("map");

					List<Attribute> attrList = (List<Attribute>) attribumap.get("list");

					attributes.addAll(attrList);

				} catch (Exception e) {

					log.warn("Element {} is hidden. Will be skipped", counter);

					continue;

				}

				FieldType type = webElementIdentifierConstants.getTypeOfElement(attributesMap);

				if (type == null) {

					log.warn("Could not get type element {}. This element will be skipped", counter);

					continue;

				}

				try {

					uidMap = getUniqueIdOfElement(attributesMap, element, driver);

				} catch (Exception e) {

					log.warn("Could not get Unique ID for element {}. This element will be skipped", counter);

					continue;

				}

				if (uidMap == null || StringUtils.trim(uidMap.get("uid")).equalsIgnoreCase("")
						&& StringUtils.trim(uidMap.get("absoluteXpath")).equalsIgnoreCase("")) {

					log.warn("Could not get Unique ID for element {}. This element will be skipped", counter);

					continue;

				}

				String identifiedBy = uidMap.get("uidType").toUpperCase();

				String uid = uidMap.get("uid");

				String xPath = uidMap.get("xPath");

				String absoluteXpath = uidMap.get("absoluteXpath");

				if (contains(testBotElements, identifiedBy, uid, xPath, absoluteXpath)) {

					log.warn("Duplicate element with same UID {}. This element will be skipped", counter);

					continue;

				}

				String label = WebElementPropertyLearner.getLabelOfElement(type, element, attributesMap, driver);

				if (!StringUtils.trim(label).equalsIgnoreCase("")
						&& (StringUtils.trim(label).equalsIgnoreCase("password")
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

					label = type.toString() + "_" + Integer.toString(counter);

				} else if (StringUtils.trim(label).equalsIgnoreCase("|")) {

					log.warn("Label is | . So no need of this element");

					continue;
				}

				String dropValues = WebElementPropertyLearner.getDropdownValuesOfElement(type, element, attributesMap,
						driver);

				log.debug("Default Options --> {}", dropValues);

				boolean mandatory = isMandatory(element);

				/**
				 * To get the Bot element for the above learned element
				 */

				ElementRequest testBotElement = getTestBotElement(attributesMap, type, label, uid, identifiedBy, xPath,
						password, dropValues, sequence, attributes, mandatory, absoluteXpath, driver);

				testBotElements.add(testBotElement);

				sequence++;

			} catch (Exception e) {

			}
		}
		log.info("Totalnumber of elements added to list of TestBotElement are :"
				+ Integer.toString(testBotElements.size()));

		return testBotElements;

	}

	/**
	 * 
	 * @param testBotElements
	 * @param identifiedBy
	 * @param uid
	 * @param xPath
	 * @param absoluteXpath
	 * @return
	 */

	static boolean contains(Set<ElementRequest> testBotElements, String identifiedBy, String uid, String xPath,
			String absoluteXpath) {

		/**
		 * checking for duplicate element
		 */

		if (testBotElements != null && testBotElements.size() > 0) {

			Locator primary = null;

			Set<Locator> locators = new HashSet<>();
			if (!identifiedBy.isEmpty()) {
				Locator locator = new Locator(LocatorType.valueOf(identifiedBy), uid);

				locators.add(locator);

				locator = new Locator(LocatorType.XPATH, xPath);

				locators.add(locator);
			}
			if (!absoluteXpath.isEmpty()) {

				Locator locator = new Locator(LocatorType.ABSOLUTEXPATH, absoluteXpath);

				locators.add(locator);

			}
			for (Locator plocator : locators) {

				if (!plocator.getValue().isEmpty()) {

					primary = plocator;

					break;

				}
			}
			for (ElementRequest item : testBotElements) {

				if (item.getPrimaryLocator().getType().equals(primary.getType())
						&& item.getPrimaryLocator().getValue().equalsIgnoreCase(primary.getValue())) {

					return true;

				}
			}
		}
		return false;
	}

	/**
	 * 
	 * @param attributesMap
	 * @param type
	 * @param label
	 * @param uid
	 * @param identifiedBy
	 * @param xPath
	 * @param password
	 * @param dropValues
	 * @param sequence
	 * @param attributes
	 * @param mandatory
	 * @param absoluteXpath
	 * @param minabsoluteXpath
	 * @return
	 */
	public static ElementRequest getTestBotElement(Map<String, String> attributesMap, FieldType type, String label,
			String uid, String identifiedBy, String xPath, boolean password, String dropValues, int sequence,
			Set<Attribute> attributes, boolean mandatory, String absoluteXpath, WebDriver driver) {

		ElementRequest element = new ElementRequest();

		element.setAttributes(attributes);

		element.setLabel(label);

		LinkedHashSet<Locator> locators = new LinkedHashSet<>();

		Locator locator = new Locator(LocatorType.valueOf(identifiedBy.toUpperCase()), uid);

		locators.add(locator);

		locator = new Locator(LocatorType.XPATH, xPath, false);

		locators.add(locator);

		locator = new Locator(LocatorType.ABSOLUTEXPATH, absoluteXpath, false);

		locators.add(locator);

		/**
		 * added the logic for the storing the location of the elemet start
		 */
		JavascriptExecutor js = (JavascriptExecutor) driver;

		long y_offset = (Long) js.executeScript("return window.scrollY;");

		long x_offset = (Long) js.executeScript("return window.scrollX;");

		Rectangle ele = driver.findElement(By.xpath(xPath)).getRect();

		StringJoiner strjoin = new StringJoiner(",", "(", ")");

		StringJoiner strjoindime = new StringJoiner(",", "(", ")");

		strjoin.add(String.valueOf(ele.getX() + x_offset));

		strjoin.add(String.valueOf(ele.getY() - y_offset));

		strjoindime.add(String.valueOf(ele.getHeight()));

		strjoindime.add(String.valueOf(ele.getWidth()));

		List<String> userEleXpathList = webElementAnchoringXpathGeneratorUtil
				.generateXpathForUserElement(driver.findElement(By.xpath(xPath)), driver);

		userEleXpathList.forEach(path -> {

			locators.add(new Locator(LocatorType.XPATH, path, false));

		});

		String indexPath = WebelementLearnerHelper.indexXpath(driver.findElement(By.xpath(xPath)), driver);

		locators.add(new Locator(LocatorType.XPATH, indexPath, false));

		Locator posilocator = new Locator(LocatorType.COORDINATES, strjoin.toString(), false);

		Locator dimenslocator = new Locator(LocatorType.DIMENSION, strjoindime.toString(), false);

		locators.add(posilocator);

		locators.add(dimenslocator);

		element.setLocators(locators);

		for (Locator plocator : element.getLocators()) {

			if (!plocator.getValue().isEmpty()) {

				element.setPrimaryLocator(plocator);

				break;
			}
		}

		element.setElementClass(type.toString());

		element.setXpath(xPath);

		element.setPassword(password);

		element.setMandatory(mandatory);

		element.setTag(attributesMap.get("tag").toString());

		element.setSequence(sequence);

		element.setAttributes(attributes);

		element.setDropValues(dropValues);

		return element;
	}

	/**
	 * 
	 * @param element
	 * @return
	 */
	public static boolean isMandatory(WebElement element) {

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

	/**
	 * 
	 * @param attributesMap
	 * @param xPath
	 * @param element
	 * @return
	 */
	private static String getxPath(Map<String, String> attributesMap, String xPath, WebElement element) {

		if (attributesMap.get("tag") != null
				&& (attributesMap.get("tag").toString().equalsIgnoreCase("a")
						|| attributesMap.get("tag").toString().equalsIgnoreCase("span"))
				&& element.getText() != null && !element.getText().equalsIgnoreCase("")) {

			// Added span for T24's Button
			xPath = ".//" + attributesMap.get("tag").toString() + "[text()='" + element.getText() + "'";

		} else {

			for (String key : attributesMap.keySet()) {

				if (key.equalsIgnoreCase("all") || key.equalsIgnoreCase("tag") || key.equalsIgnoreCase("elem_type")
						|| key.equalsIgnoreCase("onclick")) {

					continue;

				}

				String value = "";

				if (attributesMap.get(key) != null) {

					value = attributesMap.get(key).toString();

					if (xPath.equalsIgnoreCase("")) {

						xPath = ".//" + attributesMap.get("tag").toString() + "[@" + key + "='" + value + "'";

					} else if (xPath.endsWith("]")) {

						xPath = xPath + "/parent::" + attributesMap.get("tag").toString() + "[@" + key + "='" + value
								+ "'";

					} else {

						xPath = xPath + " and " + "@" + key + "='" + value + "'";

					}
				}
			}
		}

		xPath = xPath + "]";

		return xPath;

	}

	/**
	 * 
	 * @param element
	 * @param driver
	 * @return
	 */
	public static String indexXpath(WebElement element, WebDriver driver) {

		String xpath = null;

		String tagName = element.getTagName();

		List<WebElement> elements = driver.findElements(By.tagName(tagName));

		int index = elements.indexOf(element) + 1;

		System.out.println("index number: " + index);

		xpath = "(//" + tagName + ")[" + index + "]";

		return xpath;
	}

}
