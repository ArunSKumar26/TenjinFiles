package com.yethi.tenjin.finacle.generic;

import java.awt.AWTException;
import java.awt.Robot;
import java.awt.event.KeyEvent;
import java.time.Duration;
import java.util.List;
import java.util.Set;

import org.apache.commons.exec.ExecuteException;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.yethi.tenjin.agent.executor.ExecutionStatus;
import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.executor.ExecutorActionOutput;
import com.yethi.tenjin.executor.RunTimeValues;
import com.yethi.tenjin.executor.TJNCustomMethod;
import com.yethi.tenjin.executor.screenshot.ExecutionScreenshots;
import com.yethi.tenjin.executor.screenshot.ScreenshotType;
import com.yethi.tenjin.sdk.adapter.Application;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CustomGenericMethods {
	
	GenericMethods gen = new GenericMethods();

	@TJNCustomMethod(name = "ACTION")
	public ExecutorActionOutput actionClick(Application application, ExecutorAction action) {

		ExecutorActionOutput output = new ExecutorActionOutput();
		String data = action.getData();
		output.setAction(action);
		WebElement arrow = null;

		try {
			if (data.equalsIgnoreCase("back"))
				application.getDriver().navigate().back();
			else if (data.equalsIgnoreCase("refresh")) {
				application.getDriver().navigate().refresh();
				this.explicitWait(1);
			} else if (data.equalsIgnoreCase("Show more actions")) {
				arrow = checkVisiblity(application.getDriver()
						.findElements(By.xpath(".//span[text()='Show more actions']/ancestor::button[1]")));
				((JavascriptExecutor) application.getDriver())
						.executeScript("window.scrollTo(document.body.scrollHeight, 0)");
				Thread.sleep(500);
				arrow.click();
			} else if (data.equalsIgnoreCase("Delete Show more actions")) {
				WebDriverWait wait = new WebDriverWait(application.getDriver(), Duration.ofSeconds(3));
				arrow = checkVisiblity(application.getDriver()
						.findElements(By.xpath(".//span[text()='Show more actions']/ancestor::a[1]")));
				((JavascriptExecutor) application.getDriver()).executeScript("arguments[0].click();", arrow);
				wait.until(ExpectedConditions.elementToBeClickable(By.xpath(".//a[@title='Delete']"))).click();
				wait.until(ExpectedConditions
						.elementToBeClickable(By.xpath(".//div[@role='dialog']//button[@title='Delete']"))).click();
			} else if (data.equalsIgnoreCase("Applicants") || data.equalsIgnoreCase("Assets")) {
				this.moveToCenterOfScreen(application.getDriver());
				Thread.sleep(500);
				arrow = checkVisiblity(application.getDriver().findElements(
						By.xpath(".//span[@title='" + data + "']/ancestor::article[1]//slot/span/ancestor::a[1]")));
				this.explicitWait(1);
				((JavascriptExecutor) application.getDriver()).executeScript("arguments[0].click();", arrow);
			} else if (data.equalsIgnoreCase("Screenshot")) {
				ExecutionScreenshots.captureScreenshot(application.getDriver(), ScreenshotType.SUCCESS,null);
			} else if (data.equalsIgnoreCase("FullScreenshot")) {
				Long heights = (Long) ((JavascriptExecutor) application.getDriver())
						.executeScript("return document.body.scrollHeight;");
				((JavascriptExecutor) application.getDriver())
						.executeScript("window.scrollTo(document.body.scrollHeight, 0)");
				ExecutionScreenshots.captureScreenshot(application.getDriver(), ScreenshotType.SUCCESS,null);
				int n = (int) (heights / 700);
				while (n >= 1) {
					((JavascriptExecutor) application.getDriver()).executeScript("window.scrollBy(0,700)");
					ExecutionScreenshots.captureScreenshot(application.getDriver(), ScreenshotType.SUCCESS,null);
					n--;
				}
			} else if (data.equalsIgnoreCase("Scroll")) {
				WebElement element = application.getDriver().findElement(By.xpath(".//div[@class='actionBody']"));
				element.sendKeys(Keys.DOWN);
				element.sendKeys(Keys.DOWN);
			}
			this.explicitWait(1);
			output.setResult(ActionResult.S);
		} catch (Exception e) {
			log.error("Failed to close the {} tab beacuse {}", data, e.getMessage());
			output.setResult(ActionResult.F);
		}
		return output;
	}

//	public void waitTillLoad(WebDriver driver) {
//
//		WebDriverWait wait = null;
//		ExpectedCondition<Boolean> expectation = new ExpectedCondition<Boolean>() {
//			public Boolean apply(WebDriver driver) {
//				return ((JavascriptExecutor) driver).executeScript("return document.readyState").toString()
//						.equals("complete");
//			}
//		};
//		try {
//			this.explicitWait(1);
//			wait = new WebDriverWait(driver, Duration.ofSeconds(10));
//			wait.until(expectation);
//		} catch (Throwable error) {
//			log.error("Timeout waiting for Page Load Request to complete.");
//		}
//
//		try {
//			boolean flag = this.checkVisiblityflag(
//					driver.findElements(By.xpath(".//span[text()='Loading...']|.//span[text()='Loading']")));
//			int counter = 0;
//			while (flag && counter <= 50) {
//				log.info("Page loading..." + counter);
//				Thread.sleep(500);
//				flag = this.checkVisiblityflag(
//						driver.findElements(By.xpath(".//span[text()='Loading...']|.//span[text()='Loading']")));
//			}
//			log.info("Page loaded...");
//		} catch (Exception e) {
//			log.info("No Spinner");
//		}
//		// checkMessage(driver);
//	}
//
//	public boolean checkVisiblityflag(List<WebElement> elements) {
//		for (WebElement element : elements) {
//			if (element.isDisplayed())
//				return true;
//		}
//		return false;
//	}

	public WebElement checkVisiblity(List<WebElement> elements) {
		for (WebElement element : elements) {
			if (element.isDisplayed())
				return element;
		}
		return null;
	}

	public void explicitWait(int n) {
		try {
			Thread.sleep(1000 * n);
		} catch (InterruptedException e) {
		}
	}

	// to capture message when application loading
	public void checkMessage(WebDriver driver) {
		WebElement msgele = checkVisiblity(driver.findElements(By.xpath(".//div[@role='dialog']//p")));
		if (msgele != null && !msgele.getText().isEmpty()) {
			RunTimeValues.setRunTimeValue("Application Message", msgele.getText());
			if (msgele.getText().contains("error")) {
				ExecutionStatus executionStatus = new ExecutionStatus();
				executionStatus.setStatus(ActionResult.F);
				executionStatus.setMessage(msgele.getText());
			} else {
				this.explicitWait(2);
			}
		}
	}

	public String checkErrorDialogMessage(WebDriver driver) {
		String pageStatus = gen.pageLoaded(driver);
		if (!pageStatus.equalsIgnoreCase("complete")) {
			return "Page Loading is not Completed";
		} else {
			WebElement msgele = checkVisiblity(driver.findElements(By.xpath(
					".//tr[@class='alert']| .//div[contains(@style,'color: red')] | .//div[@class='fieldLevelErrors'] | .//h2[@title='Resolve error']")));
			if (msgele != null && !msgele.getText().isEmpty() || (msgele.getText().contains("Review")
					|| msgele.getText().contains("Duplicate") || msgele.getText().contains("snag")
					|| msgele.getText().contains("error") || msgele.getText().contains("mandatory"))) {
				return msgele.getText();
			}
		}

		return null;
	}

	public void moveToCenterOfScreen(WebDriver driver) {
		try {
			((JavascriptExecutor) driver).executeScript("window.scrollBy(0,1200)");
			Thread.sleep(300);
		} catch (Exception e) {
		}
	}

	@TJNCustomMethod(name = "customButton")
	public ExecutorActionOutput Checkboc(Application application, ExecutorAction action) {
		ExecutorActionOutput output = new ExecutorActionOutput();

		WebElement button;
		try {
			Thread.sleep(1000);
			button = application.getDriver().findElement(By.xpath(".//a[@id='sLnk36']"));
			((JavascriptExecutor) application.getDriver()).executeScript("arguments[0].click();", button);
			Thread.sleep(2000);
			// button.click();
		} catch (Exception e) {

		}

		output.setAction(action);
		output.setResult(ActionResult.S);
		return output;

	}

	@TJNCustomMethod(name = "tab")
	public ExecutorActionOutput tab(Application application, ExecutorAction action) {
		WebDriverWait wait = new WebDriverWait(application.getDriver(), Duration.ofSeconds(60));
		ExecutorActionOutput output = new ExecutorActionOutput();
		String data = action.getData().trim();
		try {

			if (data.equalsIgnoreCase("Amortization Schedule")) {
				WebElement btn = application.getDriver()
						.findElement(By.xpath("//*[contains(@value,'Amortization Schedule')]"));
				btn.click();
				output.setAction(action);
				output.setResult(ActionResult.S);
				return output;
			}
		} catch (Exception e) {
		}
		WebElement tabElement = application.getDriver().findElement(By.partialLinkText(data));
		try {
			log.info("Before Tab click   " + data);
			((JavascriptExecutor) application.getDriver()).executeScript("arguments[0].click();", tabElement);
			log.info("After Tab click    " + data);
		} catch (Exception e) {
			e.printStackTrace();
			tabElement.click();
		}
		gen.ecplicitWait(3);
		try {
			application.getDriver().switchTo().alert().accept();
		} catch (Exception e) {

		}

		gen.waitForPageLoading(application.getDriver());
		gen.waitTogetCloseDialogWin(application.getDriver());

		output.setAction(action);
		output.setResult(ActionResult.S);
		return output;
	}

	@TJNCustomMethod(name = "Accept")
	public ExecutorActionOutput acceptException(Application application, ExecutorAction action) {

		ExecutorActionOutput output = new ExecutorActionOutput();
		String data = action.getData();
		try {
			Robot r = new Robot();
			r.delay(400);
			r.keyPress(KeyEvent.VK_ENTER);
			r.delay(200);
			r.keyRelease(KeyEvent.VK_ENTER);
			r.delay(200);
		} catch (AWTException e) {

		}
		output.setAction(action);
		output.setResult(ActionResult.S);
		return output;

	}

	@TJNCustomMethod(name = "expand")
	public ExecutorActionOutput expand(Application application, ExecutorAction action) {
		ExecutorActionOutput output = new ExecutorActionOutput();
		WebDriverWait wait = new WebDriverWait(application.getDriver(), Duration.ofSeconds(5)); /// To handle expand
		try {
			List<WebElement> expands = application.getDriver().findElements(By.xpath("//img[contains(@id,'expand')]"));
			for (WebElement expand : expands) {
				((JavascriptExecutor) application.getDriver()).executeScript("arguments[0].scrollIntoView(true);",
						expand);
				wait.until(ExpectedConditions.elementToBeClickable(expand));
				((JavascriptExecutor) application.getDriver()).executeScript("arguments[0].click();", expand);
			}
		} catch (Exception e) {

		}
		output.setAction(action);
		output.setResult(ActionResult.S);
		return output;
	}

	@TJNCustomMethod(name = "tableCheckbox")
	public ExecutorActionOutput checkBoxMrb(Application application, ExecutorAction action) {
		ExecutorActionOutput output = new ExecutorActionOutput();
		String data = action.getData();
		String[] chckBoxList = data.split(";");
		for (String box : chckBoxList) {
			try {
				WebElement checkBox = null;
				try {
					checkBox = application.getDriver().findElement(
							By.xpath("//td[contains(text(),'" + box.trim() + "')]/preceding-sibling::td//input"));
					((JavascriptExecutor) application.getDriver()).executeScript("arguments[0].click();", checkBox);
				} catch (Exception e) {

				}
				if (!checkBox.isEnabled()) {
					checkBox = application.getDriver().findElement(By.xpath(
							"//input[contains(@value,'" + box.trim() + "')]/parent::td//preceding-sibling::td//input"));
					((JavascriptExecutor) application.getDriver()).executeScript("arguments[0].click();", checkBox);
					output.setAction(action);
					output.setResult(ActionResult.S);
					return output;
				} else if (!checkBox.isSelected()) {
					checkBox = application.getDriver().findElement(
							By.xpath("//td[contains(text(),'" + box.trim() + "')]/parent::tr[1]//td[1]/input[2]"));
					((JavascriptExecutor) application.getDriver()).executeScript("arguments[0].click();", checkBox);
					output.setAction(action);
					output.setResult(ActionResult.S);
					return output;
				}

			} catch (Exception e) {
				WebElement checkBox = application.getDriver().findElement(By.xpath(
						"//input[contains(@value,'" + box.trim() + "')]/parent::td//preceding-sibling::td//input"));
				((JavascriptExecutor) application.getDriver()).executeScript("arguments[0].click();", checkBox);
			}

		}
		output.setAction(action);
		output.setResult(ActionResult.S);
		return output;
	}

	@TJNCustomMethod(name = "CalenderTable")
	public ExecutorActionOutput calenderTable(Application application, ExecutorAction action) {
		ExecutorActionOutput output = new ExecutorActionOutput();
		String data = action.getData().trim();
		WebElement date = application.getDriver().findElement(By.xpath("//td[contains(text(),'" + data + "')]"));
		date.click();
		output.setAction(action);
		output.setResult(ActionResult.S);
		return output;
	}

	@TJNCustomMethod(name = "closeBindo")
	public ExecutorActionOutput closeBindo(Application application, ExecutorAction action) {
		ExecutorActionOutput output = new ExecutorActionOutput();
		Set<String> windows = application.getDriver().getWindowHandles();
		application.getDriver().switchTo().defaultContent();
		String parent = application.getDriver().getWindowHandle();
		for (String window : windows) {
			if (parent.equals(window)) {
				application.getDriver().switchTo().window(window).close();

			}
		}
		output.setAction(action);
		output.setResult(ActionResult.S);
		return output;
	}


	@TJNCustomMethod(name = "scrollscreenshot")
	public ExecutorActionOutput scrollscreenshot(Application application, ExecutorAction action) {
		ExecutorActionOutput output = new ExecutorActionOutput();

		try {
			int height = 0;
			int width = 0;
			int scroolCount = 0;
			WebElement frame = gen.locateElement(application.getDriver(), ".//iframe[@name='dataframe']", 5);
			if (frame != null) {
				application.getDriver().switchTo().frame(frame);
			}
			WebElement dataEle = gen.locateElement(application.getDriver(), ".//body[@class='cbody']", 5);
			if (dataEle != null) {
				dataEle.click();
				height = dataEle.getSize().height;
				width = dataEle.getSize().width;
				scroolCount = width / height + 1;
				for (int i = 0; i < scroolCount; i++) {
					dataEle.sendKeys(Keys.PAGE_DOWN);
					Thread.sleep(1000);
					ExecutionScreenshots.captureScreenshot(application.getDriver(), ScreenshotType.SUCCESS,null);
				}
			}
		} catch (InterruptedException e) {
			e.printStackTrace();
		}

		output.setAction(action);
		output.setResult(ActionResult.S);
		return output;

	}
	
	@TJNCustomMethod(name = "Alert")
	public ExecutorActionOutput alertHandling(Application application, ExecutorAction action) {
		ExecutorActionOutput output = new ExecutorActionOutput();
		try {
			Thread.sleep(2000);
        WebElement	accept=application.getDriver().findElement(By.xpath("//*[@name='Accept']"));
        accept.click();
			
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
		application.getDriver().switchTo().alert().accept();
		output.setAction(action);
		output.setResult(ActionResult.S);
		return output;
		
	}


}
