package org.automatest.course.demos;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.automatest.course.base.BaseTest;
import org.automatest.course.config.ConfigManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

@Epic("Section 1: Official Selenium Demo Mastery")
@Feature("First End-to-End Web Form Automation")
@Tag("official-demos")
@Tag("regression")
class WebFormFirstTest extends BaseTest {

    @Test
    @DisplayName("Lesson 04: Fill and submit official Selenium web-form.html end-to-end")
    void shouldCompleteAndSubmitOfficialWebForm() {
        browserBot().navigateTo(ConfigManager.getOfficialDemoUrl() + "/web-form.html");

        elementBot().clearAndType(By.id("my-text-id"), "Pure Selenium 4.54 on Java 25");
        elementBot().clearAndType(By.name("my-password"), "CleanCode2026!");
        elementBot().clearAndType(By.name("my-textarea"), "Zero ThreadLocal leaks and zero sleeps.");
        elementBot().selectByVisibleText(By.name("my-select"), "Two");

        boolean disabledState = driver().findElement(By.name("my-disabled")).isEnabled();
        String readonlyValue = elementBot().getAttribute(By.name("my-readonly"), "value");

        elementBot().click(By.cssSelector("button[type='submit']"));
        browserBot().waitForUrlContains("submitted-form.html");

        String heading = elementBot().getText(By.tagName("h1"));
        String confirmationMsg = elementBot().getText(By.id("message"));

        assertAll(
                () -> assertFalse(disabledState, "my-disabled input should not be enabled"),
                () -> assertEquals("Readonly input", readonlyValue),
                () -> assertEquals("Form submitted", heading),
                () -> assertEquals("Received!", confirmationMsg)
        );
    }
}
