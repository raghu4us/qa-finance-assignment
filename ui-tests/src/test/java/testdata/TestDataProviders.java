package testdata;

import org.testng.annotations.DataProvider;

/**
 * TestNG DataProvider supplying test data for TC-01 equal split checks.
 */
public final class TestDataProviders {

    private TestDataProviders() {
    }

    @DataProvider(name = "equalSplitScenarios")
    public static Object[][] equalSplitScenarios() {
        return new Object[][]{
                // title, amount, paidBy, expectedSharePaise, expectedTotalPaise
                {"Team dinner", "900", "John", 30000L, 90000L}
        };
    }
}
