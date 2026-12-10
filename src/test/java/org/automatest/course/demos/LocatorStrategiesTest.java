package org.automatest.course.demos;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.automatest.course.base.BaseTest;
import org.automatest.course.config.ConfigManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.locators.RelativeLocator;

@Epic("Section 1: Official Selenium Demo Mastery")
@Feature("Core & Relative Locator Strategies")
@Tag("official-demos")
@Tag("regression")
class LocatorStrategiesTest extends BaseTest {

    @Test
    @DisplayName("Lesson 06: Locate elements using ID, CSS, XPath, LinkText, and Selenium 4 RelativeLocator")
    void shouldLocateElementsWithStandardAndRelativeLocators() {
        browserBot().navigateTo(ConfigManager.getOfficialDemoUrl() + "/locators_tests/locators.html");

        WebElement firstNameById = elementBot().waitForVisible(By.id("fname"));
        WebElement femaleRadioByCss = driver().findElement(By.cssSelector("input[name='gender'][value='f']"));
        WebElement officialLink = driver().findElement(By.linkText("Selenium Official Page"));
        WebElement newsletterByXpath = driver().findElement(By.xpath("//input[@name='newsletter']"));

        WebElement inputAboveLastName = driver().findElement(
                RelativeLocator.with(By.tagName("input")).above(By.id("lname"))
        );
        WebElement inputBelowFirstName = driver().findElement(
                RelativeLocator.with(By.tagName("input")).below(By.id("fname"))
        );

        femaleRadioByCss.click();
        newsletterByXpath.click();

        assertAll(
                () -> assertEquals("Jane", firstNameById.getDomProperty("value")),
                () -> assertEquals("fname", inputAboveLastName.getAttribute("id")),
                () -> assertEquals("lname", inputBelowFirstName.getAttribute("id")),
                () -> assertTrue(femaleRadioByCss.isSelected()),
                () -> assertTrue(newsletterByXpath.isSelected()),
                () -> assertEquals("https://www.selenium.dev/", officialLink.getAttribute("href"))
        );
    }
}
