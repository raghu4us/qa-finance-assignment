package listeners;

import base.BaseTest;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import reports.ExtentManager;
import utilities.ScreenshotUtils;

import java.util.Arrays;

/**
 * TestNG listener connecting Log4j2 logs, failure screenshots, and ExtentReports.
 */
public class TestListener implements ITestListener {

    private static final Logger LOG = LogManager.getLogger(TestListener.class);

    @Override
    public void onStart(ITestContext context) {
        LOG.info("Starting suite: {}", context.getName());
        ExtentManager.getExtent();
    }

    @Override
    public void onFinish(ITestContext context) {
        LOG.info("Finished suite: {} (Passed: {}, Failed: {}, Skipped: {})",
                context.getName(),
                context.getPassedTests().size(),
                context.getFailedTests().size(),
                context.getSkippedTests().size());
        ExtentManager.flush();
    }

    @Override
    public void onTestStart(ITestResult result) {
        String name = formatTestName(result);
        String description = result.getMethod().getDescription();
        LOG.info("TEST START: {} - {}", name, description != null ? description : "");
        ExtentManager.startTest(name, description);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        LOG.info("TEST PASS: {}", formatTestName(result));
        ExtentTest test = ExtentManager.getTest();
        if (test != null) {
            test.log(Status.PASS, "Test passed");
        }
        ExtentManager.unloadTest();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        Throwable error = result.getThrowable();
        LOG.error("TEST FAIL: {} - {}", formatTestName(result),
                error != null ? error.getMessage() : "Unknown failure", error);

        ExtentTest test = ExtentManager.getTest();
        Object attrBase64 = result.getAttribute("screenshotBase64");
        String base64 = attrBase64 instanceof String ? (String) attrBase64 : null;

        if (base64 == null && result.getInstance() instanceof BaseTest) {
            WebDriver driver = ((BaseTest) result.getInstance()).getDriver();
            if (driver != null) {
                ScreenshotUtils.captureToFile(driver, result.getMethod().getMethodName());
                base64 = ScreenshotUtils.captureBase64(driver);
            }
        }
        if (test != null && base64 != null) {
            test.fail(error, MediaEntityBuilder.createScreenCaptureFromBase64String(base64, "Failure Screenshot").build());
        } else if (test != null) {
            test.fail(error);
        }
        ExtentManager.unloadTest();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        LOG.warn("TEST SKIP: {}", formatTestName(result));
        ExtentTest test = ExtentManager.getTest();
        if (test != null) {
            Throwable cause = result.getThrowable();
            if (cause != null) {
                test.skip(cause);
            } else {
                test.log(Status.SKIP, "Test skipped");
            }
        }
        ExtentManager.unloadTest();
    }

    private static String formatTestName(ITestResult result) {
        String name = result.getMethod().getMethodName();
        Object[] params = result.getParameters();
        if (params != null && params.length > 0) {
            return name + " " + Arrays.toString(params);
        }
        return name;
    }
}
