package com.yethi.tenjin.finacle.accessors;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;

import com.yethi.tenjin.sdk.accessors.DefaultElementAccessor;
import com.yethi.tenjin.sdk.accessors.ElementAccessor;

public class CustomCheckBoxAccessors extends DefaultElementAccessor implements ElementAccessor {
	
	Boolean flag=false;
	@Override
	public void input(WebElement element, String data) {
		
		if(element.getAttribute("id").equalsIgnoreCase("chkbox")) {
			if(data.equalsIgnoreCase("yes")) {
				((JavascriptExecutor) getDriver()).executeScript("arguments[0].click();",element);  //for checkbox
			}
		}
		/*
		 * else if(data.contains("yes")) { element.click(); }
		 */
		
		//input[@name='acint.post_flg' and following-sibling::text()[contains(.,'Yes')]]
		else {
 			List<WebElement> Boxs=element.findElements(By.xpath(".//parent::td/input"));  // for radio(CustomCheckBox)
 			
			for(WebElement Box: Boxs) {
				char chValue= data.charAt(0); //Yes to Y
				String charValue=Character.toString(chValue);
				String value=Box.getAttribute("value"); //Y
				String data1=data.toUpperCase().trim();
				if(value.equalsIgnoreCase(charValue)) {         //data1.startsWith(value)
					//Box.click();
					((JavascriptExecutor) getDriver()).executeScript("arguments[0].click();",Box);
					flag=true;
					break;
				}
			}
			if(!flag) {
			List<WebElement> Boxs1=element.findElements(By.xpath(".//parent::td"));
			for(WebElement Box: Boxs1) {
			String[] str= Box.getText().split("\n");
			for(String text:str) {
				
				if(data.equalsIgnoreCase(text))
				{
					//driver.findElement(By.xpath(".//text[contains(.,'"+data+"')]/preceding-sibling::input[1]")).click();
					WebElement ele = driver.findElement(By.xpath(".//input[following-sibling::text()[1][contains(.,'"+data+"')]]"));
					//ele.click();
					((JavascriptExecutor) getDriver()).executeScript("arguments[0].click();",ele);
					
				}
				
			}
			
		}
			}
		
			}
		flag=false;
     }
	
	@Override
	public void click(WebElement element,String data) {
		element.click();
	}
}



	
	


