package pages;

import base.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Creates a fresh INR group before each test so test runs stay isolated.
 */
public class CreateGroupPage extends BasePage {

    private static final Pattern GROUP_URL = Pattern.compile("/groups/([^/]+)/expenses");

    private final By groupName = By.xpath("//label[normalize-space()='Group name']/following::input[1]");
    private final By currencyDropdown = By.xpath("//label[normalize-space()='Main currency']/following::button[@role='combobox'][1]");
    private final By currencySearchInput = By.cssSelector("input[placeholder='Search currency...']");
    private final By participantInputs = By.cssSelector("input[name^='participants.']");
    private final By createButton = By.xpath("//button[normalize-space()='Create']");

    public CreateGroupPage(WebDriver driver) {
        super(driver);
    }

    public CreateGroupPage open() {
        driver.get(Config.get("baseUrl") + "/groups/create");
        waitForVisible(groupName);
        return this;
    }

    public CreateGroupPage selectCurrency(String currencyLabel) {
        click(currencyDropdown);
        String searchQuery = currencyLabel.replaceAll("\\s*\\([^)]*\\)", "").trim();
        clearAndType(currencySearchInput, searchQuery);
        click(By.xpath("//*[@role='option'][contains(normalize-space(), '" + currencyLabel + "')]"));
        return this;
    }

    public String createGroup(String name, String currency, List<String> participants) {
        clearAndType(groupName, name);
        selectCurrency(currency);
        waitForVisible(participantInputs);
        List<WebElement> inputs = driver.findElements(participantInputs);
        for (int i = 0; i < participants.size() && i < inputs.size(); i++) {
            clearAndType(inputs.get(i), participants.get(i));
        }
        click(createButton);
        wait.waitForUrlMatches(".*/groups/[^/]+/expenses.*");
        Matcher m = GROUP_URL.matcher(driver.getCurrentUrl());
        if (!m.find()) {
            throw new IllegalStateException("Could not read group id from URL: " + driver.getCurrentUrl());
        }
        return m.group(1);
    }
}
