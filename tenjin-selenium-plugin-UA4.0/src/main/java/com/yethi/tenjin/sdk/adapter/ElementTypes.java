package com.yethi.tenjin.sdk.adapter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.yethi.tenjin.agent.learner.Classification;
import com.yethi.tenjin.agent.learner.ElementType;
import com.yethi.tenjin.sdk.accessors.DefaultElementAccessor;
import com.yethi.tenjin.sdk.accessors.SelectElementAccessor;

public class ElementTypes {
	
	private ElementTypes() {}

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

	private static ElementType textbox() {
		ElementType textbox = new ElementType();
		textbox.setType("Textbox");

		Map<String, String[]> classifierAttributes = new HashMap<>();
		classifierAttributes.put("type", new String[] { "text", "date", "datetime-local", "email", "month", "number",
				"password", "range", "search", "tel", "time", "url", "week", "color", "file" });

		textbox.setClassifiers(Collections.singletonList(new Classification("input", classifierAttributes)));
		textbox.setAccessor(new DefaultElementAccessor());
		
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
		button.setAccessor(new DefaultElementAccessor());
		
		return button;
	}

	private static ElementType list() {
		Classification byTag = new Classification("select", new HashMap<>());

		ElementType list = new ElementType();
		list.setClassifiers(Arrays.asList(byTag));
		list.setType("List");
		list.setAccessor(new SelectElementAccessor());
		
		return list;
	}

	private static ElementType textArea() {
		Classification byTag = new Classification("textarea", new HashMap<>());

		ElementType textArea = new ElementType();
		textArea.setClassifiers(Arrays.asList(byTag));
		textArea.setType("Textarea");
		textArea.setAccessor(new DefaultElementAccessor());
		
		return textArea;
	}

	private static ElementType checkbox() {
		Classification classification = new Classification();
		classification.setTag("input");
		classification.setAttributes(Collections.singletonMap("type", new String[] { "checkbox" }));

		ElementType checkbox = new ElementType();
		checkbox.setType("Checkbox");
		checkbox.setClassifiers(Collections.singletonList(classification));
		checkbox.setAccessor(new DefaultElementAccessor());
		
		return checkbox;
	}

	private static ElementType radioButton() {
		Classification classification = new Classification();
		classification.setTag("input");
		classification.setAttributes(Collections.singletonMap("type", new String[] { "radio" }));

		ElementType radio = new ElementType();
		radio.setType("Radio");
		radio.setClassifiers(Collections.singletonList(classification));
		radio.setAccessor(new DefaultElementAccessor());
		
		return radio;
	}

}
