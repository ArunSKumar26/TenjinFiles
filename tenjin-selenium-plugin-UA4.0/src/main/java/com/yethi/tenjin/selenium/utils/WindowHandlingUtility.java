package com.yethi.tenjin.selenium.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.openqa.selenium.WebDriver;
import com.yethi.tenjin.Condition;
import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.executor.ExecutorAction;
import com.yethi.tenjin.executor.ExecutorActionOutput;

public class WindowHandlingUtility {

	/**
	 * close window action
	 * 
	 * @param botAction
	 * @return
	 * Deprecated because of condition and data handling
	 */
	@Deprecated
	public static void closeWindow(ExecutorAction botAction, WebDriver driver,
			ExecutorActionOutput executorActionOutput) {

		switch (botAction.getCondition()) {

		case latest:

			closeLatestWindow(botAction, driver, executorActionOutput);
			break;

		case previous:

			closePreviousWindow(botAction, driver, executorActionOutput);
			break;

		case byindex:

			closeWindowByUsingIndex(botAction, driver, executorActionOutput);
			break;

		case next:

			closeNextWindow(botAction, driver, executorActionOutput);
			break;

		default:
			break;
		}

	}
	
	public static void closeWindow02(ExecutorAction botAction, WebDriver driver,
			ExecutorActionOutput executorActionOutput) {
		
		Condition dataCondition = Condition.valueOf(botAction.getData());
		
		switch (dataCondition) {

		case latest:

			closeLatestWindow(botAction, driver, executorActionOutput);
			break;

		case previous:

			closePreviousWindow(botAction, driver, executorActionOutput);
			break;

		case byindex:

			closeWindowByUsingIndex(botAction, driver, executorActionOutput);
			break;

		case next:

			closeNextWindow(botAction, driver, executorActionOutput);
			break;

		default:
			break;
		}

	}

	/**
	 * switch window action
	 * 
	 * @param botAction
	 * @return
	 * @throws InterruptedException
	 * 
	 * Deprecated because of condition and data handling
	 */
	@Deprecated
	public static void switchWindow(ExecutorAction botAction, WebDriver driver,
			ExecutorActionOutput executorActionOutput) {

		switch (botAction.getCondition()) {

		case latest:

			switchLatestWindow(botAction, driver, executorActionOutput);

			break;

		case previous:

			switchPreviousWindow(botAction, driver, executorActionOutput);

			break;

		case byindex:

			switchWindowByUsingIndex(botAction, driver, executorActionOutput);

			break;

		case next:

			switchNextWindow(botAction, driver, executorActionOutput);

			break;

		default:
			break;
		}

	}
	
	
	public static void switchWindow02(ExecutorAction botAction, WebDriver driver,
			ExecutorActionOutput executorActionOutput) {

		Condition dataCondition = Condition.valueOf(botAction.getData());
		
		switch (dataCondition) {

		case latest:

			switchLatestWindow(botAction, driver, executorActionOutput);

			break;

		case previous:

			switchPreviousWindow(botAction, driver, executorActionOutput);

			break;

		case byindex:

			switchWindowByUsingIndex(botAction, driver, executorActionOutput);

			break;

		case next:

			switchNextWindow(botAction, driver, executorActionOutput);

			break;

		default:
			break;
		}

	}

	public static void switchWindowByUsingIndex(ExecutorAction botAction, WebDriver driver,
			ExecutorActionOutput executorActionOutput) {
		try {

			int indexNum = botAction.getIndex() - 1;

			Set<String> windowHandles = driver.getWindowHandles();

			List<String> windowHandlesList = new ArrayList<>(windowHandles);

			if (indexNum >= 0 && indexNum < windowHandlesList.size()) {

				String getWindowByIndex = windowHandlesList.get(indexNum);

				driver.switchTo().window(getWindowByIndex);

				try {

					Thread.sleep(2000);

				} catch (InterruptedException e) {

				}

			} else {

				executorActionOutput.setRemarks("Index not found: Invalid window index");

				executorActionOutput.setResult(ActionResult.F);

			}

			executorActionOutput.setRemarks("switching Window by Index successfully ");

			executorActionOutput.setResult(ActionResult.S);

		} catch (ArrayIndexOutOfBoundsException e) {

			executorActionOutput.setRemarks("Index not found");

			executorActionOutput.setResult(ActionResult.F);

		}
	}

	/**
	 * switch previous
	 * 
	 * @param botAction
	 * @return
	 */
	public static void switchPreviousWindow(ExecutorAction botAction, WebDriver driver,
			ExecutorActionOutput executorActionOutput) {

		try {

			String getCurrentWindow = driver.getWindowHandle();

			Set<String> allWindowHandles = driver.getWindowHandles();

			List<String> windowList = new ArrayList<>(allWindowHandles);

			int windowIndex = windowList.indexOf(getCurrentWindow);

			int num = windowIndex - 1;

			if (num == -1) {

				executorActionOutput.setRemarks("Error occured while switching previous window");

				executorActionOutput.setResult(ActionResult.F);

				return;
			}

			driver.switchTo().window(windowList.get(num));

			Thread.sleep(2000);

			executorActionOutput.setRemarks("switch previous Window successfully ");

			executorActionOutput.setResult(ActionResult.S);

		} catch (Exception e) {

			executorActionOutput.setRemarks("Error occured while switching previous window");

			executorActionOutput.setResult(ActionResult.F);

		}
	}

	/**
	 * switch next window
	 * 
	 * @param botAction
	 * @return
	 */
	public static void switchNextWindow(ExecutorAction botAction, WebDriver driver,
			ExecutorActionOutput executorActionOutput) {

		try {

			String getCurrentWindow = driver.getWindowHandle();

			Set<String> allWindowHandles = driver.getWindowHandles();

			List<String> windowList = new ArrayList<>(allWindowHandles);

			int windowIndex = windowList.indexOf(getCurrentWindow);

			int num = windowIndex + 1;

			if (windowList.size() > 1) {

				num = windowIndex + 1;

			} else {

				num = windowIndex;

			}

			driver.switchTo().window(windowList.get(num));

			Thread.sleep(2000);

			executorActionOutput.setRemarks("switching Next Window successfully ");

			executorActionOutput.setResult(ActionResult.S);

		} catch (ArrayIndexOutOfBoundsException e) {

			executorActionOutput.setRemarks("Index not found");

			executorActionOutput.setResult(ActionResult.F);

		} catch (Exception e) {

			executorActionOutput.setRemarks("Error occured while switching Next Window");

			executorActionOutput.setResult(ActionResult.F);

		}
	}

	/**
	 * To handle window action
	 */

	public static void switchLatestWindow(ExecutorAction botAction, WebDriver driver,
			ExecutorActionOutput executorActionOutput) {

		try {

			Set<String> windowHandles = driver.getWindowHandles();

			List<String> windowHandleList = new ArrayList<>(windowHandles);

			String latestWindowHandle = null;

			for (String latest : windowHandleList) {
				latestWindowHandle = latest;
			}

			driver.switchTo().window(latestWindowHandle);

			Thread.sleep(2000);

			executorActionOutput.setRemarks("switch Latest Window successfully ");

			executorActionOutput.setResult(ActionResult.S);

		} catch (Exception e) {

			executorActionOutput.setRemarks("Error occured while switch Latest Window");

			executorActionOutput.setResult(ActionResult.F);

		}
	}

	/**
	 * close latest window
	 * 
	 * @param botAction
	 * @return
	 */
	public static void closeLatestWindow(ExecutorAction botAction, WebDriver driver,
			ExecutorActionOutput executorActionOutput) {

		try {

			Set<String> windowHandles = driver.getWindowHandles();

			List<String> windowHandleList = new ArrayList<>(windowHandles);

			String mainWindow = driver.getWindowHandle();

			String latestWindowHandle = null;

			for (String latest : windowHandleList) {

				latestWindowHandle = latest;
			}

			driver.switchTo().window(latestWindowHandle);

			Thread.sleep(2000);

			driver.close();

			if (mainWindow.equals(latestWindowHandle)) {

				int winIndex = windowHandleList.indexOf(latestWindowHandle);

				String switchWindow = windowHandleList.get(winIndex - 1);

				driver.switchTo().window(switchWindow);

			} else {

				driver.switchTo().window(mainWindow);

			}

			executorActionOutput.setRemarks("close Latest Window successfully ");

			executorActionOutput.setResult(ActionResult.S);

		} catch (Exception e) {

			executorActionOutput.setRemarks("Error occurred while closing Latest Window");

			executorActionOutput.setResult(ActionResult.F);

		}
	}

	/**
	 * close pervious window
	 * 
	 * @param botAction
	 * @return
	 */
	public static void closePreviousWindow(ExecutorAction botAction, WebDriver driver,
			ExecutorActionOutput executorActionOutput) {

		try {

			String getCurrentWindow = driver.getWindowHandle();

			Set<String> allWindowHandles = driver.getWindowHandles();

			List<String> windowList = new ArrayList<>(allWindowHandles);

			int windowIndex = windowList.indexOf(getCurrentWindow);

			int num = windowIndex - 1;

			String prevWindow = windowList.get(num);

			driver.switchTo().window(prevWindow);

			Thread.sleep(2000);

			driver.close();

			Thread.sleep(2000);

			if (getCurrentWindow.equals(prevWindow)) {

				int winIndex = windowList.indexOf(prevWindow);

				String switchWindow = windowList.get(winIndex - 1);

				driver.switchTo().window(switchWindow);

			} else {

				driver.switchTo().window(windowList.get(windowIndex));
			}

			executorActionOutput.setRemarks("close Previous Window successfully");

			executorActionOutput.setResult(ActionResult.S);

		} catch (Exception e) {

			executorActionOutput.setRemarks("Error occured while close Previous Window");

			executorActionOutput.setResult(ActionResult.F);

		}

	}

	/**
	 * close Next window
	 * 
	 * @param botAction
	 * @return
	 */
	public static void closeNextWindow(ExecutorAction botAction, WebDriver driver,
			ExecutorActionOutput executorActionOutput) {

		try {

			String getCurrentWindow = driver.getWindowHandle();

			Set<String> allWindowHandles = driver.getWindowHandles();

			List<String> windowList = new ArrayList<>(allWindowHandles);

			int windowIndex = windowList.indexOf(getCurrentWindow);

			int num = windowIndex + 1;

			String nextWindow = windowList.get(num);

			driver.switchTo().window(nextWindow);

			Thread.sleep(2000);

			driver.close();

			if (!getCurrentWindow.equals(nextWindow)) {

				driver.switchTo().window(getCurrentWindow);

			} else {

				int nextwindIndex = windowList.indexOf(nextWindow);

				int num1 = nextwindIndex - 1;

				driver.switchTo().window(windowList.get(num1));
			}

			executorActionOutput.setRemarks("close Next Window successfully");

			executorActionOutput.setResult(ActionResult.S);

		} catch (ArrayIndexOutOfBoundsException e) {

			executorActionOutput.setRemarks("Index not found");

			executorActionOutput.setResult(ActionResult.F);

		} catch (Exception e) {

			executorActionOutput.setRemarks("Error occured while close Next Window");

			executorActionOutput.setResult(ActionResult.F);

		}

	}

	/**
	 * close window by using index
	 * 
	 * @param botAction
	 * @return
	 * @throws InterruptedException
	 */
	public static void closeWindowByUsingIndex(ExecutorAction botAction, WebDriver driver,
			ExecutorActionOutput executorActionOutput) {

		try {

			Set<String> windowHandles = driver.getWindowHandles();

			List<String> windowHandlesList = new ArrayList<>(windowHandles);

			int indexNum = botAction.getIndex() - 1;

			if (indexNum >= 0 && indexNum < windowHandlesList.size()) {

				String currWindow = driver.getWindowHandle();

				try {

					String getWindowByIndex = windowHandlesList.get(indexNum);

					driver.switchTo().window(getWindowByIndex);

					Thread.sleep(2000);

					driver.close();

					if (!currWindow.equals(getWindowByIndex)) {

						driver.switchTo().window(currWindow);

					} else {
						int indexNum1 = 0;
						
						if (indexNum > 0) {
							
							 indexNum1 = indexNum - 1;
							 String getPrevWindByIndex = windowHandlesList.get(indexNum1);
							 driver.switchTo().window(getPrevWindByIndex);
						}else {
							Set<String> windowHandlesloc = driver.getWindowHandles();
							driver.switchTo().window(windowHandlesloc.iterator().next());
							
						}

						

						
					}

					Thread.sleep(2000);

				} catch (InterruptedException e) {
					executorActionOutput.setRemarks("Index not found");

					executorActionOutput.setResult(ActionResult.F);

				}

			} else {

				executorActionOutput.setRemarks("Index not found: Invalid window index");

				executorActionOutput.setResult(ActionResult.F);

			}

			executorActionOutput.setRemarks("closing Window by using Index successfully");

			executorActionOutput.setResult(ActionResult.S);

		} catch (ArrayIndexOutOfBoundsException e) {

			executorActionOutput.setRemarks("Index not found");

			executorActionOutput.setResult(ActionResult.F);

		}
	}

}
