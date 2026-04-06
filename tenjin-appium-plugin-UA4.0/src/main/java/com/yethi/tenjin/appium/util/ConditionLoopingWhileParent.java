package com.yethi.tenjin.appium.util;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Stack;

import org.openqa.selenium.WebElement;

import com.yethi.tenjin.executor.ExecutorAction;

import lombok.Data;

/**
 * 
 * @author yethi
 *
 */
@Data
public class ConditionLoopingWhileParent {

	private static ConditionLoopingWhileParent instance = new ConditionLoopingWhileParent();

	private ConditionLoopingWhileParent() {

	}

	private int parentSequence;

	private Stack<ExecutorAction> action = new Stack<>();

	private LinkedHashMap<String, List<WebElement>> parent = new LinkedHashMap<String, List<WebElement>>();

	public static ConditionLoopingWhileParent getInstance() {
		return instance;
	}
}
