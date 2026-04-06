package com.yethi.tenjin.selenium.tasks.models;



import java.util.Objects;

import org.openqa.selenium.WebElement;

import lombok.Data;

@Data
public class CustomWebElemnt {

	private WebElementInfo webEleInfo;
	private WebElement element;
	private String childrenEleText;

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		CustomWebElemnt that = (CustomWebElemnt) o;
		return Objects.equals(childrenEleText, that.childrenEleText);
	}

	@Override
	public int hashCode() {
		return Objects.hash(childrenEleText);
	}

}
