package com.yethi.tenjin.finacle.generic;

import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import lombok.extern.slf4j.Slf4j;
@Slf4j
public class GenericMethods {

	public static String tabToLearn="";
	public static int MRBNumber=0;
	
	public void switchToFinwFrame(WebDriver driver) {
		driver.switchTo().defaultContent();

		List<WebElement> mainFrame = driver.findElements(By.xpath(".//frame"));
		driver.switchTo().frame(mainFrame.get(0));

		WebElement subFrame = driver.findElement(By.xpath(".//iframe"));
		driver.switchTo().frame(subFrame);
		List<WebElement> frames = driver.findElements(By.xpath(".//iframe"));
		for (WebElement frame : frames) {
			if (frame.isDisplayed()) {
				if (frame.getAttribute("id").equals("FINW")) {
					driver.switchTo().frame(frame);
					break;
				}
			}
		}
	}
	
	public void ecplicitWait(long seconds) {
		try {
			Thread.sleep(seconds * 1000);
		} catch (InterruptedException e) {
		}
	}
	public WebElement locateElement(WebDriver driver, String xpath, int waitTime) {
		List<WebElement> element = null;
		int count = 0;
		try {
			while (count < waitTime) {

				element = driver.findElements(By.xpath(xpath));
				if (element != null) {
					for (WebElement ele : element) {
						if (ele.isDisplayed()) {
							return ele;
						}
					}
					Thread.sleep(1000);
					count++;
				}
			}
		} catch (Exception e) {
			//log.debug("Element not found");
		}
		return null;

	}

	public void highLightElement(WebDriver driver,WebElement element) {
		JavascriptExecutor js=(JavascriptExecutor)driver;
		js.executeScript("arguments[0].setAttribute('style','background: yellow; border: 2px solid red;');",element);
	}
	
	public void whiteLightElement(WebDriver driver,WebElement element) {
		JavascriptExecutor js=(JavascriptExecutor)driver;
		js.executeScript("arguments[0].setAttribute('style', 'background: white;');",element);
	}
	
	public String pageLoaded(WebDriver driver) {
		String pageLoadStatus="";
		JavascriptExecutor js;
		js=(JavascriptExecutor)driver;
		pageLoadStatus=(String)js.executeScript("return document.readyState");
		if(!pageLoadStatus.isEmpty()) {
			return pageLoadStatus;
		}
		return pageLoadStatus;
   }
	
	public void waitForPageLoading(WebDriver driver) {
		String loadingStatus="";
        loadingStatus=pageLoaded(driver);
        boolean Status=loadingStatus.equalsIgnoreCase("loading"); //FALS
        int i=0;
        while(Status==true) {
            ecplicitWait(1);
        	loadingStatus=pageLoaded(driver);
        	if(loadingStatus.equalsIgnoreCase("complete")) {
        		break;
        	}
        }
        log.info("Page loading Complete");
	}
	
	
	public void waitTogetCloseDialogWin(WebDriver driver) {
		 boolean flag=false;
		 int maxIteration=30;
		 int iteration =0;
		 
		 try {
			 
			 while(!flag && iteration <= maxIteration) {
				 
				 if(driver.getWindowHandles().size() >=2) {
					 Thread.sleep(1000);
				 }else {
					 flag=true;
				 }
				 iteration++;
				 
			 }
			 
		 
	}catch(Exception e) {
		log.info("Screen is loading");
	}
	}

	
}
