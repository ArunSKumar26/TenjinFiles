package com.yethi.tenjin.selenium.utils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.modelmapper.ModelMapper;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import io.appium.java_client.AppiumDriver;
import lombok.extern.slf4j.Slf4j;

/**
 * 
 * @author yethi
 *
 */
@Slf4j
public class webElementAnchoringXpathGeneratorUtil {

	ModelMapper modelMapper = new ModelMapper();

	public static List<String> generateXpathForUserElement(WebElement element, WebDriver driver) {

		List<String> usrElementXpath = new ArrayList<String>();

		List<String> aboveAnchorElebasedXpathList = generateAboveAnchorElebasedXpathList(element, driver);

		usrElementXpath.addAll(aboveAnchorElebasedXpathList);

		List<String> belowAnchorElebasedXpathList = genrateBelowAnchorElebasedXpathList(element, driver);

		usrElementXpath.addAll(belowAnchorElebasedXpathList);

		log.info("List of anchoring xpath of usrElement :" + usrElementXpath);

		return usrElementXpath;

	}

	/**
	 * 
	 * @param element
	 * @param driver
	 * @return
	 */
	public static List<String> generateAboveAnchorElebasedXpathList(WebElement element, WebDriver driver) {

		List<WebElement> aboveAnchorElementList = new ArrayList<WebElement>();

		List<String> aboveAnchorElementBasedXpathList = new ArrayList<String>();

		if (element != null) {

			List<WebElement> aboveAnchorElement = element.findElements(By.xpath(
					"preceding::input | preceding::label | preceding::a | preceding::button | preceding::select"));

			try {

				if (aboveAnchorElement.size() != 0) {

					for (int i = aboveAnchorElement.size() - 1; i >= 0; i--) {

						if (aboveAnchorElementList.size() == 2) {

							break;

						}

						WebElement currentEle = aboveAnchorElement.get(i);

						Map<String, String> attributes = getAttributes(currentEle, driver);

						WebElement getAboveElement = checkSuitableAnchorElement(currentEle, attributes);

						if (getAboveElement != null) {

							Set<String> aboveAnchorXpathList = generateAnchorXpath(getAboveElement, attributes, driver);

							if (aboveAnchorXpathList != null) {

								String sampleXpath = null;

								for (String xpath : aboveAnchorXpathList) {

									log.info("Processing XPath: " + xpath);

									if (xpath != null && !xpath.isEmpty()) {

										if (sampleXpath == null) {

											sampleXpath = generateXpathForUserElementFromAboveEle(xpath, element,
													driver);

										} else {

											int indexOfFollowing = sampleXpath.indexOf("//following::");

											String afterFollowing = sampleXpath.substring(indexOfFollowing);

											sampleXpath = "(" + xpath + afterFollowing;

										}
									}

									if (sampleXpath != null) {

										aboveAnchorElementBasedXpathList.add(sampleXpath);
									}
								}

							}

							aboveAnchorElementList.add(getAboveElement);

						}
					}

				}

				log.info("AboveElementxpathsize :" + aboveAnchorElementBasedXpathList.size());

				log.info("AboveElementxpath : " + aboveAnchorElementBasedXpathList);

			} catch (Exception e) {

			}

		}
		return aboveAnchorElementBasedXpathList;
	}

	/**
	 * 
	 * @param element
	 * @param driver
	 * @return
	 */
	public static Map<String, String> getAttributes(WebElement element, WebDriver driver) {

		JavascriptExecutor js = (JavascriptExecutor) driver;

		Map<String, String> attributes = new HashMap<String, String>();

		String script = "var items = {}; " + "for (index = 0; index < arguments[0].attributes.length; index++) { "
				+ "items[arguments[0].attributes[index].name] = arguments[0].attributes[index].value }; "
				+ "return items;";

		attributes = (Map<String, String>) js.executeScript(script, element);

		return attributes;
	}

	public static List<String> genrateBelowAnchorElebasedXpathList(WebElement element, WebDriver driver) {
		List<WebElement> belowAnchorElementList = new ArrayList<WebElement>();
		List<String> belowAnchorElementBasedXpathList = new ArrayList<String>();
		if (element != null) {
			List<WebElement> belowAnchorElement = element.findElements(By.xpath(
					"following::input | following::label | following::a | following::button | following::select"));
			try {
				if (belowAnchorElement.size() != 0) {
					for (int i = 0; i < belowAnchorElement.size(); i++) {

						if (belowAnchorElementList.size() == 2) {
							break;
						}
						WebElement currentEle = belowAnchorElement.get(i);
						Map<String, String> attributes = getAttributes(currentEle, driver);
						WebElement getbelowElement = checkSuitableAnchorElement(currentEle, attributes);
						if (getbelowElement != null) {
							Set<String> belowAnchorXpathList = generateAnchorXpath(getbelowElement, attributes, driver);
							if (belowAnchorXpathList != null) {

								String sampleXpath = null;
								for (String xpath : belowAnchorXpathList) {
									log.info("Processing XPath: " + xpath);
									if (sampleXpath == null) {
										sampleXpath = generateXpathForUserElementFromBelowEle(xpath, element, driver);
									} else {
										int indexOfpreceding = sampleXpath.indexOf("//preceding::");
										String afterFollowing = sampleXpath.substring(indexOfpreceding);
										sampleXpath = "(" + xpath + afterFollowing;

									}

									if (sampleXpath != null) {

										belowAnchorElementBasedXpathList.add(sampleXpath);
									}
								}
							}

							belowAnchorElementList.add(getbelowElement);
						}

					}

					log.info("belowElementxpathsize :" + belowAnchorElementBasedXpathList.size());

					log.info("belowElementxpath : " + belowAnchorElementBasedXpathList);
				}
			} catch (Exception e) {

			}

		}
		return belowAnchorElementBasedXpathList;
	}

	/**
	 * 
	 * @param xpath
	 * @param element
	 * @param driver
	 * @return
	 */
	public static String generateXpathForUserElementFromBelowEle(String xpath, WebElement element, WebDriver driver) {

		String UserElementTagName = element.getTagName().toLowerCase();

		List<WebElement> listpreElements = driver.findElements(By.xpath(xpath + "//preceding::" + UserElementTagName));

		WebElement currEle = null;

		int elementIndex = 0;

		for (int i = listpreElements.size() - 1; i >= 0; i--) {

			currEle = listpreElements.get(i);

			boolean isEleFound = elementsAreEqual(element, currEle);

			if (isEleFound) {

				elementIndex = i + 1;

				break;

			}
		}

		String precedingxpath = "(" + xpath + "//preceding::" + UserElementTagName + ")[" + elementIndex + "]";

		return precedingxpath;

	}

	/**
	 * 
	 * @param xpath
	 * @param element
	 * @param driver
	 * @return
	 */
	public static String generateXpathForUserElementFromAboveEle(String xpath, WebElement element, WebDriver driver) {

		String UserElementTagName = element.getTagName().toLowerCase();

		List<WebElement> listElements = driver.findElements(By.xpath(xpath + "//following::" + UserElementTagName));

		int elementIndex = 0;

		WebElement currEle = null;

		for (int i = 0; i < listElements.size(); i++) {

			currEle = listElements.get(i);

			boolean isEleFound = elementsAreEqual(element, currEle);

			if (isEleFound) {

				elementIndex = i + 1;

				break;
			}
		}

		String followingxpath = "(" + xpath + "//following::" + UserElementTagName + ")[" + elementIndex + "]";

		return followingxpath;

	}

	/**
	 * 
	 * @param ele1
	 * @param ele2
	 * @return
	 */
	private static boolean elementsAreEqual(WebElement ele1, WebElement ele2) {

		Point ele1Loc = ele1.getLocation();

		Point ele2Loc = ele2.getLocation();

		boolean isLocationEqual = ele1Loc.equals(ele2Loc);

		String text1 = ele1.getText();

		String text2 = ele2.getText();

		boolean isTagNameEqual = ele1.getTagName().equals(ele2.getTagName());

		boolean isEqualEle = ele1.equals(ele2);

		boolean isTextEqual = (text1 != null && text2 != null) ? text1.equals(text2) : text1 == text2;

		return (isLocationEqual && isTextEqual && isTagNameEqual && isEqualEle);
	}

	/**
	 * 
	 * @param element
	 * @param attributes
	 * @param driver
	 * @return
	 */
	public static Set<String> generateAnchorXpath(WebElement element, Map<String, String> attributes,
			WebDriver driver) {

		String xpath = null;

		String tagName = element.getTagName().toLowerCase();

		Set<String> xpathList = new HashSet<String>();

		String getText = element.getText().trim();

		if (getText.endsWith("*")) {

			getText = getText.replaceAll("[\\n\\*]+$", "");

		}

		if (tagName.equals("label") || tagName.equals("a") || tagName.equals("button")) {

			if (getText != null && !getText.isBlank()) {

				xpath = "//" + tagName + "[contains(normalize-space(),'" + getText + "')]";

				List<WebElement> elem = driver.findElements(By.xpath(xpath));

				if (elem.size() == 1) {

					xpathList.add(xpath);

				}
			}

			for (Map.Entry<String, String> entry : attributes.entrySet()) {

				String key = entry.getKey();

				String value = entry.getValue();

				if (key.contains("id") && !value.isBlank()) {

					if (key.equals("aria-invalid")) {

						continue;
					}

					xpath = "//" + tagName + "[@" + key + "='" + value + "']";

					List<WebElement> elem = driver.findElements(By.xpath(xpath));

					if (elem.size() == 1) {

						xpathList.add(xpath);

					}

				}

				if (key.contains("name") && !value.isBlank()) {

					xpath = "//" + tagName + "[@" + key + "='" + value + "']";

					List<WebElement> elem = driver.findElements(By.xpath(xpath));

					if (elem.size() == 1) {

						xpathList.add(xpath);
					}

				}
				if (key.contains("value") && !value.isBlank()) {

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

				if (key.contains("id") && !value.isBlank()) {

					if (key.equals("aria-invalid")) {

						continue;

					}
					xpath = "//" + tagName + "[@" + key + "='" + value + "']";

					List<WebElement> elem = driver.findElements(By.xpath(xpath));

					if (elem.size() == 1) {

						xpathList.add(xpath);

					}
				}

				if (key.contains("name") && !value.isBlank()) {

					xpath = "//" + tagName + "[@" + key + "='" + value + "']";

					List<WebElement> elem = driver.findElements(By.xpath(xpath));

					if (elem.size() == 1) {

						xpathList.add(xpath);

					}
				}
				if (key.contains("value") && !value.isBlank()) {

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

	/**
	 * 
	 * @param element
	 * @param attributes
	 * @return
	 */
	public static WebElement checkSuitableAnchorElement(WebElement element, Map<String, String> attributes) {

		List<String> allowedTagName = Arrays.asList("input", "button", "label", "a", "select");

		String aboveElementTagName = element.getTagName().toLowerCase();

		if (allowedTagName.contains(aboveElementTagName)) {

			String text = element.getText();

			for (String attributeName : attributes.keySet()) {

				if (attributeName.contains("id") || attributeName.contains("name")) {

					return element;

				}
			}

			if (text != null && !text.isBlank()) {

				return element;

			}
		}

		return null;
	}

	/**
	 * mobile
	 * 
	 * @param xpath
	 * @param driver
	 * @return
	 */
	public List<String> generateAnchorXpathWebViewElement(String xpath, AppiumDriver driver, WebElement element) {

		List<String> usrElementXpath = new ArrayList<String>();

		List<String> aboveAnchorElebasedXpathList = findAboveAnchorElebasedXpathList(xpath, driver, element);

		usrElementXpath.addAll(aboveAnchorElebasedXpathList);

		List<String> belowAnchorElebasedXpathList = findBelowAnchorElebasedXpathList(xpath, driver, element);

		usrElementXpath.addAll(belowAnchorElebasedXpathList);

		log.info("List of anchoring xpath of usrElement :" + usrElementXpath);

		return usrElementXpath;
	}

	/**
	 * 
	 * @param element
	 * @param driver
	 * @return
	 */
	private Map<String, String> getWebViewEleAttributes(WebElement element, AppiumDriver driver) {

		JavascriptExecutor js = (JavascriptExecutor) driver;

		Map<String, String> attributes = new HashMap<String, String>();

		String script = "var items = {}; " + "for (index = 0; index < arguments[0].attributes.length; index++) { "
				+ "items[arguments[0].attributes[index].name] = arguments[0].attributes[index].value }; "
				+ "return items;";

		attributes = (Map<String, String>) js.executeScript(script, element);

		return attributes;
	}

	/**
	 * 
	 * @param element
	 * @param attributes
	 * @return
	 */
	public WebElement checkSuitableWebViewAnchorElement(WebElement element, Map<String, String> attributes) {

		List<String> allowedTagName = Arrays.asList("input", "button", "label", "a", "select");

		String aboveElementTagName = element.getTagName().toLowerCase();

		if (allowedTagName.contains(aboveElementTagName)) {

			String text = element.getText();

			for (String attributeName : attributes.keySet()) {

				if (attributeName.contains("id") || attributeName.contains("name")) {

					return element;

				}
			}

			if (text != null && !text.isBlank()) {

				return element;

			}
		}

		return null;
	}

	/**
	 * 
	 * @param element
	 * @param attributes
	 * @param driver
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

		if (tagName.equals("label") || tagName.equals("a") || tagName.equals("button")) {

			if (getText != null && !getText.isBlank()) {

				xpath = "//" + tagName + "[contains(normalize-space(),'" + getText + "')]";

				List<WebElement> elem = driver.findElements(By.xpath(xpath));

				if (elem.size() == 1) {

					xpathList.add(xpath);

				}
			}

			for (Map.Entry<String, String> entry : attributes.entrySet()) {

				String key = entry.getKey();

				String value = entry.getValue();

				if (key.contains("id") && !value.isBlank()) {

					if (key.equals("aria-invalid")) {

						continue;
					}

					xpath = "//" + tagName + "[@" + key + "='" + value + "']";

					List<WebElement> elem = driver.findElements(By.xpath(xpath));

					if (elem.size() == 1) {

						xpathList.add(xpath);

					}
				}
				if (key.contains("name") && !value.isBlank()) {

					xpath = "//" + tagName + "[@" + key + "='" + value + "']";

					xpathList.add(xpath);

				}

				if (key.contains("value") && !value.isBlank()) {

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

				if (key.contains("id") && !value.isBlank()) {

					if (key.equals("aria-invalid")) {

						continue;
					}

					xpath = "//" + tagName + "[@" + key + "='" + value + "']";

					List<WebElement> elem = driver.findElements(By.xpath(xpath));

					if (elem.size() == 1) {

						xpathList.add(xpath);

					}
				}

				if (key.contains("name") && !value.isBlank()) {

					xpath = "//" + tagName + "[@" + key + "='" + value + "']";

					List<WebElement> elem = driver.findElements(By.xpath(xpath));

					if (elem.size() == 1) {

						xpathList.add(xpath);
					}
				}

				if (key.contains("value") && !value.isBlank()) {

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

	/**
	 * 
	 * @param xpath
	 * @param driver
	 * @param element
	 * @return
	 */
	public List<String> findBelowAnchorElebasedXpathList(String xpath, AppiumDriver driver, WebElement element) {

		List<WebElement> belowAnchorElementList = new ArrayList<WebElement>();

		List<WebElement> belowAnchorSuitableElementList = new ArrayList<WebElement>();

		List<String> belowAnchorSuitableElementXpathList = new ArrayList<>();

		List<String> belowAnchorElementBasedXpathList = new ArrayList<>();

		belowAnchorElementList = driver
				.findElements(By.xpath(xpath + "/following::input | " + xpath + "/following::label | " + xpath
						+ "/following::button | " + xpath + "/following::select | " + xpath + "/following::a"));
		try {

			if (belowAnchorElementList.isEmpty() && belowAnchorElementList.size() > 0) {

				for (int i = belowAnchorElementList.size() - 1; i >= 0; i--) {

					if (belowAnchorSuitableElementList.size() == 2) {

						break;

					}

					WebElement currentEle = belowAnchorElementList.get(i);

					Map<String, String> attributes = getWebViewEleAttributes(currentEle, driver);

					WebElement belowElement = checkSuitableWebViewAnchorElement(currentEle, attributes);

					if (belowElement != null) {

						Set<String> belowAnchorXpathList = generateWebViewEleAnchorXpath(belowElement, attributes,
								driver);

						if (belowAnchorXpathList != null) {

							String sampleXpath = null;

							for (String xpath1 : belowAnchorXpathList) {

								log.info("Processing XPath: " + xpath1);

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

							}
							belowAnchorSuitableElementList.add(belowElement);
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

		for (int i = 0; i < belowAnchorSuitableElementXpathList.size(); i++) {

			String eachXpath = belowAnchorSuitableElementXpathList.get(i);

			String targetXpath = generateXpathusrEleBelow(eachXpath, element, driver);

			if (targetXpath != null) {

				belowAnchorElementBasedXpathList.add(targetXpath);

			}

		}

		return belowAnchorElementBasedXpathList;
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

	}

	/**
	 * 
	 * @param singleXpath
	 * @param element
	 * @param driver
	 * @return
	 */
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

	}

	private boolean mobWebElementsAreEqual(WebElement ele1, WebElement ele2) {

		Point ele1Loc = ele1.getLocation();

		Point ele2Loc = ele2.getLocation();

		boolean isLocationEqual = ele1Loc.equals(ele2Loc);

		String text1 = ele1.getText();

		String text2 = ele2.getText();

		boolean isTagNameEqual = ele1.getTagName().equals(ele2.getTagName());

		boolean isEqualEle = ele1.equals(ele2);

		boolean isTextEqual = (text1 != null && text2 != null) ? text1.equals(text2) : text1 == text2;

		return (isLocationEqual && isTextEqual && isTagNameEqual && isEqualEle);
	}

	/**
	 * 
	 * @param xpath
	 * @param driver
	 * @param element
	 * @return
	 */
	public List<String> findAboveAnchorElebasedXpathList(String xpath, AppiumDriver driver, WebElement element) {

		List<WebElement> aboveAnchorElementList = new ArrayList<WebElement>();

		List<WebElement> aboveAnchorSuitableElementList = new ArrayList<WebElement>();

		List<String> aboveAnchorSuitableElementXpathList = new ArrayList<>();

		List<String> aboveAnchorElementBasedXpathList = new ArrayList<String>();

		aboveAnchorElementList = driver
				.findElements(By.xpath(xpath + "/preceding::input | " + xpath + "/preceding::label | " + xpath
						+ "/preceding::button | " + xpath + "/preceding::select | " + xpath + "/preceding::a"));

		if (!aboveAnchorElementList.isEmpty() && aboveAnchorElementList.size() > 0) {
			try {

				for (int i = aboveAnchorElementList.size() - 1; i >= 0; i--) {

					if (aboveAnchorSuitableElementList.size() == 2) {

						break;

					}

					WebElement currentEle = aboveAnchorElementList.get(i);

					Map<String, String> attributes = getWebViewEleAttributes(currentEle, driver);

					WebElement aboveElement = checkSuitableWebViewAnchorElement(currentEle, attributes);

					if (aboveElement != null) {

						Set<String> aboveAnchorXpathList = generateWebViewEleAnchorXpath(aboveElement, attributes,
								driver);

						if (aboveAnchorXpathList != null) {

							String sampleXpath = null;

							for (String xpath1 : aboveAnchorXpathList) {

								log.info("Processing XPath: " + xpath1);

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

							}
							aboveAnchorSuitableElementList.add(aboveElement);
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
		return aboveAnchorElementBasedXpathList;
	}

	public WebElement getElement(String xpath, WebDriver dribver) {

		return dribver.findElement(By.xpath(xpath));
	}
}
