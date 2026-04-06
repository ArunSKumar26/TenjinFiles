package com.yethi.tenjin.sdk.adapter;

import java.util.List;

import org.openqa.selenium.WebDriver;

import com.yethi.tenjin.agent.learner.ElementType;
import com.yethi.tenjin.sessions.BrowserType;

import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * This class provides the default generic methods.
 * <p>
 * Please see the {@link Application} class for generic methods.
 * 
 * @author Sriram Sridharan
 * 
 */
public abstract class GuiApplication implements Application {

	@Getter
	@Setter
	private BrowserType browser;

	protected List<ElementType> elementTypes;

	protected GuiApplication() {
		this.elementTypes = ElementTypes.getNativeTypes();
		this.registerCustomElementTypes();
	}

	/**
	 * This will return list of ElementType.
	 * 
	 */
	@Override
	public List<ElementType> getElementTypes() {
		return elementTypes;
	}

	@Override
	public void login(String username, String password) {
		login(username, password, GenericArguments.create());
	}

	@Override
	public void logout() {
		logout(GenericArguments.create());
	}

	@Override
	public void recover() {
		recover(GenericArguments.create());
	}

	@Override
	public void handleAlerts(WebDriver driver) {

	}

	/**
	 * This implements the registering custom types of elements.
	 * <p>
	 * Custom elements will be added to the ElementTypes list.
	 * <p>
	 * Ex: elementTypes.add(CustomElementTypes.getLinkElementType());
	 * <p>
	 * 
	 * @see {@link ElementType}
	 */
	protected abstract void registerCustomElementTypes();

}
