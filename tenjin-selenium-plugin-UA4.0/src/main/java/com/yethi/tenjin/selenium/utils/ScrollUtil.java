package com.yethi.tenjin.selenium.utils;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

public class ScrollUtil {

	private WebDriver driver;

	public ScrollUtil(WebDriver driver) {
		this.driver = driver;
	}

	/**
	 * Smart scroll method for element or window.
	 *
	 * @param element    The starting WebElement (can be null for window scroll).
	 * @param direction  "up", "down", "left", "right", "top", "bottom"
	 * @param percentage Percentage (0–100) for relative scroll.
	 */
	public boolean smartScroll(WebElement element, String direction, int percentage) {
		String script = """
				function isScrollable(el) {
				  if (!(el instanceof HTMLElement)) return false;
				  const style = getComputedStyle(el);
				  const overflowY = style.overflowY;
				  const overflowX = style.overflowX;
				  const canScrollY = (overflowY === "auto" || overflowY === "scroll") && el.scrollHeight > el.clientHeight;
				  const canScrollX = (overflowX === "auto" || overflowX === "scroll") && el.scrollWidth > el.clientWidth;
				  return canScrollY || canScrollX;
				}

				function findScrollableElement(element) {
				  if (!element) return window;
				  if (isScrollable(element)) return element;
				  const children = element.querySelectorAll("*");
				  for (let child of children) {
				    if (isScrollable(child)) return child;
				  }
				  let parent = element.parentElement;
				  while (parent) {
				    if (isScrollable(parent)) return parent;
				    parent = parent.parentElement;
				  }
				  return window;
				}

				function smartScroll(el, direction, percentage) {
				  const scrollable = findScrollableElement(el);
				  percentage = Math.max(0, Math.min(percentage, 100));

				  if (scrollable === window) {
				    const doc = document.documentElement;
				    const scrollHeight = doc.scrollHeight - window.innerHeight;
				    const scrollWidth = doc.scrollWidth - window.innerWidth;
				    switch (direction) {
				      case "up": window.scrollBy({ top: -(scrollHeight * percentage / 100), behavior: "smooth" }); break;
				      case "down": window.scrollBy({ top: scrollHeight * percentage / 100, behavior: "smooth" }); break;
				      case "left": window.scrollBy({ left: -(scrollWidth * percentage / 100), behavior: "smooth" }); break;
				      case "right": window.scrollBy({ left: scrollWidth * percentage / 100, behavior: "smooth" }); break;
				      case "top": window.scrollTo({ top: 0, behavior: "smooth" }); break;
				      case "bottom": window.scrollTo({ top: doc.scrollHeight, behavior: "smooth" }); break;
				    }
				  } else {
				    const scrollHeight = scrollable.scrollHeight;
				    const scrollWidth = scrollable.scrollWidth ;
				    switch (direction) {
				      case "up": scrollable.scrollBy({ top: -(scrollHeight * percentage / 100), behavior: "smooth" }); break;
				      case "down": scrollable.scrollBy({ top: scrollHeight * percentage / 100, behavior: "smooth" }); break;
				      case "left": scrollable.scrollBy({ left: -(scrollWidth * percentage / 100), behavior: "smooth" }); break;
				      case "right": scrollable.scrollBy({ left: scrollWidth * percentage / 100, behavior: "smooth" }); break;
				      case "top": scrollable.scrollTo({ top: 0, behavior: "smooth" }); break;
				      case "bottom": scrollable.scrollTo({ top: scrollable.scrollHeight, behavior: "smooth" }); break;
				    }
				  }
				}

				smartScroll(arguments[0], arguments[1].toLowerCase(), arguments[2]);
				""";

		((JavascriptExecutor) driver).executeScript(script, element, direction, percentage);
		return true;
	}

	public static void main(String[] args) {

		WebDriver driver = new ChromeDriver();
		driver.get("https://yethi-test.tenjinonline.com/");

		ScrollUtil scrollUtil = new ScrollUtil(driver);

		// Scroll inside a div (child/parent/window fallback)
		WebElement myDiv = driver.findElement(By.xpath(
				"//*[@id=\"root\"]/div[1]/div/div/div/div[2]/div/div[2]/div/div/div/div/div[1]/div/div[2]/div/div"));

		// Scroll whole page to bottom
		scrollUtil.smartScroll(myDiv, "bottom", 100);

	}
}
