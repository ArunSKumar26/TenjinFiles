package com.yethi.tenjin.agent.learner;

import java.util.List;

import org.openqa.selenium.WebElement;

import com.yethi.tenjin.TestObject;

public interface GuiLearner {

	public List<TestObject> learn(String wrapper);

	public List<TestObject> learn(String wrapper, List<String> elementsXpath);

	public List<TestObject> learn(String parentFrame, String wrapper);

	public List<TestObject> learn(String parentFrame, String wrapper, List<String> elementsXpath);

	public TestObject captureElement(String element);

	public TestObject captureElement(String parentFrame, String element);

	public List<TestObject> learn(WebElement wrapper);

	public List<TestObject> learn(String parentFrame, WebElement wrapper);

}
