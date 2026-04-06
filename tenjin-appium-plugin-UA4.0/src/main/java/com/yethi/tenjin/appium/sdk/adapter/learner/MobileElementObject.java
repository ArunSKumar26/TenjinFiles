package com.yethi.tenjin.appium.sdk.adapter.learner;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.Platform;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.remote.RemoteWebElement;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;

/**
 * This class provides the located native elements properties as an object.
 * 
 * @author yethi
 *
 */
@Slf4j
@Data
public class MobileElementObject {

	protected long id;
	protected String uuid;
	protected String name;
	protected Integer x1;
	protected Integer y1;
	protected Integer x2;
	protected Integer y2;
	protected Platform platform;
	protected Integer width;
	protected Integer height;
	protected String webViewName;
	protected String tagName;
	private String value;
	private String type;
	private Boolean enabled;
	private Boolean visible;
	private Integer index;
	private String contentDesc;
	private String resourceId;
	private Boolean password;
	private Boolean clickable;
	private Boolean checked;
	private Boolean longClickable;
	private Boolean selected;
	private Boolean scrollable;
	private Boolean checkable;
	private Boolean focusable;
	private String text;
	private String packageName;
	private String label;
	private Boolean valid;
	private String accessibilityId;
	private Map<String, String> attributes;
	private Set<String> contextNames;
	private String absoluteXpath;

	public MobileElementObject() {

	}

	/**
	 * 
	 * @param remoteWebElement
	 * @param platform
	 */
	public MobileElementObject(RemoteWebElement remoteWebElement, Platform platform) {

		this.populateAttributes(remoteWebElement);

		Rectangle rectangle = remoteWebElement.getRect();

		setBounds(rectangle);

		if (Platform.ANDROID.equals(platform)) {

			this.populateAndroidAttributes(remoteWebElement);

		} else {

			this.populateIosAttributes(remoteWebElement);
		}

	}

	/**
	 * 
	 * @param node
	 * @param platform
	 */
	public MobileElementObject(Node node, Platform platform) {

		this.platform = platform;

		this.uuid = UUID.randomUUID().toString();

		Matcher matcher;

		NamedNodeMap nodeAttributes = node.getAttributes();

//		Added by Vishnu starts
		this.attributes = new HashMap<String, String>();
//		Added by Vishnu ends

		for (int i = 0; i < nodeAttributes.getLength(); i++) {

			Node attribute = nodeAttributes.item(i);

//			Added by Vishnu starts
			this.attributes.put(attribute.getNodeName(), attribute.getNodeValue());
//			Added by Vishnu ends

			switch (attribute.getNodeName()) {

			case "name":

				this.setName(attribute.getNodeValue());

				if (Platform.IOS.equals(this.platform)) {

					this.setAccessibilityId(attribute.getNodeValue());

				}

				break;
			
			case "value":
			
				this.setValue(attribute.getNodeValue());
				
				break;
			
			case "class":
			case "type":
			
				this.setType(attribute.getNodeValue());
				
				break;
			
			case "enabled":
			
				this.setEnabled(Boolean.valueOf(attribute.getNodeValue()));
				
				break;
			
			case "visible":
			
				this.setVisible(Boolean.valueOf(attribute.getNodeValue()));
				
				break;
			
			case "password":
			
				this.setPassword(Boolean.valueOf(attribute.getNodeValue()));
				
				break;
			
			case "clickable":
			
				this.setClickable(Boolean.valueOf(attribute.getNodeValue()));
				
				break;
			
			case "checked":
			
				this.setChecked(Boolean.valueOf(attribute.getNodeValue()));
				
				break;
			
			case "longClickable":
			
				this.setLongClickable(Boolean.valueOf(attribute.getNodeValue()));
				
				break;
			
			case "selected":
			
				this.setSelected(Boolean.valueOf(attribute.getNodeValue()));
				
				break;
			
			case "scrollable":
				
				this.setScrollable(Boolean.valueOf(attribute.getNodeValue()));
				
				break;
			
			case "checkable":
				
				this.setCheckable(Boolean.valueOf(attribute.getNodeValue()));
				
				break;
			
			case "content-desc":
			
				this.setContentDesc(attribute.getNodeValue());
				
				if (Platform.ANDROID.equals(this.platform)) {
				
					this.setAccessibilityId(attribute.getNodeValue());
				
				}
			
				break;
			
			case "accessibility-id":
				
				this.setAccessibilityId(attribute.getNodeValue());
				
				break;
			
			case "text":
			
				this.setText(attribute.getNodeValue());
				
				break;
			
			case "package":
			
				this.setPackageName(attribute.getNodeValue());
				
				break;
			
			case "resource-id":
				
				this.setResourceId(attribute.getNodeValue());

				break;
			
			case "index":
			
				this.setIndex(Integer.valueOf(attribute.getNodeValue()));
				
				break;
			
			case "bounds":
			
				if ((matcher = Pattern.compile("\\[(\\d+),(\\d+)\\]\\[(\\d+),(\\d+)\\]")
						.matcher(attribute.getNodeValue())).find()) {
				
					this.setX1(Integer.parseInt(matcher.group(1)));
					
					this.setY1(Integer.parseInt(matcher.group(2)));
					
					this.setX2(Integer.parseInt(matcher.group(3)));
					
					this.setY2(Integer.parseInt(matcher.group(4)));
				
				}
				
				break;
			
			case "valid":
			
				this.setValid(Boolean.valueOf(attribute.getNodeValue()));
				
				break;
			
			case "label":
			
				this.setLabel(attribute.getNodeValue());
				
				break;
			
			case "x":
			
				this.setX1(Integer.valueOf(attribute.getNodeValue()));
				
				break;
			
			case "y":
		
				this.setY1(Integer.valueOf(attribute.getNodeValue()));
				
				break;
			
			case "width":
			
				this.setWidth(Integer.valueOf(attribute.getNodeValue()));
				
				break;
			
			case "height":
			
				this.setHeight(Integer.valueOf(attribute.getNodeValue()));
				
				break;

			default:
			
				break;
			
			}
			
		}
		if (this.getType() == null) {
			
			this.setType(node.getNodeName());
		
		}
		if ((this.getX2() == null) && (this.getWidth() != null) && (this.getX1() != null)) {
		
			this.setX2(this.getX1() + this.getWidth());
		
		}
		
		if ((this.getY2() == null) && (this.getHeight() != null) && (this.getY1() != null)) {
		
			this.setY2(this.getY1() + this.getHeight());
		
		}

		setAbsoluteXpath(getAbsoluteXPath(node));

	}

	/**
	 * 
	 * @param remoteWebElement
	 */
	private void populateIosAttributes(RemoteWebElement remoteWebElement) {

		this.setName(remoteWebElement.getAttribute("name"));

		this.setAccessibilityId(name);

		this.setType(remoteWebElement.getAttribute("type"));

		this.setLabel(remoteWebElement.getAttribute("label"));
	}

	/**
	 * 
	 * @param remoteWebElement
	 */
	private void populateAndroidAttributes(RemoteWebElement remoteWebElement) {

		this.setName(remoteWebElement.getTagName());

		this.setType(remoteWebElement.getAttribute("class"));

		this.setResourceId(remoteWebElement.getAttribute("resource-id"));

		this.setContentDesc(remoteWebElement.getAttribute("content-desc"));

		this.setAccessibilityId(this.contentDesc);

		this.setPassword(Boolean.valueOf(remoteWebElement.getAttribute("password")));

		this.setClickable(Boolean.valueOf(remoteWebElement.getAttribute("clickable")));

		this.setChecked(Boolean.valueOf(remoteWebElement.getAttribute("checked")));

		this.setLongClickable(Boolean.valueOf(remoteWebElement.getAttribute("longClickable")));

		this.setScrollable(Boolean.valueOf(remoteWebElement.getAttribute("scrollable")));

		this.setCheckable(Boolean.valueOf(remoteWebElement.getAttribute("checkable")));

		this.setPackageName(remoteWebElement.getAttribute("package"));

	}

	/**
	 * 
	 * @param remoteWebElement
	 */
	private void populateAttributes(RemoteWebElement remoteWebElement) {

		this.setEnabled(remoteWebElement.isEnabled());

		this.setVisible(remoteWebElement.isDisplayed());

		try {

			this.setSelected(remoteWebElement.isSelected());

		} catch (Exception exception) {

			log.error(exception.getMessage(), exception);

		}

		this.setText(remoteWebElement.getText());

		this.setWidth(remoteWebElement.getSize().getWidth());

		this.setHeight(remoteWebElement.getSize().getHeight());

	}

	/**
	 * 
	 * @param rectangle
	 */
	private void setBounds(Rectangle rectangle) {

		this.setX1(rectangle.getX());

		this.setX2(this.x1 + this.width);

		this.setY1(rectangle.getY());

		this.setY2(this.y1 + this.height);

	}

	/**
	 * 
	 * @param MobileElementObject
	 * @return
	 */
	protected String getXpathByUniqueIds(MobileElementObject MobileElementObject) {

		String xPathValue = null;

		String doubleForwardSlash = "//";

		if (StringUtils.isNotBlank(MobileElementObject.getContentDesc())) {

			xPathValue = doubleForwardSlash + MobileElementObject.getType() + "[@content-desc=\""
					+ MobileElementObject.getContentDesc() + "\"]";

		} else if (StringUtils.isNotBlank(MobileElementObject.getResourceId())
				&& !StringUtils.equalsIgnoreCase("undefined", MobileElementObject.getResourceId())) {

			xPathValue = doubleForwardSlash + MobileElementObject.getType() + "[@resource-id=\""
					+ MobileElementObject.getResourceId() + "\"]";

		} else if (StringUtils.isNotBlank(MobileElementObject.getName())) {

			xPathValue = doubleForwardSlash + MobileElementObject.getType() + "[@name=\""
					+ MobileElementObject.getName() + "\"]";

		}

		return xPathValue;
	}

	/**
	 * 
	 * @param node
	 * @return
	 */
	private String getAbsoluteXPath(Node node) {

		StringBuilder builder = new StringBuilder();

		Node current = node;

		while (current != null) {

			if (current.getNodeType() == Node.ELEMENT_NODE) {

				String tag = current.getNodeName();

				int i = getElementIndex((Element) current);

				builder.insert(0, "/" + tag + "[" + i + "]");

			}

			current = current.getParentNode();
		}

		return (builder.toString().contains("AppiumAUT[1]")) ? builder.toString().replace("AppiumAUT[1]", "")
				: builder.toString();
	}

	/**
	 * 
	 * @param element
	 * @return
	 */
	private int getElementIndex(Element element) {
		
		Node parent = element.getParentNode();
		
		if (parent == null) {
		
			return 0;
		
		}
		
		int count = 1;
		
		for (Node node = parent.getFirstChild(); node != null; node = node.getNextSibling()) {
		
			if (node.getNodeType() == Node.ELEMENT_NODE && node.getNodeName().equals(element.getNodeName())) {
			
				if (node == element) {
				
					return count;
				
				}
			
				count++;
			
			}
		
		}
		
		return 0;
	}
}
