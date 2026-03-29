# Insider One — Selenium (case study)

Java **17**, **Selenium 4.27**, **JUnit 5**, **Page Object Model** (no BDD). Tests target **https://insiderone.com/** and **Lever** (`jobs.lever.co/insiderone`).

## Requirements

- JDK 17+
- Maven 3.9+
- Chrome or Firefox installed (drivers resolved via WebDriverManager)

## Run

```bash
chmod +x run_tests.sh
./run_tests.sh              # default: chrome
./run_tests.sh firefox
BROWSER=firefox ./run_tests.sh
HEADLESS=true ./run_tests.sh
```

Or:

```bash
mvn clean test -Dbrowser=chrome
mvn clean test -Dbrowser=firefox
mvn clean test -Dbrowser=chrome -Dheadless=true
mvn clean test -Dbrowser=firefox -Dheadless=true
```

## Allure report

Test run after Allure results are written to `target/allure-results`.

```bash
mvn clean test -Dbrowser=chrome
mvn allure:report
```

Generated static report path: `target/site/allure-maven-plugin/index.html`

To open report with a temporary local server:

```bash
mvn allure:serve
```

Browser is chosen with **`-Dbrowser=chrome|firefox`** or **`BROWSER`** (same values).  
Headless mode is controlled with **`-Dheadless=true|false`** or **`HEADLESS=true|false`** (default: `false`).

In **Firefox**, following an `<a>` to Lever or clicking **Apply** does not always trigger navigation; the code then loads the target URL directly via `href` if the address bar does not change. In **Chrome**, clicks are sometimes blocked by the cookie banner; the same fallback applies.

## What the test does

1. Opens the Insider One home page and checks main sections (`navigation` + key `section.homepage-*` blocks).
2. Opens `careers/#open-roles`, clicks **See all teams**, then opens **Quality Assurance** (waits for Lever API to set the card `href`, see `insiderone-icon-card-main.js`).
3. On Lever, applies the **Istanbul** filter together with **Quality Assurance** (`?team=Quality%20Assurance&location=Istanbul`).
4. **Case study (step 3):** For each job — **Position** title contains “Quality Assurance”, or under the QA team URL filter a clear **QA** role title (e.g. “Software QA Engineer”); **Department** via row text or QA team URL + visible “Quality Assurance” on the page; **Location** contains “Istanbul, Turkey” / “Istanbul, Turkiye”, or short “Istanbul” with `location=Istanbul` in the URL.
5. **Apply:** Clicks the first posting’s Apply link using **Actions** (move + short pause + click), then falls back to a JS click and finally `href` navigation if the job page URL does not load. Then checks that application UI is present (form or email/textarea / application blocks).

## Failure screenshots

If a test fails, a PNG is written under **`target/screenshots/`** (handled by `WebDriverJUnitExtension`).

## Layout

- `com.insiderone.selenium.config` — URLs and matching rules
- `com.insiderone.selenium.pages` — POM: `HomePage`, `CareersOpenRolesPage`, `LeverJobListPage`
- `com.insiderone.selenium.driver` — `BrowserDriverFactory`
- `com.insiderone.selenium.tests` — `InsiderOneCareersE2ETest`, JUnit extension

## Note on locale

Assertions use **`Locale.ROOT`** for case folding so Turkish default locale does not break checks on English titles (e.g. “Insider”).
