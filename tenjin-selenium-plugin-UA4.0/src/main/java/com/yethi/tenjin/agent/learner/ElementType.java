package com.yethi.tenjin.agent.learner;

import java.util.List;

import com.yethi.tenjin.sdk.accessors.DefaultElementAccessor;
import com.yethi.tenjin.sdk.accessors.SeleniumElementAccessor;

import lombok.Data;

/**
 * {@code ElementType} used to define the type of element. For example:
 * <blockquote>
 * 
 * <pre>
 * ElementType type = new ElementType();
 * type.setType("TABLE");
 * type.setMRBElement(true);
 * {@link Classification} classification = new Classification();
 * classification.setTag("table");
 * classification.setAttributes(Collections.singletonMap("class", new String[] { "TBLgrid" }));
 * type.setClassifiers(Collections.singletonList(classification));
 * type.setAccessor(new MRBAccessor());
 * </pre>
 * 
 * <p>
 * Note: {@code type.setMRBElement(true);} This will set for only in case of MRB
 * element type elements. And {@code MRBAccessor} is child class of {@link DefaultElementAccessor}
 * 
 * </p>
 * <p>
 * </blockquote>
 * <p>
 * 
 * @see {@link ElementAccessor}
 * 
 * @author Virupaksha.VT
 *
 */
@Data
public class ElementType {
	private String type;
	private boolean isMRBElement;
	private List<Classification> classifiers;
	private SeleniumElementAccessor accessor;
}
