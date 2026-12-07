package reports;

import base.Config;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Manages the ExtentReports Spark HTML report and thread-local test nodes.
 */
public final class ExtentManager {

    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> CURRENT_TEST = new ThreadLocal<>();

    private ExtentManager() {
    }

    public static synchronized ExtentReports getExtent() {
        if (extent == null) {
            Path reportDir = Paths.get("target", "extent-reports");
            try {
                Files.createDirectories(reportDir);
            } catch (Exception e) {
                throw new IllegalStateException("Could not create extent-reports directory", e);
            }
            ExtentSparkReporter spark = new ExtentSparkReporter(reportDir.resolve("ExtentReport.html").toString());
            spark.config().setTheme(Theme.STANDARD);
            spark.config().setDocumentTitle("Spliit UI Automation Report");
            spark.config().setReportName("Spliit Expense Suite");

            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Application", "Spliit (" + Config.get("baseUrl") + ")");
            extent.setSystemInfo("Browser", Config.get("browser"));
            extent.setSystemInfo("Headless", Config.get("headless"));
            extent.setSystemInfo("Java Version", System.getProperty("java.version"));
        }
        return extent;
    }

    public static ExtentTest startTest(String name, String description) {
        ExtentTest test = getExtent().createTest(name, description);
        CURRENT_TEST.set(test);
        return test;
    }

    public static ExtentTest getTest() {
        return CURRENT_TEST.get();
    }

    public static void unloadTest() {
        CURRENT_TEST.remove();
    }

    public static synchronized void flush() {
        if (extent != null) {
            extent.flush();
        }
    }
}
