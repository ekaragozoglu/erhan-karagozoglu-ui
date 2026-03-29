package com.insiderone.selenium.pages;

import com.insiderone.selenium.config.Urls;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;
import java.util.Locale;

public class HomePage extends BasePage {

    private static final List<By> MAIN_SECTIONS = List.of(
            By.cssSelector("section.homepage-social-proof"),
            By.cssSelector("section.homepage-channels"),
            By.cssSelector("section.homepage-call-to-action")
    );

    public HomePage(WebDriver driver) {
        super(driver);
    }

    @Step("Open Insider One home page")
    public void open() {
        driver.get(Urls.INSIDER_ONE_HOME);
        waitForDocumentReady();
    }

    @Step("Verify Insider One home page is opened")
    public void assertInsiderHomeOpened() {
        String title = driver.getTitle();
        if (!title.toLowerCase(Locale.ROOT).contains("insider")) {
            throw new AssertionError("Expected title to reference Insider, was: " + title);
        }
    }

    @Step("Verify homepage navigation and key blocks are visible")
    public void assertMainBlocksVisible() {
        waitVisible(By.id("navigation"));
        for (By section : MAIN_SECTIONS) {
            waitVisible(section);
        }
    }
}
