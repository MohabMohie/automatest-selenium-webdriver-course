package org.automatest.course.demos;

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
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.WebElement;

@Epic("Section 1: Official Selenium Demo Mastery")
@Feature("Native W3C Shadow DOM Piercing")
@Tag("official-demos")
@Tag("regression")
class ShadowDomTest extends BaseTest {

    @Test
    @DisplayName("Lesson 07: Pierce open Shadow DOM via native WebElement.getShadowRoot()")
    void shouldInteractWithCheckboxInsideOpenShadowRoot() {
        browserBot().navigateTo(ConfigManager.getOfficialDemoUrl() + "/shadowRootPage.html");

        WebElement shadowHost = elementBot().waitForPresent(By.cssSelector("custom-checkbox-element"));
        SearchContext shadowRoot = shadowHost.getShadowRoot();

        WebElement shadowCheckbox = shadowRoot.findElement(By.cssSelector("input[type='checkbox']"));
        assertFalse(shadowCheckbox.isSelected(), "Shadow checkbox should initially be unchecked");

        shadowCheckbox.click();
        assertTrue(shadowCheckbox.isSelected(), "Shadow checkbox should be checked after click");
    }
}
