package org.automatest.course.listeners;

import io.qameta.allure.Allure;
import io.qameta.allure.AttachmentOptions;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;
import org.automatest.course.driver.DriverFactory;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.logging.LogEntries;
import org.openqa.selenium.logging.LogEntry;
import org.openqa.selenium.logging.LogType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * JUnit Jupiter AfterTestExecutionCallback that captures failure artifacts
 * (PNG screenshot, HTML page source, and browser console logs) BEFORE @AfterEach
 * quits and removes the ThreadLocal WebDriver.
 */
public class AllureFailureExtension implements AfterTestExecutionCallback {

    private static final Logger LOG = LoggerFactory.getLogger(AllureFailureExtension.class);

    @Override
    public void afterTestExecution(ExtensionContext context) {
        if (context.getExecutionException().isEmpty()) {
            return;
        }
        WebDriver driver = DriverFactory.peekDriver();
        if (driver == null) {
            return;
        }
        String testName = context.getDisplayName();
        LOG.error("Test failed [{}]; capturing Allure diagnostic attachments...", testName);

        try {
            if (driver instanceof TakesScreenshot screenshotDriver) {
                byte[] pngBytes = screenshotDriver.getScreenshotAs(OutputType.BYTES);
                Allure.attachment(
                        "Failure Screenshot - " + testName,
                        "image/png",
                        new ByteArrayInputStream(pngBytes),
                        AttachmentOptions.withFileExtension(".png")
                );
            }
        } catch (Exception e) {
            LOG.debug("Could not capture failure screenshot: {}", e.getMessage());
        }

        try {
            String html = driver.getPageSource();
            if (html != null) {
                Allure.attachment(
                        "DOM Page Source - " + testName,
                        "text/html",
                        new ByteArrayInputStream(html.getBytes(StandardCharsets.UTF_8)),
                        AttachmentOptions.withFileExtension(".html")
                );
            }
        } catch (Exception e) {
            LOG.debug("Could not capture failure page source: {}", e.getMessage());
        }

        try {
            LogEntries entries = driver.manage().logs().get(LogType.BROWSER);
            String formatted = entries.getAll().stream()
                    .map(LogEntry::toString)
                    .collect(Collectors.joining(System.lineSeparator()));
            if (!formatted.isBlank()) {
                Allure.attachment(
                        "Browser Console Logs - " + testName,
                        "text/plain",
                        formatted,
                        AttachmentOptions.withFileExtension(".txt")
                );
            }
        } catch (Exception e) {
            LOG.debug("Browser console log capture skipped: {}", e.getMessage());
        }
    }
}
