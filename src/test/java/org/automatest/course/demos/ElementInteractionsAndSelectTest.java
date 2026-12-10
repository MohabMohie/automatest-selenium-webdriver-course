package org.automatest.course.demos;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import java.util.List;
import org.automatest.course.base.BaseTest;
import org.automatest.course.config.ConfigManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

@Epic("Section 1: Official Selenium Demo Mastery")
@Feature("HTML5 Input Controls & Multi-Select Dropdowns")
@Tag("official-demos")
@Tag("regression")
class ElementInteractionsAndSelectTest extends BaseTest {

    @Test
    @DisplayName("Lesson 08: Read and update HTML5 typed inputs on inputs.html")
    void shouldManipulateHtml5Inputs() {
        browserBot().navigateTo(ConfigManager.getOfficialDemoUrl() + "/inputs.html");

        String initialNumber = elementBot().getAttribute(By.name("number_input"), "value");
        elementBot().clearAndType(By.name("email_input"), "student@automatest.org");
        WebElement checkbox = driver().findElement(By.name("checkbox_input"));

        assertAll(
                () -> assertEquals("42", initialNumber),
                () -> assertEquals("student@automatest.org", elementBot().getAttribute(By.name("email_input"), "value")),
                () -> assertTrue(checkbox.isSelected())
        );
    }

    @Test
    @DisplayName("Lesson 09: Automate single and multi-select <select> widgets on formPage.html")
    void shouldHandleSingleAndMultiSelectDropdowns() {
        browserBot().navigateTo(ConfigManager.getOfficialDemoUrl() + "/formPage.html");

        elementBot().selectByValue(By.name("selectomatic"), "four");
        Select singleSelect = new Select(driver().findElement(By.name("selectomatic")));

        Select multiSelect = new Select(driver().findElement(By.id("multi")));
        assertTrue(multiSelect.isMultiple());
        multiSelect.deselectAll();
        multiSelect.selectByVisibleText("Ham");
        multiSelect.selectByValue("onion gravy");

        List<String> chosenTexts = multiSelect.getAllSelectedOptions().stream()
                .map(WebElement::getText)
                .toList();

        assertAll(
                () -> assertEquals("Four", singleSelect.getFirstSelectedOption().getText()),
                () -> assertEquals(List.of("Ham", "Onion gravy"), chosenTexts)
        );
    }
}
