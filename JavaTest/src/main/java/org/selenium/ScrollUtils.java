package org.selenium;


import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.interactions.WheelInput;

import java.util.Objects;

public class ScrollUtils {

    private ScrollUtils() {
        throw new IllegalStateException("Utility class");
    }

    public static void scrollToElement(WebDriver driver, WebElement element) {
        Objects.requireNonNull(element, "element");
        new Actions(driver).moveToElement(element).perform();
    }

    public static void scrollToElement(WebDriver driver, String xpath) {
        WebElement element = driver.findElement(By.xpath(xpath));
        scrollToElement(driver, element);
    }

    public static void scrollToElementAndClick(WebDriver driver, String xpath) {
        WebElement element = driver.findElement(By.xpath(xpath));
        scrollToElement(driver, element);
        element.click();
    }


    // Scroll o zadany offset pikseli
    public static void scrollByAmount(WebDriver driver, int x, int y) {
        new Actions(driver).scrollByAmount(x, y).perform();
    }

    // Scroll z określonego pochodzenia (viewport)
    public static void scrollFromViewport(WebDriver driver, int xOffset, int yOffset) {
        WheelInput.ScrollOrigin origin = WheelInput.ScrollOrigin.fromViewport();
        new Actions(driver).scrollFromOrigin(origin, xOffset, yOffset).perform();
    }

    // Scroll z pochodzenia opartego na elemencie (np. „podjedź” o 200px poniżej elementu)
    public static void scrollFromElement(WebDriver driver, WebElement element, int xOffset, int yOffset) {
        Objects.requireNonNull(element, "element");
        WheelInput.ScrollOrigin origin = WheelInput.ScrollOrigin.fromElement(element);
        new Actions(driver).scrollFromOrigin(origin, xOffset, yOffset).perform();
    }

    // Do dołu/góry strony przez klawisze (HOME/END) – bez JS
    public static void scrollToBottom(WebDriver driver) {
        driver.switchTo().activeElement(); // upewnij się, że jest fokus
        driver.findElement(By.tagName("body")).sendKeys(Keys.END);
    }

    public static void scrollToTop(WebDriver driver) {
        driver.switchTo().activeElement();
        driver.findElement(By.tagName("body")).sendKeys(Keys.HOME);
    }

    // Stronicowanie
    public static void pageDown(WebDriver driver) {
        driver.findElement(By.tagName("body")).sendKeys(Keys.PAGE_DOWN);
    }

    public static void pageUp(WebDriver driver) {
        driver.findElement(By.tagName("body")).sendKeys(Keys.PAGE_UP);
    }


}
