package com.yethi.tenjin.sdk.providers;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.openqa.selenium.WebElement;

import com.yethi.tenjin.agent.learner.ElementType;

/**
 * {@code ClassificationProvider} will classify element type based on the
 * attributes types of the element and ElementType registered in generic level
 * or CustomElements from the adapter level.
 * 
 * @see
 *      <li>{@link ElementType}</li>
 * 
 */
public interface ClassificationProvider {

	/**
	 * This method implements the classification of the element type.
	 * 
	 * @param {@code Map<String, String>} WebElement attributes.
	 * @param {@code List<ElementType>} List of registered and generic elementTypes.
	 * @return {@code Optional<String>} type of element.
	 * 
	 **/
	/* Modified by Vishnu for TAS3-367 starts */
	public Optional<String> classify(WebElement element, Map<String, String> attributes, List<ElementType> elementTypes);
	/* Modified by Vishnu for TAS3-367 ends */
}
