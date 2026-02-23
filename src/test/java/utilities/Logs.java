package utilities;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import io.qameta.allure.Allure;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import ru.yandex.qatools.ashot.AShot;
import ru.yandex.qatools.ashot.coordinates.WebDriverCoordsProvider;
import ru.yandex.qatools.ashot.shooting.ShootingStrategies;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.OutputType;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.List;
import static utilities.StartupCode.driver;
import static utilities.StartupCode.test;

public class Logs {
    private static Logger Logger() {
        String className = Thread.currentThread().getStackTrace()[3].getClassName();
        return LogManager.getLogger(className);
    }

    private static void attachScreenshot(WebDriver driver, ExtentTest test, String label, String message) {
        try {
            String screenshotPath = Screenshot.takeScreenshot(driver, label);
            String fileName = new File(screenshotPath).getName();
            String relativePath = ".." + File.separator + "screenshots" + File.separator + fileName;

            test.info(MediaEntityBuilder.createScreenCaptureFromPath(relativePath).build());
            File screenshotFile = new File(screenshotPath);

            Allure.step(message, () -> {
                Allure.addAttachment("Screenshot", "image/png", new FileInputStream(screenshotFile), ".png");
            });
        } catch (IOException e) {
            Logs.info(test, "⚠️ Failed to capture screenshot: " + e.getMessage());
        }
    }

    public static void pass(WebDriver driver, ExtentTest test, String message) {
        Logger().info("✅ " + message);
        test.pass("✅ " + message);
        Allure.step("✅ " + message);
        attachScreenshot(driver, test, "pass", "✅ " + message);
    }

    public static void fail(WebDriver driver, ExtentTest test, String message) {
        Logger().error("❌ " + message);
        test.fail("❌ " + message);
        Allure.step("❌ " + message);
        attachScreenshot(driver, test, "fail", "❌ " + message);
    }

    public static void info(ExtentTest test, String message) {
        Logger().info("ℹ️ " + message);
        test.info("ℹ️ " + message);
        Allure.step("ℹ️ " + message);
    }

    public static void warn(WebDriver driver, ExtentTest test, String message) {
        Logger().warn("⚠️ " + message);
        test.warning("⚠️ " + message);
        Allure.step("⚠️ " + message);
        attachScreenshot(driver, test, "warn", "⚠️ " + message);
    }
   }