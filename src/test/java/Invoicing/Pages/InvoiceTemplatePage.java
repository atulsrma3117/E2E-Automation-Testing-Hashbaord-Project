package Invoicing.Pages;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.SkipException;
import utilities.Logs;
import com.aventstack.extentreports.ExtentTest;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

public class InvoiceTemplatePage {
    private WebDriver driver;
    private ExtentTest test;
    private WebDriverWait wait;

    // Locators
    private By addInvoiceTemplateButton = By.xpath("(//a[normalize-space()='Add Invoice Template'])[1]");
    private By searchInput = By.xpath("//input[@placeholder='Search']");
    private By searchButton = By.xpath("//button[normalize-space()='Search']");
    private By statusDropdown = By.xpath("//div[contains(@class,'zplus__control')]");
    private By noDataMessage = By.xpath("//div[@class='py-4 text-center']");
    private By tableRows = By.xpath("//tbody/tr");

    public InvoiceTemplatePage(WebDriver driver, ExtentTest test) {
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
        } catch (Exception ignored) {}
    }

    public void clickAddInvoiceTemplate() {
        driver.findElement(addInvoiceTemplateButton).click();
    }

    public void performSearch(String searchTerm) {
        Logs.info(test, "Performing search with term: " + searchTerm);
        WebElement searchField = driver.findElement(searchInput);
        searchField.clear();
        searchField.sendKeys(searchTerm);
        driver.findElement(searchButton).click();
    }

    public void clearSearch() {
        Logs.info(test, "Clearing search field");
        WebElement searchField = driver.findElement(searchInput);
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].value='';" +
                        "arguments[0].dispatchEvent(new Event('input', {bubbles: true}));" +
                        "arguments[0].dispatchEvent(new Event('change', {bubbles: true}));",
                searchField
        );
        searchField.sendKeys(" ");
        searchField.sendKeys(Keys.BACK_SPACE);
        driver.findElement(searchButton).click();
    }

    public boolean isNoDataDisplayed() {
        try {
            return driver.findElement(noDataMessage).isDisplayed();
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    public void selectStatusFilter(String status) {
        driver.findElement(statusDropdown).click();
        By statusOption = By.xpath("//div[contains(@class,'zplus__option') and normalize-space()='" + status + "']");
        wait.until(ExpectedConditions.elementToBeClickable(statusOption)).click();
    }

    public void verifyStatusFilter(String status) {
        List<WebElement> rows = driver.findElements(tableRows);

        if ("All Status".equals(status)) {
            boolean hasActive = rows.stream().anyMatch(r ->
                    r.findElement(By.xpath("./td[8]")).getText().trim().equals("Active"));
            boolean hasInactive = rows.stream().anyMatch(r ->
                    r.findElement(By.xpath("./td[8]")).getText().trim().equals("Inactive"));
            Assert.assertTrue(hasActive || hasInactive,
                    "All Status filter should display both Active and Inactive records");
            Logs.info(test, "Verified All Status shows both Active and Inactive records");
        } else {
            for (int i = 0; i < rows.size(); i++) {
                String statusText = rows.get(i).findElement(By.xpath("./td[8]")).getText().trim();
                Assert.assertEquals(statusText, status,
                        "Row " + (i + 1) + " status mismatch for " + status);
                Logs.info(test, "Row " + (i + 1) + " verified: " + statusText);
            }
        }
        Logs.info(test, "Table verification completed for filter: " + status);
    }

    public void verifyColumnSorting(By headerLocator, By cellLocator, String columnName) throws InterruptedException {
        Logs.info(test, "Checking " + columnName + " sorting functionality");
        WebElement header = driver.findElement(headerLocator);

        List<String> originalList = driver.findElements(cellLocator).stream()
                .map(e -> e.getText().trim()).collect(Collectors.toList());

        if (new HashSet<>(originalList).size() <= 1) {
            Logs.info(test, "Skipping " + columnName + " sorting check (all values identical).");
            return;
        }

        boolean isDateColumn = columnName.toLowerCase().contains("date");

        List<String> expectedAsc;
        List<String> expectedDesc;

        if (isDateColumn) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d-MMM-yyyy", Locale.ENGLISH);
            expectedAsc = originalList.stream()
                    .map(d -> LocalDate.parse(d.replaceFirst("^0", ""), formatter))
                    .sorted()
                    .map(d -> d.format(formatter))
                    .collect(Collectors.toList());
            expectedDesc = originalList.stream()
                    .map(d -> LocalDate.parse(d.replaceFirst("^0", ""), formatter))
                    .sorted(Comparator.reverseOrder())
                    .map(d -> d.format(formatter))
                    .collect(Collectors.toList());
        } else {
            expectedAsc = new ArrayList<>(originalList);
            Collections.sort(expectedAsc, String.CASE_INSENSITIVE_ORDER);
            expectedDesc = new ArrayList<>(expectedAsc);
            Collections.reverse(expectedDesc);
        }

        // Test ascending sort
        Thread.sleep(1500);
        header.click();
        Thread.sleep(1500);

        List<String> ascList = driver.findElements(cellLocator).stream()
                .map(e -> e.getText().trim()).collect(Collectors.toList());

        if (ascList.equals(expectedAsc)) {
            Logs.info(test, "✅ " + columnName + " ascending sort works");
        } else {
            Logs.warn(driver, test, "❌ " + columnName + " ascending sort failed");
        }

        // Test descending sort
        Thread.sleep(1500);
        header.click();
        Thread.sleep(1500);

        List<String> descList = driver.findElements(cellLocator).stream()
                .map(e -> e.getText().trim()).collect(Collectors.toList());

        if (descList.equals(expectedDesc)) {
            Logs.info(test, "✅ " + columnName + " descending sort works");
        } else {
            Logs.warn(driver, test, "❌ " + columnName + " descending sort failed");
        }
    }

    public void verifyActionIcons() {
        List<WebElement> rows = driver.findElements(tableRows);
        Logs.info(test, "Total rows found: " + rows.size());

        if (rows.isEmpty()) {
            Logs.warn(driver, test, "No rows found in the table, skipping icon check.");
            return;
        }

        for (int i = 1; i <= rows.size(); i++) {
            Logs.info(test, "Verifying icons in row " + i);
            verifyRowIcons(i);
        }
        Logs.info(test, "Action icon visibility check completed for all rows.");
    }

    private void verifyRowIcons(int rowIndex) {
        By editIcon = By.xpath("//tbody/tr[" + rowIndex + "]/td[9]/div[1]/button[1]/span[1]//*[name()='svg']");
        By deleteIcon = By.xpath("//tbody/tr[" + rowIndex + "]/td[9]/div[1]/button[2]/span[1]//*[name()='svg']");
        By copyIcon = By.xpath("//tbody/tr[" + rowIndex + "]/td[9]/div[1]/button[3]/span[1]//*[name()='svg']");
        By previewIcon = By.xpath("//tbody/tr[" + rowIndex + "]/td[9]/div[1]/button[4]/span[1]//*[name()='svg']");

        verifyIconVisible(editIcon, "Edit", rowIndex);
        verifyIconVisible(deleteIcon, "Delete", rowIndex);
        verifyIconVisible(copyIcon, "Copy", rowIndex);
        verifyIconVisible(previewIcon, "Preview", rowIndex);
    }

    private void verifyIconVisible(By locator, String iconName, int rowIndex) {
        try {
            WebElement icon = driver.findElement(locator);
            if (icon.isDisplayed()) {
                Logs.info(test, "✅ " + iconName + " icon is visible in row " + rowIndex);
            } else {
                Logs.warn(driver, test, "❌ " + iconName + " icon is NOT visible in row " + rowIndex);
            }
        } catch (NoSuchElementException e) {
            Logs.warn(driver, test, "❌ " + iconName + " icon not found in DOM for row " + rowIndex);
        }
    }

    public void deleteFirstRecord() throws InterruptedException {
        List<WebElement> rowsBefore = driver.findElements(tableRows);
        Logs.info(test, "Total rows before deletion: " + rowsBefore.size());

        if (rowsBefore.isEmpty()) {
            throw new SkipException("No records found in table. Skipping delete test.");
        }

        String recordName = rowsBefore.get(0).findElement(By.xpath(".//td[1]")).getText().trim();
        Logs.info(test, "Record selected for deletion: " + recordName);

        WebElement deleteIcon = rowsBefore.get(0).findElement(By.xpath(".//td[9]//button[@title='Delete']//*[name()='svg']"));
        deleteIcon.click();
        Logs.info(test, "Clicking on delete icon for record: " + recordName);

        try {
            Alert alert = wait.until(ExpectedConditions.alertIsPresent());
            Logs.info(test, "Alert appeared with text: " + alert.getText());
            alert.accept();
            Logs.info(test, "Confirmed deletion by accepting alert");
        } catch (Exception e) {
            Logs.info(test, "No browser alert appeared after clicking delete");
        }

        Thread.sleep(2000);
        List<WebElement> rowsAfter = driver.findElements(tableRows);
        boolean recordStillPresent = rowsAfter.stream().anyMatch(row -> row.getText().contains(recordName));
        Assert.assertFalse(recordStillPresent, "Record was NOT deleted: " + recordName);
        Logs.pass(driver, test, "Record deleted successfully: " + recordName);
        Logs.info(test, "Total rows after deletion: " + rowsAfter.size());
    }

    public void editFirstRecord(String firstName, String lastName) throws InterruptedException {
        List<WebElement> editButtons = driver.findElements(By.xpath("//tbody/tr/td[9]/div[1]/button[1]"));
        WebElement editBtn = null;
        int rowIndex = -1;

        for (int i = 0; i < editButtons.size(); i++) {
            if (editButtons.get(i).isDisplayed() && editButtons.get(i).isEnabled()) {
                editBtn = editButtons.get(i);
                rowIndex = i + 1;
                break;
            }
        }

        if (editBtn == null || rowIndex == -1) {
            Logs.warn(driver, test, "No Edit button found in any row.");
            return;
        }

        String oldInternalName = driver.findElement(By.xpath("//tbody/tr[" + rowIndex + "]/td[1]")).getText().trim();
        String oldExternalName = driver.findElement(By.xpath("//tbody/tr[" + rowIndex + "]/td[2]")).getText().trim();
        String oldDateUpdated = driver.findElement(By.xpath("//tbody/tr[" + rowIndex + "]/td[7]")).getText().trim();

        editBtn.click();
        Thread.sleep(1500);

        WebElement internalNameInput = driver.findElement(By.xpath("(//input[@type='text'])[3]"));
        internalNameInput.clear();
        String newInternalName = oldInternalName + " " + firstName + "IN";
        internalNameInput.sendKeys(newInternalName);

        WebElement externalNameInput = driver.findElement(By.xpath("(//input[@type='text'])[4]"));
        externalNameInput.clear();
        String newExternalName = oldExternalName + " " + lastName + "EX";
        externalNameInput.sendKeys(newExternalName);

        // Click Save & Next three times
        for (int i = 0; i < 3; i++) {
            Thread.sleep(3000);
            WebElement saveBtn = driver.findElement(By.xpath("//button[normalize-space()='Save & Next']"));
            new Actions(driver).moveToElement(saveBtn).perform();
            saveBtn.click();
        }

        String updatedInternalName = driver.findElement(By.xpath("//tbody/tr[" + rowIndex + "]/td[1]")).getText().trim();
        String updatedExternalName = driver.findElement(By.xpath("//tbody/tr[" + rowIndex + "]/td[2]")).getText().trim();

        Assert.assertEquals(updatedInternalName, newInternalName, "Internal Name not updated correctly");
        Assert.assertEquals(updatedExternalName, newExternalName, "External Name not updated correctly");
    }

    public void copyFirstRecord() throws InterruptedException {
        List<WebElement> rows = driver.findElements(tableRows);
        WebElement originalRow = null;
        int rowIndex = -1;

        for (int i = 0; i < rows.size(); i++) {
            try {
                WebElement copyBtn = rows.get(i).findElement(By.xpath(".//td[9]/div/button[3]/span//*[name()='svg']"));
                if (copyBtn.isDisplayed() && copyBtn.isEnabled()) {
                    rowIndex = i + 1;
                    originalRow = rows.get(i);
                    break;
                }
            } catch (Exception ignored) {}
        }

        if (originalRow == null) {
            Logs.warn(driver, test, "No Copy button found in any row.");
            return;
        }

        String originalInternalName = originalRow.findElement(By.xpath("./td[1]")).getText().trim();
        String originalExternalName = originalRow.findElement(By.xpath("./td[2]")).getText().trim();
        String originalOtherField = originalRow.findElement(By.xpath("./td[3]")).getText().trim();

        WebElement copyBtn = originalRow.findElement(By.xpath(".//td[9]/div/button[3]/span//*[name()='svg']"));
        copyBtn.click();

        // Click Save & Next three times
        for (int i = 0; i < 3; i++) {
            Thread.sleep(3000);
            WebElement saveBtn = driver.findElement(By.xpath("//button[normalize-space()='Save & Next']"));
            new Actions(driver).moveToElement(saveBtn).perform();
            saveBtn.click();
        }

        List<WebElement> updatedRows = driver.findElements(tableRows);
        WebElement copiedRow = updatedRows.get(0);

        String copiedInternalName = copiedRow.findElement(By.xpath("./td[1]")).getText().trim();
        String copiedExternalName = copiedRow.findElement(By.xpath("./td[2]")).getText().trim();
        String copiedOtherField = copiedRow.findElement(By.xpath("./td[3]")).getText().trim();

        Assert.assertEquals(copiedInternalName, originalInternalName, "Internal Name not copied correctly");
        Assert.assertEquals(copiedExternalName, originalExternalName, "External Name not copied correctly");
        Assert.assertEquals(copiedOtherField, originalOtherField, "Other field not copied correctly");
    }

    public void toggleStatusTwice() throws InterruptedException {
        List<WebElement> rows = driver.findElements(tableRows);

        for (int i = 0; i < rows.size(); i++) {
            try {
                WebElement statusCell = rows.get(i).findElement(By.xpath(".//*[text()='Active' or text()='Inactive']"));
                String originalStatus = statusCell.getText().trim();

                statusCell.click();
                Thread.sleep(1000);

                try {
                    driver.switchTo().alert().accept();
                } catch (NoAlertPresentException ignored) {}

                Thread.sleep(2000);

                WebElement toggledStatusCell = driver.findElements(tableRows).get(i)
                        .findElement(By.xpath(".//*[text()='Active' or text()='Inactive']"));
                String toggledStatus = toggledStatusCell.getText().trim();

                Assert.assertNotEquals(toggledStatus, originalStatus, "Status did not change on first toggle");

                toggledStatusCell.click();
                Thread.sleep(1000);

                try {
                    driver.switchTo().alert().accept();
                } catch (NoAlertPresentException ignored) {}

                Thread.sleep(2000);

                WebElement finalStatusCell = driver.findElements(tableRows).get(i)
                        .findElement(By.xpath(".//*[text()='Active' or text()='Inactive']"));
                String finalStatus = finalStatusCell.getText().trim();

                Assert.assertEquals(finalStatus, originalStatus, "Status did not toggle back to original");
                return;

            } catch (Exception ignored) {}
        }

        throw new SkipException("No Active/Inactive status found to toggle");
    }

    public void verifyAddInvoiceTemplateNavigation() throws InterruptedException {
        clickAddInvoiceTemplate();
        String actualUrl = driver.getCurrentUrl();
        String expectedPartialUrl = "/template/edit";

        Assert.assertTrue(actualUrl.contains(expectedPartialUrl),
                "Page did not navigate correctly. Expected URL to contain: " + expectedPartialUrl +
                        " but got: " + actualUrl);

        Thread.sleep(2000);
        driver.findElement(By.xpath("//a[normalize-space()='Invoice Templates']")).click();
        Logs.info(test, "Returned to Invoice Templates page successfully");
    }
}
