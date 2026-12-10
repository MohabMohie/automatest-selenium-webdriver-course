package org.automatest.course.demos;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.automatest.course.base.BaseTest;
import org.automatest.course.config.ConfigManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

@Epic("Section 1: Official Selenium Demo Mastery")
@Feature("W3C Actions API & Local/Remote File Upload")
@Tag("official-demos")
@Tag("regression")
class ActionsAndFileUploadTest extends BaseTest {

    @Test
    @DisplayName("Lesson 13A: Perform hover, double-click, context-click, and drag-and-drop on mouse_interaction.html")
    void shouldExecutePointerActionsViaW3cActionsApi() {
        browserBot().navigateTo(ConfigManager.getOfficialDemoUrl() + "/mouse_interaction.html");

        WebElement clickable = elementBot().waitForVisible(By.id("clickable"));
        WebElement hoverBtn = elementBot().waitForVisible(By.id("hover"));
        WebElement draggable = elementBot().waitForVisible(By.id("draggable"));
        WebElement droppable = elementBot().waitForVisible(By.id("droppable"));

        Actions actions = new Actions(driver());

        actions.doubleClick(clickable).perform();
        String afterDoubleClick = elementBot().getText(By.id("click-status"));

        actions.contextClick(clickable).perform();
        String afterContextClick = elementBot().getText(By.id("click-status"));

        actions.moveToElement(hoverBtn).perform();
        String hoverStatus = elementBot().getText(By.id("move-status"));

        actions.dragAndDrop(draggable, droppable).perform();
        String dropStatus = elementBot().getText(By.id("drop-status"));

        assertAll(
                () -> assertEquals("double-clicked", afterDoubleClick),
                () -> assertEquals("context-clicked", afterContextClick),
                () -> assertEquals("hovered", hoverStatus),
                () -> assertEquals("dropped", dropStatus)
        );
    }

    @Test
    @DisplayName("Lesson 13B: Upload a dynamically created file on web-form.html (supports LocalFileDetector on Grid)")
    void shouldUploadTempFileOnOfficialWebForm() throws IOException {
        Path tempUpload = Files.createTempFile("automatest-upload-", ".txt");
        try {
            Files.writeString(tempUpload, "Automatest Pure Selenium Upload Payload", StandardCharsets.UTF_8);

            browserBot().navigateTo(ConfigManager.getOfficialDemoUrl() + "/web-form.html");
            WebElement fileInput = elementBot().waitForPresent(By.name("my-file"));
            fileInput.sendKeys(tempUpload.toAbsolutePath().toString());

            elementBot().click(By.cssSelector("button[type='submit']"));
            browserBot().waitForUrlContains("submitted-form.html");

            String currentUrl = browserBot().getCurrentUrl();
            String message = elementBot().getText(By.id("message"));

            assertAll(
                    () -> assertEquals("Received!", message),
                    () -> assertTrue(currentUrl.contains(tempUpload.getFileName().toString()),
                            "Submitted URL query should include uploaded filename")
            );
        } finally {
            Files.deleteIfExists(tempUpload);
        }
    }
}
