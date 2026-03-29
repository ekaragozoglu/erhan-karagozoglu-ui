package com.insiderone.selenium.tests;

import com.insiderone.selenium.pages.CareersOpenRolesPage;
import com.insiderone.selenium.pages.HomePage;
import com.insiderone.selenium.pages.LeverJobListPage;
import io.qameta.allure.Allure;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.WebDriver;

@ExtendWith(WebDriverJUnitExtension.class)
class InsiderOneCareersE2ETest {

    @Test
    @DisplayName("Insider One: home, QA careers on Lever (Istanbul), Apply opens Lever application")
    void insiderOneQualityAssuranceCareersFlow(WebDriver driver) {
        HomePage home = new HomePage(driver);
        home.open();
        home.acceptCookiesIfPresent();
        home.assertInsiderHomeOpened();
        home.assertMainBlocksVisible();

        CareersOpenRolesPage careers = new CareersOpenRolesPage(driver);
        careers.openOpenRolesSection();
        careers.acceptCookiesIfPresent();
        careers.clickSeeAllTeams();
        careers.openQualityAssurancePositions();

        LeverJobListPage lever = new LeverJobListPage(driver);
        lever.assertOnLeverHost();
        lever.filterByLocationIstanbul();
        lever.assertJobPostingsPresent();
        lever.assertEachPostingMatchesCaseStudy();

        String windowBefore = driver.getWindowHandle();
        lever.clickApplyOnFirstJob();

        Allure.step("Switch to new tab when Apply opens another window", () -> {
            if (driver.getWindowHandles().size() > 1) {
                for (String h : driver.getWindowHandles()) {
                    if (!h.equals(windowBefore)) {
                        driver.switchTo().window(h);
                        break;
                    }
                }
            }
        });

        lever.assertLeverApplicationFormPage();
    }
}
