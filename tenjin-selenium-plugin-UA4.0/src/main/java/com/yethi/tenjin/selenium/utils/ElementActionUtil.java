package com.yethi.tenjin.selenium.utils;

import java.awt.AWTException;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.Select;

import com.yethi.tenjin.ArtifactType;
import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.executor.ExecutorActionOutput;

import io.micrometer.common.util.StringUtils;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ElementActionUtil {

	/**
	 * To get the substring index of the given condition
	 * 
	 * @param referenceName
	 * @param reference
	 * @param responseObj
	 * @return
	 */
	public static String getSubStringIndex(String referenceName, String reference, String value) {

		String substringRes = null;

		try {

			String[] strLOck = reference.replaceAll("[^0-9-]+", "").split("-");

			int startIndex = Integer.parseInt(strLOck[0]);

			int endIndex = Integer.parseInt(strLOck[1]) + 1;

			if (startIndex > endIndex || endIndex > value.length()) {

				return substringRes;
			}
			substringRes = value.substring(startIndex, endIndex);

		} catch (Exception e) {

			return substringRes;

		}
		return substringRes;
	}

	/**
	 * 
	 * @param webElement
	 * @param data
	 * @param botaction
	 * @param actionOutput
	 */
	public static String getsubstring(WebElement webElement, String data, ExecutorAction botaction,
			ExecutorActionOutput actionOutput) {

		String textFromApp = null;
		String subString = null;

		try {
			if (webElement.getTagName().equals("li")) {
				textFromApp = webElement.getText();

			} else {
				textFromApp = webElement.getAttribute("value");
			}

			if (textFromApp == null) {
				textFromApp = webElement.getText();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		Integer startIndex = botaction.getIndex() - 1;
		Integer endIndex = botaction.getEndIndex();

		if (startIndex < 0 || (endIndex != null && endIndex > textFromApp.length())) {

			log.info("Invalid substring indexes: " + botaction.getIndex() + ", " + endIndex);
			actionOutput.setResult(ActionResult.F);
			actionOutput.setRemarks("Invalid substring indexes: " + botaction.getIndex() + ", " + endIndex);

		} else {

			if (endIndex == null)
				endIndex = textFromApp.length();

			subString = textFromApp.substring(startIndex, endIndex);

			StepRuntimeValues.setRunTimeValue(botaction.getVariable(), subString);
			actionOutput.setOutput(subString);
		}

		return subString;

	}

	/**
	 * Added for the KeyPress
	 * 
	 * @param webElement
	 * @param data
	 * @param botAction
	 * @param elementClass
	 * @param label
	 * @return
	 */
	public static boolean keyPress(String data, ExecutorAction botAction, WebDriver driver, WebElement webElement) {

		try {
			if (data == null) {
				return false;
			}

			Actions action = new Actions(driver);

			switch (data) {

			case "ARROW_UP":

				action.sendKeys(Keys.ARROW_UP).build().perform();
				break;

			case "ARROW_DOWN":

				action.sendKeys(Keys.ARROW_DOWN).build().perform();

				break;

			case "ARROW_LEFT":

				action.sendKeys(Keys.ARROW_LEFT).build().perform();
				break;

			case "ARROW_RIGHT":

				action.sendKeys(Keys.ARROW_RIGHT).build().perform();
				break;

			case "PAGE_DOWN":

				((JavascriptExecutor) driver).executeScript("document.activeElement.blur();");

				action.sendKeys(Keys.PAGE_DOWN).build().perform();

				break;

			case "PAGE_UP":

				((JavascriptExecutor) driver).executeScript("document.activeElement.blur();");

				action.sendKeys(Keys.PAGE_UP).build().perform();
				break;

			case "PageDown":

				((JavascriptExecutor) driver).executeScript("document.activeElement.blur();");

				action.sendKeys(Keys.PAGE_DOWN).build().perform();
				break;

			case "PageUp":

				((JavascriptExecutor) driver).executeScript("document.activeElement.blur();");

				action.sendKeys(Keys.PAGE_UP).build().perform();
				break;

			case "ENTER":

				action.sendKeys(Keys.ENTER).build().perform();
				break;

			case "ESCAPE":

				action.sendKeys(Keys.ESCAPE).build().perform();
				break;

			default:

				Keys key = getKeyEnum(data);

				webElement.sendKeys(key);

				log.debug("Message : KeyCode pressed successfully" + data);

				break;

			}
		} catch (Exception e) {
			try {

				Robot robot = new Robot();

				Thread.sleep(100);

				switch (data) {

				case "enter":

					robot.keyPress(KeyEvent.VK_ENTER);
					robot.keyRelease(KeyEvent.VK_ENTER);
					break;

				case "spacebar":

					robot.keyPress(KeyEvent.VK_SPACE);
					robot.keyRelease(KeyEvent.VK_SPACE);
					break;

				case "tab":

					robot.keyPress(KeyEvent.VK_TAB);
					robot.keyRelease(KeyEvent.VK_TAB);
					break;

				case "backspace":

					robot.keyPress(KeyEvent.VK_BACK_SPACE);
					robot.keyRelease(KeyEvent.VK_BACK_SPACE);
					break;

				default:

					break;

				}

			} catch (AWTException | InterruptedException e1) {

				log.debug("Message : could not press keycode with code : " + data);
				return false;
			}

		}

		log.debug("Message : KeyCode pressed successfully" + data);
		return true;
	}

	/**
	 * 
	 * @param keyName
	 * @return
	 */
	public static Keys getKeyEnum(String keyName) {

		Keys enumValue = null;

		for (Keys eachKey : Keys.values()) {

			if (eachKey.name().equalsIgnoreCase(keyName)) {

				enumValue = eachKey;

				return enumValue;

			}
		}
		return enumValue;
	}

	/**
	 * 
	 * @param webElement
	 * @param data
	 * @param botaction
	 * @param actionOutput
	 */
	public static boolean regexCompare(WebElement webElement, ExecutorAction botaction,
			ExecutorActionOutput actionOutput) {

		String text = "";

		boolean status = false;
		if (botaction.getElement().getElementClass().equalsIgnoreCase("select")) {

			try {
				Select select = new Select(webElement);

				WebElement option = select.getFirstSelectedOption();

				text = option.getText();

			} catch (Exception e) {

				log.error("issue in identifying text for compare", e.toString());

			}

		} else {

			try {

				text = webElement.getAttribute("value");

				if (text == null) {

					text = webElement.getText();

				}

			} catch (Exception e) {

				log.error("issue in identifying text for compare", e.toString());

			}
		}

		String message = "Text [" + botaction.getData() + "] ";

		Pattern pattern = Pattern.compile(botaction.getData());

		Matcher matcher = pattern.matcher(text);

		try {
			if (!matcher.matches()) {

				message += "did not match " + "[" + text + "]";

				log.info("Message : Text [" + botaction.getData() + "] did not match with [" + text + "]");

				status = false;
			} else {

				message += "matched " + "[" + text + "]";

				log.debug("Message : Text [" + botaction.getData() + "] has matched with element value [" + text + "]");

				status = true;
			}

		} catch (Exception e) {

			log.error("issue in identifying text for compare", e.toString());

		}

		botaction.setAssertActual(text);
		actionOutput.setOutput(text);
		actionOutput.setRemarks(message);
		botaction.setData(botaction.getData());

		return status;
	}

	public static boolean attachFile(WebElement webElement, String data, ExecutorAction botAction) {

		log.info("Performing the Attach Action... ");

		WebElement uploadfile = null;
		try {
			// ARTIFACT
			// ARTIFACT_INPUT
			// ARTIFACT_LOCAL
			// download the s3link file to the local storage and getb the path to process

			if (botAction.getArtifactType() == ArtifactType.ARTIFACT
					|| botAction.getArtifactType() == ArtifactType.ARTIFACT_INPUT
					|| botAction.getArtifactType() == null) {

				String filePath = downloadFileFomS3Link(botAction.getFileLink(), botAction.getFileNameWithType());

				// if (filePath == null)
				data = filePath;

			} else if (ArtifactType.ARTIFACT_LOCAL == botAction.getArtifactType()) {

				// data = "/Users/yethi/Downloads/parsingResult.txt";

			}

			try {

				/**
				 * added for the file upload handling for the different application flows
				 */

				try {

					uploadfile = (webElement.getAttribute("type") != null)
							&& (webElement.getAttribute("type").equals("file")) ? webElement
									: webElement.findElements(By.xpath("input[@type='file'][1]")).get(0);

				} catch (Exception e) {

					// TODO: handle exception
				}

				if (uploadfile == null) {

					uploadfile = webElement.findElements(By.xpath("following::input[@type='file'][1]")).get(0);

				}

				if (uploadfile == null) {

					uploadfile = webElement.findElements(By.xpath("parent::div/preceding::input[@type='file'][1]"))
							.get(0);

				}
				if (uploadfile == null) {

					try {

						uploadfile = webElement.findElement(By.xpath(
								".//label[contains(@class,'btn-outline-primary') and contains(@class,'btn-upload')]/input[1]"));

					} catch (Exception ex) {

						uploadfile = webElement;

					}
				}

			} catch (Exception e) {

				uploadfile = webElement;

			}

			try {

				uploadfile.sendKeys(data);

				return true;

			} catch (Exception e) {

				/**
				 * added robot class for handling the file upload action
				 */

				try {

					StringSelection s = new StringSelection(data);

					Toolkit.getDefaultToolkit().getSystemClipboard().setContents(s, null);

					Thread.sleep(5000);

					webElement.click();

					Robot robot = new Robot();

					Thread.sleep(1000);

					robot.keyPress(KeyEvent.VK_ENTER);

					robot.keyRelease(KeyEvent.VK_ENTER);

					Thread.sleep(1000);

					robot.keyPress(KeyEvent.VK_CONTROL);

					robot.keyPress(KeyEvent.VK_V);

					Thread.sleep(1000);

					robot.keyRelease(KeyEvent.VK_CONTROL);

					robot.keyRelease(KeyEvent.VK_V);

					Thread.sleep(1000);

					robot.keyPress(KeyEvent.VK_ENTER);

					robot.keyRelease(KeyEvent.VK_ENTER);

					robot = null;
					return true;
				} catch (Exception exe) {

					log.error("Unable to upload the file");

					return false;

				} catch (Throwable e2) {
					// TODO: handle exception
				}

			}

		} catch (Exception e) {
			log.info("Exception in the attach file {}", e.getMessage());
			return false;
		}

		return false;

	}

	/**
	 * method to download the file from the s3 link
	 * 
	 * @param downloadLink
	 * @param fileName
	 * @return
	 */

	public static String downloadFileFomS3Link(String downloadLink, String fileName) {

		String downloadDirectory = getArtifactdownloadPath();

		String filePath = null;

		try {

			File directory = new File(downloadDirectory);

			if (!directory.exists()) {

				directory.mkdirs();

			}

			filePath = downloadDirectory + File.separator + fileName;

			URL url = new URL(downloadLink);

			InputStream in = url.openStream();

			FileOutputStream fos = new FileOutputStream(filePath);

			log.info("Downloading from URL...");

			int length;

			byte[] buffer = new byte[1024];

			while ((length = in.read(buffer)) > -1) {

				fos.write(buffer, 0, length);
			}

			fos.close();

			in.close();

			log.info("File downloaded successfully: " + new File(filePath));

			filePath = new File(filePath).getAbsolutePath();

		} catch (IOException ex) {

			ex.printStackTrace();

		}
		return filePath;
	}

	public static String getArtifactdownloadPath() {

		StringBuilder sb = new StringBuilder();

		sb.append(System.getProperty("user.dir"));

		sb.append(File.separator);

		sb.append("FileArtifact");

		return sb.toString();
	}

}
