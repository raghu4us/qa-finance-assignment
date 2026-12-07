package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.Platform;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utilities.WaitUtils;

/**
 * Shared helpers for all Page Objects. Synchronization is handled via WaitUtils.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WaitUtils wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
    }

    protected WebElement waitForVisible(By locator) {
        return wait.waitForVisible(locator);
    }

    protected void click(By locator) {
        wait.waitForClickable(locator).click();
    }

    /** React-controlled inputs ignore clear(), so select all and overwrite instead. */
    protected void clearAndType(By locator, String text) {
        clearAndType(wait.waitForClickable(locator), text);
    }

    protected void clearAndType(WebElement element, String text) {
        wait.waitForClickable(element);
        Keys selectAllModifier = Platform.getCurrent().is(Platform.MAC) ? Keys.COMMAND : Keys.CONTROL;
        element.click();
        element.sendKeys(Keys.chord(selectAllModifier, "a"), Keys.DELETE);
        if (!text.isEmpty()) {
            element.sendKeys(text);
        }
    }

    public String pageText() {
        return driver.findElement(By.tagName("body")).getText().replaceAll("\\s+", " ").trim();
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }
}
