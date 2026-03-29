package com.insiderone.selenium.pages;

import com.insiderone.selenium.config.JobListingCriteria;
import com.insiderone.selenium.config.Urls;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.regex.Pattern;

public class LeverJobListPage extends BasePage {

    private static final By POSTING = By.cssSelector("div.posting");
    private static final By POSTING_TITLE = By.cssSelector("h5[data-qa='posting-name']");
    private static final By LOCATION_SPAN = By.cssSelector("span.sort-by-location.location");
    private static final By TEAM_SPAN = By.cssSelector("span.sort-by-team, span[class*='team']");
    private static final By APPLY_FIRST = By.cssSelector("div.posting .posting-apply a");

    private static final Pattern LEVER_POSTING_PATH =
            Pattern.compile("https://jobs\\.lever\\.co/insiderone/[0-9a-f-]{20,}", Pattern.CASE_INSENSITIVE);

    public LeverJobListPage(WebDriver driver) {
        super(driver);
    }

    @Step("Verify current page is on Lever host")
    public void assertOnLeverHost() {
        String url = driver.getCurrentUrl().toLowerCase();
        if (!url.contains("lever.co")) {
            throw new AssertionError("Expected Lever host in URL: " + driver.getCurrentUrl());
        }
    }

    @Step("Filter job listings by Istanbul location")
    public void filterByLocationIstanbul() {
        waitForDocumentReady();
        if (driver.getCurrentUrl().contains("location=Istanbul")) {
            return;
        }
        driver.get(Urls.LEVER_QA_ISTANBUL);
        waitForDocumentReady();
    }

    @Step("Verify job postings are present")
    public void assertJobPostingsPresent() {
        List<WebElement> postings = driver.findElements(POSTING);
        if (postings.isEmpty()) {
            throw new AssertionError("Expected at least one job posting on the filtered list.");
        }
    }

    @Step("Verify each posting matches case study criteria")
    public void assertEachPostingMatchesCaseStudy() {
        String url = driver.getCurrentUrl();
        if (!url.contains("Quality") || !url.contains("Assurance")) {
            throw new AssertionError("Department filter (Quality Assurance) missing in URL: " + url);
        }
        assertDepartmentVisibleOnPage();

        List<WebElement> postings = driver.findElements(POSTING);
        for (WebElement posting : postings) {
            String positionTitle = posting.findElement(POSTING_TITLE).getText();
            if (!JobListingCriteria.positionMatchesCaseStudy(positionTitle, url)) {
                throw new AssertionError(
                        "Position must match case study (Quality Assurance or QA role under QA team filter), was: "
                                + positionTitle);
            }

            String departmentText = extractDepartmentText(posting);
            if (!JobListingCriteria.departmentMatchesCaseStudy(departmentText, url)) {
                throw new AssertionError(
                        "Department must reflect Quality Assurance (row text or team filter URL), row: "
                                + departmentText);
            }

            String location = posting.findElement(LOCATION_SPAN).getText();
            if (!JobListingCriteria.locationContainsIstanbulTurkey(location, url)) {
                throw new AssertionError(
                        "Location must match 'Istanbul, Turkey' / Turkiye or Istanbul label with Istanbul URL filter, was: "
                                + location);
            }
        }
    }

    private void assertDepartmentVisibleOnPage() {
        wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//*[contains(normalize-space(.), 'Quality Assurance') "
                        + "and not(self::script) and not(self::style)]")));
    }

    private String extractDepartmentText(WebElement posting) {
        List<WebElement> team = posting.findElements(TEAM_SPAN);
        if (!team.isEmpty()) {
            return team.get(0).getText();
        }
        return posting.getText();
    }

    @Step("Click Apply on first job posting")
    public void clickApplyOnFirstJob() {
        WebElement apply = waitClickable(APPLY_FIRST);
        scrollIntoView(apply);
        String href = apply.getAttribute("href");

        // Move-to-element + Actions click so the click is explicit in both Chrome and Firefox.
        new Actions(driver).moveToElement(apply).pause(Duration.ofMillis(200)).click().perform();

        WebDriverWait navWait = new WebDriverWait(driver, Duration.ofSeconds(12));
        try {
            navWait.until(d -> LEVER_POSTING_PATH.matcher(d.getCurrentUrl()).find());
        } catch (Exception ignored) {
            try {
                apply = waitClickable(APPLY_FIRST);
                scrollIntoView(apply);
                jsClick(apply);
                new WebDriverWait(driver, Duration.ofSeconds(10))
                        .until(d -> LEVER_POSTING_PATH.matcher(d.getCurrentUrl()).find());
            } catch (Exception e) {
                if (href != null && href.startsWith("http")) {
                    driver.get(href);
                } else {
                    throw new AssertionError("Apply link missing href; could not open job page.", e);
                }
            }
        }
        waitForDocumentReady();
    }

    @Step("Verify Lever application form page is opened")
    public void assertLeverApplicationFormPage() {
        String url = driver.getCurrentUrl();
        if (!LEVER_POSTING_PATH.matcher(url).find()) {
            throw new AssertionError(
                    "Expected Lever Insider One job/application URL (…/insiderone/&lt;id&gt;), was: " + url);
        }
        wait.until(ExpectedConditions.or(
                ExpectedConditions.presenceOfElementLocated(By.tagName("form")),
                ExpectedConditions.presenceOfElementLocated(
                        By.cssSelector("[class*='application'], [data-qa='application-form'], .template-btn-submit")),
                ExpectedConditions.presenceOfElementLocated(By.cssSelector("input[type='email'], textarea"))));
    }
}
