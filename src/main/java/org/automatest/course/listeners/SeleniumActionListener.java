package org.automatest.course.listeners;

import java.util.Arrays;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.events.WebDriverListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Pure Selenium 4 WebDriverListener decorated via EventFiringDecorator.
 * Emits concise SLF4J audit logs per thread without leaking sensitive credentials.
 */
public class SeleniumActionListener implements WebDriverListener {

    private static final Logger LOG = LoggerFactory.getLogger(SeleniumActionListener.class);

    @Override
    public void beforeGet(WebDriver driver, String url) {
        LOG.info("Navigating to URL: {}", url);
    }

    @Override
    public void beforeFindElement(WebDriver driver, By locator) {
        LOG.debug("Locating element: {}", locator);
    }

    @Override
    public void beforeClick(WebElement element) {
        LOG.info("Clicking element");
    }

    @Override
    public void beforeSendKeys(WebElement element, CharSequence... keysToSend) {
        String preview = keysToSend == null ? "" : Arrays.toString(keysToSend);
        if (preview.length() > 60) {
            preview = preview.substring(0, 60) + "...";
        }
        LOG.debug("Typing keys ({} chars)", preview.length());
    }
}
