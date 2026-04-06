package com.yethi.tenjin.agent.learner;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import com.yethi.tenjin.FieldType;
import lombok.extern.slf4j.Slf4j;

/**
 * 
 * @author yethi
 *
 */

@Slf4j
public class WebElementPropertyLearner {

	/**
	 * To get the label of the Web Element
	 * 
	 * @param type
	 * @param element
	 * @param attributesMap
	 * @param driver
	 * @return
	 */

	public static String getLabelOfElement(FieldType type, WebElement element, Map<String, String> attributesMap,
			WebDriver driver) {

		String script = "const element = arguments[0];" + "let labelText = 'No label found';"
				+ "const elementType = element.tagName;" + "if(element.tagName === 'BUTTON' ||"
				+ "(element.tagName === 'INPUT' && element.type === 'submit') ||"
				+ "element.getAttribute('role') === 'button') {"
				+ "labelText = element.textContent.trim() || element.value || element.getAttribute('aria-label') || element.title || 'Unlabeled button';"
				+ "} else if (element.tagName === 'A') {"
				+ "labelText = element.textContent.trim() || element.getAttribute('aria-label') || element.title || element.getAttribute('href') || 'Unlabeled link';"
				+ "} else if (element.tagName === 'IMG') {"
				+ "labelText = element.alt || element.getAttribute('aria-label') || element.title || 'Unlabeled image';"
				+ "} else {" + "let prev = element.previousElementSibling;"
				+ "while (prev) { if (['LABEL','SPAN'].includes(prev.tagName)) { labelText = prev.textContent.trim(); if (labelText) break; } prev = prev.previousElementSibling; }"
				+ "if (labelText === 'No label found' && element.parentElement) {"
				+ "const parentPrev = element.parentElement.previousElementSibling;"
				+ "if (parentPrev && ['LABEL','SPAN'].includes(parentPrev.tagName)) { labelText = parentPrev.textContent.trim(); } }"
				+ "if (labelText === 'No label found' && element.id) {"
				+ "const explicitLabel = document.querySelector('label[for=\"' + element.id + '\"]');"
				+ "if (explicitLabel) labelText = explicitLabel.textContent.trim(); }"
				+ "if (labelText === 'No label found') {" + "const parentLabel = element.closest('label');"
				+ "if (parentLabel) labelText = parentLabel.textContent.trim(); }"
				+ "if (labelText === 'No label found' && element.hasAttribute('aria-labelledby')) {"
				+ "const ids = element.getAttribute('aria-labelledby').split(/\\s+/);"
				+ "const labels = ids.map(id => { const el = document.getElementById(id); return el ? el.textContent.trim() : ''; }).filter(Boolean);"
				+ "if (labels.length) labelText = labels.join(' '); }"
				+ "if (element.hasAttribute('aria-describedby')) {"
				+ "const ids = element.getAttribute('aria-describedby').split(/\\s+/);"
				+ "const descriptions = ids.map(id => { const el = document.getElementById(id); return el ? el.textContent.trim() : ''; }).filter(Boolean);"
				+ "if (descriptions.length) labelText += ' (' + descriptions.join(' ') + ')'; }"
				+ "if (labelText === 'No label found') {"
				+ "labelText = element.getAttribute('aria-label') || element.placeholder || element.title || element.textContent.trim() || ''; }"
				+ "}" + "return labelText;";

		JavascriptExecutor js1 = (JavascriptExecutor) driver;
		String label1 = (String) js1.executeScript(script, element);
		return label1;

		/**
		 * var s = []; try {
		 * s.push($0.offsetParent.parentElement.attributes.href.value); } catch (error)
		 * {
		 * 
		 * }
		 * 
		 * 
		 * 
		 * s.push($0.innerText); s.push($0.attributes.name); //s.push($0.innerHTML);
		 * s.push($0.value); s.push($0.className); try {
		 * s.push($0.offsetParent.parentElement.previousSibling.tagName); } catch
		 * (error) {
		 * 
		 * } try { s.push($0.offsetParent.innerText); } catch (error) {
		 * 
		 * } try { s.push($0.offsetParent.parentElement.previousSibling.innerText); }
		 * catch (error) {
		 * 
		 * }
		 * 
		 * s = s.filter(function (e) {
		 * 
		 * return e; });
		 * 
		 * console.log(s);
		 * 
		 * $0.parentElement.previousElementSibling.innerText
		 */
		/*
		 * ArrayList<String> LabelList = new ArrayList<>(); String label = ""; try {
		 * LabelList = (ArrayList<String>) ((JavascriptExecutor) driver).executeScript(
		 * "var s = [];\n" + "    try {\n" +
		 * "        s.push(arguments[0].offsetParent.parentElement.attributes.href.value);\n"
		 * +
		 * "        s.push(arguments[0].offsetParent.parentElement.previousSibling.innerText);\n"
		 * +
		 * "         s.push(arguments[0].offsetParent.parentElement.previousSibling.tagName);\n"
		 * + "    } catch (error) {\n" + "        \n" + "    }\n" + "try {\n" +
		 * "        s.push(arguments[0].offsetParent.parentElement.previousSibling.innerText);\n"
		 * +
		 * "         s.push(arguments[0].offsetParent.parentElement.previousSibling.tagName);\n"
		 * + "    } catch (error) {\n" + "        \n" + "    }\n" + " \n" + "\n" +
		 * " s.push(arguments[0].innerText);\n" +
		 * " s.push(arguments[0].attributes.name);\n" +
		 * " //s.push(arguments[0].innerHTML);\n" + " s.push(arguments[0].className);\n"
		 * + "\n" + "s = s.filter(function (e) {\n" + "    \n" + "    return e;\n" +
		 * "}); return s;", element);
		 * 
		 * label = LabelList.isEmpty() ? element.getAttribute("name") :
		 * LabelList.get(0).toString().length() > 30 ? element.getAttribute("name") :
		 * LabelList.get(0); } catch (Exception e) { return
		 * element.getAttribute("name"); }
		 * 
		 * return label;
		 */
	}

	String script = "document.addEventListener('click',function(event){const element=event.target;let labelText='No label found';const elementType=element.tagName;const root=element.getRootNode();if(root&&root.host){console.log('Element is inside Shadow DOM of:',root.host);}if(element.tagName==='BUTTON'||(element.tagName==='INPUT'&&element.type==='submit')||element.getAttribute('role')==='button'){labelText=element.textContent.trim()||element.value||element.getAttribute('aria-label')||element.title||'Unlabeled button';}else if(element.tagName==='A'){labelText=element.textContent.trim()||element.getAttribute('aria-label')||element.title||element.getAttribute('href')||'Unlabeled link';}else if(element.tagName==='IMG'){labelText=element.alt||element.getAttribute('aria-label')||element.title||'Unlabeled image';}else{let prev=element.previousElementSibling;while(prev){if(['LABEL','SPAN'].includes(prev.tagName)){labelText=prev.textContent.trim();if(labelText)break;}prev=prev.previousElementSibling;}if(labelText==='No label found'&&element.parentElement){const parentPrev=element.parentElement.previousElementSibling;if(parentPrev&&['LABEL','SPAN'].includes(parentPrev.tagName)){labelText=parentPrev.textContent.trim();}}if(labelText==='No label found'&&element.id){const explicitLabel=document.querySelector(`label[for=\"${element.id}\"]`);if(explicitLabel)labelText=explicitLabel.textContent.trim();}if(labelText==='No label found'){const parentLabel=element.closest('label');if(parentLabel)labelText=parentLabel.textContent.trim();}if(labelText==='No label found'&&element.hasAttribute('aria-labelledby')){const ids=element.getAttribute('aria-labelledby').split(/\\s+/);const labels=ids.map(id=>{const el=document.getElementById(id);return el?el.textContent.trim():'';}).filter(Boolean);if(labels.length)labelText=labels.join(' ');}if(element.hasAttribute('aria-describedby')){const ids=element.getAttribute('aria-describedby').split(/\\s+/);const descriptions=ids.map(id=>{const el=document.getElementById(id);return el?el.textContent.trim():'';}).filter(Boolean);if(descriptions.length)labelText+=' ('+descriptions.join(' ')+')';}if(labelText==='No label found'){labelText=element.getAttribute('aria-label')||element.placeholder||element.title||element.textContent.trim()||'No identifiable text';}}console.log(`Clicked ${elementType}:`,{label:labelText,textContent:element.textContent.trim(),previousSibling:element.previousElementSibling?.textContent.trim(),parentPreviousSibling:element.parentElement?.previousElementSibling?.textContent.trim(),ariaLabel:element.getAttribute('aria-label'),title:element.getAttribute('title'),role:element.getAttribute('role')});const feedback=document.createElement('div');feedback.style.cssText='position:fixed;bottom:20px;right:20px;padding:12px 16px;background:rgba(0,0,0,0.85);color:white;border-radius:6px;z-index:9999;max-width:320px;font-family:Arial,sans-serif;font-size:16px;box-shadow:0 2px 10px rgba(0,0,0,0.3);';feedback.innerHTML=`<strong>${elementType}</strong><br>${labelText}`;document.body.appendChild(feedback);setTimeout(()=>feedback.remove(),2000);});";

	/**
	 * 
	 * @param type
	 * @param element
	 * @param attributesMap
	 * @param driver
	 * @return
	 */
	public static String getDropdownValuesOfElement(FieldType type, WebElement element,
			Map<String, String> attributesMap, WebDriver driver) {

		String dropValues = "";

		if (type.toString().equalsIgnoreCase(FieldType.LIST.toString())) {

			dropValues = getDropdownValuesOfList(element, driver);

		} else if (type.toString().equalsIgnoreCase(FieldType.RADIO.toString())) {

			dropValues = getDropdownValuesOfRadioGroup(element, attributesMap, driver);

		} else if (type.toString().equalsIgnoreCase(FieldType.CHECKBOX.toString())) {

			dropValues = "YES;NO";

		}

		return dropValues;
	}

	/**
	 * 
	 * @param element
	 * @return
	 */

	public static String getDropdownValuesOfList(WebElement element, WebDriver driver) {

		/**
		 * var val = []; function dropDownValues( ele) {
		 * 
		 * for (let index = 0; index <ele.children.length; index++) { if
		 * (ele.children[index].children.length>0) { console.log(ele.children[index]);
		 * dropDownValues(ele.children[index]); }else{
		 * val.push(ele.children[index].innerText); } }
		 * 
		 * } dropDownValues($0); return val;
		 */

		String script = "var val = [];\n" + "\n" + "\n"
				+ "for (let index = 0; index <arguments[0].children.length; index++) {\n"
				+ "    val.push(arguments[0].children[index].innerText);" + "return val;\n" + "}";
		ArrayList<String> LabelList = (ArrayList<String>) ((JavascriptExecutor) driver).executeScript(script, element);
		String dropValues = "";

		try {

			String innerHtml = element.getAttribute("innerHTML");

			innerHtml = innerHtml.replace("< /", "</");

			innerHtml = innerHtml.replace("<  /", "</");

			innerHtml = innerHtml.replace("<   /", "</");

			innerHtml = innerHtml.replace("<    /", "</");

			innerHtml = innerHtml.replace("<     /", "</");

			String[] options = innerHtml.split("</");

			for (int i = 0; i < options.length - 1; i++) {

				String[] values = options[i].split(">");

				String value = "";

				if (values.length > 1) {

					value = values[values.length - 1].trim();

				}

				if (value.isEmpty()) {

					continue;

				}

				dropValues = dropValues + value + ";";

			}

			if (!dropValues.equals(""))
				dropValues = dropValues.substring(0, dropValues.length() - 1);

		} catch (Exception e) {

			log.error("Error to get options for : " + element.getAttribute("innerHTML"));

		}

		return dropValues;
	}

	/**
	 * 
	 * @param element
	 * @param attributesMap
	 * @param driver
	 * @return
	 */
	public static String getDropdownValuesOfRadioGroup(WebElement element, Map<String, String> attributesMap,
			WebDriver driver) {
		String dropValues = "";
		List<WebElement> radios = null;
		try {
			String radioName = attributesMap.get("name").toString();
			radios = driver.findElements(By.name(radioName));
		} catch (Exception e) {
			log.error("ERROR in locateElemenets(By by)", e);

		}
		for (WebElement radio : radios) {
			if (!dropValues.equalsIgnoreCase("")) {
				if (radio.getAttribute("label_value") != null) {
					dropValues = dropValues + ";" + radio.getAttribute("label_value");
				} else {
					dropValues = dropValues + ";" + radio.getAttribute("value");
				}
			} else {
				if (radio.getAttribute("label_value") != null) {
					dropValues = radio.getAttribute("label_value");
				} else {
					dropValues = radio.getAttribute("value");
				}

			}
		}
		return dropValues;
	}

}
