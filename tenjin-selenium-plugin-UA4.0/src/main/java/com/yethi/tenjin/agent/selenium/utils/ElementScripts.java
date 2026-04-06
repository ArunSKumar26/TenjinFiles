package com.yethi.tenjin.agent.selenium.utils;

/**
 * @author virupaksha.vt
 *
 */
public class ElementScripts {

	private ElementScripts() {
	}

	public static final String SCROLL_IN_TO_VIEW = "function scrollIntoView( element ) {\r\n"
			+ "    var innerHeight_Half = (window.innerHeight >> 1); // Int value\r\n"
			+ "                        // = (window.innerHeight / 2); // Float value\r\n" + "\r\n"
			+ "    var elementRect = element.getBoundingClientRect();\r\n" + "\r\n"
			+ "    window.scrollBy( (elementRect.left >> 1), elementRect.top - innerHeight_Half);\r\n"
			+ "} return scrollIntoView(arguments[0]);";

	public static final String IS_ELEMENT_HAS_VIEWABLEDIMENSIONS = "try{ if (" + " arguments[0].offsetWidth ||"
			+ " arguments[0].offsetHeight ||" + "arguments[0].getClientRects().length)" + "return true;" + " else "
			+ "return false;" + "}catch(e){" + "return false;" + "}";

	public static final String SCROLL_TO_ELEMENT = "try{ " + "arguments[0].scrollIntoView({"
			+ " behavior: 'auto', block: 'center', inline: 'center'" + "}); return false;" + "}catch(e){"
			+ "return true;" + "}";

}
