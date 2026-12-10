package org.automatest.course.demos;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.automatest.course.base.BaseTest;
import org.automatest.course.config.ConfigManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Cookie;

@Epic("Section 1: Official Selenium Demo Mastery")
@Feature("Browser Cookies & Web Storage State Management")
@Tag("official-demos")
@Tag("regression")
class CookiesAndStorageTest extends BaseTest {

    @Test
    @DisplayName("Lesson 14: Manage HTTP cookies and HTML5 localStorage state cleanly")
    void shouldManageCookiesAndLocalStorageState() {
        browserBot().navigateTo(ConfigManager.getOfficialDemoUrl() + "/web-form.html");

        Cookie courseCookie = new Cookie.Builder("course_edition", "pure-webdriver-java25")
                .path("/")
                .build();
        driver().manage().addCookie(courseCookie);

        Cookie fetchedCookie = driver().manage().getCookieNamed("course_edition");
        driver().manage().deleteCookieNamed("course_edition");
        Cookie afterDeleteCookie = driver().manage().getCookieNamed("course_edition");

        browserBot().setLocalStorageItem("student_track", "capstone-ready");
        String storedTrack = browserBot().getLocalStorageItem("student_track");
        browserBot().clearLocalStorage();
        String afterClearTrack = browserBot().getLocalStorageItem("student_track");

        assertAll(
                () -> assertNotNull(fetchedCookie),
                () -> assertEquals("pure-webdriver-java25", fetchedCookie.getValue()),
                () -> assertNull(afterDeleteCookie),
                () -> assertEquals("capstone-ready", storedTrack),
                () -> assertNull(afterClearTrack)
        );
    }
}
