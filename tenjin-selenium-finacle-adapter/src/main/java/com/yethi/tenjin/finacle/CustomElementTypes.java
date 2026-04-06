package com.yethi.tenjin.finacle;


import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import com.yethi.tenjin.agent.learner.Classification;
import com.yethi.tenjin.agent.learner.ElementType;
import com.yethi.tenjin.finacle.accessors.CustomCheckBoxAccessors;
import com.yethi.tenjin.finacle.accessors.MRBAccessor;


public class CustomElementTypes {
	
	
	public static ElementType getTableElement() {
		ElementType type = new ElementType();
		type.setType("TABLE");
		type.setMRBElement(true);
		Classification classification = new Classification();
		classification.setTag("table");

		Map<String, String[]> attributes = new HashMap<>();

		String[] atr = { ".//td[starts-with(@class,'searcheader')]/parent::tr/parent::tbody/parent::table" };
		attributes.put("xpath", atr);
		attributes.put("id", new String[] { "HPR_table" });
		classification.setAttributes(attributes);

		/*
		 * classification.setAttributes(Collections.singletonMap("xpath", new String[]
		 * {".//td[starts-with(@class,'searcheader')]/parent::tr/parent::tbody/parent::table"
		 * }));
		 */
		type.setClassifiers(Collections.singletonList(classification));
		type.setAccessor(new MRBAccessor());
		return type;
	}

	

	public static ElementType getCustomCheckbox() {
		ElementType type = new ElementType();
		type.setType("Customcheckbox");
		Classification classification = new Classification();
		classification.setTag("input");
		classification.setAttributes(Collections.singletonMap("type", new String[] { "radio" }));
		type.setClassifiers(Collections.singletonList(classification));
		type.setAccessor(new CustomCheckBoxAccessors());
		return type;
	}

}
