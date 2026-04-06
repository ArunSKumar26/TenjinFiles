package com.yethi.tenjin.selenium.tasks.models;

import java.util.Objects;

import org.openqa.selenium.Point;


import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class WebElementInfo {

	private  String tagName;
	private  Point location;
	
	  @Override
	    public boolean equals(Object obj) {
	       // if (this == obj) return true;
	        //if (obj == null || getClass() != obj.getClass()) return false;
	        WebElementInfo that = (WebElementInfo) obj;
	        return tagName.equals(that.tagName) &&
	               location.equals(that.location);
	        
	    }

	    @Override
	    public int hashCode() {
	        return Objects.hash(tagName, location);
	    }

}

