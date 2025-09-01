package org.selenium;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class WebDriverWaiter {

    private WebDriverWaiter() {}

    private static final Duration DEFAULT = Duration.ofSeconds(10);

    public static WebElement waitForVisibility(WebDriver driver, By locator, Duration timeout) {
        return new WebDriverWait(driver, timeout)
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static WebElement waitForVisibility(WebDriver driver, By locator) {
        return waitForVisibility(driver, locator, DEFAULT);
    }

    public static WebElement waitForVisibility(WebDriver driver, String xPath, Duration timeout) {
        return waitForVisibility(driver, By.xpath(xPath), timeout);
    }

    public static WebElement waitForVisibility(WebDriver driver, String xPath) {
        return waitForVisibility(driver, By.xpath(xPath), DEFAULT);
    }

    public static WebElement waitForVisibilityShortTime(WebDriver driver, String xPath) {
        return waitForVisibility(driver, By.xpath(xPath), DEFAULT);
    }

    public static WebElement waitForVisibilityShortTime(WebDriver driver, By locator) {
        return waitForVisibility(driver, locator, DEFAULT);
    }

    public static WebElement waitForVisibilityAndClick(WebDriver driver, By locator, Duration timeout) {
        WebElement el = new WebDriverWait(driver, timeout)
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
        el.click();
        return el;
    }

    public static WebElement waitForVisibilityAndClick(WebDriver driver, By locator) {
        return waitForVisibilityAndClick(driver, locator, DEFAULT);
    }

    public static WebElement waitForVisibilityAndClick(WebDriver driver, String xPath, Duration timeout) {
        return waitForVisibilityAndClick(driver, By.xpath(xPath), timeout);
    }

    public static WebElement waitForVisibilityAndClick(WebDriver driver, String xPath) {
        return waitForVisibilityAndClick(driver, By.xpath(xPath), DEFAULT);
    }

    public static WebElement waitForVisibilityShortTimeAndClick(WebDriver driver, Duration timeout, String xPath) {
        WebElement el = new WebDriverWait(driver, timeout)
                .until(ExpectedConditions.elementToBeClickable(By.xpath(xPath)));
        el.click();
        return el;
    }

    public static WebElement waitForVisibilityShortTimeAndClick(WebDriver driver, String xPath) {
        return waitForVisibilityAndClick(driver, By.xpath(xPath), DEFAULT);
    }

    public static WebElement waitForVisibilityShortTimeAndClick(WebDriver driver, By locator) {
        return waitForVisibilityAndClick(driver, locator, DEFAULT);
    }

    public static boolean waitForInvisibility(WebDriver driver, By locator, Duration timeout) {
        return new WebDriverWait(driver, timeout)
                .until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    public static boolean waitForInvisibility(WebDriver driver, By locator) {
        return waitForInvisibility(driver, locator, DEFAULT);
    }

    public static boolean waitForInvisibility(WebDriver driver, String xPath, Duration timeout) {
        return waitForInvisibility(driver, By.xpath(xPath), timeout);
    }

    public static boolean waitForInvisibility(WebDriver driver, String xPath) {
        return waitForInvisibility(driver, By.xpath(xPath), DEFAULT);
    }


    public static boolean waitForInvisibility(WebDriver driver, WebElement element, Duration timeout) {
        return new WebDriverWait(driver, timeout)
                .until(ExpectedConditions.invisibilityOf(element));
    }

    public static boolean waitForInvisibility(WebDriver driver, WebElement element) {
        return waitForInvisibility(driver, element, DEFAULT);
    }


    public static WebElement waitForClickable(WebDriver driver, By locator, Duration timeout) {
        return new WebDriverWait(driver, timeout)
                .until(ExpectedConditions.elementToBeClickable(locator));
    }

    public static WebElement waitForClickable(WebDriver driver, By locator) {
        return waitForClickable(driver, locator, DEFAULT);
    }

    public static WebElement waitForClickable(WebDriver driver, String xPath, Duration timeout) {
        return waitForClickable(driver, By.xpath(xPath), timeout);
    }

    public static WebElement waitForClickable(WebDriver driver, String xPath) {
        return waitForClickable(driver, By.xpath(xPath), DEFAULT);
    }

    public static WebElement waitForClickableAndClick(WebDriver driver, By locator, Duration timeout) {
        WebElement el = new WebDriverWait(driver, timeout)
                .until(ExpectedConditions.elementToBeClickable(locator));
        el.click();
        return el;
    }

    public static WebElement waitForClickableAndClick(WebDriver driver, By locator) {
        return waitForClickableAndClick(driver, locator, DEFAULT);
    }

    public static WebElement waitForClickableAndClick(WebDriver driver, String xPath, Duration timeout) {
        return waitForClickableAndClick(driver, By.xpath(xPath), timeout);
    }

    public static WebElement waitForClickableAndClick(WebDriver driver, String xPath) {
        return waitForClickableAndClick(driver, By.xpath(xPath), DEFAULT);
    }

    public static WebElement waitForVisibilityAndSendKeys(WebDriver driver, By locator, String text) {
        WebElement el = new WebDriverWait(driver, DEFAULT)
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
        el.sendKeys(text);
        return el;
    }

    public static WebElement waitForVisibilityAndSendKeys(WebDriver driver, String xpath, String text) {
        return waitForVisibilityAndSendKeys(driver, By.xpath(xpath), text);
    }

}