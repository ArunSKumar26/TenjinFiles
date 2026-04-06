package com.yethi.tenjin.agent.learner.selenium;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.yethi.tenjin.agent.learner.Classification;
import com.yethi.tenjin.agent.learner.ElementType;

public class ElementTypesTest {
	public static List<ElementType> getNativeTypes() {
		List<ElementType> allElementTypes = new ArrayList<>();
		allElementTypes.add(textbox());
		allElementTypes.add(button());
		allElementTypes.add(checkbox());
		allElementTypes.add(radioButton());
		allElementTypes.add(textArea());
		allElementTypes.add(list());
		return allElementTypes;
	}

	public static List<ElementType> customTypes() {
		List<ElementType> customElementTypes = new ArrayList<>();
		customElementTypes.add(materialSelect());
		return customElementTypes;
	}

	private static ElementType materialSelect() {
		Classification byTag = new Classification("div", new HashMap<>());

		ElementType button = new ElementType();
		button.setClassifiers(Arrays.asList(byTag));
		button.setType("List");

		return button;
	}

	private static ElementType textbox() {
		ElementType textbox = new ElementType();
		textbox.setType("Textbox");

		Map<String, String[]> classifierAttributes = new HashMap<>();
		classifierAttributes.put("type", new String[] { "text", "date", "datetime-local", "email", "month", "number",
				"password", "range", "search", "tel", "time", "url", "week", "color", "file" });

		textbox.setClassifiers(Collections.singletonList(new Classification("input", classifierAttributes)));

		return textbox;
	}

	private static ElementType button() {
		Classification byTag = new Classification("button", new HashMap<>());

		Map<String, String[]> classifierAttributes = new HashMap<>();
		classifierAttributes.put("type", new String[] { "button", "reset", "submit", "image" });
		Classification byAttributes = new Classification("input", classifierAttributes);

		ElementType button = new ElementType();
		button.setClassifiers(Arrays.asList(byTag, byAttributes));
		button.setType("Button");

		return button;
	}

	private static ElementType list() {
		Classification byTag = new Classification("select", new HashMap<>());

		ElementType button = new ElementType();
		button.setClassifiers(Arrays.asList(byTag));
		button.setType("List");

		return button;
	}

	private static ElementType textArea() {
		Classification byTag = new Classification("textarea", new HashMap<>());

		ElementType button = new ElementType();
		button.setClassifiers(Arrays.asList(byTag));
		button.setType("Textarea");

		return button;
	}

	private static ElementType checkbox() {
		Classification classification = new Classification();
		classification.setTag("input");
		classification.setAttributes(Collections.singletonMap("type", new String[] { "checkbox" }));

		ElementType checkbox = new ElementType();
		checkbox.setType("Checkbox");
		checkbox.setClassifiers(Collections.singletonList(classification));

		return checkbox;
	}

	private static ElementType radioButton() {
		Classification classification = new Classification();
		classification.setTag("input");
		classification.setAttributes(Collections.singletonMap("type", new String[] { "radio" }));

		ElementType checkbox = new ElementType();
		checkbox.setType("Radio");
		checkbox.setClassifiers(Collections.singletonList(classification));

		return checkbox;
	}
}
