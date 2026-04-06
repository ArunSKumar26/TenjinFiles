package com.yethi.tenjin.appium.util;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;

import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebElement;
import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import com.yethi.tenjin.appium.sdk.adapter.session.TaskHelper;
import com.yethi.tenjin.automation.sessions.SessionRegistry;
import com.yethi.tenjin.executor.DeviceContext;

import io.appium.java_client.AppiumDriver;

import io.appium.java_client.android.AndroidDriver;
import lombok.extern.slf4j.Slf4j;
import org.w3c.dom.*;
import javax.xml.parsers.*;
import java.io.StringReader;
import java.util.*;
import org.xml.sax.InputSource;

@Slf4j
public class XPathGenerator {

	public class XPathVariants {
		public String absolute;
		public String relative;
		public String anchor;
		public String bounds;

		@Override
		public String toString() {
			return "Absolute: " + absolute + "\nRelative: " + relative + "\nAnchor: " + anchor;
		}
	}

	public List<String> getListOfXpath(List<String> xpathList, String platformName, boolean mobbrowser,
			AppiumDriver driver, DeviceContext deviceContext) {

		String selectedXpath = null;
		WebElement usrElem = null;
		List<String> generateUserElementXpath = new ArrayList<>();
		if (xpathList != null && xpathList.size() != 0) {

			for (int i = 0; i < xpathList.size(); i++) {
				selectedXpath = xpathList.get(i);
				try {
					usrElem = driver.findElement(By.xpath(selectedXpath));

					if (usrElem != null) {
						break;
					}
				} catch (Exception e) {

				}
			}

		} else {
			log.info("List of xpath is null " + xpathList);
		}
		if (platformName.equalsIgnoreCase("android")) {

			if (deviceContext != DeviceContext.WEB_VIEW || mobbrowser) {
				final String xpathLoc = selectedXpath;
				final WebElement usrElemLoca = usrElem;

				/**
				 * adding user element details
				 */
				Map<String, Object> usrEleDetails = getElementDetails(usrElemLoca, platformName);
				//
				//

				Map<String, List<String>> generatePrcedingEleAnchorXpath = generateAboveAnchorElementXpathList(xpathLoc,
						driver, usrElemLoca, platformName, usrEleDetails);

				Map<String, List<String>> generateFollowingEleAnchorXpath = generateBelowAnchorElementXpathList(
						xpathLoc, driver, usrElemLoca, platformName, usrEleDetails);

				if (generatePrcedingEleAnchorXpath != null && generateFollowingEleAnchorXpath != null) {

					generateUserElementXpath.addAll(generatePrcedingEleAnchorXpath.get("list1"));
					generateUserElementXpath.addAll(generateFollowingEleAnchorXpath.get("list3"));
					generateUserElementXpath.addAll(generatePrcedingEleAnchorXpath.get("list2"));
					generateUserElementXpath.addAll(generateFollowingEleAnchorXpath.get("list4"));

				}
				// }));

			} else {
				try {

					usrElem = driver.findElement(By.xpath(selectedXpath));

				} catch (Exception e) {

				}

				List<String> genrateListofUserEleXpath = generateAnchorXpathWebViewElement(selectedXpath, driver,
						usrElem);

				generateUserElementXpath.addAll(genrateListofUserEleXpath);
			}
		} else {

			// handling for ios
			log.info("entering into the ios platform");
			log.info("Entering into the iOS platform");

			// Define the base XPath location and user element
			final String xpathLoc = selectedXpath;
			final WebElement usrElemLoca = usrElem;

			Map<String, Object> usrEleDetails = getElementDetails(usrElemLoca, platformName);

			Map<String, List<String>> generatePrcedingEleAnchorXpath = generateAboveAnchorElementXpathList(xpathLoc,
					driver, usrElemLoca, platformName, usrEleDetails);

			// }));

			// executor.submit((() -> {
			Map<String, List<String>> generateFollowingEleAnchorXpath = generateBelowAnchorElementXpathList(xpathLoc,
					driver, usrElemLoca, platformName, usrEleDetails);

			if (generatePrcedingEleAnchorXpath != null && generateFollowingEleAnchorXpath != null) {

				generateUserElementXpath.addAll(generatePrcedingEleAnchorXpath.get("list1"));
				generateUserElementXpath.addAll(generateFollowingEleAnchorXpath.get("list3"));
				generateUserElementXpath.addAll(generatePrcedingEleAnchorXpath.get("list2"));
				generateUserElementXpath.addAll(generateFollowingEleAnchorXpath.get("list4"));

			}

			log.info("Final list of generated XPaths: " + generateUserElementXpath);

		}

		return generateUserElementXpath;
	}

	public List<String> generateAnchorXpathWebViewElement(String xpath, AppiumDriver driver, WebElement element) {

		List<String> usrElementXpath = new ArrayList<String>();
		Map<String, List<String>> aboveAnchorElebasedXpathList = findAboveAnchorElebasedXpathList(xpath, driver,
				element);

		Map<String, List<String>> belowAnchorElebasedXpathList = findBelowAnchorElebasedXpathList(xpath, driver,
				element);

		if (aboveAnchorElebasedXpathList.containsKey("list1") && !aboveAnchorElebasedXpathList.get("list1").isEmpty()) {
			usrElementXpath.addAll(aboveAnchorElebasedXpathList.get("list1"));
		}

		if (belowAnchorElebasedXpathList.containsKey("list3") && !belowAnchorElebasedXpathList.get("list3").isEmpty()) {
			usrElementXpath.addAll(belowAnchorElebasedXpathList.get("list3"));
		}

		if (aboveAnchorElebasedXpathList.containsKey("list2") && !aboveAnchorElebasedXpathList.get("list2").isEmpty()) {
			usrElementXpath.addAll(aboveAnchorElebasedXpathList.get("list2"));
		}

		if (belowAnchorElebasedXpathList.containsKey("list4") && !belowAnchorElebasedXpathList.get("list4").isEmpty()) {
			usrElementXpath.addAll(belowAnchorElebasedXpathList.get("list4"));
		}

		log.info("List of anchoring xpath of usrElement :" + usrElementXpath);
		return usrElementXpath;
	}

	private Map<String, String> getWebViewEleAttributes(WebElement element, AppiumDriver driver) {
		JavascriptExecutor js = (JavascriptExecutor) driver;
		Map<String, String> attributes = new HashMap<String, String>();

		String script = "var items = {}; " + "for (index = 0; index < arguments[0].attributes.length; index++) { "
				+ "items[arguments[0].attributes[index].name] = arguments[0].attributes[index].value }; "
				+ "return items;";

		attributes = (Map<String, String>) js.executeScript(script, element);

		return attributes;
	}

	public WebElement checkSuitableAnchorElement(WebElement element, Map<String, String> attributes) {
		List<String> allowedTagName = new ArrayList<String>(Arrays.asList("input", "button", "label", "a", "select"));
		List<String> notAllowedTagName = new ArrayList<String>(Arrays.asList("div", "span", "p", "form", "path", "svg",
				"legend", "noscript", "style", "body", "meta", "title", "head", "html", "fieldset"));
		String aboveElementTagName = element.getTagName().toLowerCase();
		if (!notAllowedTagName.contains(aboveElementTagName)) {
			allowedTagName.add(aboveElementTagName);
		}
		if (allowedTagName.contains(aboveElementTagName)) {

			String text = element.getText();
			text = (text != null) ? text.trim() : "";
			for (String attributeName : attributes.keySet()) {

				String attributeValue = attributes.get(attributeName);
				attributeValue = (attributeValue != null) ? attributeValue.trim() : "";

				if ((attributeName.contains("id") && (!attributeValue.isBlank() || !attributeValue.equals(""))) ||

						(attributeName.contains("name") && (!attributeValue.isBlank() || !attributeValue.equals("")))) {

					return element;
				}
			}

			if (text != null && !text.isBlank() && !text.equals("")) {
				return element;
			}
		}
		return null;
	}

	public List<String> userWebViewEleRelativeXapthList(WebElement usrElement, AppiumDriver driver) {
		List<String> xpathList = new ArrayList<>();
		List<String> excludedAttrs = Arrays.asList("class", "style", "aria-invalid", "autocomplete", "href",
				"tabindex");
		Map<String, String> usrEleAttr = getWebViewEleAttributes(usrElement, driver);
		String elemText = usrElement.getText();

		if (elemText == null || elemText.isBlank()) {
			elemText = usrElement.getAttribute("value");
		}
		elemText = (elemText != null) ? elemText.trim() : null;

		if (elemText != null && elemText.endsWith("*")) {
			elemText = elemText.replace("*", "").trim();
		}

		for (Map.Entry<String, String> entry : usrEleAttr.entrySet()) {
			String name = entry.getKey();
			String val = entry.getValue();
			val = (val != null) ? val.trim() : null;
			if (excludedAttrs.contains(name) || val == null || val.isBlank()) {
				continue;
			}

			String xpath = usrElement.getTagName() + "[@" + name + "='" + val + "']";
			xpathList.add(xpath);
		}

		if (elemText != null && !elemText.isBlank()) {
			String textXpath = usrElement.getTagName() + "[normalize-space()='" + elemText + "']";
			xpathList.add(textXpath);
		}

		return xpathList;
	}

	/**
	 * 
	 * @param xpath
	 * @param driver
	 * @param element
	 * @return
	 */
	public Set<String> generateWebViewEleAnchorXpath(WebElement element, Map<String, String> attributes,
			AppiumDriver driver) {

		String xpath = null;
		String tagName = element.getTagName().toLowerCase();
		Set<String> xpathList = new HashSet<String>();
		String getText = element.getText().trim();
		if (getText.endsWith("*")) {
			getText = getText.replaceAll("[\\n\\*]+$", "");
		}
		getText = (getText != null) ? getText.trim() : "";
		Set<String> suitAbleTag = new HashSet<>(Arrays.asList("label", "a", "button", tagName));
		if (suitAbleTag.contains(tagName)) {

			if (getText != null && !getText.isBlank() && !getText.equals("")) {
				xpath = "//" + tagName + "[contains(normalize-space(),'" + getText + "')]";
				List<WebElement> elem = driver.findElements(By.xpath(xpath));
				if (elem.size() == 1) {
					xpathList.add(xpath);
				}
			}
			for (Map.Entry<String, String> entry : attributes.entrySet()) {
				String key = entry.getKey();
				String value = entry.getValue();
				value = (value != null) ? value.trim() : "";
				if (key.equals("aria-invalid")) {
					continue;
				}
				if (key.contains("id") && !value.isBlank() && !value.equals("")) {

					xpath = "//" + tagName + "[@" + key + "='" + value + "']";
					List<WebElement> elem = driver.findElements(By.xpath(xpath));
					if (elem.size() == 1) {
						xpathList.add(xpath);
					}
				}
				if (key.contains("name") && !value.isBlank() && !value.equals("")) {
					xpath = "//" + tagName + "[@" + key + "='" + value + "']";
					xpathList.add(xpath);
				}
				if (key.contains("value") && !value.isBlank() && !value.equals("")) {
					xpath = "//" + tagName + "[@" + key + "='" + value + "']";
					List<WebElement> elem = driver.findElements(By.xpath(xpath));
					if (elem.size() == 1) {
						xpathList.add(xpath);
					}
				}

			}

		} else if (tagName.equals("input") || tagName.equals("select")) {
			for (Map.Entry<String, String> entry : attributes.entrySet()) {
				String key = entry.getKey();
				String value = entry.getValue();
				value = (value != null) ? value.trim() : "";
				if (key.equals("aria-invalid")) {
					continue;
				}
				if (key.contains("id") && !value.isBlank() && !value.equals("")) {

					xpath = "//" + tagName + "[@" + key + "='" + value + "']";
					List<WebElement> elem = driver.findElements(By.xpath(xpath));
					if (elem.size() == 1) {
						xpathList.add(xpath);
					}
				}
				if (key.contains("name") && !value.isBlank() && !value.equals("")) {
					xpath = "//" + tagName + "[@" + key + "='" + value + "']";
					List<WebElement> elem = driver.findElements(By.xpath(xpath));
					if (elem.size() == 1) {
						xpathList.add(xpath);
					}
				}
				if (key.contains("value") && !value.isBlank() && !value.equals("")) {
					xpath = "//" + tagName + "[@" + key + "='" + value + "']";
					List<WebElement> elem = driver.findElements(By.xpath(xpath));
					if (elem.size() == 1) {
						xpathList.add(xpath);
					}
				}
			}

		}

		return xpathList;
	}

	private boolean mobWebElementsAreEqual(WebElement ele1, WebElement ele2) {
		Rectangle rect1 = ele1.getRect();
		Rectangle rect2 = ele2.getRect();
		boolean areRectanglesSame = rect1.equals(rect2);
		boolean areTextsSame = ele1.getText().equals(ele2.getText());
		boolean areTagNamesSame = ele1.getTagName().equals(ele2.getTagName());
		return areRectanglesSame && areTextsSame && areTagNamesSame;
	}

	public Map<String, List<String>> findBelowAnchorElebasedXpathList(String xpath, AppiumDriver driver,
			WebElement element) {

		List<WebElement> belowAnchorElementList = new ArrayList<WebElement>();
		List<WebElement> belowAnchorSuitableElementList = new ArrayList<WebElement>();
		List<String> belowAnchorSuitableElementXpathList = new ArrayList<>();
		List<String> belowAnchorElementBasedXpathList = new ArrayList<>();
		List<String> belowAnchorRelativeBasedXpathList = new ArrayList<>();
		Map<String, List<String>> mapxPathList = new LinkedHashMap<>();
		/*
		 * belowAnchorElementList = driver .findElements(By.xpath(xpath +
		 * "/following::input | " + xpath + "/following::label | " + xpath +
		 * "/following::button | " + xpath + "/following::select | " + xpath +
		 * "/following::a"));
		 */
		belowAnchorElementList = driver.findElements(By.xpath(xpath + "//following::*"));
		try {
			if (!belowAnchorElementList.isEmpty() && belowAnchorElementList.size() > 0) {
				for (int i = belowAnchorElementList.size() - 1; i >= 0; i--) {

					if (belowAnchorSuitableElementList.size() == 1) {
						break;
					}
					WebElement currentEle = belowAnchorElementList.get(i);
					Map<String, String> attributes = getWebViewEleAttributes(currentEle, driver);

					WebElement belowElement = checkSuitableAnchorElement(currentEle, attributes);
					if (belowElement != null) {
						Set<String> belowAnchorXpathList = generateWebViewEleAnchorXpath(belowElement, attributes,
								driver);
						if (belowAnchorXpathList != null) {

							String sampleXpath = null;
							for (String xpath1 : belowAnchorXpathList) {
								log.info("Processing XPath: " + xpath1);

								String actualUsrEleXapth = null;
								List<String> usrEleXapth = userWebViewEleRelativeXapthList(element, driver);
								if (usrEleXapth != null && !usrEleXapth.isEmpty()) {
									for (String xp : usrEleXapth) {
										actualUsrEleXapth = xpath + "//preceding::" + xp;
										List<WebElement> eleList = driver.findElements(By.xpath(actualUsrEleXapth));
										if (eleList.size() > 1) {
											WebElement currEle = null;
											int eleCount = 1;
											for (int j = 0; j < eleList.size(); j++) {
												currEle = eleList.get(j);
												boolean isEleFound = mobWebElementsAreEqual(element, currEle);
												if (isEleFound) {
													eleCount = i + 1;
													break;
												}
											}
											actualUsrEleXapth = "(" + xpath + "//preceding::" + xp + ")[" + eleCount
													+ "]";
											belowAnchorRelativeBasedXpathList.add(actualUsrEleXapth);
										} else {
											belowAnchorRelativeBasedXpathList.add(actualUsrEleXapth);
										}
									}
								}

								if (belowAnchorRelativeBasedXpathList != null
										&& !belowAnchorRelativeBasedXpathList.isEmpty()) {
									break;
								}

								if (sampleXpath == null) {
									sampleXpath = generateXpathusrEleBelow(xpath1, element, driver);

								} else {
									int indexOfpreceding = sampleXpath.indexOf("//preceding::");
									String afterFollowing = sampleXpath.substring(indexOfpreceding);
									sampleXpath = "(" + xpath1 + afterFollowing;

								}

								if (sampleXpath != null) {

									belowAnchorElementBasedXpathList.add(sampleXpath);
								}
								belowAnchorSuitableElementList.add(belowElement);
							}

						}

					}

				}
				log.info("BelowElementxpathsize :" + belowAnchorSuitableElementXpathList.size());
				log.info("BelowElementxpath : " + belowAnchorSuitableElementXpathList);

			} else {
				log.info("list of following element not found ");
			}
		} catch (Exception e) {

		}
//		for (int i = 0; i < belowAnchorSuitableElementXpathList.size(); i++) {
//			String eachXpath = belowAnchorSuitableElementXpathList.get(i);
//
//			String targetXpath = generateXpathusrEleBelow(eachXpath, element, driver);
//			if (targetXpath != null) {
//				belowAnchorElementBasedXpathList.add(targetXpath);
//			}
//
//		}

		if (belowAnchorRelativeBasedXpathList != null) {
			mapxPathList.put("list3", belowAnchorRelativeBasedXpathList);
		}

		if (belowAnchorElementBasedXpathList != null) {
			mapxPathList.put("list4", belowAnchorElementBasedXpathList);
		}

		return mapxPathList;
	}

	/**
	 * 
	 * @param singleXpath
	 * @param element
	 * @param driver
	 * @return
	 */
	public String generateXpathusrEleBelow(String xpath, WebElement element, AppiumDriver driver) {

		WebElement currElement = null;
		String UserElementTagName = element.getTagName().toLowerCase();
		List<WebElement> elements = driver.findElements(By.xpath(xpath + "//preceding::" + UserElementTagName));
		int elementIndex = 0;
		for (int i = elements.size() - 1; i >= 0; i--) {
			currElement = elements.get(i);
			boolean isEleFound = mobWebElementsAreEqual(element, currElement);
			if (isEleFound) {
				elementIndex = i + 1;
				break;
			}
		}

		String precedingxpath = "(" + xpath + "//preceding::" + UserElementTagName + ")[" + elementIndex + "]";
		return precedingxpath;

		/*
		 * if (elements.size() > 0) { for (int count = 1; count <= elements.size();
		 * count++) { String precedingxpath = "(" + xpath + "//preceding::" +
		 * UserElementTagName + "[" + count + "]" + ")[1]"; try { userElement =
		 * driver.findElement(By.xpath(precedingxpath)); if (userElement != null) { if
		 * (mobWebElementsAreEqual(userElement, element)) { return precedingxpath; }
		 * else { continue; } } else { break; }
		 * 
		 * } catch (Exception e) { log.info("element not found"); } break; } } else {
		 * log.info("above user type element is not found"); }
		 * 
		 * return null;
		 */
	}

	/**
	 * 
	 * @param xpath
	 * @param driver
	 * @param element
	 * @return
	 */
	public Map<String, List<String>> findAboveAnchorElebasedXpathList(String xpath, AppiumDriver driver,
			WebElement element) {
		List<WebElement> aboveAnchorElementList = new ArrayList<WebElement>();
		List<WebElement> aboveAnchorSuitableElementList = new ArrayList<WebElement>();
		List<String> aboveAnchorSuitableElementXpathList = new ArrayList<>();
		List<String> aboveAnchorElementBasedXpathList = new ArrayList<String>();
		List<String> aboveAnchorEleRelativeBasedXpathList = new ArrayList<String>();
		Map<String, List<String>> mapxPathList = new LinkedHashMap<>();

		/*
		 * aboveAnchorElementList = driver .findElements(By.xpath(xpath +
		 * "/preceding::input | " + xpath + "/preceding::label | " + xpath +
		 * "/preceding::button | " + xpath + "/preceding::select | " + xpath +
		 * "/preceding::a"));
		 */
		aboveAnchorElementList = driver.findElements(By.xpath(xpath + "//preceding::*"));
		if (!aboveAnchorElementList.isEmpty() && aboveAnchorElementList.size() > 0) {
			try {

				for (int i = aboveAnchorElementList.size() - 1; i >= 0; i--) {

					if (aboveAnchorSuitableElementList.size() == 1) {
						break;
					}
					WebElement currentEle = aboveAnchorElementList.get(i);
					Map<String, String> attributes = getWebViewEleAttributes(currentEle, driver);
					WebElement aboveElement = checkSuitableAnchorElement(currentEle, attributes);
					if (aboveElement != null) {
						Set<String> aboveAnchorXpathList = generateWebViewEleAnchorXpath(aboveElement, attributes,
								driver);
						if (aboveAnchorXpathList != null) {
							String sampleXpath = null;
							for (String xpath1 : aboveAnchorXpathList) {
								log.info("Processing XPath: " + xpath1);
								String actualUsrEleXapth = null;
								List<String> usrEleXapth = userWebViewEleRelativeXapthList(element, driver);
								;
								if (usrEleXapth != null && !usrEleXapth.isEmpty()) {
									for (String xp : usrEleXapth) {
										actualUsrEleXapth = xpath + "//following::" + xp;
										List<WebElement> eleList = driver.findElements(By.xpath(actualUsrEleXapth));
										if (eleList.size() > 1) {
											WebElement currEle = null;
											int eleCount = 1;
											for (int j = 0; j < eleList.size(); j++) {
												currEle = eleList.get(j);
												boolean isEleFound = mobWebElementsAreEqual(element, currEle);
												if (isEleFound) {
													eleCount = i + 1;
													break;
												}
											}
											actualUsrEleXapth = "(" + xpath + "//following::" + xp + ")[" + eleCount
													+ "]";
											aboveAnchorEleRelativeBasedXpathList.add(actualUsrEleXapth);
										} else {
											aboveAnchorEleRelativeBasedXpathList.add(actualUsrEleXapth);
										}
									}
								}

								if (aboveAnchorEleRelativeBasedXpathList != null
										&& !aboveAnchorEleRelativeBasedXpathList.isEmpty()) {
									break;
								}

								if (sampleXpath == null) {
									sampleXpath = generateXpathusrEleAbove(xpath1, element, driver);

								} else {
									int indexOfFollowing = sampleXpath.indexOf("//following::");
									String afterFollowing = sampleXpath.substring(indexOfFollowing);
									sampleXpath = "(" + xpath1 + afterFollowing;

								}

								if (sampleXpath != null) {

									aboveAnchorElementBasedXpathList.add(sampleXpath);
								}
								aboveAnchorSuitableElementList.add(aboveElement);
							}

						}

					}

				}
				log.info("AboveElementxpathsize :" + aboveAnchorSuitableElementXpathList.size());
				log.info("AboveElementxpath : " + aboveAnchorSuitableElementXpathList);

			} catch (Exception e) {

			}
		} else {
			log.info("list of preceding element not found ");
		}

		if (aboveAnchorEleRelativeBasedXpathList != null) {
			mapxPathList.put("list1", aboveAnchorEleRelativeBasedXpathList);
		}

		if (aboveAnchorElementBasedXpathList != null) {
			mapxPathList.put("list2", aboveAnchorElementBasedXpathList);
		}

		return mapxPathList;
	}

	public String generateXpathusrEleAbove(String xpath, WebElement element, AppiumDriver driver) {

		WebElement currElement = null;
		String UserElementTagName = element.getTagName().toLowerCase();
		List<WebElement> elements = driver.findElements(By.xpath(xpath + "//following::" + UserElementTagName));

		int elementIndex = 0;
		for (int i = 0; i < elements.size(); i++) {
			currElement = elements.get(i);
			boolean isEleFound = mobWebElementsAreEqual(element, currElement);
			if (isEleFound) {
				elementIndex = i + 1;
				break;
			}
		}

		String followingxpath = "(" + xpath + "//following::" + UserElementTagName + ")[" + elementIndex + "]";
		return followingxpath;
		/*
		 * if (elements.size() > 0) { for (int count = 1; count <= elements.size();
		 * count++) { String followingxpath = "(" + xpath + "//following::" +
		 * UserElementTagName + "[" + count + "]" + ")[1]"; try { userElement =
		 * driver.findElement(By.xpath(followingxpath)); if (userElement != null) { if
		 * (mobWebElementsAreEqual(userElement, element)) { return followingxpath; }
		 * else { continue; } } else { break; }
		 * 
		 * } catch (Exception e) { log.info("element not found"); } break; } } else {
		 * log.info("below user type element not found"); }
		 * 
		 * return null;
		 */
	}

	public List<String> generateXPaths(String pageSource, WebElement element, AppiumDriver driver,
			DeviceContext deviceContext) throws Exception {

		List<String> xpathList = new ArrayList<>();

		// newXpathGeneration(element);
		/*
		 * String elementId = ((RemoteWebElement) element).getId();
		 * 
		 * String tagName = element.getTagName();
		 * 
		 * DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
		 * dbf.setNamespaceAware(false); DocumentBuilder db = dbf.newDocumentBuilder();
		 * Document doc = db.parse(new
		 * ByteArrayInputStream(pageSource.getBytes(StandardCharsets.UTF_8))); XPath
		 * xpath = XPathFactory.newInstance().newXPath();
		 */
		XPathVariants variants = new XPathVariants();
		Map<String, String> elementAttributes = getMobileElementAttributes(element, driver);

		variants.bounds = elementAttributes.get("bounds");
		// variants.absolute = "//" + elementAttributes.get("class");

		if (driver.getCapabilities().getPlatformName().toString().equalsIgnoreCase("android")) {

			AndroidDriver androidDriver = (AndroidDriver) driver;

			String currentContext = androidDriver.getContext();

			if (currentContext.contains("webview")) {
				// WebView - use HTML attributes
				if (elementAttributes.containsKey("id")) {
					variants.relative = "//*[@id='" + elementAttributes.get("id") + "']";
					xpathList.add(variants.relative);
				}
				if (elementAttributes.containsKey("class")) {
					variants.relative = "//*[@class='" + elementAttributes.get("class") + "']";
					xpathList.add(variants.relative);
				}
				if (elementAttributes.containsKey("name")) {
					variants.relative = "//*[@name='" + elementAttributes.get("name") + "']";
					xpathList.add(variants.relative);
				}
				if (elementAttributes.containsKey("aria-label")) {
					variants.relative = "//*[@aria-label='" + elementAttributes.get("aria-label") + "']";
					xpathList.add(variants.relative);
				}
				if (elementAttributes.containsKey("text")) {
					variants.relative = "//*[text()='" + elementAttributes.get("text") + "']";
					xpathList.add(variants.relative);
				}
			} else {

				if ((elementAttributes.entrySet().stream()
						.filter(a -> (a.getKey().equals("resource-id") & !a.getValue().equals("null"))).findFirst()
						.isPresent())) {
					variants.relative = "//" + elementAttributes.get("class") + "[@resource-id='"
							+ elementAttributes.get("resource-id") + "']";
					xpathList.add(variants.relative);
				}
				if ((elementAttributes.entrySet().stream()
						.filter(a -> (a.getKey().equals("content-desc") & !a.getValue().equals("null"))).findFirst()
						.isPresent())) {
					variants.relative = "//*[@content-desc='" + elementAttributes.get("content-desc") + "']";
					xpathList.add(variants.relative);
				}
				if ((elementAttributes.entrySet().stream()
						.filter(a -> (a.getKey().equals("text") & !a.getValue().equals("null"))).findFirst()
						.isPresent())) {
					variants.relative = "//*[(text()='" + elementAttributes.get("text") + "' or @text='"
							+ elementAttributes.get("text") + "')]";
					xpathList.add(variants.relative);
				}
			}
			// use resource-id, content-desc, text
		} else if (driver.getCapabilities().getPlatformName().toString().equalsIgnoreCase("ios")) {
			if ((elementAttributes.entrySet().stream()
					.filter(a -> (a.getKey().equals("name") && !a.getValue().equals("null"))).findFirst()
					.isPresent())) {
				variants.relative = "//*[@name='" + elementAttributes.get("name") + "']";
				xpathList.add(variants.relative);
			}

			if ((elementAttributes.entrySet().stream()
					.filter(a -> (a.getKey().equals("label") && !a.getValue().equals("null"))).findFirst()
					.isPresent())) {
				variants.relative = "//*[@label='" + elementAttributes.get("label") + "']";
				xpathList.add(variants.relative);
			}

			if ((elementAttributes.entrySet().stream()
					.filter(a -> (a.getKey().equals("value") && !a.getValue().equals("null"))).findFirst()
					.isPresent())) {
				variants.relative = "//*[@value='" + elementAttributes.get("value") + "']";
				xpathList.add(variants.relative);
			}

		}
		if (xpathList.isEmpty()) {
			if (elementAttributes.containsKey("class")) {
				generateXPaths(element, driver, xpathList);
			}
		}
		/*
		 * variants.relative = "";//generateRelativeXPath(targetNode); variants.anchor =
		 * "";//generateAnchoringXPath(doc, targetNode);
		 * 
		 * // Find the node with the same attributes as the element Node targetNode =
		 * findNodeByAttributes(doc.getDocumentElement(), element); if (targetNode ==
		 * null) { throw new RuntimeException("Element not found in page source"); }
		 * 
		 * variants.absolute = generateAbsoluteXPath(targetNode); variants.relative =
		 * generateRelativeXPath(targetNode); variants.anchor =
		 * generateAnchoringXPath(doc, targetNode);
		 */
		String platformName = driver.getCapabilities().getCapability("platformName").toString();

		List<String> listPath = getListOfXpath(xpathList, platformName, true, driver, deviceContext);
		// xpathList.addAll(listPath);
		return xpathList;
	}

	private Node findNodeByAttributes(Node node, WebElement element) {
		if (node.getNodeType() != Node.ELEMENT_NODE)
			return null;

		NamedNodeMap attributes = node.getAttributes();
		Map<String, String> elementAttributes = getMobileElementAttributes(element, null);

		boolean match = true;
		for (Map.Entry<String, String> entry : elementAttributes.entrySet()) {
			Node attr = attributes.getNamedItem(entry.getKey());
			if (attr == null || !attr.getNodeValue().equals(entry.getValue())) {
				match = false;
				break;
			}
		}

		if (match)
			return node;

		NodeList children = node.getChildNodes();
		for (int i = 0; i < children.getLength(); i++) {
			Node found = findNodeByAttributes(children.item(i), element);
			if (found != null)
				return found;
		}

		return null;
	}

	private Map<String, String> getMobileElementAttributes(WebElement element, AppiumDriver driver) {
		Map<String, String> attributes = new HashMap<>();
		// List<String> attrList = Arrays.asList("class", "resource-id", "text",
		// "content-desc", "package", "bounds");
		List<String> attrList;

		if (driver.getCapabilities().getPlatformName().toString().equalsIgnoreCase("android")) {

			AndroidDriver androidDriver = (AndroidDriver) driver;

			String currentContext = androidDriver.getContext();

			if (currentContext.contains("WEBVIEW")) {
				// WebView context – use DOM attributes
				attrList = Arrays.asList("id", "name", "class", "aria-label", "value", "type");
			} else {
				attrList = Arrays.asList("class", "resource-id", "text", "content-desc", "package", "bounds");
			}
		} else {
			attrList = Arrays.asList("type", "name", "label", "value", "enabled", "visible", "bounds");
		}
		for (String attr : attrList) {
			try {
				String value = element.getAttribute(attr);
				if (value != null && !value.isEmpty()) {
					attributes.put(attr, value);
				}
			} catch (Exception ignored) {
			}
		}
		return attributes;
	}

	private String generateAbsoluteXPath(Node node) {
		StringBuilder path = new StringBuilder();
		while (node != null && node.getNodeType() == Node.ELEMENT_NODE) {
			String name = node.getNodeName();
			int index = getSiblingIndex(node);
			path.insert(0, "/" + name + "[" + index + "]");
			node = node.getParentNode();
		}
		return path.toString();
	}

	private String generateRelativeXPath(Node node) {
		String resourceId = getAttr(node, "resource-id");
		if (resourceId != null && !resourceId.isEmpty()) {
			return "//*[@resource-id='" + resourceId + "']";
		}
		String contentDesc = getAttr(node, "content-desc");
		if (contentDesc != null && !contentDesc.isEmpty()) {
			return "//*[@content-desc='" + contentDesc + "']";
		}
		String text = getAttr(node, "text");
		if (text != null && !text.isEmpty()) {
			return "//*[(text()='" + text + "' or @text='" + text + "')]";
		}
		return generateAbsoluteXPath(node); // fallback
	}

	private String generateAnchoringXPath(Document doc, Node node) throws XPathExpressionException {
		XPath xpath = XPathFactory.newInstance().newXPath();
		String anchorText = getAnchorText(node);
		if (anchorText != null) {
			String anchorXpath = "//*[contains(@text, '" + anchorText + "') or contains(text(), '" + anchorText + "')]";
			Node anchorNode = (Node) xpath.evaluate(anchorXpath, doc, XPathConstants.NODE);
			if (anchorNode != null && anchorNode != node) {
				int index = getSiblingIndex(node);
				return generateAbsoluteXPath(anchorNode) + "/following-sibling::" + node.getNodeName() + "[" + index
						+ "]";
			}
		}
		return generateRelativeXPath(node); // fallback
	}

	private String getAttr(Node node, String attr) {
		Node attrNode = node.getAttributes().getNamedItem(attr);
		return attrNode != null ? attrNode.getNodeValue() : null;
	}

	private String getAnchorText(Node node) {
		String text = getAttr(node, "text");
		if (text != null && !text.isBlank() && text.length() > 3)
			return text;
		return null;
	}

	private int getSiblingIndex(Node node) {
		int index = 1;
		Node previous = node.getPreviousSibling();
		while (previous != null) {
			if (previous.getNodeType() == Node.ELEMENT_NODE && previous.getNodeName().equals(node.getNodeName())) {
				index++;
			}
			previous = previous.getPreviousSibling();
		}
		return index;
	}

	// Example usage
	public void main(String[] args) throws Exception {
		WebElement element = null;// ...; // Your located element from Appium

		AppiumDriver driver = null;
		String pageSource = driver.getPageSource();

		XPathVariants result = null;// generateXPaths(pageSource, element,driver);
		System.out.println(result);
	}

	public List<String> newXpathGeneration(WebElement element) {
		List<String> xpathList = new ArrayList<>();
		try {
			// Example: Get attributes from the element (Appium WebElement)
			String className = element.getAttribute("class");
			String resourceId = element.getAttribute("resource-id"); // Android
			String name = element.getAttribute("name"); // iOS
			String text = element.getAttribute("text");

			// Relative XPath (by unique attribute)
			String relativeXPath;
			if (resourceId != null && !resourceId.isEmpty()) {
				relativeXPath = String.format("//%s[@resource-id='%s']", className, resourceId);
			} else if (name != null && !name.isEmpty()) {
				relativeXPath = String.format("//%s[@name='%s']", className, name);
			} else if (text != null && !text.isEmpty()) {
				relativeXPath = String.format("//%s[@text='%s']", className, text);
			} else {
				// Fallback: use index (not robust)
				relativeXPath = String.format("//%s", className); // You may add [index] if needed
			}

			xpathList.add(relativeXPath);

		} catch (Exception e) {
			// TODO: handle exception
		}
		return xpathList;

	}

	public Map<String, Object> getElementDetails(WebElement usrElement, String platformName) {

		Map<String, Object> result = new HashMap<>();

		if (platformName.equalsIgnoreCase("android")) {
			log.info("Entering the Android platform for checking the suitable element");
			String tagName = usrElement.getAttribute("className");
			String resourceId = usrElement.getAttribute("resourceId");
			String contentDesc = usrElement.getAttribute("content-desc");
			String text = usrElement.getText().trim();

			if (text != null && !text.isEmpty()) {
				result.put("text", text);
			}
			if (resourceId != null && !resourceId.isBlank() && !resourceId.equals("null")) {
				result.put("resourceId", resourceId);
			}
			if (contentDesc != null && !contentDesc.isBlank() && !contentDesc.equals("null")) {
				result.put("contentDesc", contentDesc);
			}

			if (tagName != null && !tagName.isBlank()) {
				result.put("tagName", tagName);
			}
			if (!result.isEmpty()) {
				result.put("element", usrElement);
				return result;
			}

		} else {
			log.info("Entering the iOS platform for checking the suitable element");
			String tagName = usrElement.getAttribute("type");

			String name = usrElement.getAttribute("name");
			log.info("Getting the element: " + name);

			String label = null;

			try {
				label = usrElement.getAttribute("label");
				log.info("Label Attribute present: " + label);
			} catch (Exception e) {
				log.info("Label Attribute not present");
			}
			if (tagName != null && !tagName.isBlank()) {
				result.put("tagName", tagName);
			}
			if (name != null && !name.isBlank()) {
				result.put("name", name);
			}
			if (label != null && !label.isBlank()) {
				result.put("label", label);
			}

			if (!result.isEmpty()) {
				result.put("element", usrElement);
				return result;
			}
		}

		return null;

	}

	public Map<String, List<String>> generateAboveAnchorElementXpathList(String xpath, AppiumDriver driver,
			WebElement userElement, String platformName, Map<String, Object> usrEleDetails) {
		log.info("entering to get the above list of user element");
		List<WebElement> aboveAnchorEleList = new ArrayList<>();
		List<WebElement> aboveAnchorSuitableElementList = new ArrayList<>();
		List<String> generatePrecedingXpathList = new ArrayList<>();
		List<String> generateusrPrecedingXpathList = new ArrayList<>();
		Map<String, List<String>> mapxPathList = new LinkedHashMap<>();
		if (platformName.equalsIgnoreCase("android")) {
			aboveAnchorEleList = getListOfAboveAndroidElements(driver, xpath);

		} else if (platformName.equalsIgnoreCase("ios")) {
			log.info("entering into the ios platform for getting element");
			aboveAnchorEleList = getListOfAboveiOSElements(driver, xpath);

		}

		try {

			if (aboveAnchorEleList.size() != 0) {

				for (int i = aboveAnchorEleList.size() - 1; i >= 0; i--) {

					if (aboveAnchorSuitableElementList.size() == 1) {

						break;

					}

					WebElement checkEle = aboveAnchorEleList.get(i);
					Map<String, Object> suitableEleMap = checkSuitableAnchorEle(checkEle, platformName);
					if (suitableEleMap != null) {
						Set<String> aboveAnchElementXpath = generateXpath(suitableEleMap, driver, platformName);
						if (aboveAnchElementXpath != null) {
							String generateXpath = null;
							for (String xpath1 : aboveAnchElementXpath) {
								List<String> relativeXapthList = userEleRelativeXapthList(usrEleDetails, platformName);
								for (String xp : relativeXapthList) {
									String newXapth = xpath1 + "/following::" + xp;
									generateusrPrecedingXpathList.add(newXapth);
								}
								if (generateusrPrecedingXpathList != null && !generateusrPrecedingXpathList.isEmpty()) {
									break;
								}
								if (generateXpath == null) {
									generateXpath = generateXpathForUserElementFromAboveEle(xpath1, userElement, driver,
											platformName);
								} else {
									int indexOfFollowing = generateXpath.indexOf("/following::");
									String followingXpath = generateXpath.substring(indexOfFollowing);
									if (generateXpath.startsWith("(")) {
										generateXpath = "(" + xpath1 + followingXpath;
									} else {
										generateXpath = xpath1 + followingXpath;
									}
								}
								generatePrecedingXpathList.add(generateXpath);
							}
							generateXpath = null;
						}
						aboveAnchorSuitableElementList.add((WebElement) suitableEleMap.get("element"));
					}

				}

			}

		} catch (Exception e) {

		}
		if (generateusrPrecedingXpathList != null) {
			mapxPathList.put("list1", generateusrPrecedingXpathList);
		}
		if (generatePrecedingXpathList != null) {
			mapxPathList.put("list2", generatePrecedingXpathList);
		}
		return mapxPathList;
	}

	public Map<String, List<String>> generateBelowAnchorElementXpathList(String xpath, AppiumDriver driver,
			WebElement userElement, String platformName, Map<String, Object> usrEleDetails) {
		log.info("entering to get the below list of user element");
		List<WebElement> belowAnchElemList = new ArrayList<>();
		List<WebElement> belowAnchorSuitableElementList = new ArrayList<>();
		List<String> generateFollowingXpathListOfUsrEle = new ArrayList<>();
		List<String> generateusrFollowingXpathListOfUsrEle = new ArrayList<>();
		Map<String, List<String>> mapxPathList = new LinkedHashMap<>();
		if (platformName.equalsIgnoreCase("android")) {
			belowAnchElemList = getListOfBelowAndroidElements(driver, xpath);

		} else if (platformName.equalsIgnoreCase("ios")) {
			log.info("entering the ios plateform for taking user element below element list");

			belowAnchElemList = getListOfBelowiOSElements(driver, xpath);
			log.info("Total below element size :" + belowAnchElemList.size());

		}
		try {
			if (belowAnchElemList.size() != 0) {
				for (int i = 0; i < belowAnchElemList.size(); i++) {
					if (belowAnchorSuitableElementList.size() == 1) {
						break;
					}
					WebElement checkEle = belowAnchElemList.get(i);
					Map<String, Object> suitableEleMap = checkSuitableAnchorEle(checkEle, platformName);
					if (suitableEleMap != null) {
						Set<String> belowAnchElementXpath = generateXpath(suitableEleMap, driver, platformName);
						if (belowAnchElementXpath != null) {
							String generateXpath = null;
							for (String xpath1 : belowAnchElementXpath) {

								List<String> relativeXapthList = userEleRelativeXapthList(usrEleDetails, platformName);
								for (String xp : relativeXapthList) {
									String newXapth = xpath1 + "/preceding::" + xp;
									generateusrFollowingXpathListOfUsrEle.add(newXapth);
								}
								if (generateusrFollowingXpathListOfUsrEle != null
										&& !generateusrFollowingXpathListOfUsrEle.isEmpty()) {
									break;
								}
								if (generateXpath == null) {
									generateXpath = generateXpathForUserElementFromBelowEle(xpath1, userElement, driver,
											platformName);
								} else {
									int indexOfFollowing = generateXpath.indexOf("/preceding::");
									String followingXpath = generateXpath.substring(indexOfFollowing);
									if (generateXpath.startsWith("(")) {
										generateXpath = "(" + xpath1 + followingXpath;
									} else {
										generateXpath = xpath1 + followingXpath;
									}
								}
								generateFollowingXpathListOfUsrEle.add(generateXpath);
							}
							generateXpath = null;
						}
						belowAnchorSuitableElementList.add((WebElement) suitableEleMap.get("element"));
					}
				}

			}

		} catch (Exception e) {

		}
		if (generateusrFollowingXpathListOfUsrEle != null) {
			mapxPathList.put("list3", generateusrFollowingXpathListOfUsrEle);
		}

		if (generateFollowingXpathListOfUsrEle != null) {
			mapxPathList.put("list4", generateFollowingXpathListOfUsrEle);
		}

		return mapxPathList;
	}

	public Set<String> generateXpath(Map<String, Object> anchElementMap, AppiumDriver driver, String platfromName) {

		log.info("entering into generateXpath method");
		Set<String> xpathList = new HashSet<>();
		String xpath = null;
		WebElement webElement = (WebElement) anchElementMap.get("element");
		log.info("Getting the user element :" + webElement);
		if (platfromName.equalsIgnoreCase("android")) {
			String text = (String) anchElementMap.get("text");
			text = (text != null) ? text.trim() : "";
			if (text.endsWith("*")) {
				text = text.replace("*", "");
			}
			if (text.equals("\u00A0")) {
				text = text.replace("\u00A0", "");
			}
			String tagName = webElement.getAttribute("className");
			String resourceId = (String) anchElementMap.get("resourceId");
			String contentDesc = (String) anchElementMap.get("contentDesc");
			if (text != null && !text.isBlank() && !text.equals("null")) {
				xpath = "//" + tagName + "[normalize-space(@text)='" + text + "']";
				xpathList.add(xpath);
				// return xpathList;
			}

			if (resourceId != null && !resourceId.isBlank() && !resourceId.equals("null")) {
				xpath = "//" + tagName + "[@resource-id='" + resourceId + "']";
				xpathList.add(xpath);
				// return xpathList;

			}

			if (contentDesc != null && !contentDesc.isBlank() && !contentDesc.equals("null")) {
				xpath = "//" + tagName + "[@content-desc='" + contentDesc + "']";
				xpathList.add(xpath);
				// return xpathList;
			}
		} else {
			log.info("entering into the ios platform for generating anchor element xpath");
			String iosTagname = webElement.getAttribute("type");
			log.info("Getting the element: " + iosTagname);
			String nameValue = (String) anchElementMap.get("name");
			log.info("Getting the element nameValue: " + nameValue);
			String labelVal = (String) anchElementMap.get("label");
			log.info("Getting the element labelVal: " + labelVal);

			if (iosTagname.equals("XCUIElementTypeButton") || iosTagname.equals("XCUIElementTypeText")
					|| iosTagname.equals("XCUIElementTypeImage") || iosTagname.equals("XCUIElementTypeOther")
					|| iosTagname.equals("XCUIElementTypeTextField") || iosTagname.equals("XCUIElementTypeCell")) {
				if (nameValue != null && !nameValue.isBlank() && !nameValue.equals("null")) {
					xpath = "//" + iosTagname + "[normalize-space(@name)='" + nameValue + "']";
					xpathList.add(xpath);
					// return xpathList;
				}
				if (labelVal != null && !labelVal.isBlank() && !labelVal.equals("null")) {
					xpath = "//" + iosTagname + "[@label='" + labelVal + "']";
					xpathList.add(xpath);
					// return xpathList;
				}
			}

		}

		log.info("Generated XPath: " + xpathList);
		return xpathList;
	}

	public String generateXpathForUserElementFromAboveEle(String xpath, WebElement element, AppiumDriver driver,
			String platformName) {

		log.info("enter into the xpath generating of user element");
		try {

			if (platformName.equalsIgnoreCase("android")) {
				String userElementTagName = element.getAttribute("className");
				List<WebElement> elements = driver.findElements(By.xpath(xpath + "/following::" + userElementTagName));

				int elementIndex = 0;
				for (int i = 0; i < elements.size(); i++) {
					WebElement currEle = elements.get(i);
					boolean isEleFound = elementsAreEqual(element, currEle, platformName);
					if (isEleFound) {
						elementIndex = i + 1;
						break;
					}

				}
				if (elementIndex == 0) {
					return null;
				}
				String usrEleXpath = "(" + xpath + "/following::" + userElementTagName + ")[" + elementIndex + "]";
				return usrEleXpath;

			} else {
				log.info("enter into the xpath generating below xpath of user element of ios app");
				String userElementTagName = element.getAttribute("type");
				// List<WebElement> elements = driver.findElements(By.xpath(xpath +
				// "/following::" + userElementTagName));
				WebElement currEle = null;
				String usrEleXpath = null;
				String name = null;
				try {
					name = element.getAttribute("name");
					usrEleXpath = xpath + "/following::" + userElementTagName + "[@name=\"" + name + "\"]";
					if (name == null) {
						name = element.getAttribute("label");
						usrEleXpath = xpath + "/following::" + userElementTagName + "[@label=\"" + name + "\"]";
					}
					log.info(" Attribute present: " + name);
				} catch (Exception e) {
					log.info(" Attribute not present");
				}

				if (usrEleXpath != null) {
					return usrEleXpath;
				} else {

					for (int i = 1; i <= 5; i++) {
						usrEleXpath = "(" + xpath + "/following::" + userElementTagName + ")[" + i + "]";
						try {
							currEle = driver.findElement(By.xpath(usrEleXpath));
						} catch (Exception e) {

						}
						if (currEle != null) {
							boolean isEleFound = elementsAreEqual(element, currEle, platformName);
							if (isEleFound) {
								break;
							}
						}
					}
					return usrEleXpath;
				}
			}
		} catch (Exception e) {
			log.info("Element are not getting properly");
		}

		return null;
	}

	public String generateXpathForUserElementFromBelowEle(String xpath, WebElement element, AppiumDriver driver,
			String platformName) {
		try {
			if (platformName.equalsIgnoreCase("android")) {
				String userElementTagName = element.getAttribute("className");
				List<WebElement> elements = driver.findElements(By.xpath(xpath + "//preceding::" + userElementTagName));
				int elementIndex = 0;
				for (int i = elements.size() - 1; i >= 0; i--) {
					WebElement currEle = elements.get(i);
					boolean isEleFound = elementsAreEqual(element, currEle, platformName);
					if (isEleFound) {
						elementIndex = i + 1;
						break;
					}

				}
				if (elementIndex == 0) {
					return null;
				}
				String usrEleXpath = "(" + xpath + "/preceding::" + userElementTagName + ")[" + elementIndex + "]";
				return usrEleXpath;

			} else {
				log.info("enter into the xpath generating above xpath of user element of ios app");
				String userElementTagName = element.getAttribute("type");
				String usrEleXpath = null;
				WebElement currEle = null;
				String name = null;
				try {
					name = element.getAttribute("name");
					usrEleXpath = xpath + "/preceding::" + userElementTagName + "[@name=\"" + name + "\"]";
					if (name == null) {
						name = element.getAttribute("label");
						usrEleXpath = xpath + "/preceding::" + userElementTagName + "[@label=\"" + name + "\"]";
					}
					log.info(" Attribute present: " + name);
				} catch (Exception e) {
					log.info(" Attribute not present");
				}

				if (usrEleXpath != null) {
					return usrEleXpath;
				} else {
					int i = 1;
					while (true) {
						usrEleXpath = "(" + xpath + "/preceding::" + userElementTagName + ")[" + i + "]";
						try {
							currEle = driver.findElement(By.xpath(usrEleXpath));
						} catch (NoSuchElementException e) {
							break;
						}
						if (currEle != null) {
							boolean isEleFound = elementsAreEqual(element, currEle, platformName);
							if (isEleFound) {
								break;
							}
						}
						i++;
					}
					return usrEleXpath;
				}

			}
		} catch (Exception e) {
			log.info("Elements are not getting properly");
		}

		return null;
	}

	private boolean elementsAreEqual(WebElement ele1, WebElement ele2, String platformName) {

		boolean equalBounds = false;
		boolean isTagNameEqual = false;
		boolean textCompare = false;

		log.info("Comparing elements...");

		if (platformName.equalsIgnoreCase("android")) {
			String bounds1 = ele1.getAttribute("bounds");
			String bounds2 = ele2.getAttribute("bounds");
			equalBounds = safeEquals(bounds1, bounds2);

			String className1 = ele1.getAttribute("className");
			String className2 = ele2.getAttribute("className");
			isTagNameEqual = safeEquals(className1, className2);

			String text1 = ele1.getText();
			String text2 = ele2.getText();
			textCompare = safeEquals(text1, text2);

			log.info("Android comparison: Bounds: {}, ClassName: {}, Text: {}", equalBounds, isTagNameEqual,
					textCompare);

			return (textCompare && isTagNameEqual && equalBounds);
		} else {
			log.info("Non-Android comparison...");

			int location1 = ele1.getLocation().getY();
			int location2 = ele2.getLocation().getY();
			int location1X = ele1.getLocation().getX();
			int location2X = ele2.getLocation().getX();
			boolean isSameLocation = location1X == location2X && location1 == location2;

			Dimension size1 = ele1.getSize();
			Dimension size2 = ele2.getSize();
			boolean isSameSize = size1.equals(size2);

			String type1 = ele1.getAttribute("type");
			String type2 = ele2.getAttribute("type");
			isTagNameEqual = safeEquals(type1, type2);

			String name1 = ele1.getAttribute("name");
			String name2 = ele2.getAttribute("name");
			textCompare = safeEquals(name1, name2);

			log.info("Non-Android comparison: Location: {}, Size: {}, Type: {}, Name: {}", isSameLocation, isSameSize,
					isTagNameEqual, textCompare);

			return (textCompare && isTagNameEqual && isSameLocation && isSameSize);
		}
	}

	private boolean safeEquals(String str1, String str2) {
		return (str1 == null ? str2 == null : str1.equals(str2));
	}

	public Map<String, Object> checkSuitableAnchorEle(WebElement element, String platformName) {
		Map<String, Object> result = new HashMap<>();

		if (platformName.equalsIgnoreCase("android")) {
			log.info("Entering the Android platform for checking the suitable element");

			String resourceId = element.getAttribute("resourceId");
			String contentDesc = element.getAttribute("content-desc");
			String text = element.getText().trim();

			if (text != null && !text.isEmpty()) {
				result.put("text", text);
			}
			if (resourceId != null && !resourceId.isBlank() && !resourceId.equals("null")) {
				result.put("resourceId", resourceId);
			}
			if (contentDesc != null && !contentDesc.isBlank() && !contentDesc.equals("null")) {
				result.put("contentDesc", contentDesc);
			}

			if (!result.isEmpty()) {
				result.put("element", element);
				return result;
			}

		} else {
			log.info("Entering the iOS platform for checking the suitable element");

			String name = element.getAttribute("name");
			log.info("Getting the element: " + name);

			String label = null;

			try {
				label = element.getAttribute("label");
				log.info("Label Attribute present: " + label);
			} catch (Exception e) {
				log.info("Label Attribute not present");
			}

			if (name != null && !name.isBlank()) {
				result.put("name", name);
			}
			if (label != null && !label.isBlank()) {
				result.put("label", label);
			}

			if (!result.isEmpty()) {
				result.put("element", element);
				return result;
			}
		}

		return null;

	}

	/**
	 * list of ios above anchor element
	 * 
	 * @param driver
	 * @param xpath
	 * @return
	 */
	public List<WebElement> getListOfBelowiOSElements(AppiumDriver driver, String xpath) {

		log.info("entering the ios plateform for checking user element below element list ");

		String xpathQuery = xpath + "/following::XCUIElementTypeTextField | " + xpath
				+ "/following::XCUIElementTypeButton | " + xpath + "/following::XCUIElementTypeText | " + xpath
				+ "/following::XCUIElementTypeImage | " + xpath + "/following::XCUIElementTypeOther | " + xpath
				+ "/following::XCUIElementTypeCell";

		List<WebElement> belowElements = driver.findElements(By.xpath(xpathQuery));

		return belowElements;
	}

	/**
	 * list of ios above element anchor element
	 * 
	 * @param driver
	 * @param xpath
	 * @return
	 */
	public List<WebElement> getListOfAboveiOSElements(AppiumDriver driver, String xpath) {

		List<WebElement> aboveElements = null;
		aboveElements = driver.findElements(By
				.xpath(xpath + "/preceding::XCUIElementTypeTextField |" + xpath + "/preceding::XCUIElementTypeButton |"
						+ xpath + "/preceding::XCUIElementTypeText |" + xpath + "/preceding::XCUIElementTypeImage |"
						+ xpath + "/preceding::XCUIElementTypeOther |" + xpath + "/preceding::XCUIElementTypeCell"));

		return aboveElements;
	}

	/**
	 * list of android below anchor element
	 * 
	 * @param driver
	 * @param xpath
	 * @return
	 */
	public List<WebElement> getListOfBelowAndroidElements(AppiumDriver driver, String xpath) {

		List<WebElement> belowElements = null;
		belowElements = driver.findElements(By.xpath(xpath + "/following::android.widget.TextView | " + xpath

				+ "/following::android.view.View | " + xpath + "/following::android.widget.EditText | " + xpath

				+ "/following::android.widget.Button |" + xpath + "/following::android.widget.CheckBox | " + xpath

				+ "/following::android.widget.RadioButton"));

		return belowElements;
	}

	/**
	 * list of android above anchor element
	 * 
	 * @param driver
	 * @param xpath
	 * @return
	 */

	public List<WebElement> getListOfAboveAndroidElements(AppiumDriver driver, String xpath) {

		List<WebElement> aboveElements = null;
		aboveElements = driver.findElements(By.xpath(xpath + "/preceding::android.widget.TextView | " + xpath
				+ "/preceding::android.view.View | " + xpath + "/preceding::android.widget.EditText | " + xpath
				+ "/preceding::android.widget.Button | " + xpath + "/preceding::android.widget.RadioButton | " + xpath
				+ "/preceding::android.widget.CheckBox "));

		return aboveElements;
	}

	public List<String> userEleRelativeXapthList(Map<String, Object> usrEleDetails, String platformName) {
		List<String> xpathList = new ArrayList<>();
		String xpath = null;

		if (platformName.equalsIgnoreCase("android")) {
			String elementText = (String) usrEleDetails.get("text");
			String resourceId = (String) usrEleDetails.get("resourceId");
			String contentDesc = (String) usrEleDetails.get("contentDesc");
			String elementTagName = (String) usrEleDetails.get("tagName");
			if (elementText != null && !elementText.isBlank() && !elementText.equals("null")) {
				xpath = elementTagName + "[normalize-space(@text)='" + elementText + "']";
				xpathList.add(xpath);

			}

			if (resourceId != null && !resourceId.isBlank() && !resourceId.equals("null")) {
				xpath = elementTagName + "[@resource-id='" + resourceId + "']";
				xpathList.add(xpath);

			}

			if (contentDesc != null && !contentDesc.isBlank() && !contentDesc.equals("null")) {
				xpath = elementTagName + "[@content-desc='" + contentDesc + "']";
				xpathList.add(xpath);

			}
		} else {
			String tagName = (String) usrEleDetails.get("tagName");
			String elementText = (String) usrEleDetails.get("name");
			elementText = (elementText != null) ? elementText.trim() : "";
			String label = (String) usrEleDetails.get("label");
			if (elementText != null && !elementText.isBlank() && !elementText.equals("null")) {
				xpath = tagName + "[@name='" + elementText + "']";
				xpathList.add(xpath);

			}
			if (label != null && !label.isBlank() && !label.equals("null")) {
				xpath = tagName + "[@label='" + label + "']";
				xpathList.add(xpath);
			}

		}

		return xpathList;
	}

	public Map<String, String> generateXPaths(WebElement element, AppiumDriver driver, List<String> list) {
		Map<String, String> xpaths = new LinkedHashMap<>();

		String className = element.getAttribute("className");
		String resourceId = element.getAttribute("resource-id");
		String contentDesc = element.getAttribute("content-desc");
		String text = element.getText();

		// XPath using resource-id
		if (!resourceId.isEmpty() && !resourceId.equals("null"))
			xpaths.put("By Resource-id", "//*[@resource-id='" + resourceId + "']");

		// XPath using content-desc
		if (!contentDesc.isEmpty() && !contentDesc.equals("null"))
			xpaths.put("By Content-desc", "//*[@content-desc='" + contentDesc + "']");

		// XPath using text
		if (!text.isEmpty() && !text.equals("null"))
			xpaths.put("By Text", "//*[@text='" + text + "']");

		// XPath using className and resource-id
		if (!resourceId.isEmpty() && !resourceId.equals("null"))
			xpaths.put("By Class + Resource-id", "//" + className + "[@resource-id='" + resourceId + "']");

		// XPath using className and text
		if (!text.isEmpty() && !text.equals("null"))
			xpaths.put("By Class + Text", "//" + className + "[@text='" + text + "']");

		// Index-based XPath
		// List<WebElement> classElements = driver.findElementsByClassName(className);
		List<WebElement> classElements = driver.findElements(By.className(className));

		int index = 1;
		for (int i = 0; i < classElements.size(); i++) {
			if (classElements.get(i).equals(element)) {
				index = i + 1;
				break;
			}
		}
		xpaths.put("By Index", "(" + "//" + className + ")[" + index + "]");
		list.add("(" + "//" + className + ")[" + index + "]");
		// Absolute XPath using XML page source
		String absXPath = generateAbsoluteXPath(driver.getPageSource(), element);
		if (absXPath != null) {
			xpaths.put("Absolute XPath", absXPath);
			list.add(absXPath);
		}

		return xpaths;
	}

	private String generateAbsoluteXPath(String xml, WebElement targetElement) {
		try {
			DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
			factory.setNamespaceAware(false);
			DocumentBuilder builder = factory.newDocumentBuilder();
			Document doc = builder.parse(new InputSource(new StringReader(xml)));

			String targetText = targetElement.getText();
			String targetId = targetElement.getAttribute("resource-id");
			String targetClass = targetElement.getAttribute("className");

			List<String> path = new ArrayList<>();
			if (findXPathRecursive(doc.getDocumentElement(), targetClass, targetId, targetText, path)) {
				Collections.reverse(path);
				return String.join("/", path);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	private boolean findXPathRecursive(Node node, String className, String resourceId, String text, List<String> path) {
		if (node.getNodeType() != Node.ELEMENT_NODE)
			return false;

		Element elem = (Element) node;
		String nodeClass = elem.getAttribute("class");
		String nodeId = elem.getAttribute("resource-id");
		String nodeText = elem.getAttribute("text");

		boolean match = className.equals(nodeClass) && (resourceId.isEmpty() || resourceId.equals(nodeId))
				&& (text.isEmpty() || text.equals(nodeText));

		if (match) {
			path.add(buildXPathNode(elem));
			return true;
		}

		NodeList children = node.getChildNodes();
		for (int i = 0; i < children.getLength(); i++) {
			Node child = children.item(i);
			if (findXPathRecursive(child, className, resourceId, text, path)) {
				path.add(buildXPathNode(elem));
				return true;
			}
		}
		return false;
	}

	private String buildXPathNode(Element elem) {
		Node parent = elem.getParentNode();
		if (parent == null)
			return elem.getNodeName();

		NodeList siblings = parent.getChildNodes();
		int index = 1;
		for (int i = 0; i < siblings.getLength(); i++) {
			Node sib = siblings.item(i);
			if (sib == elem)
				break;
			if (sib.getNodeType() == Node.ELEMENT_NODE && sib.getNodeName().equals(elem.getNodeName())) {
				index++;
			}
		}
		return elem.getNodeName() + "[" + index + "]";
	}

}
