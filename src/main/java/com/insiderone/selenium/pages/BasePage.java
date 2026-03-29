package com.insiderone.selenium.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static com.insiderone.selenium.config.BrowserConfig.DEFAULT_TIMEOUT;

public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, DEFAULT_TIMEOUT);
    }

    protected void waitForDocumentReady() {
        wait.until(d -> ((JavascriptExecutor) d).executeScript("return document.readyState").equals("complete"));
    }

    protected WebElement waitVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    @Step("Accept cookie banner if present")
    public void acceptCookiesIfPresent() {
        Duration shortWait = Duration.ofSeconds(8);
        WebDriverWait w = new WebDriverWait(driver, shortWait);
        try {
            WebElement accept = w.until(ExpectedConditions.elementToBeClickable(By.id("wt-cli-accept-all-btn")));
            accept.click();
            return;
        } catch (Exception ignored) {
        }
        try {
            WebElement legacy = w.until(ExpectedConditions.elementToBeClickable(By.id("cookie-law-info-bar")));
            legacy.click();
        } catch (Exception ignored) {
        }
    }

    protected void scrollIntoView(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", element);
    }

    protected void jsClick(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }
}
