package com.yethi.tenjin.learner;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import com.yethi.tenjin.agent.learner.Classification;
import com.yethi.tenjin.agent.learner.ElementType;
import com.yethi.tenjin.agent.selenium.utils.ElementUtils;
import com.yethi.tenjin.agent.selenium.utils.OtherBrowsersElementUtils;

class CompositeXpathsTest {
	
	private ElementUtils elementUtils = new OtherBrowsersElementUtils();
	
	@Test
	void testBuildXpathForClassifierWithTagAndNoAttributes() {
		Classification classifier = new Classification("button", null);
		String xpath = elementUtils.buildXpath(classifier);
		Assertions.assertEquals("//button", xpath);
	}
	
	@Test
	void testBuildXpathforClassifierWithTagAndOneAttribute() {
		Classification classifier = new Classification("input", Collections.singletonMap("type", new String[] {"text"}));
		String xpath = elementUtils.buildXpath(classifier);
		Assertions.assertEquals("//input[translate(@type,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz')='text']", xpath);
	}
	
	@Test
	void testBuildXpathforClassifierWithTagAndOneAttributeManyValues() {
		Classification classifier = new Classification("input", Collections.singletonMap("type", new String[] {"text", "email", "number"}));
		String xpath = elementUtils.buildXpath(classifier);
		Assertions.assertEquals("//input[translate(@type,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz')='text'] | //input[translate(@type,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz')='email'] | //input[translate(@type,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz')='number']", xpath);
	}
	
	@Test
	void testBuildXpathForElementTypeWithOneClassifier() {
		ElementType type = new ElementType();
		type.setType("List");
		type.setClassifiers(Collections.singletonList(new Classification("select", null)));
		
		String xpath = elementUtils.buildXpath(type);
		
		Assertions.assertEquals("//select", xpath);
	}
	
	@Test
	void testBuildXpathForElementTypeWithMoreThanOneClassifier() {
		ElementType type = new ElementType();
		type.setType("Button");
		
		List<Classification> classifiers = new ArrayList<>();
		classifiers.add(new Classification("button", null));
		classifiers.add(new Classification("input", Collections.singletonMap("type", new String[] {"button", "submit", "reset", "image"})));
		type.setClassifiers(classifiers);
		
		String xpath = elementUtils.buildXpath(type);
		
		Assertions.assertEquals("//button | //input[translate(@type,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz')='button'] | //input[translate(@type,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz')='submit'] | //input[translate(@type,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz')='reset'] | //input[translate(@type,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz')='image']", xpath);
	}
}
