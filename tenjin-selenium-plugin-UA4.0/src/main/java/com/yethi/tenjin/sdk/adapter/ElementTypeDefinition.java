package com.yethi.tenjin.sdk.adapter;

import java.util.List;

import com.yethi.tenjin.agent.learner.ElementType;

public class ElementTypeDefinition {
	
	public List<ElementType> registerElementTypes() {
		return ElementTypes.getNativeTypes();
	}
}
