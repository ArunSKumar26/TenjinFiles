package com.yethi.tenjin.finacle.providers;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import com.yethi.tenjin.TestObject;
import com.yethi.tenjin.sdk.providers.LabelProvider;
import com.yethi.tenjin.sdk.providers.impl.DefaultLabelProvider;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class SFDCLabelProvider extends DefaultLabelProvider implements LabelProvider{

	@Override
	public Optional<String> getLabel(WebElement element, WebDriver driver, String elementType) {
		String label = null;
		driver.manage().timeouts().implicitlyWait(Duration.of(0, ChronoUnit.SECONDS));
		try {
			if (elementType.equalsIgnoreCase("Textbox")) {
				try {
					label = element.findElement(By.xpath(".//parent::td//preceding-sibling::td[1]")).getText();
					if(label.contains("SelectD - DailyF - FortnightlyH")) {
						label=label.split("-")[0].trim();
					}
				} catch (Exception e) {
					try {
						label=element.findElement(By.xpath(".//ancestor::td/preceding-sibling::td[1]")).getText();
					} catch (Exception e1) {
						
					}
				}
				if(label.isEmpty()||label==null)
				{
						label=element.getAttribute("id");
					
				}
			}
			else if (elementType.equalsIgnoreCase("list")) {
				try {
					label = element.findElement(By.xpath(".//parent::td//preceding-sibling::td[1]")).getText();
				} catch (Exception e) {
					label = element.findElement(By.xpath(".//ancestor::tr[1]/td[1]")).getText();
				}
			}
			else if (elementType.equalsIgnoreCase("Radio")) {
				label = element.findElement(By.xpath(".//parent::td//preceding-sibling::td[1]")).getText();
			}else if(elementType.equalsIgnoreCase("customcheckbox")) {
				label = element.findElement(By.xpath(".//parent::td//preceding-sibling::td[1]")).getText();
			}else if (elementType.equalsIgnoreCase("checkbox")) {
				label = element.findElement(By.xpath(".//parent::td//preceding-sibling::td[1]|.//following-sibling::a")).getText();
			}
			else if (elementType.equalsIgnoreCase("Button")) {
				label = element.getAttribute("id");
			}else if(elementType.equalsIgnoreCase("textarea")) {
				label= element.findElement(By.xpath(".//parent::td/preceding-sibling::td[1]")).getText();
			}
			else if (elementType.equalsIgnoreCase("table")) {
				try {
					return Optional.ofNullable(this.findTableName(element, driver));
				} catch (Exception e) {
					label="table";
				}
			}
			
			else {
				return super.getLabel(element, driver, elementType);
			}//WebElement
		} catch (Exception e) {
			//log.error(e.getMessage());
		}
		try {
			if(label.contains("*")) {
				label=label.replace("*","").trim();
			}
		} catch (Exception e) {
			label="Invalid";
		}
		return Optional.ofNullable(label.trim());
	}

	private String findTableName(WebElement element, WebDriver driver) {
		String name = "Table";
		return name;
	}
	
	@Override
	public boolean isMandatory(WebDriver driver, TestObject testObject, WebElement element) {
		    try {
				String label=  element.findElement(By.xpath(".//ancestor::td/preceding-sibling::td[1]")).getText().trim();
				if(label.contains("*")) {
					return true;
				}
			} catch (Exception e) {
			}
		return false;
	}
	
}
