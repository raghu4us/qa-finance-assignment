package testcases;

import base.BaseTest;
import base.Config;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.CreateGroupPage;
import pages.ExpenseFormPage;
import reports.ExtentManager;
import testdata.TestDataProviders;

import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

/**
 * Automates TC-01, TC-02, and TC-04 from test-cases/manual-test-cases.md.
 */
public class ExpenseTest extends BaseTest {

    private static final Logger LOG = LogManager.getLogger(ExpenseTest.class);
    private String groupId;

    @BeforeMethod(alwaysRun = true)
    public void prepareGroup() {
        String existing = Config.get("spliitGroupId");
        if (existing != null && !existing.isBlank()) {
            groupId = existing.trim();
            LOG.info("Reusing configured Spliit groupId: {}", groupId);
            return;
        }
        groupId = new CreateGroupPage(getDriver())
                .open()
                .createGroup("QA-" + System.currentTimeMillis(), "Indian Rupee (INR)", List.of("John", "Jane", "Jack"));
        LOG.info("Created fresh INR groupId: {}", groupId);
    }

    @Test(dataProvider = "equalSplitScenarios",
            dataProviderClass = TestDataProviders.class,
            description = "TC-01: Equal split shows the correct share for every participant")
    public void equalSplitShowsCorrectShares(String title, String amount, String paidBy,
                                             long expectedSharePaise, long expectedTotalPaise) {
        logStep("Opening Create expense form and entering '" + title + "' for ₹" + amount + " paid by " + paidBy);
        ExpenseFormPage form = new ExpenseFormPage(getDriver()).open(groupId);
        form.enterTitle(title).enterAmount(amount).selectPaidBy(paidBy);

        long john = form.shareInPaise("John");
        long jane = form.shareInPaise("Jane");
        long jack = form.shareInPaise("Jack");

        assertEquals(john, expectedSharePaise, "John's share should be ₹300.00");
        assertEquals(jane, expectedSharePaise, "Jane's share should be ₹300.00");
        assertEquals(jack, expectedSharePaise, "Jack's share should be ₹300.00");
        assertEquals(john + jane + jack, expectedTotalPaise, "All three shares should add up to ₹900.00");
    }

    @Test(description = "TC-02: Unticking a participant recalculates the shares")
    public void untickingParticipantRecalculatesShares() {
        logStep("Opening Create expense form, entering Amount 900, and unticking Jack under Paid for");
        ExpenseFormPage form = new ExpenseFormPage(getDriver()).open(groupId);
        form.enterAmount("900").untickParticipant("Jack");

        assertFalse(form.isParticipantChecked("Jack"), "Jack should be unticked");
        assertTrue(form.hasNoShare("Jack"), "Jack should show no share when unticked");

        long john = form.shareInPaise("John");
        long jane = form.shareInPaise("Jane");

        assertEquals(john, 45000L, "John's share should recalculate to ₹450.00");
        assertEquals(jane, 45000L, "Jane's share should recalculate to ₹450.00");
        assertEquals(john + jane, 90000L, "Remaining shares should still add up to ₹900.00");
    }

    @Test(description = "TC-04: Creating an expense with nobody selected in Paid for is blocked")
    public void selectingNoOneInPaidForShowsValidationError() {
        logStep("Opening Create expense form, selecting Paid by John, and clicking 'Select none'");
        ExpenseFormPage form = new ExpenseFormPage(getDriver()).open(groupId);
        form.enterTitle("Team dinner").enterAmount("900").selectPaidBy("John").selectNoOneInPaidFor();

        assertTrue(form.isParticipantHighlightedInRed("John"), "John should be highlighted in red");
        assertTrue(form.isParticipantHighlightedInRed("Jane"), "Jane should be highlighted in red");
        assertTrue(form.isParticipantHighlightedInRed("Jack"), "Jack should be highlighted in red");
        assertTrue(form.pageShows("The expense must be paid for at least one participant."),
                "Expected validation message not shown: " + form.pageText());
        assertTrue(form.currentUrl().contains("/expenses/create"),
                "User should remain on Create expense form, was: " + form.currentUrl());
    }

    private static void logStep(String message) {
        LOG.info(message);
        if (ExtentManager.getTest() != null) {
            ExtentManager.getTest().info(message);
        }
    }
}
