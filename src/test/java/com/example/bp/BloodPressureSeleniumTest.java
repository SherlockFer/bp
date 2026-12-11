package com.example.bp;

import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import static org.junit.jupiter.api.Assertions.assertTrue;

class BloodPressureSeleniumTest {

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage", "--window-size=1280,800", "--disable-gpu");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    void calculatesAllBloodPressureCategories() {
        String baseUrl = System.getProperty("baseUrl", "https://bpcafermin-staging-awffb2ayhka8f9a9.denmarkeast-01.azurewebsites.net");

        assertCategory(baseUrl, "85", "55", "Low Blood Pressure");
        assertCategory(baseUrl, "100", "60", "Ideal Blood Pressure");
        assertCategory(baseUrl, "125", "75", "Pre-High Blood Pressure");
        assertCategory(baseUrl, "150", "85", "High Blood Pressure");
    }

    private void assertCategory(String baseUrl, String systolic, String diastolic, String category) {
        driver.get(baseUrl);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("systolic"))).clear();
        driver.findElement(By.id("systolic")).sendKeys(systolic);
        driver.findElement(By.id("diastolic")).clear();
        driver.findElement(By.id("diastolic")).sendKeys(diastolic);
        driver.findElement(By.cssSelector("button[type='submit']")).click();
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.cssSelector(".mt-2 span"), category));

        String result = (String) ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("return document.querySelector('.mt-2 span').innerText");
        assertTrue(result.equals(category), "Expected " + category + " but got " + result);
    }
}
