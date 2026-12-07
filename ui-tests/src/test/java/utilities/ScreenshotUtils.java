package utilities;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Captures failure screenshots to target/screenshots/ and Base64 for ExtentReports.
 */
public final class ScreenshotUtils {

    private static final Logger LOG = LogManager.getLogger(ScreenshotUtils.class);
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");
    private static final Path SCREENSHOT_DIR = Paths.get("target", "screenshots");

    private ScreenshotUtils() {
    }

    public static String captureToFile(WebDriver driver, String testName) {
        if (!(driver instanceof TakesScreenshot)) {
            return null;
        }
        try {
            Files.createDirectories(SCREENSHOT_DIR);
            String safeName = testName.replaceAll("[^a-zA-Z0-9._-]", "_");
            Path destination = SCREENSHOT_DIR.resolve(safeName + "_" + LocalDateTime.now().format(TIMESTAMP) + ".png");
            Path source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE).toPath();
            Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING);
            LOG.info("Saved failure screenshot: {}", destination.toAbsolutePath());
            return destination.toAbsolutePath().toString();
        } catch (IOException | RuntimeException e) {
            LOG.warn("Could not save screenshot for {}: {}", testName, e.getMessage());
            return null;
        }
    }

    public static String captureBase64(WebDriver driver) {
        if (!(driver instanceof TakesScreenshot)) {
            return null;
        }
        try {
            return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
        } catch (RuntimeException e) {
            LOG.warn("Could not capture Base64 screenshot: {}", e.getMessage());
            return null;
        }
    }
}
