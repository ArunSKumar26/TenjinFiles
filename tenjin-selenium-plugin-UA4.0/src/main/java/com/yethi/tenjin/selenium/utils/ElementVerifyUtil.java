package com.yethi.tenjin.selenium.utils;

import java.time.Duration;

import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.yethi.tenjin.Condition;
import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.executor.ExecutorActionOutput;
import com.yethi.tenjin.selenium.executor.impl.FindElementByLocatorsImpl;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ElementVerifyUtil {

	/**
	 * 
	 * @param webElement
	 * @param elementAction
	 * @param driver
	 * @param actionOutput
	 * @return
	 */
	public static boolean verifyElement(ExecutorAction elementAction, WebDriver driver,
			ExecutorActionOutput actionOutput) {

		/**
		 * Check for the element to be displayed and visible then only we can say its
		 * Clickable
		 */

		log.info("In the Smart verify element handling and The Condition is : {}", elementAction.getData());

		int timeInterval = elementAction.getActionTimeout() == 0 ? 2 : elementAction.getActionTimeout();

		long timeIntervaltill = (System.currentTimeMillis() / 1000) + timeInterval;

		boolean waitStatus = true;

		WebElement element = null;

		WebElement ele = null;

		String actualValue = null;

		String expectedValue = null;

		switch (Condition.valueOf(elementAction.getData().toString())) {

		case IS_ELEMENT_CLICKABLE, isElementClickable:

			while (waitStatus) {

				new FrameSwitchingUtility().switchDriverToTheIframe(elementAction.getElement(), driver);

				try {
					element = FindElementByLocatorsImpl.getInstance().findElement(driver, elementAction.getElement())
							.get();
				} catch (Exception e) {
					log.debug("Failed to locate element.");
				}

				if ((System.currentTimeMillis() / 1000) > timeIntervaltill) {

					waitStatus = false;

				}
				expectedValue = elementAction.getElement().getLabel() + " is Clickable?";

				if (element == null)
					continue;

				Boolean isEleDisabled = false;
				String eleDisabledAttr = element.getAttribute("aria-disabled");

				if (!StringUtils.isBlank(eleDisabledAttr)) {
					isEleDisabled = Boolean.parseBoolean(eleDisabledAttr);
				}

				if (element.isEnabled() && element.isDisplayed() && !isEleDisabled) {

					ele = element;

					waitStatus = false;

					actualValue = "Yes, " + expectedValue.replace("?", "");

				} else {

					actualValue = "No, " + elementAction.getElement().getLabel() + " Is Not Clickable. ";

				}

				actionOutput.setOutput(actualValue);

			}
			if (ele != null) {

				return true;

			} else {

				return false;

			}

		case isElementEnabled:

			while (waitStatus) {

				new FrameSwitchingUtility().switchDriverToTheIframe(elementAction.getElement(), driver);

				try {
					element = FindElementByLocatorsImpl.getInstance().findElement(driver, elementAction.getElement())
							.get();
				} catch (Exception e) {
					log.debug("Failed to locate element.");
				}

				if ((System.currentTimeMillis() / 1000) > timeIntervaltill) {

					waitStatus = false;

				}
				expectedValue = elementAction.getElement().getLabel() + " is Enabled?";

				if (element == null)
					continue;

				Boolean isEleDisabled = false;
				String eleDisabledAttr = element.getAttribute("aria-disabled");

				if (!StringUtils.isBlank(eleDisabledAttr)) {
					isEleDisabled = Boolean.parseBoolean(eleDisabledAttr);
				}

				if (element.isEnabled() && element.isDisplayed() && !isEleDisabled) {

					ele = element;

					waitStatus = false;

					actualValue = "Yes, " + expectedValue.replace("?", "");

				} else {

					actualValue = "No, " + elementAction.getElement().getLabel() + " Is Not Enabled. ";

				}

				actionOutput.setOutput(actualValue);

			}
			if (ele != null) {

				return true;

			} else {

				return false;

			}

		case IS_ELEMENT_NOT_CLICKABLE, isElementNotClickable:

			while (waitStatus) {

				new FrameSwitchingUtility().switchDriverToTheIframe(elementAction.getElement(), driver);

				try {
					element = FindElementByLocatorsImpl.getInstance().findElement(driver, elementAction.getElement())
							.get();
				} catch (Exception e) {
					log.debug("Failed to locate element.");
				}

				if ((System.currentTimeMillis() / 1000) > timeIntervaltill) {

					waitStatus = false;

				}
				expectedValue = elementAction.getElement().getLabel() + " is Clickable?";

				if (element == null)
					continue;

				Boolean isEleDisabled = false;
				String eleDisabledAttr = element.getAttribute("aria-disabled");

				if (!StringUtils.isBlank(eleDisabledAttr)) {
					isEleDisabled = Boolean.parseBoolean(eleDisabledAttr);
				}

				if (!element.isEnabled() || !element.isDisplayed() || isEleDisabled) {

					ele = element;
					waitStatus = false;
					actualValue = "Yes, " + expectedValue.replace("?", "");

				} else {

					actualValue = "No, " + elementAction.getElement().getLabel() + " Is Clickable. ";

				}

				actionOutput.setOutput(actualValue);

			}
			if (ele != null) {

				return true;

			} else {

				return false;

			}

		case isElementDisabled:

			while (waitStatus) {

				new FrameSwitchingUtility().switchDriverToTheIframe(elementAction.getElement(), driver);

				try {
					element = FindElementByLocatorsImpl.getInstance().findElement(driver, elementAction.getElement())
							.get();
				} catch (Exception e) {
					log.debug("Failed to locate element.");
				}

				if ((System.currentTimeMillis() / 1000) > timeIntervaltill) {

					waitStatus = false;

				}
				expectedValue = elementAction.getElement().getLabel() + " is Disabled?";

				if (element == null)
					continue;

				Boolean isEleDisabled = false;
				String eleDisabledAttr = element.getAttribute("aria-disabled");

				if (!StringUtils.isBlank(eleDisabledAttr)) {
					isEleDisabled = Boolean.parseBoolean(eleDisabledAttr);
				}

				if (!element.isEnabled() || !element.isDisplayed() || isEleDisabled) {

					ele = element;
					waitStatus = false;
					actualValue = "Yes, " + expectedValue.replace("?", "");

				} else {

					actualValue = "No, " + elementAction.getElement().getLabel() + " Is not Disabled. ";

				}

				actionOutput.setOutput(actualValue);

			}
			if (ele != null) {

				return true;

			} else {

				return false;

			}

		case IS_ELEMENT_SELECTED, isElementSelected:

			while (waitStatus) {

				new FrameSwitchingUtility().switchDriverToTheIframe(elementAction.getElement(), driver);

				try {
					element = FindElementByLocatorsImpl.getInstance().findElement(driver, elementAction.getElement())
							.get();
				} catch (Exception e) {
					log.debug("Failed to locate element.");
				}

				if ((System.currentTimeMillis() / 1000) > timeIntervaltill) {

					waitStatus = false;
				}
				expectedValue = elementAction.getElement().getLabel() + " is Selected?";

				if (element == null)
					continue;

				if (element.isSelected()) {

					ele = element;

					waitStatus = false;

					actualValue = "Yes, " + expectedValue.replace("?", "");

				} else {

					actualValue = "No, " + elementAction.getElement().getLabel() + " Is Not Selected. ";

				}
				actionOutput.setOutput(actualValue);
			}
			if (ele != null) {

				return true;

			} else {

				return false;

			}

		case IS_ELEMENT_UNSELECTED, isElementNotSelected:

			while (waitStatus) {

				new FrameSwitchingUtility().switchDriverToTheIframe(elementAction.getElement(), driver);

				try {
					element = FindElementByLocatorsImpl.getInstance().findElement(driver, elementAction.getElement())
							.get();
				} catch (Exception e) {
					log.debug("Failed to locate element.");
				}

				if ((System.currentTimeMillis() / 1000) > timeIntervaltill) {

					waitStatus = false;
				}
				expectedValue = elementAction.getElement().getLabel() + " is Selected?";

				if (element == null)
					continue;

				if (!element.isSelected()) {

					ele = element;

					waitStatus = false;

					actualValue = "Yes, " + expectedValue.replace("?", "");

				} else {

					actualValue = "No, " + elementAction.getElement().getLabel() + " Is Selected. ";

				}
				actionOutput.setOutput(actualValue);
			}
			if (ele != null) {

				return true;

			} else {

				return false;

			}

		case IS_ELEMENT_VISIBLE, isElementVisible, isElementPresent:

			while (waitStatus) {

				new FrameSwitchingUtility().switchDriverToTheIframe(elementAction.getElement(), driver);

				try {
					element = FindElementByLocatorsImpl.getInstance().findElement(driver, elementAction.getElement())
							.get();
				} catch (Exception e) {
					log.debug("Failed to locate element.");
				}

				if ((System.currentTimeMillis() / 1000) > timeIntervaltill) {

					waitStatus = false;
				}
				expectedValue = elementAction.getElement().getLabel() + " is Visible?";

				if (element == null)

					continue;

				if (element.isDisplayed()) {

					ele = element;

					waitStatus = false;

					actualValue = "Yes, " + expectedValue.replace("?", "");

				} else {

					actualValue = "No, " + elementAction.getElement().getLabel() + " Is Not Visible. ";

				}
				actionOutput.setOutput(actualValue);
			}
			if (ele != null) {

				actualValue = "Yes, " + expectedValue.replace("?", "");
				actionOutput.setOutput(actualValue);
				return true;

			} else {

				actualValue = "No, " + elementAction.getElement().getLabel() + " Is Not Visible. ";
				actionOutput.setOutput(actualValue);
				return false;
			}
		case IS_ELEMENT_INVISIBLE, isElementInvisible, isElementNotPresent:

			while (waitStatus) {

				new FrameSwitchingUtility().switchDriverToTheIframe(elementAction.getElement(), driver);

				try {
					element = FindElementByLocatorsImpl.getInstance().findElement(driver, elementAction.getElement())
							.get();
				} catch (Exception e) {
					log.debug("Failed to locate element.");
				}

				if ((System.currentTimeMillis() / 1000) > timeIntervaltill) {

					waitStatus = false;
				}
				expectedValue = elementAction.getElement().getLabel() + " is Invisible?";

				if (element == null)
					continue;

				if (!element.isDisplayed()) {

					ele = element;

					waitStatus = false;

					actualValue = "Yes, " + expectedValue.replace("?", "");
					actionOutput.setOutput(actualValue);

				} else {

					actualValue = "No, " + elementAction.getElement().getLabel() + " Is Not Invisible. ";

					actionOutput.setOutput(actualValue);
				}

			}
			if (!(element != null && element.isDisplayed())) {

				actualValue = "Yes, " + expectedValue.replace("?", "");

				actionOutput.setOutput(actualValue);

				return true;

			} else {

				actualValue = "No, " + elementAction.getElement().getLabel() + " Is Not Invisible. ";

				actionOutput.setOutput(actualValue);

				return false;
			}

		default:

			break;
		}
		// TODO Auto-generated method stub
		return false;
	}

	/**
	 * Smart wait handling for the explicit wait conditions for the element
	 * identification
	 * 
	 * @param botAction
	 * @return
	 */
	public static boolean performSmartWait(ExecutorAction action, WebDriver driver) {

		log.info("In the Smart Wait handling and The Condition is : {}", action.getData());

		int timeInterval = action.getActionTimeout() == 0 ? 2 : action.getActionTimeout();

		long timeIntervaltill = (System.currentTimeMillis() / 1000) + timeInterval;

		boolean waitStatus = true;

		WebElement ele = null;

		WebElement element = null;

		/**
		 * locating element based on the given
		 */

		switch (Condition.valueOf(action.getData().toString())) {

		/**
		 * Check for the element to be displayed and visible then only we can say its
		 * Clickable
		 */

		case IS_ELEMENT_CLICKABLE, isElementClickable, isElementEnabled:

			while (waitStatus) {

				new FrameSwitchingUtility().switchDriverToTheIframe(action.getElement(), driver);

				try {
					element = FindElementByLocatorsImpl.getInstance().findElement(driver, action.getElement()).get();
				} catch (Exception e) {
					log.debug("Failed to locate element.");
				}

				if ((System.currentTimeMillis() / 1000) > timeIntervaltill) {

					waitStatus = false;
				}

				if (element == null)
					continue;

				Boolean isEleDisabled = false;
				String eleDisabledAttr = element.getAttribute("aria-disabled");

				if (!StringUtils.isBlank(eleDisabledAttr)) {
					isEleDisabled = Boolean.parseBoolean(eleDisabledAttr);
				}

				if (element.isEnabled() && element.isDisplayed() && !isEleDisabled) {

					ele = element;

					waitStatus = false;

				}

			}
			if (ele != null) {

				return true;

			} else {

				return false;
			}

		case isElementNotClickable, isElementDisabled:

			while (waitStatus) {

				new FrameSwitchingUtility().switchDriverToTheIframe(action.getElement(), driver);

				try {
					element = FindElementByLocatorsImpl.getInstance().findElement(driver, action.getElement()).get();
				} catch (Exception e) {
					log.debug("Failed to locate element.");
				}

				if ((System.currentTimeMillis() / 1000) > timeIntervaltill) {

					waitStatus = false;
				}

				if (element == null)
					continue;

				Boolean isEleDisabled = false;
				String eleDisabledAttr = element.getAttribute("aria-disabled");

				if (!StringUtils.isBlank(eleDisabledAttr)) {
					isEleDisabled = Boolean.parseBoolean(eleDisabledAttr);
				}

				if (!element.isEnabled() || !element.isDisplayed() || isEleDisabled) {

					ele = element;
					waitStatus = false;

				}

			}
			if (ele != null) {

				return true;

			} else {

				return false;
			}

		case IS_ELEMENT_SELECTED, isElementSelected:

			while (waitStatus) {

				new FrameSwitchingUtility().switchDriverToTheIframe(action.getElement(), driver);

				try {
					element = FindElementByLocatorsImpl.getInstance().findElement(driver, action.getElement()).get();
				} catch (Exception e) {
					log.debug("Failed to locate element.");
				}

				if ((System.currentTimeMillis() / 1000) > timeIntervaltill) {

					waitStatus = false;

				}

				if (element == null)
					continue;

				if (element.isSelected()) {

					ele = element;

					waitStatus = false;

				}

			}
			if (ele != null) {

				return true;

			} else {

				return false;
			}

		case isElementNotSelected:

			while (waitStatus) {

				new FrameSwitchingUtility().switchDriverToTheIframe(action.getElement(), driver);

				try {
					element = FindElementByLocatorsImpl.getInstance().findElement(driver, action.getElement()).get();
				} catch (Exception e) {
					log.debug("Failed to locate element.");
				}

				if ((System.currentTimeMillis() / 1000) > timeIntervaltill) {

					waitStatus = false;

				}

				if (element == null)
					continue;

				if (!element.isSelected()) {

					ele = element;

					waitStatus = false;

				}

			}
			if (ele != null) {

				return true;

			} else {

				return false;
			}

		case IS_ELEMENT_VISIBLE, isElementVisible, isElementPresent:

			while (waitStatus) {

				new FrameSwitchingUtility().switchDriverToTheIframe(action.getElement(), driver);

				try {
					element = FindElementByLocatorsImpl.getInstance().findElement(driver, action.getElement()).get();
				} catch (Exception e) {
					log.debug("Failed to locate element.");
				}

				if ((System.currentTimeMillis() / 1000) > timeIntervaltill) {

					waitStatus = false;
				}

				if (element == null)
					continue;

				if (element.isDisplayed()) {

					ele = element;

					waitStatus = false;

				}

			}
			if (ele != null) {

				return true;

			} else {

				return false;

			}
		case IS_ELEMENT_INVISIBLE, isElementInvisible, isElementNotPresent:

			while (waitStatus) {

				new FrameSwitchingUtility().switchDriverToTheIframe(action.getElement(), driver);

				try {
					element = FindElementByLocatorsImpl.getInstance().findElement(driver, action.getElement()).get();
				} catch (Exception e) {
					log.debug("Failed to locate element.");
				}

				if ((System.currentTimeMillis() / 1000) > timeIntervaltill) {

					waitStatus = false;
				}

				if (element == null)
					continue;

				if (!element.isDisplayed()) {

					ele = element;

					waitStatus = false;

				}

			}
			if (!(element != null && element.isDisplayed())) {

				return true;

			} else {

				return false;
			}

		default:

			break;
		}

		return false;
	}
}
