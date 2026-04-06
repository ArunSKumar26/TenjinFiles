package com.yethi.tenjin.selenium.utils;

import java.util.Map;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.yethi.tenjin.FieldType;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;

@Data
@Slf4j
public class webElementIdentifierConstants {
	
	public static String compositeXpath = ".//input[@type='text' or @type='Text' or @type='TEXT']|.//textarea|.//input[@placeholder]|.//input[@type='tel'] |"
			+ ".//input[@type='password' or @type='Password' or @type='PASSWORD' or @type='passWord' or @type='PassWord']|"
			+ ".//button|.//input[@type='button' or @type='submit' or @type='Button' or @type='Submit' or @type='BUTTON' or @type='SUBMIT']|"
			+ ".//select|.//input[@type='radio' or @type='Radio' or @type='RADIO']|"
			+ ".//input[@type='Checkbox' or @type='CHECKBOX' or @type='checkbox' or @type='checkBox']|"
			+ ".//a[@href='#']|.//a[contains(href, '')]|.//td/a/span|" + ".//input[@type='email'] |"
			+ "//*[@role='combobox']|//input";
	
	/**
	 * get the absolute xpath of an element
	 * 
	 * @param element
	 * @return
	 */
	
	public static String getAbsoluteXPath(WebElement element,WebDriver driver) {

		return (String) ((JavascriptExecutor) driver).executeScript(" function getAbsXpath(element) {\r\n"
				+ "  const Locators = {\r\n" + "    xpath: (element) => {\r\n" + "      console.log(element);\r\n"
				+ "      if (typeof element === \"string\")\r\n"
				+ "        return document.evaluate(element, document, null, 0, null);\r\n"
				+ "      if (!element || element.nodeType !== 1) return \"\";\r\n" + "\r\n"
				+ "      return `${Locators.xpath(element.parentNode)}/${Locators.xpathOne(\r\n" + "        element\r\n"
				+ "      )}`;\r\n" + "    },\r\n" + "    xpathOne: (element) => {\r\n" + "      let sames = [];\r\n"
				+ "      let samesIndex = 0;\r\n" + "\r\n"
				+ "      if (!element || element.nodeType !== 1) return \"\";\r\n" + "\r\n"
				+ "      if (!!element.parentNode) {\r\n"
				+ "        const children = element.parentNode.children || [];\r\n" + "\r\n"
				+ "        for (let i = 0; i < children.length; i++) {\r\n"
				+ "          if (element.tagName === children[i].tagName) {\r\n"
				+ "            sames.push(children[i]);\r\n" + "\r\n" + "            if (element === children[i]) {\r\n"
				+ "              samesIndex = sames.length - 1;\r\n" + "            }\r\n" + "          }\r\n"
				+ "        }\r\n" + "      } else {\r\n" + "        sames = [element];\r\n" + "      }\r\n" + "\r\n"
				+ "      return `${normalizeTagName(element).toLowerCase()}${\r\n"
				+ "        sames.length > 1 ? `[${samesIndex + 1}]` : \"\"\r\n" + "      }`;\r\n" + "    },\r\n"
				+ "  };\r\n" + "\r\n" + "  /**\r\n"
				+ "   * Formats svg tag to another format and all his children to format:\r\n"
				+ "   * tag  ==  *[name()='tag']\r\n" + "   * otherwise selenium can't find element\r\n"
				+ "   * @param element\r\n" + "   * @returns {string}\r\n" + "   */\r\n"
				+ "  function svgToName(element) {\r\n" + "    if (hasParentOrSelfWithTag(element, \"svg\")) {\r\n"
				+ "      return `*[name()='${element.tagName}']`;\r\n" + "    }\r\n" + "\r\n"
				+ "    return element.tagName || \"\";\r\n" + "  }\r\n" + "\r\n" + "  /**\r\n"
				+ "   * Formats invalid tag to another format:\r\n" + "   * tag  ==  *[name()='tag']\r\n"
				+ "   * otherwise selenium can't find element\r\n" + "   * @param element\r\n"
				+ "   * @returns {string}\r\n" + "   */\r\n" + "  function normalizeTagName(element) {\r\n"
				+ "    if (!/^[a-z]([a-z0-9-]*[a-z0-9])?$/i.test(element.tagName)) {\r\n"
				+ "      return `*[name()='${element.tagName}']`;\r\n" + "    }\r\n" + "\r\n"
				+ "    return svgToName(element);\r\n" + "  }\r\n" + "\r\n" + "  /**\r\n"
				+ "   * Checks if element is equal to tagName or has parent equal to tagName\r\n"
				+ "   * @param element\r\n" + "   * @param tagName\r\n" + "   * @returns {boolean}\r\n" + "   */\r\n"
				+ "  function hasParentOrSelfWithTag(element, tagName) {\r\n" + "    let has = false;\r\n" + "\r\n"
				+ "    if (element && tagName) {\r\n" + "      let parent = element;\r\n" + "\r\n"
				+ "      while (parent && parent.tagName && !has) {\r\n"
				+ "        has = parent.tagName.toLowerCase() === tagName.toLowerCase();\r\n" + "\r\n"
				+ "        parent = parent.parentNode;\r\n" + "      }\r\n" + "    }\r\n" + "\r\n"
				+ "    return has;\r\n" + "  }\r\n" + "\r\n" + "  return Locators.xpath(element);\r\n"
				+ "} return getAbsXpath(arguments[0]);", element);
	}

	// get the min abs xpath of an element
	public static String getMinAbsoluteXPath(String absxpath,WebDriver driver) {

		return (String) ((JavascriptExecutor) driver).executeScript("function decodeAMPEntities(a){ \r\n"

				+ " const b = document.createElement(\"textarea\"); b.innerHTML = a; return b.value; \r\n" + "}\r\n"
				+ "\r\n" + "function getElementCount(xpath) {\r\n"
				+ "	return document.evaluate(decodeAMPEntities( xpath ), document, null, XPathResult.UNORDERED_NODE_SNAPSHOT_TYPE,null ).snapshotLength;\r\n"
				+ "}\r\n" + "\r\n" + "function hasOneElement(xpath) {\r\n" + "\r\n" + "	let hasOne;			\r\n"
				+ "	try {\r\n" + "		const one = getElementCount( xpath );\r\n" + "					\r\n"
				+ "			hasOne = one === 1;\r\n" + "	} catch ( e ) {\r\n" + "		hasOne = false;\r\n"
				+ "	}\r\n" + "				\r\n" + "	return hasOne;\r\n" + "}\r\n" + "\r\n"
				+ "function getMinXPathHelper( xpath, addition = '' ) {\r\n" + "\r\n"
				+ "			let newXPath = '';\r\n" + "			const xpathArr = xpath.split( '/' ).reverse();\r\n"
				+ "			\r\n" + "			if ( xpathArr.length > 0 ) {\r\n" + "				try {\r\n"
				+ "					let itemArray = undefined;\r\n" + "					let item = undefined;\r\n"
				+ "					let tempItem = undefined;\r\n" + "					\r\n"
				+ "					for ( let i = 0; i < xpathArr.length; i++ ) {\r\n"
				+ "						item = xpathArr[ i ];\r\n" + "						\r\n"
				+ "						if ( item === '' ) {\r\n"
				+ "							if ( newXPath.indexOf( '//' ) !== 0 ) {\r\n"
				+ "								newXPath = '/' + newXPath;\r\n" + "							}\r\n"
				+ "						} else {\r\n" + "						\r\n"
				+ "						itemArray = item.split( '[' );\r\n" + "							\r\n"
				+ "						for ( let j = 0; j < itemArray.length; j++ ) {\r\n"
				+ "							if ( j === 0 ) {\r\n"
				+ "								tempItem = '/' + itemArray[ j ];\r\n"
				+ "							} else {\r\n"
				+ "								tempItem += '[' + itemArray[ j ];\r\n"
				+ "							}\r\n" + "								\r\n"
				+ "							if (hasOneElement( '/' + tempItem + newXPath + addition ) ) {\r\n"
				+ "								return '/' + tempItem + newXPath;\r\n"
				+ "							}\r\n" + "						}\r\n" + "							\r\n"
				+ "						newXPath = tempItem + newXPath;\r\n" + "					}\r\n"
				+ "				}\r\n" + "			} catch ( e ) {\r\n" + "				return xpath;\r\n"
				+ "			}\r\n" + "		}\r\n" + "			\r\n" + "		return newXPath;\r\n" + "};\r\n"
				+ "\r\n" + "function getMinXPath( xpath, addition ){\r\n" + "\r\n"
				+ "	xpath = getMinXPathHelper( xpath, addition );\r\n" + "				\r\n"
				+ "	const xpathArr = xpath.split( '/' );\r\n" + "				\r\n"
				+ "	if ( xpathArr.length > 0 ) {\r\n" + "		try {\r\n" + "				let index = 0;\r\n"
				+ "				let lastIndex = xpathArr.length - 1;\r\n"
				+ "				let lastItem = xpathArr[ lastIndex ];\r\n"
				+ "				let lastItemArray = lastItem.split( '[' );\r\n"
				+ "				let lastItemBuild = '';\r\n" + "				let partialXPath = '';\r\n"
				+ "				let beginXPath = '';\r\n" + "				let item = '';\r\n"
				+ "				let splitter = '';\r\n" + "				let oneSlash = false;\r\n"
				+ "				let length;\r\n" + "				let itemArray = undefined;\r\n"
				+ "						\r\n"
				+ "				if ( xpathArr.length > 2 && xpathArr[ 0 ] === '' && xpathArr[ 0 ] !== xpathArr[ 1 ] ) {\r\n"
				+ "						xpathArr[ 0 ] = '/';\r\n" + "						oneSlash = true;\r\n"
				+ "				}\r\n" + "						\r\n"
				+ "				while ( index !== lastIndex ) {\r\n"
				+ "						item = xpathArr[ index ];\r\n" + "							\r\n"
				+ "						if ( oneSlash ) {\r\n" + "							oneSlash = false;\r\n"
				+ "						} else {\r\n"
				+ "							splitter = item === '' ? '' : '/';\r\n" + "						}\r\n"
				+ "							\r\n" + "						itemArray = item.split( '[' );\r\n"
				+ "							\r\n" + "						index++;\r\n"
				+ "							\r\n"
				+ "							for ( let i = 0; i < itemArray.length; i++ ) {\r\n"
				+ "								if ( i === 0 ) {\r\n"
				+ "									beginXPath += itemArray[ i ];\r\n"
				+ "								} else {\r\n"
				+ "									beginXPath += '[' + itemArray[ i ];\r\n"
				+ "								}\r\n" + "								\r\n"
				+ "								lastItemBuild = '';\r\n" + "								\r\n"
				+ "								for ( let j = 0; j < lastItemArray.length; j++ ) {\r\n"
				+ "									if ( j === 0 ) {\r\n"
				+ "										lastItemBuild = lastItemArray[ j ];\r\n"
				+ "									} else {\r\n"
				+ "										lastItemBuild += '[' + lastItemArray[ j ];\r\n"
				+ "									}\r\n" + "									\r\n"
				+ "									partialXPath = beginXPath + ( index !== lastIndex ? '/' : '' ) + splitter + lastItemBuild + addition;\r\n"
				+ "									\r\n"
				+ "									if ( partialXPath !== '/*' ) {\r\n"
				+ "										if (hasOneElement( partialXPath ) ) {\r\n"
				+ "											return partialXPath;\r\n"
				+ "										}\r\n" + "									}\r\n"
				+ "								}\r\n" + "							}\r\n"
				+ "							\r\n" + "							if ( index !== lastIndex ) {\r\n"
				+ "								beginXPath += '/';\r\n" + "							}\r\n"
				+ "						}\r\n" + "						\r\n"
				+ "						length = getElementCount( xpath + addition );\r\n"
				+ "						\r\n" + "						if ( length === 0 ) {\r\n"
				+ "							// if full xpath with addition not found, return xpath;\r\n"
				+ "							return xpath;\r\n" + "						}\r\n"
				+ "					} catch ( e ) {\r\n"
				+ "						return xpath + decodeAMPEntities( addition );\r\n" + "					}\r\n"
				+ "				}\r\n" + "				\r\n" + "	return xpath + decodeAMPEntities( addition );\r\n"
				+ "} return getMinXPath(arguments[0],'');", absxpath);
	}

	
	/**
	 * 
	 * @param attributesMap
	 * @return
	 */

	public static FieldType getTypeOfElement(Map<String, String> attributesMap) {

		FieldType elementDesc = null;

		String type = "";

		try {
			if (attributesMap.get("type") != null) {

				type = attributesMap.get("type").toString();

			} else if (attributesMap.get("tag") != null) {

				type = attributesMap.get("tag").toString();

			}

			if (type != null && (type.equalsIgnoreCase("text") || type.equalsIgnoreCase("email"))) {

				elementDesc = FieldType.TEXTBOX;

			} else if (type != null && type.equalsIgnoreCase("password")) {

				elementDesc = FieldType.PASSWORD;

			} else if (type != null && type.equalsIgnoreCase("checkbox")) {

				elementDesc = FieldType.CHECKBOX;

			} else if (type != null && type.toLowerCase().contains("radio")) {

				elementDesc = FieldType.RADIO;

			} else if (type != null && type.equalsIgnoreCase("button")) {

				elementDesc = FieldType.BUTTON;

			} else if (type != null && type.equalsIgnoreCase("submit")) {

				elementDesc = FieldType.BUTTON;

			} else if (type != null && type.equalsIgnoreCase("file")) {

				elementDesc = FieldType.FILE;

			} else if (type != null && (type.equalsIgnoreCase("select")||type.equalsIgnoreCase("select-one"))) {

				elementDesc = FieldType.LIST;

			} else if (type != null && type.equalsIgnoreCase("a")) {

				elementDesc = FieldType.LINK;

			} else if (type != null && type.equalsIgnoreCase("table")) {

				elementDesc = FieldType.TABLE;

			} else if (type != null && type.equalsIgnoreCase("button")) {

				elementDesc = FieldType.BUTTON;

			} else if (type != null && type.equalsIgnoreCase("textarea")) {

				elementDesc = FieldType.TEXTAREA;

			} else if (type != null && type.equalsIgnoreCase("me")) {

				elementDesc = FieldType.TABLE;

			} else if (type != null && type.equalsIgnoreCase("span")) {

				// Type of button for T24 application
				elementDesc = FieldType.BUTTON;

			} else if (type != null && type.equalsIgnoreCase("input")) {

				// Type of button for T24 application
				elementDesc = FieldType.BUTTON;

			} else if (type != null && type.equalsIgnoreCase("tel")) {

				elementDesc = FieldType.TEXTBOX;

			} else {

				log.error("Element type not found");
			}

			if (elementDesc != null) {

				attributesMap.put("elem_type", elementDesc.toString());

			}

		} catch (Exception e) {

		}

		return elementDesc;
	}

}
