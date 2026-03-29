package com.insiderone.selenium.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.openqa.selenium.support.ui.ExpectedConditions.urlContains;

import static com.insiderone.selenium.config.BrowserConfig.LEVER_API_CARD_TIMEOUT;
import static com.insiderone.selenium.config.Urls.CAREERS_OPEN_ROLES;

public class CareersOpenRolesPage extends BasePage {

    private static final By SEE_ALL_TEAMS = By.cssSelector("a.inso-btn.see-more");
    private static final By QA_CARD_BUTTON = By.cssSelector(
            "#open-roles div[data-department='Quality Assurance'] a.insiderone-icon-cards-grid-item-btn");

    public CareersOpenRolesPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open careers page at open roles section")
    public void openOpenRolesSection() {
        driver.get(CAREERS_OPEN_ROLES);
        waitForDocumentReady();
        waitVisible(By.id("open-roles"));
    }

    @Step("Click See all teams")
    public void clickSeeAllTeams() {
        WebElement btn = waitClickable(SEE_ALL_TEAMS);
        scrollIntoView(btn);
        btn.click();
    }

    @Step("Open Quality Assurance positions on Lever")
    public void openQualityAssurancePositions() {
        WebDriverWait apiWait = new WebDriverWait(driver, LEVER_API_CARD_TIMEOUT);
        WebElement link = apiWait.until(ExpectedConditions.elementToBeClickable(QA_CARD_BUTTON));
        String href = apiWait.until(d -> {
            String h = link.getAttribute("href");
            return h != null && h.contains("jobs.lever.co") ? h : null;
        });
        scrollIntoView(link);
        try {
            link.click();
        } catch (Exception ignored) {
            // Chrome: çerez / overlay tıklamayı keser; Firefox: bazen navigasyon tetiklenmez.
        }
        WebDriverWait navWait = new WebDriverWait(driver, Duration.ofSeconds(12));
        try {
            navWait.until(urlContains("jobs.lever.co"));
        } catch (Exception ignored) {
            driver.get(href);
        }
        waitForDocumentReady();
    }
}
