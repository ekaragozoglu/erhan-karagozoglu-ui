package com.insiderone.selenium.tests;

import com.insiderone.selenium.config.BrowserConfig;
import com.insiderone.selenium.driver.BrowserDriverFactory;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolutionException;
import org.junit.jupiter.api.extension.ParameterResolver;
import org.junit.jupiter.api.extension.TestExecutionExceptionHandler;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;

public class WebDriverJUnitExtension implements BeforeEachCallback, AfterEachCallback, ParameterResolver,
        TestExecutionExceptionHandler {

    private static final ExtensionContext.Namespace NS =
            ExtensionContext.Namespace.create(WebDriverJUnitExtension.class);
    private static final Object DRIVER_KEY = new Object();

    private WebDriver driver(ExtensionContext context) {
        return (WebDriver) context.getStore(NS).get(DRIVER_KEY);
    }

    @Override
    public void beforeEach(ExtensionContext context) {
        WebDriver driver = BrowserDriverFactory.create(BrowserConfig.resolveBrowserName());
        context.getStore(NS).put(DRIVER_KEY, driver);
    }

    @Override
    public void afterEach(ExtensionContext context) {
        WebDriver driver = driver(context);
        if (driver != null) {
            driver.quit();
            context.getStore(NS).remove(DRIVER_KEY);
        }
    }

    @Override
    public boolean supportsParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {
        return parameterContext.getParameter().getType() == WebDriver.class;
    }

    @Override
    public Object resolveParameter(ParameterContext parameterContext, ExtensionContext extensionContext)
            throws ParameterResolutionException {
        return driver(extensionContext);
    }

    @Override
    public void handleTestExecutionException(ExtensionContext context, Throwable throwable) throws Throwable {
        WebDriver driver = driver(context);
        if (driver instanceof TakesScreenshot takesScreenshot) {
            Path dir = Path.of("target", "screenshots");
            Files.createDirectories(dir);
            String name = "failure-" + Instant.now().toEpochMilli() + "-"
                    + context.getDisplayName().replaceAll("[^a-zA-Z0-9._-]+", "_") + ".png";
            Path file = dir.resolve(name);
            byte[] png = takesScreenshot.getScreenshotAs(OutputType.BYTES);
            Files.write(file, png);
            System.err.println("Screenshot saved: " + file.toAbsolutePath());
        }
        throw throwable;
    }
}
