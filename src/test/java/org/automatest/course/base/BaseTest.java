package org.automatest.course.base;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import org.automatest.course.bot.BrowserBot;
import org.automatest.course.bot.ElementBot;
import org.automatest.course.config.ConfigManager;
import org.automatest.course.driver.DriverFactory;
import org.automatest.course.listeners.AllureFailureExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.WebDriver;

/**
 * Thread-safe JUnit 6 BaseTest managing per-test WebDriver isolation and Allure environment metadata.
 */
@ExtendWith(AllureFailureExtension.class)
public abstract class BaseTest {

    @BeforeAll
    static void writeAllureEnvironmentMetadata() throws IOException {
        String resultsDir = System.getProperty("allure.results.directory", "target/allure-results");
        Path dirPath = Path.of(resultsDir);
        Files.createDirectories(dirPath);

        Properties env = new Properties();
        env.setProperty("Java.Version", Runtime.version().toString());
        env.setProperty("OS.Name", System.getProperty("os.name", "unknown"));
        env.setProperty("Browser", ConfigManager.getBrowser());
        env.setProperty("Execution.Mode", ConfigManager.getExecutionMode());
        env.setProperty("Headless", String.valueOf(ConfigManager.isHeadless()));
        env.setProperty("Base.URL", ConfigManager.getBaseUrl());
        env.setProperty("Parallel.Threads", String.valueOf(ConfigManager.getThreadCount()));

        Path envFile = dirPath.resolve("environment.properties");
        try (OutputStream out = Files.newOutputStream(envFile)) {
            env.store(out, "Automatest Pure Selenium WebDriver Course Environment");
        }
    }

    @BeforeEach
    void setUpDriver() {
        DriverFactory.initDriver();
    }

    @AfterEach
    void tearDownDriver() {
        DriverFactory.quitDriver();
    }

    protected WebDriver driver() {
        return DriverFactory.getDriver();
    }

    protected ElementBot elementBot() {
        return new ElementBot(driver());
    }

    protected BrowserBot browserBot() {
        return new BrowserBot(driver());
    }
}
