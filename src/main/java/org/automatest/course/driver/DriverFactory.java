package org.automatest.course.driver;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Semaphore;
import org.automatest.course.config.ConfigManager;
import org.automatest.course.listeners.SeleniumActionListener;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.LocalFileDetector;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.safari.SafariDriver;
import org.openqa.selenium.safari.SafariOptions;
import org.openqa.selenium.support.events.EventFiringDecorator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Thread-safe WebDriver lifecycle factory backed by ThreadLocal.
 * Supports local (Selenium Manager) and remote (Selenium Grid 4) execution
 * across Chrome, Firefox, Edge, and Safari with zero implicit waits.
 */
public final class DriverFactory {

    private static final Logger LOG = LoggerFactory.getLogger(DriverFactory.class);
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> HOLDS_SAFARI_LOCK = ThreadLocal.withInitial(() -> false);
    private static final Semaphore SAFARI_SESSION_LOCK = new Semaphore(1, true);
    private static final Dimension DEFAULT_VIEWPORT = new Dimension(1920, 1080);

    private DriverFactory() {
    }

    public static WebDriver initDriver() {
        if (DRIVER.get() != null) {
            quitDriver();
        }
        String browser = ConfigManager.getBrowser();
        String mode = ConfigManager.getExecutionMode();
        boolean headless = ConfigManager.isHeadless();

        LOG.info("Initializing WebDriver [browser={}, mode={}, headless={}] on thread {}",
                browser, mode, headless, Thread.currentThread().getName());

        WebDriver rawDriver = "remote".equalsIgnoreCase(mode)
                ? createRemoteDriver(browser, headless)
                : createLocalDriver(browser, headless);

        WebDriver decorated = new EventFiringDecorator<>(new SeleniumActionListener()).decorate(rawDriver);
        if ("safari".equalsIgnoreCase(browser) || !headless) {
            decorated.manage().window().setSize(DEFAULT_VIEWPORT);
        }
        DRIVER.set(decorated);
        return decorated;
    }

    public static WebDriver getDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException(
                    "No WebDriver bound to current thread (" + Thread.currentThread().getName()
                    + "). Ensure DriverFactory.initDriver() ran in @BeforeEach.");
        }
        return driver;
    }

    public static WebDriver peekDriver() {
        return DRIVER.get();
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        try {
            if (driver != null) {
                driver.quit();
            }
        } catch (Exception e) {
            LOG.warn("Ignoring error while quitting WebDriver: {}", e.getMessage());
        } finally {
            DRIVER.remove();
            if (Boolean.TRUE.equals(HOLDS_SAFARI_LOCK.get())) {
                HOLDS_SAFARI_LOCK.remove();
                SAFARI_SESSION_LOCK.release();
            }
        }
    }

    private static WebDriver createRemoteDriver(String browser, boolean headless) {
        Capabilities options = switch (browser) {
            case "chrome" -> buildChromeOptions(headless, false);
            case "firefox" -> buildFirefoxOptions(headless);
            case "edge" -> buildEdgeOptions(headless);
            case "safari" -> buildSafariOptions();
            default -> throw new IllegalArgumentException("Unsupported remote browser: " + browser);
        };
        try {
            RemoteWebDriver remoteDriver = new RemoteWebDriver(
                    URI.create(ConfigManager.getGridUrl()).toURL(),
                    options
            );
            remoteDriver.setFileDetector(new LocalFileDetector());
            return remoteDriver;
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Invalid Selenium Grid URL: " + ConfigManager.getGridUrl(), e);
        }
    }

    private static WebDriver createLocalDriver(String browser, boolean headless) {
        return switch (browser) {
            case "chrome" -> createLocalChromeDriver(headless);
            case "firefox" -> new FirefoxDriver(buildFirefoxOptions(headless));
            case "edge" -> new EdgeDriver(buildEdgeOptions(headless));
            case "safari" -> createLocalSafariDriver();
            default -> throw new IllegalArgumentException("Unsupported local browser: " + browser);
        };
    }

    private static WebDriver createLocalChromeDriver(boolean headless) {
        ChromeOptions options = buildChromeOptions(headless, true);
        String explicitDriverPath = System.getProperty("chromeDriverPath",
                System.getenv().getOrDefault("CHROMEDRIVER_PATH", "")).trim();

        if (!explicitDriverPath.isEmpty() && Files.isExecutable(Path.of(explicitDriverPath))) {
            ChromeDriverService service = new ChromeDriverService.Builder()
                    .usingDriverExecutable(new File(explicitDriverPath))
                    .build();
            return new ChromeDriver(service, options);
        }

        boolean isLinux = System.getProperty("os.name", "").toLowerCase().contains("linux");
        Path sysChromium = Path.of("/usr/bin/chromium");
        Path sysChromeDriver = Path.of("/usr/bin/chromedriver");
        Path optGoogleChrome = Path.of("/opt/google/chrome/chrome");
        if (isLinux && !Files.exists(optGoogleChrome)
                && Files.isExecutable(sysChromium)
                && Files.isExecutable(sysChromeDriver)) {
            ChromeDriverService service = new ChromeDriverService.Builder()
                    .usingDriverExecutable(sysChromeDriver.toFile())
                    .build();
            return new ChromeDriver(service, options);
        }

        return new ChromeDriver(options);
    }

    private static ChromeOptions buildChromeOptions(boolean headless, boolean allowLocalBinaryOverride) {
        ChromeOptions options = new ChromeOptions();
        options.setAcceptInsecureCerts(true);
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments(
                "--window-size=1920,1080",
                "--no-sandbox",
                "--disable-dev-shm-usage",
                "--disable-gpu",
                "--remote-allow-origins=*"
        );
        String customUa = System.getProperty("browserUserAgent", "").trim();
        if (!customUa.isEmpty()) {
            options.addArguments("--user-agent=" + customUa);
        }

        if (allowLocalBinaryOverride) {
            String explicitBinary = System.getProperty("chromeBinary",
                    System.getenv().getOrDefault("CHROME_BIN", "")).trim();
            if (!explicitBinary.isEmpty() && Files.isExecutable(Path.of(explicitBinary))) {
                options.setBinary(explicitBinary);
            } else {
                boolean isLinux = System.getProperty("os.name", "").toLowerCase().contains("linux");
                Path optGoogleChrome = Path.of("/opt/google/chrome/chrome");
                Path sysChromium = Path.of("/usr/bin/chromium");
                if (isLinux && !Files.exists(optGoogleChrome) && Files.isExecutable(sysChromium)) {
                    options.setBinary(sysChromium.toFile());
                }
            }
        }
        return options;
    }

    private static FirefoxOptions buildFirefoxOptions(boolean headless) {
        FirefoxOptions options = new FirefoxOptions();
        options.setAcceptInsecureCerts(true);
        if (headless) {
            options.addArguments("-headless");
        }
        options.addArguments("--width=1920", "--height=1080");
        return options;
    }

    private static EdgeOptions buildEdgeOptions(boolean headless) {
        EdgeOptions options = new EdgeOptions();
        options.setAcceptInsecureCerts(true);
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments(
                "--window-size=1920,1080",
                "--no-sandbox",
                "--disable-dev-shm-usage",
                "--disable-gpu"
        );
        return options;
    }

    private static WebDriver createLocalSafariDriver() {
        try {
            SAFARI_SESSION_LOCK.acquire();
            HOLDS_SAFARI_LOCK.set(true);
            return new SafariDriver(buildSafariOptions());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted waiting for Safari single-session lock", e);
        } catch (RuntimeException e) {
            if (Boolean.TRUE.equals(HOLDS_SAFARI_LOCK.get())) {
                HOLDS_SAFARI_LOCK.remove();
                SAFARI_SESSION_LOCK.release();
            }
            throw e;
        }
    }

    private static SafariOptions buildSafariOptions() {
        // Safari does NOT support headless mode; never pass headless capabilities to SafariOptions.
        MutableCapabilities check = new SafariOptions();
        return (SafariOptions) check;
    }
}
