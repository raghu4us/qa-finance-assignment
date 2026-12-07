package pages;

import base.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Page Object for Spliit's "Create expense" form and its "Paid for" split section.
 */
public class ExpenseFormPage extends BasePage {

    private final By titleInput = By.cssSelector("input[placeholder='Monday evening restaurant']");
    private final By amountInput = By.xpath("//label[normalize-space()='Amount']/following::input[1]");
    private final By paidByDropdown = By.xpath("//label[normalize-space()='Paid by']/following::button[@role='combobox'][1]");
    private final By selectNoneButton = By.xpath("//button[normalize-space()='Select none']");

    public ExpenseFormPage(WebDriver driver) {
        super(driver);
    }

    public ExpenseFormPage open(String groupId) {
        driver.get(Config.get("baseUrl") + "/groups/" + groupId + "/expenses/create");
        waitForVisible(titleInput);
        return this;
    }

    public ExpenseFormPage enterTitle(String title) {
        clearAndType(titleInput, title);
        return this;
    }

    public ExpenseFormPage enterAmount(String amount) {
        clearAndType(amountInput, amount);
        return this;
    }

    public ExpenseFormPage selectPaidBy(String name) {
        click(paidByDropdown);
        click(By.xpath("//*[@role='option'][normalize-space()='" + name + "']"));
        return this;
    }

    public ExpenseFormPage untickParticipant(String name) {
        if (isParticipantChecked(name)) {
            click(participantCheckbox(name));
            wait.until(d -> !isParticipantChecked(name));
        }
        return this;
    }

    public ExpenseFormPage selectNoOneInPaidFor() {
        click(selectNoneButton);
        return this;
    }

    public boolean isParticipantChecked(String name) {
        return "true".equals(waitForVisible(participantCheckbox(name)).getAttribute("aria-checked"));
    }

    /** Returns the participant's displayed share in paise (e.g. ₹300.00 -> 30000). */
    public long shareInPaise(String name) {
        Pattern p = Pattern.compile(Pattern.quote(name) + "\\s*\\(₹([\\d,]+)\\.(\\d{2})\\)");
        return wait.until(d -> {
            String labelText = waitForVisible(participantLabel(name)).getText().replaceAll("\\s+", " ").trim();
            Matcher m = p.matcher(labelText);
            if (!m.find()) {
                return null;
            }
            return Long.parseLong(m.group(1).replace(",", "")) * 100 + Long.parseLong(m.group(2));
        });
    }

    /** True when the participant has no calculated share displayed beside their name. */
    public boolean hasNoShare(String name) {
        try {
            return wait.until(d -> {
                String labelText = waitForVisible(participantLabel(name)).getText().trim();
                return labelText.equals(name) && !labelText.contains("₹");
            });
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** True when Spliit marks the participant label with red error styling (text-destructive). */
    public boolean isParticipantHighlightedInRed(String name) {
        try {
            return wait.until(d -> {
                String classes = waitForVisible(participantLabel(name)).getAttribute("class");
                return classes != null && classes.contains("text-destructive");
            });
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean pageShows(String text) {
        try {
            wait.until(d -> pageText().contains(text));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    private static By participantLabel(String name) {
        return By.xpath("//label[starts-with(normalize-space(), '" + name + "')]");
    }

    private static By participantCheckbox(String name) {
        return By.xpath("//label[starts-with(normalize-space(), '" + name + "')]/preceding-sibling::button[@role='checkbox']");
    }
}
