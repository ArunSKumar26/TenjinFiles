package com.yethi.tenjin.finacle;

import java.awt.AWTException;
import java.awt.MouseInfo;
import java.awt.Point;
import java.awt.Robot;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.UnhandledAlertException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import com.yethi.tenjin.agent.executor.ExecutionStatus;
import com.yethi.tenjin.agent.learner.ElementType;
import com.yethi.tenjin.automation.sessions.SessionRegistry;
import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.executor.RunTimeValues;
import com.yethi.tenjin.executor.screenshot.ExecutionScreenshots;
import com.yethi.tenjin.executor.screenshot.ScreenshotType;
import com.yethi.tenjin.finacle.accessors.ButtonAccessor;
import com.yethi.tenjin.finacle.accessors.CustomCheckBoxAccessors;
import com.yethi.tenjin.finacle.accessors.CustomTextInputAccessor;
import com.yethi.tenjin.finacle.accessors.ListAccessors;
import com.yethi.tenjin.finacle.generic.CustomGenericMethods;
import com.yethi.tenjin.finacle.generic.GenericMethods;
import com.yethi.tenjin.finacle.providers.CustomClassificationProvider;
import com.yethi.tenjin.finacle.providers.CustomLocateElementProvider;
import com.yethi.tenjin.finacle.providers.CustomLocatorProvider;
import com.yethi.tenjin.finacle.providers.CustomMrbHeaderProvider;
import com.yethi.tenjin.finacle.providers.ScreenTitleProvideImpl;
import com.yethi.tenjin.finacle.providers.PathProviderImpl;
import com.yethi.tenjin.finacle.providers.SFDCLabelProvider;
import com.yethi.tenjin.finacle.providers.WrapperProviderImpl;
import com.yethi.tenjin.sdk.adapter.Application;
import com.yethi.tenjin.sdk.adapter.CommonAttributes;
import com.yethi.tenjin.sdk.adapter.GenericArguments;
import com.yethi.tenjin.sdk.exceptions.AutException;
import com.yethi.tenjin.sdk.exceptions.ExecutorException;
import com.yethi.tenjin.sdk.providers.ApplicationDiscoveryProvider;
import com.yethi.tenjin.sdk.providers.ClassificationProvider;
import com.yethi.tenjin.sdk.providers.ElementProvider;
import com.yethi.tenjin.sdk.providers.LabelProvider;
import com.yethi.tenjin.sdk.providers.LocatorProvider;
import com.yethi.tenjin.sdk.providers.MRBHeaderProvider;
import com.yethi.tenjin.sdk.providers.PathProvider;
import com.yethi.tenjin.sdk.providers.ScreenTitleProvider;
import com.yethi.tenjin.sdk.providers.WrapperProvider;
import com.yethi.tenjin.sdk.selenium.SeleniumApplication;
import com.yethi.tenjin.selenium.tasks.TaskHelper;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ApplicationImpl extends SeleniumApplication {

	protected CustomGenericMethods customGenericMethods = new CustomGenericMethods();
	GenericMethods genericMethods = new GenericMethods();

	public void login(String username, String password, GenericArguments arg2) {
		try {

			overrideLink();
			loginFrame();	
			Login(username, password);
		} catch (Exception e) {
			throw new AutException("Could not login to the Application by ->" + username.split(">")[0]);
		}

		log.info("Successfully logged into finacle application");
	}

	public void switchToLatestWindow(WebDriver driver) {
		String firstWindow = driver.getWindowHandle();
		Set<String> windowd = driver.getWindowHandles();
		if (windowd.size() > 1) {
			for (String win : windowd) {
				if (!firstWindow.equals(win))
					driver.switchTo().window(win);
				else
					driver.close();
			}
		}
	}

	public boolean acceptSecurityAlert() {
		try {

			System.setProperty("java.awt.headless", "false");
			Robot robot = new Robot();
			log.debug("inside");
			System.out.println("inside");
			robot.keyPress(KeyEvent.VK_TAB);
			robot.delay(200);
			robot.keyRelease(KeyEvent.VK_TAB);
			robot.delay(200);

			robot.keyPress(KeyEvent.VK_TAB);
			robot.delay(200);
			robot.keyRelease(KeyEvent.VK_TAB);
			robot.delay(200);

			robot.keyPress(KeyEvent.VK_ENTER);
			robot.delay(200);
			robot.keyRelease(KeyEvent.VK_ENTER);
			robot.delay(200);
			// acceptSecurityAlert=true;
			log.info("Certificate Popup handled");
			return true;
		} catch (AWTException e) {
			System.out.println("Exception!");
			e.printStackTrace();
		}
        log.info("Certificate Pop-up handling failed");
		return false;
	}

	public void logout(GenericArguments arg0) {
		try {
			log.info("logout method");
			WebElement loginFrame = getDriver().findElement(By.name("loginFrame"));
			if (loginFrame.isDisplayed()) {
				getDriver().switchTo().frame(loginFrame);

				WebElement logout = getDriver().findElement(By.xpath(".//img[@alt='Logout']"));
				((JavascriptExecutor) getDriver()).executeScript("arguments[0].click();", logout);
				// logout.click();
				Thread.sleep(2000);
				driver.switchTo().alert().accept();
			}

		} catch (Exception e) {
			throw new AutException("Could not log out to the Application by ");
		}
		log.info("log out successfull");

	}

	private void overrideLink() {
	//	WebElement overrideLink = null;

		try {

		//	overrideLink = getDriver().findElement(By.id("overridelink"));
	//		if (overrideLink != null) {
		//		try {

		//			if (!overrideLink.isDisplayed()) {
		//			WebElement element = getDriver().findElement(By.id("infoBlockIDImage"));// .click();
		//			((JavascriptExecutor) getDriver()).executeScript("arguments[0].click();", element);
		//			ExecutionScreenshots.captureScreenshot(driver, ScreenshotType.SUCCESS);
		//			}
		//			log.info("Handling Override Link");
		//			try {
		//				WebElement overridelink = getDriver().findElement(By.id("overridelink"));
		//			((JavascriptExecutor) getDriver()).executeScript("arguments[0].click();", overridelink);// .click();
					    Thread.sleep(60000);
					    acceptSecurityAlert();
					    Thread.sleep(30000);
						securitywarning();
						Thread.sleep(1000);
						driver.switchTo().alert().accept();
			//		} catch (Exception e) {

			//		}
					log.info("Done");
				} catch (Exception e) {
					log.error(e.getMessage(), e);
					System.out.println("Could not override security prompt");
				}
			}
	//	} catch (Exception e2) {
	//		log.error("No override link found");
	//	}
//	}

	private void loginFrame() {
		try {
			Thread.sleep(2000);
			WebDriverWait wait = new WebDriverWait(driver, Duration.of(120, ChronoUnit.SECONDS));
			WebElement frame=wait.until(ExpectedConditions.presenceOfElementLocated(By.name("loginFrame")));
		    wait.until(ExpectedConditions.visibilityOf(frame));
			getDriver().switchTo().frame(frame);
			log.debug("Done");
		} catch (UnhandledAlertException e) {
			log.warn("Unhandled alert found");
			Alert alert = getDriver().switchTo().alert();
			log.warn("Alert --> {}", alert.getText());
			alert.accept();
			log.debug("Alert accepted");
		} catch (Exception e) {
			log.debug("Could not able to locate the login Frame");
		}
	}

	public void navigateToFunction(GenericArguments args) {
		log.info("Navigate to Menu Initiated");
		WebDriverWait wait = new WebDriverWait(driver, Duration.of(120, ChronoUnit.SECONDS));
		String menu= "";
		menu= args.get(CommonAttributes.MENU_PATH).toString();
		try {
			
			if(menu.contains(">")) {          // code added to handle sol change for example HOAACLA>HCCS:1100
				String hccsMenu=menu.split(">")[1].split(":")[0].trim();
				log.info("Navigating to Menu: ", args.getAsString(CommonAttributes.MENU_PATH));
		//		menu = args.get(CommonAttributes.MENU_PATH).toString();
				switchToframe();
				genericMethods.waitForPageLoading(this.getDriver());
				wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.id("menuName")));
				wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.id("menuName")));
				WebElement path = driver.findElement(By.id("menuName"));
				wait.until(ExpectedConditions.elementToBeClickable(path));
				path.clear();
				genericMethods.highLightElement(driver, path);
			//	path.sendKeys(menu);
				((JavascriptExecutor) getDriver()).executeScript("arguments[0].innerText = arguments[1];",path,hccsMenu);
				genericMethods.whiteLightElement(driver, path);
				wait.until(ExpectedConditions.elementToBeClickable(By.id("gotomenu")));
				WebElement goMenu = getDriver().findElement(By.id("gotomenu"));
				((JavascriptExecutor) getDriver()).executeScript("arguments[0].click();", goMenu);
				handleAlert();
				
				log.info("Sol ID changing");
		        String solID= menu.split(":")[1].trim();
				wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.id("targetSolId")));
				WebElement solIdElement = driver.findElement(By.id("targetSolId"));
				((JavascriptExecutor) getDriver()).executeScript("arguments[0].innerText = arguments[1];",solIdElement,solID);
			//	Submit
				WebElement submitBtn = driver.findElement(By.id("Submit"));
				ExecutionScreenshots.captureScreenshot(driver, ScreenshotType.SUCCESS,null);
				((JavascriptExecutor) getDriver()).executeScript("arguments[0].click();", submitBtn);
				menu=menu.split(">")[0].trim();
				
                
			}
			
			ExecutionScreenshots.captureScreenshot(driver, ScreenshotType.SUCCESS,null);
			log.info("Navigating to Menu: ", args.getAsString(CommonAttributes.MENU_PATH));
	//		menu = args.get(CommonAttributes.MENU_PATH).toString();
			switchToframe();
			genericMethods.waitForPageLoading(this.getDriver());
			wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.id("menuName")));
			wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.id("menuName")));
			WebElement path = driver.findElement(By.id("menuName"));
			wait.until(ExpectedConditions.elementToBeClickable(path));
			path.clear();
			genericMethods.highLightElement(driver, path);
		//	path.sendKeys(menu);
			((JavascriptExecutor) getDriver()).executeScript("arguments[0].innerText = arguments[1];",path,menu);
			genericMethods.whiteLightElement(driver, path);
			wait.until(ExpectedConditions.elementToBeClickable(By.id("gotomenu")));
			WebElement goMenu = getDriver().findElement(By.id("gotomenu"));
			((JavascriptExecutor) getDriver()).executeScript("arguments[0].click();", goMenu);
			handleAlert();
		} catch (Exception e) {
			throw new AutException("Couldn't navigate to menu " + menu);
		}
		log.info("Navigation Completed");
	}

	public ExecutionStatus postExecution() throws ExecutorException {
		try {
			TaskHelper helper = (TaskHelper) SessionRegistry.getRegisteredObject();
			ExecutionStatus executionStatus = new ExecutionStatus();
			
			if (helper.getTestStep().getExecutionType().equalsIgnoreCase("Negative")) {
				String expResult=helper.getTestStep().getExpectedResult().trim();
				String alert="";
				try {
					alert = driver.switchTo().alert().getText();
					} catch (Exception e) {
				}
				if(!alert.isEmpty()) {
					executionStatus.setStatus(ActionResult.F);
					executionStatus.setMessage(alert);
					return executionStatus;
					
				}else {
					String errorMsg="";
					try {
						errorMsg = driver.findElement(By.xpath(".//script[@language='Javascript']/parent::a[1]|.//script[@language='Javascript']/parent::td[1]")).getText().trim();
						if(!errorMsg.isEmpty()) {
							executionStatus.setStatus(ActionResult.F);
							executionStatus.setMessage(errorMsg);
							return executionStatus;
						}
					} catch (Exception e) {
					}
				}
				}

			Set<String> windowd = driver.getWindowHandles();
			for (String w : windowd) {
				if (!w.isEmpty()) {
					driver.switchTo().window(w);
					break;
				}
			}
			driver.switchTo().defaultContent();

			log.info("PostExecution Status entered");
			String loadingStatus = "";
			loadingStatus = genericMethods.pageLoaded(driver);
			log.info("Waiting for Page Loading");
			if (!loadingStatus.equalsIgnoreCase("complete")) {
				for (int i = 0; i <= 10; i++) {
					Thread.sleep(1000);
					loadingStatus = genericMethods.pageLoaded(driver);
					if (!loadingStatus.equalsIgnoreCase("complete")) {
						break;
					}
				}
			}

			WebDriverWait wait = new WebDriverWait(driver, Duration.of(10, ChronoUnit.SECONDS));
			genericMethods.switchToFinwFrame(driver);
			
			// customGenericMethods.waitTillLoad(driver);
			Thread.sleep(1000);
		//	TaskHelper helper = (TaskHelper) SessionRegistry.getRegisteredObject();

			try {
				Set<String> windows = this.getDriver().getWindowHandles();
				if (windows.size() > 1) {
					String result = handleWindowText(windows);
					if (result.contains("Set")) {
						String set = result.split("Set No.")[1].trim();
						RunTimeValues.setRunTimeValue("Set", set);

						executionStatus.setMessage("Execution Sucessfull - " + result);
						executionStatus.setStatus(ActionResult.S);
						return executionStatus;
					}
				}

			} catch (Exception e) {
				e.printStackTrace();
			}
			if (helper.getTestStep().getExecutionType().equalsIgnoreCase("Negative")) {
				// handleNegativeScenario(helper, executionStatus);
			}
			// Negative step implementation Ends
			else {
				String errorMsg = null;
				try {
					errorMsg = customGenericMethods.checkErrorDialogMessage(driver);
				} catch (Exception e) {

				}
				if (errorMsg != null && !errorMsg.isEmpty() && errorMsg.contains("Error Messages")) {
					executionStatus.setStatus(ActionResult.F);
					executionStatus.setMessage(errorMsg);
					ExecutionScreenshots.captureScreenshot(driver, ScreenshotType.SUCCESS,null);
					return executionStatus;
				}
				String referenceId = "";
				try {

					WebElement element = this.getDriver().findElements(By.xpath(
							"//table[@class='resultpage' or @class='resultPage' or @class='Resultpage' or @class='ResultPage']"))
							.get(0);
					referenceId = element.findElement(By.xpath(".//tbody/tr/td[2]")).getText().trim();
				} catch (Exception e) { // outSerial
					referenceId = driver.findElement(By.xpath(
							".//font[@face='Arial, Helvetica,sans-serif']|.//label[@id='AcctNum']|.//label[@id='acctNum']|.//td[@class='subhdr']"))
							.getText();
					if (referenceId.contains("-")) {
						String Runtime = referenceId.split("-")[0];
						String value = (referenceId.split("-")[1]).split(" ")[1];
						referenceId = referenceId.split(" ")[2];
						RunTimeValues.setRunTimeValue(Runtime, value);
						executionStatus.setMessage("Execution Sucessfull refNo - " + Runtime + "  " + value);
						ExecutionScreenshots.captureScreenshot(driver, ScreenshotType.SUCCESS,null);
						executionStatus.setStatus(ActionResult.S);
						return executionStatus;
					} else if (referenceId.contains(":")) {
						referenceId = referenceId.split(":")[1].trim();
						RunTimeValues.setRunTimeValue("tranId", referenceId);
						executionStatus.setMessage("Execution Sucessfull refNo - " + "tranId" + "  " + referenceId);
						ExecutionScreenshots.captureScreenshot(driver, ScreenshotType.SUCCESS,null);
						executionStatus.setStatus(ActionResult.S);
						return executionStatus;
					} else {
						RunTimeValues.setRunTimeValue("tranId", referenceId);
						executionStatus.setMessage("Execution Sucessfull refNo - " + "tranId" + "  " + referenceId);
						ExecutionScreenshots.captureScreenshot(driver, ScreenshotType.SUCCESS,null);
						executionStatus.setStatus(ActionResult.S);
						return executionStatus;
					}
				}
				String id = "";
				if (referenceId != null) {
					if (referenceId.contains(":")) {
						id = referenceId.split(":")[1].trim();
					} else if (referenceId.contains("<")) {
						id = referenceId.split("/")[0].trim();
						id = id.split("<")[1].trim(); // Transaction ID < UJ1000119 / 31-01-2024 > Posted successfully.
					} else if (referenceId.contains("-")) {
						// String Runtime=referenceId.split("-")[0];
						id = (referenceId.split("-")[1]).split(" ")[1];
						// id=referenceId.split(" ")[2];
					} else if (referenceId.contains("(")) {
						id = referenceId.split("(")[0].trim();
						id = id.split(".")[1].trim(); // Instruction No. 127(A/C Id 11000986763473 transfered from sol
														// id 1102 to 1100)
					}
					// String id=referenceId.split(":")[1].trim();
					if (id.isEmpty() || id == null) {
						// referenceId.concat("uj");
						id = referenceId.replaceAll("[^0-9]", "");
						if (id.isEmpty() || id == null) {
							RunTimeValues.setRunTimeValue("tranId", referenceId);
							executionStatus.setMessage("Execution Sucessfull refNo - " + "tranId" + "  " + referenceId);
							executionStatus.setStatus(ActionResult.S);
							return executionStatus;
						} else if (!id.isEmpty() && referenceId.contains("Transaction ID")) {
							String split[] = referenceId.split(" ");
							id = split[split.length - 1];
							RunTimeValues.setRunTimeValue("transcationID", id);
							executionStatus.setMessage("Execution Sucessfull refNo - " + "tranId" + "  " + referenceId);
							executionStatus.setStatus(ActionResult.S);
							return executionStatus;
						}
					}
					RunTimeValues.setRunTimeValue("tranId", id);
					executionStatus.setMessage("Execution Sucessfull refNo - " + referenceId);
					executionStatus.setStatus(ActionResult.S);
				}
				ExecutionScreenshots.captureScreenshot(driver, ScreenshotType.SUCCESS,null);
				return executionStatus;
			}
		} catch (Exception e1) {
		}
		return null;
	}

	public void recover(GenericArguments arg0) {
		log.info("Recover Method entered");
		driver.switchTo().defaultContent();

		try {
			Thread.sleep(1000);
		} catch (Exception e) {

			log.info("No tost message");
		}

	}

	@Override
	protected void registerCustomElementTypes() {

		for (ElementType type : getElementTypes()) {
			if (type.getType().equalsIgnoreCase("List"))
				type.setAccessor(new ListAccessors());
			if (type.getType().equalsIgnoreCase("Button"))
				type.setAccessor(new ButtonAccessor());
			if (type.getType().equalsIgnoreCase("textbox"))
				type.setAccessor(new CustomTextInputAccessor());
			if (type.getType().contains("checkbox"))
				type.setAccessor(new CustomCheckBoxAccessors());
		}

		getElementTypes().add(CustomElementTypes.getCustomCheckbox());
		getElementTypes().add(CustomElementTypes.getTableElement());
	}

	@Override
	public LabelProvider getLabelProvider() {
		return new SFDCLabelProvider();
	}

	@Override
	public PathProvider getPathProvider() {
		return new PathProviderImpl(this);
	}

	@Override
	public WrapperProvider getWrapperProvider() {
		return new WrapperProviderImpl();
	}
	
//	@Override
//	public ScreenTitleProvider getscreScreenTitleProvider() {
//		return new ScreenTitleProvideImpl();
//	}

	@Override
	public ElementProvider getElementProvider() {
		return new CustomLocateElementProvider();
	}

	@Override
	public ClassificationProvider getClassificatioProvider() {
		return new CustomClassificationProvider();
	}

//	@Override
//	public ApplicationDiscoveryProvider getDiscoverer() {
//		return new DiscoveryProvider(this);
//	}
	
//	public ApplicationDiscoveryProvider getDiscoverer() {
//		return new discovery
//	}

	@Override
	public LocatorProvider getLocatorProvider() {
		return new CustomLocatorProvider(getBrowser());
	}

	@Override
	public MRBHeaderProvider getMRBHeaderProvider() {
		return new CustomMrbHeaderProvider();
	}

	public void switchToframe() {
		WebDriverWait wait = new WebDriverWait(driver, Duration.of(50, ChronoUnit.SECONDS));
		driver.switchTo().defaultContent();
		wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.name("loginFrame")));
		wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.name("loginFrame")));
		List<WebElement> mainFrame = driver.findElements(By.name("loginFrame"));
		driver.switchTo().frame(mainFrame.get(0));
		wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.xpath(".//iframe")));
		wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.xpath(".//iframe")));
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

	public String checkloginError() {
		try {
			WebDriverWait wait = new WebDriverWait(driver, Duration.of(2, ChronoUnit.SECONDS));
			// .//form[@id='registration']

			String errorMsg = wait
					.until(ExpectedConditions
							.visibilityOfElementLocated(By.xpath(".//table[@class='resultpage']//td[2]//font")))
					.getText();
			return errorMsg;
		} catch (Exception e) {
			log.info("No Login Error");
		}
		return null;
	}

	public void genericLogin(String username, String password) {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(60));
		WebElement txtUserId = null;
		WebElement txtPassword = null;
		WebElement loginButton = null;
		txtUserId=wait.until(ExpectedConditions.presenceOfElementLocated(By.name("usertxt")));
		wait.until(ExpectedConditions.visibilityOf(txtUserId));
		txtUserId.click();
		txtUserId.clear();
	//	txtUserId.sendKeys(username);
		((JavascriptExecutor) getDriver()).executeScript("arguments[0].innerText = arguments[1];", txtUserId,username);
		log.info(username);
		log.debug("Done");
		txtPassword=wait.until(ExpectedConditions.presenceOfElementLocated(By.name("passtxt")));
		wait.until(ExpectedConditions.visibilityOf(txtPassword));
		txtPassword.click();
		txtPassword.clear();
  	//	txtPassword.sendKeys(password);
		((JavascriptExecutor) getDriver()).executeScript("arguments[0].innerText = arguments[1];", txtPassword,password);
		log.info(password);
		log.debug("Done");
		loginButton=wait.until(ExpectedConditions.presenceOfElementLocated(By.name("Submit")));
		wait.until(ExpectedConditions.visibilityOf(loginButton));
		wait.until(ExpectedConditions.elementToBeClickable(loginButton));
		loginButton = driver.findElement(By.name("Submit"));
	//	loginButton.click();
		((JavascriptExecutor) getDriver()).executeScript("arguments[0].click();",loginButton);
		try {
			Thread.sleep(1000);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
		try {
			driver.switchTo().alert().accept();
		} catch (Exception e) {
		}

	}

	public void invalidUser() {
		String txt = "";
		WebElement table = null;
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(60));
		try {
		    wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(".//table[@class='resultpage']")));
			wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.xpath(".//table[@class='resultpage']")));
		} catch (Exception e) {
			log.error("Result Page is not visible");
		}

		try {
			table = driver.findElement(By.xpath(".//table[@class='resultpage']"));
		} catch (Exception e) {
		}

		if (table != null) {
			try {
				txt = table.findElement(By.xpath(".//tbody/tr/td[2]/font")).getText();
			} catch (Exception e) {
				log.info("No invalid user ID or passoword found");
			}
		}

		try {
			if (txt.toLowerCase().contains("invalid user id or password")) {
				WebElement login2 = this.getDriver().findElement(By.name("Submit2"));
				if (login2.isDisplayed()) {
					login2.click();
					ExecutionScreenshots.captureScreenshot(driver, ScreenshotType.SUCCESS,null);
				}
			}
		} catch (Exception e) {
			log.error("login2 button is not clicking");
		}
	}

	public void Login(String username, String password) {

		password = "1;" + password; // Adding wrong password along with correct password
		String[] pwd = password.split(";"); // spliting incorect & correct pwd
		String wrongPassword = pwd[0];
		String correctPassword = pwd[1];

		if (!wrongPassword.isEmpty()) {
			log.info("the wrong password" + wrongPassword);
			genericLogin(username, wrongPassword);
			try {
				Thread.sleep(5000);
			} catch (InterruptedException e) {
			}
			invalidUser();
		}

		if (!password.isEmpty()) {
			log.info("the correct password" + correctPassword);
			genericLogin(username, correctPassword);
		}
	}

	public void handleAlert() {
		try {
			Alert alert = getDriver().switchTo().alert();
			log.warn("Unhandled alert found");
			log.warn("Alert --> {}", alert.getText());
			if (!alert.getText().isEmpty()) {
				genericMethods.ecplicitWait(3);
				alert.accept();
			}
		} catch (Exception e) {

		}
	}

	public String handleWindowText(Set<String> windows) {
		String result = "";
		String parent = this.getDriver().getWindowHandle();
		for (String a1 : windows) {
			if (!a1.equalsIgnoreCase(parent)) {
				this.getDriver().switchTo().window(a1);
				WebElement box = this.getDriver().findElement(By.xpath(".//*"));
				result = box.getText();
				ExecutionScreenshots.captureScreenshot(driver, ScreenshotType.SUCCESS,null);
				this.getDriver().switchTo().window(a1).close();
				this.driver.switchTo().window(parent);
				// genericMethods.ecplicitWait(3);
				return result;
			}
		}
		return result;
	}
	
	private void securitywarning() {
		 
		try {
			System.setProperty("java.awt.headless", "false");
			try {
				Thread.sleep(2000);
			} catch (InterruptedException e) {
			}
			Robot robot = new Robot();
			System.out.println("inside the security warning dialog box");
			Point mouseinfo= MouseInfo.getPointerInfo().getLocation();
			System.out.println(mouseinfo);
			// cordinates of check box //
		//	robot.mouseMove(684,718); //For System IP;- 10.10.223.178
		//	robot.mouseMove(731,647);   //10.200.207.51
			robot.mouseMove(567,555); //10.10.223.190 -- Mahendra Desktop
			log.info("mouse moved to checkbox coridantes");
			robot.delay(1000);
 
			robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);
 
			robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
 
			log.info("mouse clicked on the checkbox");
			robot.delay(1000);
 
			//Click on Run button
			robot.keyPress(KeyEvent.VK_ENTER);
			robot.delay(200);
			robot.keyRelease(KeyEvent.VK_ENTER);
			robot.delay(200);
			
			
			// cordinates of run button //
		//	robot.mouseMove(739,483);
 
			robot.delay(1000);
 
		//	robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);
 
		//	robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
 
			robot.delay(1000);
            log.info("Securtiy warning Popup handled");
		} catch (AWTException e) {
			System.out.println("Exception!");
 
		}
	}
	
	public void securityAlert() {
		WebElement loginFrame=null;
		try {
			loginFrame=driver.findElement(By.xpath("//frame[@name='loginFrame']"));
		}catch(Exception e) {
		}
			if(loginFrame==null) {
			try {
				Robot robot = new Robot();
				Point mouseinfo= MouseInfo.getPointerInfo().getLocation();
				System.out.println(mouseinfo);
			//	robot.mouseMove(858,546);
				robot.mouseMove(859,545);
			//	robot.mouseMove(703,457);  //Mahendra system
				robot.delay(1000);
				robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);
				robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
				System.out.println("Security Alert, In the future. do not show this warning");
			
				robot.keyPress(KeyEvent.VK_ENTER);
			robot.delay(200);
				robot.keyRelease(KeyEvent.VK_ENTER);
				robot.delay(200);
				log.info("Securtity alert popup handled");
			}catch(AWTException e1) {
			System.out.println("Mouse moving failed");
			}		
			
			}
		}
		


	}
