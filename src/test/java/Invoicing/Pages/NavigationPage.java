package Invoicing.Pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utilities.Logs;
import com.aventstack.extentreports.ExtentTest;

public class NavigationPage {
    private WebDriver driver;
    private ExtentTest test;

    // Locators
    private By invoicingMenu = By.xpath("//span[contains(text(),'Invoicing')]");
    private By invoiceTemplatesLink = By.xpath("//span[normalize-space()='Invoice Templates']");

    public NavigationPage(WebDriver driver, ExtentTest test) {
        this.driver = driver;
        this.test = test;
    }

    public void hideBeaconIframe() {
        try {
            ((JavascriptExecutor) driver).executeScript(
                    "let iframe = document.getElementById('produktly-checklist-beacon-iframe505');" +
                            "if(iframe) iframe.style.display='none';"
            );
            Logs.info(test, "iframe hidden successfully");
        } catch (Exception e) {
            Logs.warn(driver, test, "Could not hide iframe: " + e.getMessage());
        }
    }

    public void navigateToInvoiceTemplates() throws InterruptedException {
        Logs.info(test, "Navigating to Invoicing menu");
        Thread.sleep(3000);
        hideBeaconIframe();

        WebElement scrolltoIT = driver.findElement(invoicingMenu);
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", scrolltoIT);
        scrolltoIT.click();
        Logs.info(test, "Clicked on Invoicing menu");

        Thread.sleep(3000);
        driver.findElement(invoiceTemplatesLink).click();
        Logs.info(test, "Navigated to Invoice Templates Page");
    }
}
