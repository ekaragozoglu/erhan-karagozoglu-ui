package com.insiderone.selenium.driver;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.time.Duration;

import static com.insiderone.selenium.config.BrowserConfig.DEFAULT_TIMEOUT;
import static com.insiderone.selenium.config.BrowserConfig.resolveHeadless;

public final class BrowserDriverFactory {

    private BrowserDriverFactory() {
    }

    public static WebDriver create(String browserName) {
        boolean headless = resolveHeadless();
        WebDriver driver = switch (browserName.toLowerCase()) {
            case "firefox", "ff" -> createFirefox(headless);
            case "chrome", "googlechrome" -> createChrome(headless);
            default -> throw new IllegalArgumentException(
                    "Unsupported browser: " + browserName + ". Use chrome or firefox.");
        };
        if (!headless) {
            driver.manage().window().maximize();
        }
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        driver.manage().timeouts().pageLoadTimeout(DEFAULT_TIMEOUT);
        driver.manage().timeouts().scriptTimeout(DEFAULT_TIMEOUT);
        return driver;
    }

    private static WebDriver createChrome(boolean headless) {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-search-engine-choice-screen");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        if (headless) {
            options.addArguments("--headless=new");
            options.addArguments("--window-size=1920,1080");
        }
        return new ChromeDriver(options);
    }

    private static WebDriver createFirefox(boolean headless) {
        WebDriverManager.firefoxdriver().setup();
        FirefoxOptions options = new FirefoxOptions();
        if (headless) {
            options.addArguments("-headless");
        }
        return new FirefoxDriver(options);
    }
}
