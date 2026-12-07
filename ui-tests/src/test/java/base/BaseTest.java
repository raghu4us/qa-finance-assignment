package base;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import utilities.ScreenshotUtils;

/**
 * Manages a fresh, thread-safe WebDriver per test and captures screenshots on failure.
 */
public abstract class BaseTest {

    private static final Logger LOG = LogManager.getLogger(BaseTest.class);
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    public WebDriver getDriver() {
        return DRIVER.get();
    }

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        String browser = Config.get("browser");
        boolean headless = Config.getBoolean("headless");
        String chosen = browser == null ? "chrome" : browser.trim().toLowerCase();
        LOG.info("Launching browser: {} (headless={})", chosen, headless);

        WebDriver webDriver;
        switch (chosen) {
            case "edge":
                EdgeOptions edge = new EdgeOptions();
                edge.addArguments("--window-size=1366,768");
                if (headless) {
                    edge.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage");
                }
                webDriver = new EdgeDriver(edge);
                break;
            case "firefox":
                FirefoxOptions firefox = new FirefoxOptions();
                firefox.addArguments("--width=1366", "--height=768");
                if (headless) {
                    firefox.addArguments("-headless");
                }
                webDriver = new FirefoxDriver(firefox);
                break;
            case "chrome":
                ChromeOptions chrome = new ChromeOptions();
                chrome.addArguments("--window-size=1366,768");
                if (headless) {
                    chrome.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage");
                }
                webDriver = new ChromeDriver(chrome);
                break;
            default:
                throw new IllegalArgumentException("Unsupported browser: " + browser + " (use chrome, edge or firefox)");
        }
        DRIVER.set(webDriver);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        WebDriver webDriver = DRIVER.get();
        if (webDriver != null) {
            try {
                if (result != null && result.getStatus() == ITestResult.FAILURE) {
                    ScreenshotUtils.captureToFile(webDriver, result.getMethod().getMethodName());
                    result.setAttribute("screenshotBase64", ScreenshotUtils.captureBase64(webDriver));
                }
            } finally {
                LOG.info("Closing browser");
                webDriver.quit();
                DRIVER.remove();
            }
        }
    }
}
