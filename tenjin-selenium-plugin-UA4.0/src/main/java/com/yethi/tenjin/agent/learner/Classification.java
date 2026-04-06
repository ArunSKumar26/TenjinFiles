package com.yethi.tenjin.agent.learner;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * <p>
 * {@code Classification} is to set element tagName and attributes of the
 * element for learning. Here based on configuration of attributes will be
 * learned.
 * <p>
 * For example:
 * <p>
 * <blockquote>
 * <ul>
 * <li>
 * 
 * <pre>
 * Classification classification = new Classification();
 * classification.setTag("div");
 * classification.setAttributes(Collections.singletonMap("class", new String[] { "chosen-select" }));
 * type.setClassifiers(Collections.singletonList(classification));
 * </pre>
 * 
 * </li>
 * <li>
 * 
 * <pre>
 * Classification classification = new Classification();
 * classification.setTag("a");
 * Map<String, String[]> attributes = new HashMap<>();
 * String[] atr = { "btn*", "canvasLeftMenuLink", "*dtln-info" };
 * attributes.put("class", atr);
 * classification.setAttributes(attributes);
 * linkElementType.setClassifiers(Collections.singletonList(classification));
 * </pre>
 * 
 * </li>
 * </ul>
 * </blockquote>
 * <p>
 * 
 * <p>
 * Note: If in case element needs to be learn based on partial attribute value,
 * set value as String[] atr = {<bold>"btn*","*dtln-info*"</bold>};
 * 
 * 
 * </p>
 * 
 **/

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Classification {
	private String tag;
	private Map<String, String[]> attributes;
}
