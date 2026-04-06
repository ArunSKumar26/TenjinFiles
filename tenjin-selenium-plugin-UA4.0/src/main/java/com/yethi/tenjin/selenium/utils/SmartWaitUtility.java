package com.yethi.tenjin.selenium.utils;

import java.util.Optional;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.selenium.executor.impl.FindElementByLocatorsImpl;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class SmartWaitUtility {

    private static final int DEFAULT_TIMEOUT = 2;

	public static boolean performSmartWait(ExecutorAction action, WebDriver driver) {
        log.info("In the Smart Wait handling. Condition: {}", action.getData());

        int timeout = action.getActionTimeout() == 0 ? DEFAULT_TIMEOUT : action.getActionTimeout();
        long timeoutEnd = (System.currentTimeMillis() / 1000) + timeout;

        WebElement targetElement = null;

        while (System.currentTimeMillis() / 1000 <= timeoutEnd) {
            new FrameSwitchingUtility().switchDriverToTheIframe(action.getElement(), driver);

            Optional<WebElement> elementOptional = 
                FindElementByLocatorsImpl.getInstance().findElement(driver, action.getElement());

            if (elementOptional.isEmpty()) {
                continue; // Retry if the element is not found
            }

            WebElement element = elementOptional.get();

            if (isConditionMet(action.getData().toString(), element)) {
                targetElement = element;
                break;
            }
        }

        return targetElement != null;
    }

    /**
     * Utility method to check the desired element condition
     */
    private static boolean isConditionMet(String condition, WebElement element) {
        return switch (condition.toUpperCase()) {
            case "IS_ELEMENT_CLICKABLE","IsElementClickable" -> element.isEnabled() && element.isDisplayed();
            case "IS_ELEMENT_SELECTED","IsElementSelected"  -> element.isSelected();
            case "IS_ELEMENT_VISIBLE","IsElementVisible"   -> element.isDisplayed();
            case "IS_ELEMENT_INVISIBLE","IsElementInvisible" -> !element.isDisplayed();
            default -> false;
        };
    }
}

