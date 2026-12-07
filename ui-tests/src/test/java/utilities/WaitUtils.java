package utilities;

import base.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.function.Function;

/**
 * Explicit wait helper used across all page objects (no Thread.sleep() anywhere).
 */
public class WaitUtils {

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final Duration timeout;

    public WaitUtils(WebDriver driver) {
        this.driver = driver;
        this.timeout = Duration.ofSeconds(Config.getInt("explicitWaitSeconds", 15));
        this.wait = new WebDriverWait(driver, timeout);
        this.wait.ignoring(StaleElementReferenceException.class);
    }

    public WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    public WebElement waitForClickable(WebElement element) {
        return wait.until(ExpectedConditions.elementToBeClickable(element));
    }

    public boolean waitForUrlMatches(String regex) {
        return wait.until(ExpectedConditions.urlMatches(regex));
    }

    public <T> T until(Function<WebDriver, T> condition) {
        return wait.until(condition);
    }

    public <T> T fluentUntil(Function<WebDriver, T> condition, Duration pollingInterval) {
        return new FluentWait<>(driver)
                .withTimeout(timeout)
                .pollingEvery(pollingInterval)
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class)
                .until(condition);
    }
}
