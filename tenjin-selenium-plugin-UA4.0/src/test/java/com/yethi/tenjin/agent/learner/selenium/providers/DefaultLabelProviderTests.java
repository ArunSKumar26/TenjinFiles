package com.yethi.tenjin.agent.learner.selenium.providers;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import com.yethi.tenjin.sdk.providers.impl.DefaultLabelProvider;

import io.github.bonigarcia.wdm.WebDriverManager;

@TestInstance(Lifecycle.PER_CLASS)
@TestMethodOrder(OrderAnnotation.class)
class DefaultLabelProviderTests {

	private DefaultLabelProvider labelProvider;

	private WebDriver driver;

	@BeforeAll
	void setup() {
		WebDriverManager.chromedriver().setup();
		driver = new ChromeDriver(new ChromeOptions());

		driver.get("https://tenjin-sample-web-app.netlify.app/");
		driver.manage().window().maximize();
		driver.manage().timeouts().implicitlyWait(Duration.of(10, ChronoUnit.SECONDS));

		labelProvider = new DefaultLabelProvider();
	}

	@ParameterizedTest
	@Order(1)
	@ValueSource(strings = { "text", "date", "datetime-local", "email", "month", "number", "password", "range",
			"search", "tel", "time", "url", "week", "color", "file" })
	void testForElementsWithExplicitLabels(String type) {
		WebElement element = driver.findElement(By.id("element-" + type));
		Optional<String> label = labelProvider.getLabel(element, driver);
		Assertions.assertEquals(type, label.get());
	}

	@Test
	@Order(2)
	void testForExplicitlyLabelledList() {
		driver.findElement(By.linkText("Labels")).click();

		WebElement element = driver.findElement(By.id("explicitlyLabelledList"));
		Optional<String> label = labelProvider.getLabel(element, driver);

		Assertions.assertEquals("Explicitly Labelled List", label.get());
	}

	@Test
	@Order(3)
	void testForExplicitlyLabelledButton() {

		WebElement element = driver.findElement(By.xpath("//input[@value='Explicitly Labelled Button']"));
		Optional<String> label = labelProvider.getLabel(element, driver);

		Assertions.assertEquals("Explicitly Labelled Button", label.get());
	}

	@Test
	@Order(4)
	void testForExplicitlyLabelledButton2() {

		WebElement element = driver.findElement(By.xpath("/html/body/div/div/div/div[1]/div/div[4]/button"));
		Optional<String> label = labelProvider.getLabel(element, driver);

		Assertions.assertEquals("Explicitly Labelled Button 2", label.get());
	}

	@Test
	@Order(5)
	void testForElementsUsingAriaLabelledBy() {

		WebElement element = driver.findElement(By.id("implicit-textbox-1"));
		Optional<String> label = labelProvider.getLabel(element, driver);

		Assertions.assertEquals("Uses aria-labelledby", label.get());
	}

	@Test
	@Order(6)
	void testForElementsUsingTitle() {

		WebElement element = driver.findElement(By.id("implicit-textbox-2"));
		Optional<String> label = labelProvider.getLabel(element, driver);

		Assertions.assertEquals("Labelled by Title", label.get());
	}

	@Test
	@Order(7)
	void testForElementsUsingPlaceholder() {

		WebElement element = driver.findElement(By.id("implicit-textbox-3"));
		Optional<String> label = labelProvider.getLabel(element, driver);

		Assertions.assertEquals("Labelled by Placeholder", label.get());
	}

	@Test
	@Order(8)
	void testForElementsUsingAriaDescribedBy() {

		WebElement element = driver.findElement(By.id("implicit-textbox-4"));
		Optional<String> label = labelProvider.getLabel(element, driver);

		Assertions.assertEquals("Search", label.get());
	}

	@Test
	@Order(9)
	void testForElementsUsingAriaLabel() {

		WebElement element = driver.findElement(By.id("implicit-button-1"));
		Optional<String> label = labelProvider.getLabel(element, driver);

		Assertions.assertEquals("Search", label.get());
	}

	@Test
	@Order(10)
	void testForElementsHavingNothingButName() {
		driver.get("https://yethi-test.tenjinonline.com");

		WebElement element = driver.findElement(By.name("username"));
		Optional<String> label = labelProvider.getLabel(element, driver);
		Assertions.assertEquals("username", label.get());
	}

	@AfterAll
	void teardown() {
		driver.close();
		driver.quit();
	}
}
