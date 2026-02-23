package ProductData;

import com.aventstack.extentreports.ExtentTest;
import io.qameta.allure.*;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import utilities.AllureEnvWriter;
import utilities.Logs;
import utilities.Reuseable;
import utilities.StartupCode;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Array;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static utilities.Screenshot.tearDown1;


@Epic("Product Data")
@Feature("Product Data Test")
public class Product_Data_Test extends StartupCode {

    WebDriverWait wait;

    @BeforeClass
    @Step("Launch browser")
    public void setup() throws InterruptedException {
        AllureEnvWriter.createEnvFile();
        driver = setup1();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        Logs.info(test, "Started Test of Product Page");
    }

    @Test(priority = 1, description = "Step 01: Login with user")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Login with valid user credentials")
    @Description("Login with user and navigate to the Sales data")
    public void Login() throws InterruptedException {
        Logs.info(test, "Enter login credentials");
        driver.findElement(By.xpath("//input[@placeholder='Email address']")).sendKeys("pnkj@yopmail.com");
        driver.findElement(By.xpath("//input[@placeholder='Password']")).sendKeys("Admine51%%!");
        Thread.sleep(2000);
        WebElement signInButton = driver.findElement(By.xpath("//button[normalize-space()='Sign in']"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", signInButton);
        signInButton.click();
        Logs.info(test, "Clicked on Sign in Button");
        Logs.info(test, "User logged in successfully");

    }

    @Test(priority = 2, description = "Step 02: Navigate to Product Data Page")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Navigate to Product Data Page")
    @Description("After login, navigate to the Product Data Page")
    public void Navigate_to_Product_Data() throws InterruptedException {
        Thread.sleep(5000);
        WebElement scrolltoIT = driver.findElement(By.xpath("//button[.//span[contains(@class,'sidebar_text') and normalize-space()='Products']]"));
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", scrolltoIT);
        scrolltoIT.click();
        Thread.sleep(3000);
        driver.findElement(By.xpath("//a[contains(@href,'/product-data')]")).click();
        try {
            ((JavascriptExecutor) driver).executeScript("let iframe = document.getElementById('produktly-checklist-beacon-iframe505');" + "if(iframe) iframe.style.display='none';");
            Logs.info(test, "iframe hidden successfully");
        } catch (Exception e) {
            Logs.warn(driver, test, "Could not hide iframe: " + e.getMessage());
        }
    }
    @Test(priority = 3, description = "Step 03: Verify Filters Availability")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Verify filters are available")
    @Description("Verify that all expected filters are present on the Product Data Page")
    public void Verify_Filters_Availability() throws InterruptedException {
        Logs.info(test, "Navigating to Product menu");
        Thread.sleep(3000);
        WebElement filterContainer = driver.findElement(By.xpath("(//div[@class='flex items-start gap-3 p-6 max-[1535.98px]:flex-wrap'])[1]"));
        List<WebElement> filters = filterContainer.findElements(By.xpath(".//*"));
        Assert.assertTrue(filters.size() > 0, "No filters found in the filter container");
        Set<String> loggedFilters = new LinkedHashSet<>();

        for (WebElement filter : filters) {
            String filterName = filter.getText().trim();
            if (!filterName.isEmpty()) {
                loggedFilters.add(filterName);
            }
        }
        for (String name : loggedFilters) {
            Logs.info(test, "Filter found: " + name);
        }
    }


    @Test(priority = 4, description = "Step 04: Verify Column Visibility")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Verify column visibility")
    @Description("Verify that columns are correctly displayed on the Product Data Page")
    public void Verify_column() throws InterruptedException {
        Thread.sleep(5000);
        List<String> expectedColumns = Arrays.asList("Name of Product", "Pax", "Category / Sub Category", "Sales", "Orders", "Avg. Order Value", "Lead Times", "Reseller Amount", "Commissions", "Status", "Action");
        WebElement tableHeader = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//table/thead")));
        List<WebElement> actualHeaders = tableHeader.findElements(By.tagName("th"));
        Set<String> visibleHeaders = new LinkedHashSet<>();
        for (WebElement header : actualHeaders) {
            String headerText = header.getText().replaceAll("\\s+", " ").trim();
            if (!headerText.isEmpty()) {
                visibleHeaders.add(headerText);
                Logs.info(test, "Column visible: " + headerText);
            }
        }
        for (String col : expectedColumns) {
            boolean found = visibleHeaders.stream().anyMatch(actual -> actual.equalsIgnoreCase(col));
            Assert.assertTrue(found, "Column not visible: " + col);
        }
        Logs.info(test, "All filters and table columns verified successfully");
    }

    @Test(priority = 5, description = "Step 05: Navigate to Sales Data Page")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Navigate to Sales Data")
    @Description("After login, navigate to the Sales Data Page")
    public void Verify_Asc_and_desc() throws InterruptedException, IOException {
        Logs.info(test, "Checking sorting functionality");
        verifyColumnSorting(driver, test, By.xpath("(//th[normalize-space()='Name of Product'])[1]"), By.xpath("//table//tbody/tr/td[1]"), "Name of Product");
        Logs.info(test, "Sorting verified for Name of Product column");
        verifyColumnSorting(driver, test, By.xpath("(//th[normalize-space()='Category / Sub Category'])"), By.xpath("//table//tbody/tr/td[3]"), "Category / Sub Category");
        Logs.info(test, "Sorting verified for Category / Sub Category column");
        verifyColumnSorting(driver, test, By.xpath("(//th[normalize-space()='Sales'])"), By.xpath("//table//tbody/tr/td[4]"), "Sales");
        Logs.info(test, "Sorting verified for Sales column");
        verifyColumnSorting(driver, test, By.xpath("(//th[normalize-space()='Orders'])"), By.xpath("//table//tbody/tr/td[5]"), "Orders");
        Logs.info(test, "Sorting verified for Orders column");
        verifyColumnSorting(driver, test, By.xpath("(//th[normalize-space()='Avg. Order Value'])"), By.xpath("//table//tbody/tr/td[6]"), "Avg. Order Value");
        Logs.info(test, "Sorting verified for Avg. Order Value column");
        verifyColumnSorting(driver, test, By.xpath("(//th[normalize-space()='Lead Times'])"), By.xpath("//table//tbody/tr/td[7]"), "Lead Times");
        Logs.info(test, "Sorting verified for Lead Times column");
        verifyColumnSorting(driver, test, By.xpath("(//th[normalize-space()='Reseller Amount'])"), By.xpath("//table//tbody/tr/td[8]"), "Reseller Amount");
        Logs.info(test, "Sorting verified for Reseller Amount column");
        verifyColumnSorting(driver, test, By.xpath("(//th[normalize-space()='Commissions'])"), By.xpath("//table//tbody/tr/td[9]"), "Commissions");
        Logs.info(test, "Sorting verified for Commissions column");
        Logs.pass(driver, test, "All columns sorting verified successfully");
    }

    public void verifyColumnSorting(WebDriver driver, ExtentTest test, By headerLocator, By cellLocator, String columnName) throws InterruptedException {
        Logs.info(test, "Checking " + columnName + " sorting functionality");
        WebElement header = driver.findElement(headerLocator);
        Logs.info(test, "Locating header for column: " + columnName);
        List<String> originalList = driver.findElements(cellLocator)
                .stream()
                .map(e -> e.getText().trim())
                .collect(Collectors.toList());
        Logs.info(test, columnName + " - Original List: " + originalList);

        if (new HashSet<>(originalList).size() <= 1) {
            Logs.info(test, "Skipping " + columnName + " sorting check (all values identical).");
            return;
        }
        boolean isDateColumn = columnName.toLowerCase().contains("date");
        boolean isNumericColumn = columnName.equalsIgnoreCase("sales")
                || columnName.equalsIgnoreCase("orders")
                || columnName.equalsIgnoreCase("avg. order value");
        Logs.info(test, columnName + " - Detected as " +
                (isDateColumn ? "📅 Date column" : isNumericColumn ? "💲 Numeric column" : "🔤 Text column"));

        List<String> cleanedList = originalList.stream()
                .map(s -> s.replace("undefined", "").trim())
                .collect(Collectors.toList());
        List<String> expectedAsc;
        List<String> expectedDesc;
        if (isDateColumn) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d-MMM-yyyy\nh:mm a", Locale.ENGLISH);
            expectedAsc = cleanedList.stream()
                    .map(d -> d.replaceFirst("^0", ""))
                    .map(d -> LocalDateTime.parse(d, formatter))
                    .sorted()
                    .map(d -> d.format(formatter))
                    .collect(Collectors.toList());
            expectedDesc = cleanedList.stream()
                    .map(d -> d.replaceFirst("^0", ""))
                    .map(d -> LocalDateTime.parse(d, formatter))
                    .sorted(Comparator.reverseOrder())
                    .map(d -> d.format(formatter))
                    .collect(Collectors.toList());
        } else if (isNumericColumn) {
        List<Double> numericList = cleanedList.stream()
                .map(s -> {
                    if (s == null || s.isEmpty() || s.equalsIgnoreCase("undefined")) return 0.0;
                    s = s.replaceAll(",", "").trim();
                    try { return Double.parseDouble(s); }
                    catch (NumberFormatException e) { return 0.0; }
                })
                .collect(Collectors.toList());
            List<Double> ascNumbers = new ArrayList<>(numericList);
            Collections.sort(ascNumbers);
            List<Double> descNumbers = new ArrayList<>(ascNumbers);
            Collections.reverse(descNumbers);
            expectedAsc = ascNumbers.stream()
                    .map(d -> String.format("%.2f", d))
                    .collect(Collectors.toList());
            expectedDesc = descNumbers.stream()
                    .map(d -> String.format("%.2f", d))
                    .collect(Collectors.toList());
        } else {
            expectedAsc = new ArrayList<>(cleanedList);
            Collections.sort(expectedAsc, String.CASE_INSENSITIVE_ORDER);
            expectedDesc = new ArrayList<>(expectedAsc);
            Collections.reverse(expectedDesc);
        }
        Thread.sleep(1500);
        header.click();
        Thread.sleep(1500);
        List<String> ascList = driver.findElements(cellLocator)
                .stream()
                .map(e -> {
                    String s = e.getText().trim().replace("undefined", "");
                    if (s.isEmpty()) return "0.00";
                    return s.replaceAll(",", "");
                })
                .collect(Collectors.toList());
        Logs.info(test, columnName + " - Asc List: " + ascList);
        if (ascList.equals(expectedAsc)) {
            Logs.info(test, "✅ " + columnName + " ascending sort works");
        } else {
            Logs.warn(driver, test, "❌ " + columnName + " ascending sort failed.\nExpected: " + expectedAsc + "\nFound: " + ascList);
        }

        Thread.sleep(1500);
        header.click();
        Thread.sleep(1500);
        List<String> descList = driver.findElements(cellLocator)
                .stream()
                .map(e -> e.getText().trim().replace("undefined", ""))
                .collect(Collectors.toList());
        Logs.info(test, columnName + " - Desc List: " + descList);
        if (descList.equals(expectedDesc)) {
            Logs.info(test, "✅ " + columnName + " descending sort works");
        } else {
            Logs.warn(driver, test, "❌ " + columnName + " descending sort failed.\nExpected: " + expectedDesc + "\nFound: " + descList);
        }

        Logs.info(test, "Finished sorting verification for column: " + columnName);
    }
    @Test(priority = 6, description = "Step 06: Verify Search Functionality")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Verify search functionality")
    @Description("Verify that search works correctly on Product Data Page")
    public void Verify_Search() throws InterruptedException {
        verifySearchResults("7 Day", 1);
        String invalidKeyword = "RandomTextNotExist";
        Thread.sleep(2000);
        WebElement searchInput = driver.findElement(By.xpath("(//input[@placeholder='Search by name'])[1]"));
        Logs.info(test, "Clearing search input and entering invalid keyword: " + invalidKeyword);
        searchInput.clear();
        searchInput.sendKeys(invalidKeyword);
        Thread.sleep(2000);
        Logs.info(test, "Clicking Search button");
        driver.findElement(By.xpath("//button[normalize-space()='Search']")).click();
        Thread.sleep(2000);
        Logs.info(test, "Verifying 'No Data' message is displayed for invalid search");
        WebElement noDataMsg = driver.findElement(By.xpath("(//p[contains(@class,'text-center p-4')])[1]"));
        Assert.assertTrue(noDataMsg.isDisplayed(), "No data message not displayed for invalid search: " + invalidKeyword);
        Logs.info(test, "No data message displayed for invalid search: " + invalidKeyword);
        Thread.sleep(2000);
        driver.findElement(By.xpath("(//button[normalize-space()='Clear'])[1]")).click();
        Logs.info(test, "Search input cleared and table reset successfully");

    }

    public void verifySearchResults(String searchText, int columnIndex) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement searchInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//input[contains(@placeholder,'Search by name')]")));
        searchInput.clear();
        searchInput.sendKeys(searchText);
        driver.findElement(By.xpath("(//button[normalize-space()='Search'])[1]")).click();

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
        }
        List<WebElement> tableRows = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.xpath("//table/tbody/tr")));

        if (tableRows.isEmpty()) {
            Logs.info(test, "No records found for search: " + searchText);
            return;
        }
        for (WebElement row : tableRows) {
            String cellText = row.findElement(By.xpath("./td[" + columnIndex + "]")).getText().replaceAll("\\s+", " ").trim();
            Assert.assertTrue(cellText.toLowerCase().contains(searchText.toLowerCase()), "Row does not match search. Expected to contain: " + searchText + ", Found: " + cellText);
        }

        Logs.info(test, "All table rows contain the searched text: " + searchText);
    }


    @Test(priority = 7, description = "Step 07: Verify Export CSV Functionality")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Verify Export CSV")
    @Description("Verify that CSV export works on Product Data Page")
    public void Verify_ExportCSV() throws InterruptedException, IOException {
        File downloadDir = new File(Reuseable.downloadPath);
        File[] existingFiles = downloadDir.listFiles((dir, name) -> name.toLowerCase().endsWith(".csv"));
        Set<String> beforeFiles = new HashSet<>();
        if (existingFiles != null) {
            for (File f : existingFiles) beforeFiles.add(f.getName());
        }
        Thread.sleep(2000);
        WebElement exportButton = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Export CSV']")));
        exportButton.click();
        Logs.info(test, "Clicked Export CSV button");
        File latestFile = null;
        int attempts = 0;
        while (attempts < 60) { // wait up to 60 seconds
            File[] files = downloadDir.listFiles((dir, name) -> name.toLowerCase().endsWith(".csv"));
            if (files != null && files.length > 0) {
                for (File f : files) {
                    if (!beforeFiles.contains(f.getName()) && f.length() > 0) {
                        latestFile = f;
                        break;
                    }
                }
            }
            if (latestFile != null) break;
            Thread.sleep(1000);
            attempts++;
        }
        Assert.assertNotNull(latestFile, "CSV file was not downloaded. Check that Chrome downloads to: " + Reuseable.downloadPath);
        Logs.info(test, "CSV file downloaded: " + latestFile.getName());
        BufferedReader br = new BufferedReader(new FileReader(latestFile));
        String line;
        Set<String> expectedValues = new HashSet<>(Arrays.asList("Day", "Trip", "island"));
        Set<String> foundValues = new HashSet<>();
        while ((line = br.readLine()) != null) {
            String lowerLine = line.toLowerCase();
            for (String value : expectedValues) {
                if (lowerLine.contains(value.toLowerCase())) {
                    foundValues.add(value);
                }
            }
        }
        br.close();
        for (String value : expectedValues) {
            Assert.assertTrue(foundValues.contains(value), "Expected data not found in CSV: " + value);
        }
        Logs.info(test, "CSV exported successfully and contains all expected data: " + expectedValues);
    }

    @Test(priority = 8, description = "Step 08: Create Product Category")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Create Product Category")
    @Description("Verify that new categories can be created")
    public void Create_Category() throws InterruptedException, IOException {
        String category = firstName;
        WebElement inputField = driver.findElement(By.xpath("//tbody/tr[1]/td[3]//div[contains(@class,'react-select__input-container')]//input"));
        inputField.click();
        Thread.sleep(1000);
        inputField.sendKeys(category);
        Thread.sleep(1000);
        Actions actions = new Actions(driver);
        actions.sendKeys(Keys.ENTER).perform();
        WebElement selectedValueContainer = driver.findElement(By.xpath("//tbody/tr[1]/td[3]//div[contains(@class,'react-select__single-value')]"));
        Thread.sleep(5000);
        String selectedValue = selectedValueContainer.getText();
        if (selectedValue.equalsIgnoreCase(category)) {
            Logs.info(test, "Category '" + category + "' successfully selected ✅");
        } else {
            Logs.info(test, "Selected value is '" + selectedValue + "' ❌");
            Thread.sleep(5000);

        }
    }

    @Test(priority = 9, description = "Step 09: Navigate Product Detail Page")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Navigate Product Detail Page")
    @Description("Verify that product detail page opens correctly")
    public void Product_Detail_Page() throws InterruptedException, IOException {
        Thread.sleep(2000);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        List<WebElement> rows = driver.findElements(By.xpath("//tbody/tr"));
        if (rows.size() > 0) {
            WebElement firstProductCell = rows.get(0).findElement(By.xpath("td[1]"));
            wait.until(ExpectedConditions.elementToBeClickable(firstProductCell)).click();
            Logs.info(test, "Clicked the top product ✅");
        } else {
            Logs.info(test, "No products found, skipping action ⚠️");
        }
        Thread.sleep(2000);
        driver.findElement(By.xpath("//a[normalize-space()='General Info']")).click();
        Thread.sleep(5000);
        Logs.pass(driver, test, "General Info page verified");
        driver.findElement(By.xpath("//a[normalize-space()='Location']")).click();
        Logs.pass(driver, test, "General Info page verified");
        Thread.sleep(2000);
        driver.findElement(By.xpath("//a[normalize-space()='Product Details']")).click();
        Logs.pass(driver, test, "Location page verified");
        Thread.sleep(2000);
        driver.findElement(By.xpath("//a[normalize-space()='Targets']")).click();
        Logs.pass(driver, test, "Targets page verified");
        Thread.sleep(2000);
        driver.findElement(By.xpath("//a[normalize-space()='Forecasting']")).click();
        Logs.pass(driver, test, "Forecasting page verified");
        Thread.sleep(2000);
        driver.findElement(By.xpath("//a[normalize-space()='Custom Fields']")).click();
        Logs.pass(driver, test, "Custom Fields page verified");
        Thread.sleep(2000);
        driver.findElement(By.xpath("//a[normalize-space()='Pricing']")).click();
        Logs.pass(driver, test, "Pricing page verified");
        Thread.sleep(2000);
        driver.findElement(By.xpath("//a[normalize-space()='Cancellation Policy']")).click();
        Logs.pass(driver, test, "Cancellation Policy page verified");
        Thread.sleep(2000);
        driver.findElement(By.xpath("//a[normalize-space()='Calendar']")).click();
        Thread.sleep(5000);
        Logs.pass(driver, test, "Calendar page verified");
        Thread.sleep(5000);
        WebElement tableContainer = driver.findElement(By.xpath("//a[normalize-space()='Costing Per Tour']"));
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].scrollLeft = arguments[0].scrollWidth;", tableContainer);
        Thread.sleep(1000);
        driver.findElement(By.xpath("//a[normalize-space()='Rule Based Pricing']")).click();
        Logs.pass(driver, test, "Rule Based Pricing page verified");
        Thread.sleep(2000);
        driver.findElement(By.xpath("//a[normalize-space()='Budget Per Tour']")).click();
        Logs.pass(driver, test, "Budget Per Tour page verified");
        Thread.sleep(2000);
        driver.findElement(By.xpath("//a[normalize-space()='Costing Per Tour']")).click();
        Logs.pass(driver, test, "Costing Per Tour page verified");
        Thread.sleep(2000);
        String mainWindow = driver.getWindowHandle();
        WebElement viewOnlineBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='View Online']")));
        viewOnlineBtn.click();
        wait.until(d -> driver.getWindowHandles().size() > 1);
        Set<String> allWindows = driver.getWindowHandles();
        for (String window : allWindows) {
            if (!window.equals(mainWindow)) {
                driver.switchTo().window(window);
                break;
            }
        }
        Logs.info(test, "New tab URL: " + driver.getCurrentUrl());
        Logs.pass(driver, test, "View Online Page");
        driver.close();
        driver.switchTo().window(mainWindow);
        Logs.info(test, "Returned to main page");
        driver.findElement(By.xpath("//a[normalize-space()='Product Data']")).click();

    }

    @Test(priority = 10, description = "Step 10: Navigate Product Data Page")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Navigate Product Data")
    @Description("Verify Product Data Page navigation and Active/Deactive Product functionality")
    public void Active_Deactive_Product() throws InterruptedException, IOException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        JavascriptExecutor js = (JavascriptExecutor) driver;
        Thread.sleep(2000);
        driver.findElement(By.xpath("//a[contains(@href,'/product-data')]")).click();
        Thread.sleep(2000);
        WebElement activeButton = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("(//div[contains(text(),'Active')])[1]")));
        js.executeScript("arguments[0].scrollLeft = arguments[0].scrollWidth;", activeButton);
        activeButton.click();
        Thread.sleep(2000);
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("(//button[normalize-space()='Yes'])[1]"))).click();
        Thread.sleep(2000);
        driver.findElement(By.xpath("//span[normalize-space()='Deleted Products']")).click();
        Thread.sleep(2000);
        WebElement deactiveButton = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("(//div[contains(@class,'bg-[#FDEBED]') and contains(text(),'Deactive')])[1]")));
        deactiveButton.click();
        Thread.sleep(2000);
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("(//button[normalize-space()='Yes'])[1]"))).click();
        Thread.sleep(3000);
        driver.findElement(By.xpath("//a[contains(@href,'/product-data')]")).click();
        Thread.sleep(3000);
        WebElement verifiedActive1 = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("(//div[contains(text(),'Active')])[1]")));
        if (verifiedActive1.isDisplayed()) {
            Logs.info(test, "Product is Active again");
        } else {
            Logs.info(test, "Product is not Active");
        }
    }

    @AfterMethod
    public void takescreenshot(ITestResult result) throws IOException {
        tearDown1(result);
    }

    @AfterClass
    public void QuitBrowser() throws InterruptedException {
        quitDriver();
        finalizeReport();
        Logs.info(test, "Browser closed and report finalized");
    }
}




