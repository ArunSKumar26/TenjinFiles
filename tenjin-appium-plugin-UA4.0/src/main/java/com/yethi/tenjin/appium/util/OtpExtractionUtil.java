package com.yethi.tenjin.appium.util;

import java.util.LinkedList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebElement;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.InteractsWithApps;
import io.appium.java_client.android.HasNotifications;
import lombok.extern.slf4j.Slf4j;

/**
 * 
 * @author yethi
 *
 */
@Slf4j
public class OtpExtractionUtil {

	/**
	 * To getting the otp from the mobile notification.
	 * 
	 * @param message
	 * @param formattedMessage
	 * @return
	 */
	public static String getOtp(String message, LinkedList<String> formattedMessage) {

		Pattern p = Pattern.compile("\\d+");

		Matcher m = p.matcher(message);

		while (m.find()) {

			if (!formattedMessage.contains(m.group())) {

				if (m.group().length() == 6 || m.group().length() == 4 || m.group().length() == 5) {

					log.debug("The OTP is: " + m.group());

					return m.group();

				}
			}

		}

		return "OTP Not Found";
	}

	/**
	 * To open the notification in mobile to read the message.
	 */
	public static void openNotification(AppiumDriver appiumDriver) {

		((HasNotifications) appiumDriver).openNotifications();

	}

	/**
	 * To getting the formatted message for the otp validation.
	 * 
	 * @param msgFormat
	 * @return
	 */
	private static LinkedList<String> getFormattedMessage(String msgFormat) {

		LinkedList<String> msglist = new LinkedList<>();

		Pattern pattern = Pattern.compile("(.*)\\$\\{[a-zA-Z]+\\}(.*)");

		Matcher matcher = pattern.matcher(msgFormat);

		if (matcher.matches()) {

			String leftOfmatchtext = matcher.group(1).trim();

			String rightOfmatchtext = matcher.group(2).trim();

			if (leftOfmatchtext != null && !leftOfmatchtext.isEmpty()) {

				msglist.add(leftOfmatchtext);

			}

			if (rightOfmatchtext != null && !rightOfmatchtext.isEmpty()) {

				msglist.add(rightOfmatchtext);

			}
		}

		return msglist;
	}

	/**
	 * Message formatting to get the ios otp message.
	 * 
	 * @param otpMessage
	 * @param formattedMsgFormat
	 * @return
	 */
	public static String formatiOSOtpMessage(String otpMessage, LinkedList<String> formattedMsgFormat) {

		String[] splitMessage = otpMessage.split(",");

		for (String msg : splitMessage) {

			if (formattedMsgFormat.size() == 1) {

				if (msg.trim().contains(formattedMsgFormat.get(0))) {

					return msg;

				}
			} else {

				return msg;

			}
		}

		return null;

	}

	/**
	 * To perform the extract otp for the IOS devices.
	 * 
	 * @param msgFormat
	 * @return
	 */
	public static String extractOtpForIosApps(String msgFormat, AppiumDriver appiumDriver) {

		LinkedList<String> formattedMsgFormat = getFormattedMessage(msgFormat);

		String otp = null;
		String otpMessage = null;
		String formattedOtpMessage = null;

		WebElement messageElement = null;

		TestBotPointerActionUtil pointerUtil = new TestBotPointerActionUtil();
		Dimension dimension = appiumDriver.manage().window().getSize();

		int widthCenter = dimension.width / 2;

		boolean otpFound = false;
		long startTime = System.currentTimeMillis();
		long currentTime = startTime;
		String bundleId = null;

		try {
			bundleId = (String) appiumDriver.getCapabilities().getCapability("bundleId");

			if (!StringUtils.isBlank(bundleId)) {
				((InteractsWithApps) appiumDriver).activateApp("com.apple.springboard");
			}

			pointerUtil.performVerticalPointerAction(appiumDriver, widthCenter, widthCenter, 5,
					(int) (dimension.height * 0.75));

			try {
				while (!otpFound && currentTime < startTime + 60000) {

					currentTime = System.currentTimeMillis();

					messageElement = appiumDriver.findElement(By.name("NotificationShortLookView"));

					if (messageElement != null) {

						otpMessage = messageElement.getText();

						formattedOtpMessage = formatiOSOtpMessage(otpMessage, formattedMsgFormat);

						if (formattedOtpMessage != null) {
							otp = getOtp(formattedOtpMessage, formattedMsgFormat);
							otpFound = true;

						}
					}

				}
			} catch (Exception e) {
				log.error("Element not found {} ", e.getMessage());
			}

			if (!StringUtils.isBlank(bundleId)) {
				((InteractsWithApps) appiumDriver).activateApp(bundleId);
			} else {
				pointerUtil.performVerticalPointerAction(appiumDriver, widthCenter, widthCenter,
						(dimension.height - 10), 50);
			}
			Thread.sleep(500);

		} catch (Exception e) {
			log.error("Error occured while handling otp extract.");
			e.printStackTrace();
		}

		return otp;

	}

}
