package com.yethi.tenjin.appium.sdk.adapter.learner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import com.yethi.tenjin.appium.sdk.adapter.accessor.DefaultElementAccessor;
import com.yethi.tenjin.appium.sdk.adapter.accessor.SelectElementAccessor;
import com.yethi.tenjin.appium.sdk.adapter.model.Classification;
import com.yethi.tenjin.appium.sdk.adapter.model.ElementType;

/**
 * This class provides the different type of native elements for automation.
 * 
 * 
 * @author yethi
 *
 */
public class ElementTypes {

	private ElementTypes() {

	}

	public static List<ElementType> getNativeTypes() {

		List<ElementType> allElementTypes = new ArrayList<>();

		if (System.getProperty("os.name").contains("Win")) {

			allElementTypes.add(textbox());

			allElementTypes.add(button());

			allElementTypes.add(checkbox());

			allElementTypes.add(radioButton());

			allElementTypes.add(list());

			allElementTypes.add(datePicker());

		} else {

			allElementTypes.add(iosTextbox());

			allElementTypes.add(iosButton());

		}

		return allElementTypes;
	}

	/**
	 * 
	 * @return
	 */
	private static ElementType textbox() {

		Classification byTag = new Classification("android.widget.EditText", new HashMap<>(1));

		ElementType textbox = new ElementType();

		textbox.setType("Textbox");

		textbox.setClassifiers(Arrays.asList(byTag));

		textbox.setAccessor(new DefaultElementAccessor());

		return textbox;

	}

	/**
	 * 
	 * @return
	 */
	private static ElementType button() {

		Classification byTag = new Classification("android.widget.Button", new HashMap<>(1));

		Classification byTag1 = new Classification("android.widget.ImageButton", new HashMap<>(1));

		ElementType button = new ElementType();

		button.setClassifiers(Arrays.asList(byTag, byTag1));

		button.setType("Button");

		button.setAccessor(new DefaultElementAccessor());

		return button;
	}

	/**
	 * 
	 * @return
	 */
	private static ElementType list() {

		Classification byTag = new Classification("android.widget.Spinner", new HashMap<>(1));

		ElementType list = new ElementType();

		list.setClassifiers(Arrays.asList(byTag));

		list.setType("List");

		list.setAccessor(new SelectElementAccessor());

		return list;

	}

	/**
	 * 
	 * @return
	 */
	private static ElementType checkbox() {

		Classification byTag = new Classification("android.widget.CheckBox", new HashMap<>(1));

		ElementType checkbox = new ElementType();

		checkbox.setType("Checkbox");

		checkbox.setClassifiers(Arrays.asList(byTag));

		checkbox.setAccessor(new DefaultElementAccessor());

		return checkbox;
	}

	/**
	 * 
	 * @return
	 */
	private static ElementType radioButton() {

		Classification byTag = new Classification("android.widget.RadioGroup", new HashMap<>(1));

		ElementType radio = new ElementType();

		radio.setType("Radio");

		radio.setClassifiers(Arrays.asList(byTag));

		radio.setAccessor(new DefaultElementAccessor());

		return radio;

	}

	/**
	 * 
	 * @return
	 */
	private static ElementType datePicker() {

		Classification byTag = new Classification("android.widget.DatePicker", new HashMap<>(1));

		ElementType datePicker = new ElementType();

		datePicker.setType("DatePicker");

		datePicker.setClassifiers(Arrays.asList(byTag));

		datePicker.setAccessor(new DefaultElementAccessor());

		return datePicker;

	}

//	Added by Vishnu for IOS starts
	/**
	 * 
	 * @return
	 */
	private static ElementType iosTextbox() {

		Classification byTag = new Classification("XCUIElementTypeTextField", new HashMap<>(1));

		ElementType textbox = new ElementType();

		textbox.setType("Textbox");

		textbox.setClassifiers(Arrays.asList(byTag));

		textbox.setAccessor(new DefaultElementAccessor());

		return textbox;
	}

	/**
	 * 
	 * @return
	 */
	private static ElementType iosButton() {

		Classification byTag = new Classification("XCUIElementTypeButton", new HashMap<>(1));

		ElementType button = new ElementType();
		
		button.setClassifiers(Arrays.asList(byTag));
		
		button.setType("Button");
		
		button.setAccessor(new DefaultElementAccessor());
		
		return button;
	}
//	Added by Vishnu for IOS ends

}
