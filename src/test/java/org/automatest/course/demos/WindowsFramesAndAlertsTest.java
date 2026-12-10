package org.automatest.course.demos;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.automatest.course.base.BaseTest;
import org.automatest.course.config.ConfigManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WindowType;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

@Epic("Section 1: Official Selenium Demo Mastery")
@Feature("IFrames, JavaScript Alerts, and Multi-Window Switching")
@Tag("official-demos")
@Tag("regression")
class WindowsFramesAndAlertsTest extends BaseTest {

    @Test
    @DisplayName("Lesson 10: Switch cleanly into an iframe and back to defaultContent on iframes.html")
    void shouldSwitchIntoIframeAndReturnToDefaultContent() {
        browserBot().navigateTo(ConfigManager.getOfficialDemoUrl() + "/iframes.html");
        String outerHeading = elementBot().getText(By.id("iframe_page_heading"));

        WebDriverWait wait = new WebDriverWait(driver(), ConfigManager.getExplicitWaitDuration());
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(By.id("iframe1")));

        elementBot().clearAndType(By.id("email"), "iframe@automatest.org");
        String typedInsideFrame = elementBot().getAttribute(By.id("email"), "value");

        driver().switchTo().defaultContent();
        String outerHeadingAfterReturn = elementBot().getText(By.id("iframe_page_heading"));

        assertAll(
                () -> assertEquals("This is the heading", outerHeading),
                () -> assertEquals("iframe@automatest.org", typedInsideFrame),
                () -> assertEquals("This is the heading", outerHeadingAfterReturn)
        );
    }

    @Test
    @DisplayName("Lesson 11: Handle synchronous, prompt, and delayed alerts plus new tab switching")
    void shouldHandleAlertsPromptsAndTabs() {
        browserBot().navigateTo(ConfigManager.getOfficialDemoUrl() + "/alerts.html");
        WebDriverWait wait = new WebDriverWait(driver(), ConfigManager.getExplicitWaitDuration());

        elementBot().click(By.id("alert"));
        Alert simpleAlert = wait.until(ExpectedConditions.alertIsPresent());
        String simpleText = simpleAlert.getText();
        simpleAlert.accept();

        elementBot().click(By.id("prompt"));
        Alert promptAlert = wait.until(ExpectedConditions.alertIsPresent());
        promptAlert.sendKeys("Pure WebDriver 4");
        promptAlert.accept();
        String promptResult = elementBot().getText(By.id("text"));

        elementBot().click(By.id("slow-alert"));
        Alert delayedAlert = wait.until(ExpectedConditions.alertIsPresent());
        String slowText = delayedAlert.getText();
        delayedAlert.accept();

        String originalWindow = driver().getWindowHandle();
        driver().switchTo().newWindow(WindowType.TAB);
        String newTabHandle = driver().getWindowHandle();
        browserBot().navigateTo(ConfigManager.getOfficialDemoUrl() + "/web-form.html");
        String newTabTitle = browserBot().getTitle();
        driver().close();
        driver().switchTo().window(originalWindow);

        assertAll(
                () -> assertEquals("cheese", simpleText),
                () -> assertEquals("Pure WebDriver 4", promptResult),
                () -> assertEquals("Slow", slowText),
                () -> assertNotEquals(originalWindow, newTabHandle),
                () -> assertEquals("Web form", newTabTitle)
        );
    }
}
