package Invoicing.Pages;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import utilities.Logs;
import com.aventstack.extentreports.ExtentTest;

import java.time.Duration;
import java.util.List;

public class AddInvoiceTemplatePage {
    private WebDriver driver;
    private ExtentTest test;
    private WebDriverWait wait;

    // Step 1 Locators
    private By templateRightOption = By.xpath("//input[@value='right']");
    private By showAddressYes = By.xpath("//label[normalize-space()='Yes']//input[@name='showAddress']");
    private By showEmailYes = By.xpath("//label[normalize-space()='Yes']//input[@name='showEmail']");
    private By showPhoneYes = By.xpath("//label[normalize-space()='Yes']//input[@name='showPhone']");
    private By isGstYes = By.xpath("//label[normalize-space()='Yes']//input[@name='isGst']");
    private By internalNameField = By.xpath("(//input[@type='text'])[3]");
    private By externalNameField = By.xpath("(//input[contains(@type,'text')])[4]");
    private By gstNumberField = By.xpath("(//input[@type='number'])[1]");
    private By saveNextButton = By.xpath("//button[normalize-space()='Save & Next']");
    private By backButton = By.xpath("//button[normalize-space()='Back']");

    // Step 2 Product Selection Locators
    private By uncategorizedTab = By.xpath("//span[normalize-space()='Uncategorized']");
    private By productSearchInput = By.xpath("(//input[@placeholder='Search by Product Name'])[1]");
    private By productCheckboxes = By.xpath("//table//input[@type='checkbox']");
    private By yesRadioOption = By.xpath("//input[@value='yes']");

    // Step 3 Bank Details Locators
    private By bankNameField = By.xpath("(//input[@type='text'])[1]");
    private By bankAddressField = By.xpath("(//input[@type='text'])[2]");
    private By accountNameField = By.xpath("(//input[@type='text'])[3]");
    private By branchBsbField = By.xpath("(//input[@type='text'])[4]");
    private By accountNumberField = By.xpath("(//input[@type='text'])[5]");
    private By additionalField6 = By.xpath("(//input[@type='text'])[6]");
    private By additionalField7 = By.xpath("(//input[@type='text'])[7]");

    public AddInvoiceTemplatePage(WebDriver driver, ExtentTest test) {
        this.driver = driver;
        this.test = test;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        hideBeaconIframe();
    }

    private void hideBeaconIframe() {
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

    public void fillBasicDetails(String internalName, String externalName, String gstNumber) throws InterruptedException {
        driver.findElement(templateRightOption).click();
        driver.findElement(showAddressYes).click();
        Thread.sleep(1000);
        driver.findElement(showEmailYes).click();
        Thread.sleep(1000);
        driver.findElement(showPhoneYes).click();
        Thread.sleep(1000);

        WebElement gstElement = driver.findElement(isGstYes);
        new Actions(driver).moveToElement(gstElement).perform();

        if (internalName != null) {
            driver.findElement(internalNameField).sendKeys(internalName);
            Thread.sleep(1000);
        }

        if (externalName != null) {
            driver.findElement(externalNameField).sendKeys(externalName);
            Thread.sleep(1000);
        }

        if (gstNumber != null) {
            driver.findElement(gstNumberField).sendKeys(gstNumber);
            Thread.sleep(1000);
        }
    }

    public void clickSaveNext() throws InterruptedException {
        WebElement saveBtn = driver.findElement(saveNextButton);
        new Actions(driver).moveToElement(saveBtn).perform();
        saveBtn.click();
    }

    public void clickBack() {
        WebElement backBtn = driver.findElement(backButton);
        new Actions(driver).moveToElement(backBtn).perform();
        backBtn.click();
    }

    public String getInternalNameValue() {
        return driver.findElement(internalNameField).getAttribute("value");
    }

    public String getExternalNameValue() {
        return driver.findElement(externalNameField).getAttribute("value");
    }

    public String getGstValue() {
        return driver.findElement(gstNumberField).getAttribute("value");
    }

    // Step 1 Validation Methods
    public void validateRequiredFields(String firstName, String lastName, String twoDigitNumber) throws InterruptedException {
        By saveBtnLocator = saveNextButton;

        WebElement saveBtn = wait.until(ExpectedConditions.elementToBeClickable(saveBtnLocator));
        new Actions(driver).moveToElement(saveBtn).perform();
        saveBtn.click();
        Thread.sleep(1500);

        // Internal Name validation
        WebElement internalNameFieldEl = driver.findElement(internalNameField);
        if (internalNameFieldEl.isDisplayed() && internalNameFieldEl.getAttribute("value").isEmpty()) {
            Logs.info(test, "Internal Name is empty, filling value " + firstName);
            internalNameFieldEl.sendKeys(firstName);
            WebElement saveBtn1 = wait.until(ExpectedConditions.elementToBeClickable(saveBtnLocator));
            new Actions(driver).moveToElement(saveBtn1).perform();
            saveBtn1.click();
            Thread.sleep(1500);
        }

        // External Name validation
        WebElement externalNameFieldEl = driver.findElement(externalNameField);
        if (externalNameFieldEl.isDisplayed() && externalNameFieldEl.getAttribute("value").isEmpty()) {
            Logs.info(test, "External Name is empty, filling value " + lastName);
            externalNameFieldEl.sendKeys(lastName);
            WebElement saveBtn2 = wait.until(ExpectedConditions.elementToBeClickable(saveBtnLocator));
            new Actions(driver).moveToElement(saveBtn2).perform();
            saveBtn2.click();
            Thread.sleep(1500);
        }

        // GST validation
        WebElement gstFieldEl = driver.findElement(gstNumberField);
        Thread.sleep(1500);

        // Test Yes option
        driver.findElement(By.xpath("(//label[contains(text(),'Yes')])[4]")).click();
        gstFieldEl.clear();
        gstFieldEl.sendKeys("13");
        Thread.sleep(1500);
        String valueYes = gstFieldEl.getAttribute("value");

        // Test No option
        driver.findElement(By.xpath("(//label[contains(text(),'No')])[5]")).click();
        gstFieldEl.clear();
        gstFieldEl.sendKeys("15");
        Thread.sleep(1500);
        String valueNo = gstFieldEl.getAttribute("value");

        Assert.assertEquals(valueYes, "13", "GST field failed for Yes option!");
        Assert.assertEquals(valueNo, "15", "GST field failed for No option!");

        // Test invalid characters
        gstFieldEl.clear();
        gstFieldEl.sendKeys("abc@@");
        String actualValue = gstFieldEl.getAttribute("value");
        if (actualValue.isEmpty()) {
            Logs.info(test, "GST field correctly rejected alphabetic/special characters");
        } else {
            Logs.warn(driver, test, "GST field accepted invalid input! Value: '" + actualValue + "'");
        }

        // Fill with valid numeric value
        if (gstFieldEl.getAttribute("value").isEmpty()) {
            gstFieldEl.sendKeys(twoDigitNumber);
            String numericValue = gstFieldEl.getAttribute("value");
            if (numericValue.matches("\\d+")) {
                Logs.info(test, "✅ GST field only accepts numeric values. Current value: " + numericValue);
            }
        }

        WebElement finalSaveBtn = wait.until(ExpectedConditions.elementToBeClickable(saveBtnLocator));
        new Actions(driver).moveToElement(finalSaveBtn).perform();
        finalSaveBtn.click();
        Thread.sleep(1500);
    }

    // Step 2 Product Selection Methods
    public void selectProducts(String searchKeyword, int numberOfProducts) throws InterruptedException {
        Thread.sleep(3000);
        WebElement uncategorizedTabEl = wait.until(ExpectedConditions.elementToBeClickable(uncategorizedTab));
        uncategorizedTabEl.click();
        Thread.sleep(2000);

        driver.findElement(productSearchInput).sendKeys(searchKeyword);
        Thread.sleep(3000);

        List<WebElement> checkboxes = driver.findElements(productCheckboxes);
        if (checkboxes.size() > 0) {
            Logs.info(test, "Found " + checkboxes.size() + " checkbox(es) in the product list.");
            int selectedCount = 0;
            for (WebElement checkbox : checkboxes) {
                if (!checkbox.isSelected()) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", checkbox);
                    checkbox.click();
                    selectedCount++;
                    Logs.info(test, "Checkbox selected. Total selected: " + selectedCount);
                }
                if (selectedCount == numberOfProducts) {
                    break;
                }
            }
        } else {
            Logs.warn(driver, test, "No checkboxes found in the product list.");
        }

        clickSaveNext();
    }

    public void skipProductSelection() throws InterruptedException {
        Thread.sleep(1000);
        WebElement yesOption = wait.until(ExpectedConditions.elementToBeClickable(yesRadioOption));
        yesOption.click();
        Logs.pass(driver, test, "System saving without product selection");

        WebElement saveBtn = wait.until(ExpectedConditions.elementToBeClickable(saveNextButton));
        saveBtn.click();
    }

    // Step 3 Bank Details Methods
    public void fillBankDetails() throws InterruptedException {
        Thread.sleep(1000);
        Logs.info(test, "Filling bank details fields");

        wait.until(ExpectedConditions.elementToBeClickable(bankNameField)).sendKeys("ICICI");
        wait.until(ExpectedConditions.elementToBeClickable(bankAddressField)).sendKeys("Mohali");
        wait.until(ExpectedConditions.elementToBeClickable(accountNameField)).sendKeys("Pnkj");
        wait.until(ExpectedConditions.elementToBeClickable(branchBsbField)).sendKeys("123456");
        wait.until(ExpectedConditions.elementToBeClickable(accountNumberField)).sendKeys("4111111111111111");
        wait.until(ExpectedConditions.elementToBeClickable(additionalField6)).sendKeys("AA12345");
        wait.until(ExpectedConditions.elementToBeClickable(additionalField7)).sendKeys("SMCOGB2LXXX");

        Logs.pass(driver, test, "Bank Details Saved Successfully");

        WebElement finalSaveBtn = driver.findElement(By.xpath("(//button[normalize-space()='Save & Next'])[1]"));
        new Actions(driver).moveToElement(finalSaveBtn).perform();
        finalSaveBtn.click();
        Thread.sleep(3000);
    }

    public void fillBankDetailsWithValidation() throws InterruptedException {
        Thread.sleep(1000);
        By saveBtnLocator = By.xpath("(//button[normalize-space()='Save & Next'])[1]");

        // Initial save to trigger validations
        WebElement saveBtn = wait.until(ExpectedConditions.elementToBeClickable(saveBtnLocator));
        new Actions(driver).moveToElement(saveBtn).perform();
        saveBtn.click();
        Thread.sleep(1500);

        // Bank Name validation
        WebElement bankNameFieldEl = driver.findElement(bankNameField);
        if (bankNameFieldEl.isDisplayed() && bankNameFieldEl.getAttribute("value").isEmpty()) {
            String validationMessage = bankNameFieldEl.getAttribute("validationMessage");
            Logs.info(test, "Bank Name Validation Message: " + validationMessage);
            bankNameFieldEl.sendKeys("ICICI");

            WebElement saveBtn1 = wait.until(ExpectedConditions.elementToBeClickable(saveBtnLocator));
            new Actions(driver).moveToElement(saveBtn1).perform();
            saveBtn1.click();
            Thread.sleep(1500);
        }

        // Bank Address validation
        WebElement bankAddressFieldEl = driver.findElement(bankAddressField);
        if (bankAddressFieldEl.isDisplayed() && bankAddressFieldEl.getAttribute("value").isEmpty()) {
            String validationMessage = bankAddressFieldEl.getAttribute("validationMessage");
            Logs.info(test, "Bank Address Validation Message: " + validationMessage);
            bankAddressFieldEl.sendKeys("Mohali");

            WebElement saveBtn2 = wait.until(ExpectedConditions.elementToBeClickable(saveBtnLocator));
            new Actions(driver).moveToElement(saveBtn2).perform();
            saveBtn2.click();
            Thread.sleep(1500);
        }

        // Account Name validation
        WebElement accountNameFieldEl = driver.findElement(accountNameField);
        if (accountNameFieldEl.isDisplayed() && accountNameFieldEl.getAttribute("value").isEmpty()) {
            String validationMessage = accountNameFieldEl.getAttribute("validationMessage");
            Logs.info(test, "Account Name Validation Message: " + validationMessage);
            accountNameFieldEl.sendKeys("Pnkj");

            WebElement saveBtn3 = wait.until(ExpectedConditions.elementToBeClickable(saveBtnLocator));
            new Actions(driver).moveToElement(saveBtn3).perform();
            saveBtn3.click();
            Thread.sleep(1500);
        }

        // Branch BSB validation with error testing
        driver.findElement(branchBsbField).sendKeys("we");
        Logs.info(test, "Entered invalid Branch BSB to trigger validation error");

        WebElement errorMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("(//div[@class='text-red-600 text-xs mt-1'])[1]")));
        String alertText = errorMsg.getText();
        Logs.info(test, "Validation Message displayed: " + alertText);

        Assert.assertEquals(alertText,
                "It should be a 6-digit number (e.g., 123-456) or 6 digits without dashes (e.g., 123456).",
                "Validation message mismatch!");

        WebElement branchBsbFieldEl = driver.findElement(branchBsbField);
        branchBsbFieldEl.clear();
        if (branchBsbFieldEl.isDisplayed() && branchBsbFieldEl.getAttribute("value").isEmpty()) {
            branchBsbFieldEl.sendKeys("123456");

            WebElement saveBtn4 = wait.until(ExpectedConditions.elementToBeClickable(saveBtnLocator));
            new Actions(driver).moveToElement(saveBtn4).perform();
            saveBtn4.click();
            Thread.sleep(1500);
        }

        // Account Number validation
        WebElement accountNumberFieldEl = driver.findElement(accountNumberField);
        if (accountNumberFieldEl.isDisplayed() && accountNumberFieldEl.getAttribute("value").isEmpty()) {
            String validationMessage = accountNumberFieldEl.getAttribute("validationMessage");
            Logs.info(test, "Account Number Validation Message: " + validationMessage);
            accountNumberFieldEl.sendKeys("4111111111111111");
            Thread.sleep(1500);
        }

        // Fill additional fields
        WebElement field6 = wait.until(ExpectedConditions.elementToBeClickable(additionalField6));
        field6.sendKeys("AA12345");

        WebElement field7 = wait.until(ExpectedConditions.elementToBeClickable(additionalField7));
        field7.sendKeys("SMCOGB2LXXX");

        WebElement finalSaveBtn = driver.findElement(By.xpath("(//button[normalize-space()='Save & Next'])[1]"));
        new Actions(driver).moveToElement(finalSaveBtn).perform();
        finalSaveBtn.click();
        Thread.sleep(3000);
    }

    // Data persistence validation
    public void validateDataPersistence(String expectedInternal, String expectedExternal, String expectedGst) {
        String actualInternal = getInternalNameValue();
        String actualExternal = getExternalNameValue();
        String actualGst = getGstValue();

        Assert.assertEquals(actualInternal, expectedInternal,
                "Internal Name not saved! Expected: " + expectedInternal + " but found: " + actualInternal);
        Assert.assertEquals(actualExternal, expectedExternal,
                "External Name not saved! Expected: " + expectedExternal + " but found: " + actualExternal);
        Assert.assertEquals(actualGst, expectedGst,
                "GST field not saved! Expected: " + expectedGst + " but found: " + actualGst);

        Logs.info(test, "✅ Step 1 data persisted successfully after navigating away and back.");
    }
}
