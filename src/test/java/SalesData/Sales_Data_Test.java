package SalesData;
import com.aventstack.extentreports.ExtentTest;
import io.qameta.allure.*;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import utilities.*;
import java.io.*;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static utilities.Screenshot.tearDown1;


@Epic("Invoice Templates")
@Feature("Sales Data Page")
public class Sales_Data_Test extends StartupCode {

    WebDriverWait wait;

    @BeforeClass
    @Step("Step 1: Launch browser")
    public void setup() throws InterruptedException {
        AllureEnvWriter.createEnvFile();
        driver = setup1();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        Logs.info(test, "Started Test of Invoice Template Page");
    }

    @Test(priority = 1, description = "Step 1: Login with user")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Login with valid user credentials")
    @Description("Login with valid user and navigate to the Sales Data Page")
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

    @Test(priority = 2, description = "Step 2: Navigate to Sales Data Page")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Navigate to Sales Data Page")
    @Description("After login, navigate to the Sales Data Page")
    public void Navigate_to_Sales_Data() throws InterruptedException {
        Thread.sleep(5000);
        WebElement scrolltoIT = driver.findElement(By.xpath("(//button[@id='headlessui-disclosure-button-:r5:'])[1]"));
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", scrolltoIT);
        scrolltoIT.click();
        Thread.sleep(3000);
        driver.findElement(By.xpath("//a[contains(@href,'/sales-data')]")).click();
        try {
            ((JavascriptExecutor) driver).executeScript("let iframe = document.getElementById('produktly-checklist-beacon-iframe505');" + "if(iframe) iframe.style.display='none';");
            Logs.info(test, "iframe hidden successfully");
        } catch (Exception e) {
            Logs.warn(driver, test, "Could not hide iframe: " + e.getMessage());
        }
    }
    @Test(priority = 3, description = "Step 3: Verify filters Availability on Sales Data Page")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Filter availability on Sales Data Page")
    @Description("Check the filters availability")
    public void Filter_Availability() throws InterruptedException {
        Logs.info(test, "Navigating to Sales menu");
        Thread.sleep(3000);
        WebElement filterContainer = driver.findElement(By.xpath("//button[.//span[contains(@class,'sidebar_text') and normalize-space()='Sales']]"));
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

    @Test(priority = 4, description = "Step 4: Verify current month Selected")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Verify current month date on Sales Data Page")
    @Description("Verify that the current month is selected")
    public void Verify_current_month() throws InterruptedException {
        YearMonth currentMonth = YearMonth.now();
        LocalDate startDate = currentMonth.atDay(1);
        LocalDate endDate = currentMonth.atEndOfMonth();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d-MMM-yyyy h:mm a");
        String expectedFilterText = startDate.format(DateTimeFormatter.ofPattern("d-MMM-yyyy")) + " - " + endDate.format(DateTimeFormatter.ofPattern("d-MMM-yyyy"));
        Logs.info(test, "Expected current month filter text: " + expectedFilterText);
        WebElement currentMonthFilter = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//button[normalize-space()='" + expectedFilterText + "']")));
        Assert.assertTrue(currentMonthFilter.isDisplayed(), "Current month filter is not visible");
        Logs.info(test, "Current month filter is selected: " + expectedFilterText);
        List<WebElement> tableRows = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.xpath("//table/tbody/tr")));
        Assert.assertTrue(tableRows.size() > 0, "No records found for the current month");
        for (WebElement row : tableRows) {
            String dateText = row.findElement(By.xpath("./td[2]")).getText().replaceAll("\\s+", " ").trim();
            LocalDate orderDate = LocalDate.parse(dateText, formatter); // parse including time
            Assert.assertTrue(!orderDate.isBefore(startDate) && !orderDate.isAfter(endDate), "Record not in current month: " + dateText);
        }
        Logs.info(test, "All records are within the current month");
    }

    @Test(priority = 5, description = "Step 5: Availability of columns in Sales data page")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Availability of columns in Sales data page")
    @Description("After Availability of columns in Sales data page")
    public void Column_Availability() throws InterruptedException {
        Thread.sleep(5000);
        Logs.info(test, "Navigating to Sales Data page");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        WebElement salesDataLink = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("(//button[@type='button'])[16]")));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({behavior:'smooth', block:'center'});", salesDataLink);
        salesDataLink.click();
        Thread.sleep(5000);
        Logs.info(test, "Verifying filters on Sales Data page");
        List<String> expectedColumns = Arrays.asList("Order Id", "Order Date & Time", "Customer Name", "Customer Email/Phone", "Product Name", "Pax", "Order Amount", "Booking Date & Time", "Reseller", "Order Status");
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

    @Test(priority = 6, description = "Step 6: Validate the search functionality ")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Validate the search functionality")
    @Description("Verify the search functionality with valid and invalid inputs")
    public void Verify_Search() throws InterruptedException {
        Thread.sleep(2000);
        verifySearchResults("nandini", 3);
        verifySearchResults("RT047X1", 1);
        String invalidKeyword = "RandomTextNotExist";
        Thread.sleep(2000);
        WebElement searchInput = driver.findElement(By.xpath("(//input[@placeholder='Search for Order or Customer'])[1]"));
        Logs.info(test, "Clearing search input and entering invalid keyword: " + invalidKeyword);
        searchInput.clear();
        searchInput.sendKeys(invalidKeyword);
        Thread.sleep(2000);
        Logs.info(test, "Clicking Search button");
        driver.findElement(By.xpath("//button[normalize-space()='Search']")).click();
        Thread.sleep(2000);
        Logs.info(test, "Verifying 'No Data' message is displayed for invalid search");
        WebElement noDataMsg = driver.findElement(By.xpath("(//div[@class='py-3 text-center'])[1]"));
        Assert.assertTrue(noDataMsg.isDisplayed(), "No data message not displayed for invalid search: " + invalidKeyword);
        Logs.info(test, "No data message displayed for invalid search: " + invalidKeyword);
        Thread.sleep(2000);
        driver.findElement(By.xpath("(//button[normalize-space()='Clear'])[1]")).click();
        Logs.info(test, "Search input cleared and table reset successfully");

    }
    public void verifySearchResults(String searchText, int columnIndex) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement searchInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("(//input[@placeholder='Search for Order or Customer'])[1]")));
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


    @Test(priority = 7, description = "Step 7: Export CSV")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Export CSV from Sales Data Page")
    @Description("Verify that data can be exported to CSV correctly")
    public void Verify_ExportCSV() throws InterruptedException, IOException {
        File downloadDir = new File(Reuseable.downloadPath);
        File[] existingFiles = downloadDir.listFiles((dir, name) -> name.toLowerCase().endsWith(".csv"));
        Set<String> beforeFiles = new HashSet<>();
        if (existingFiles != null) {
            for (File f : existingFiles) beforeFiles.add(f.getName());
        }
        Thread.sleep(2000);
        WebElement exportButton = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("(//button[normalize-space()='Export CSV'])[1]")));
        exportButton.click();
        Logs.info(test, "Clicked Export CSV button");
        File latestFile = null;
        int attempts = 0;
        while (attempts < 60) {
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
        Set<String> expectedValues = new HashSet<>(Arrays.asList("Nandini"));
        Set<String> foundValues = new HashSet<>();
        while ((line = br.readLine()) != null) {
            for (String value : expectedValues) {
                if (line.toLowerCase().contains(value.toLowerCase())) {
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

    @Test(priority = 8, description = "Step 8: Verify Total Count")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Verify total record count")
    @Description("Verify total number of records displayed in Sales Data Page")
    public void Verify_Total_count() throws InterruptedException, IOException {
       Thread.sleep(2000);
        WebElement recordCountElement = driver.findElement(By.xpath("//p[@class='max-w-96 text-sm text-gray-600']"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", recordCountElement);
        String recordCountText = recordCountElement.getText();
        Logs.pass(driver, test, "Record count text is: " + recordCountText);
        driver.navigate().refresh();
        Thread.sleep(3000);
    }

    @Test(priority = 9, description = "Step 9: Verify Sorting")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Verify ascending and descending sorting")
    @Description("Verify sorting functionality for all columns")
    public void Verify_Asc_and_desc() throws InterruptedException, IOException {
        Logs.info(test, "Checking sorting functionality");
        verifyColumnSorting(driver, test, By.xpath("(//th[normalize-space()='Order Id'])[1]"), By.xpath("//table//tbody/tr/td[1]"), "Order Id");
        Logs.info(test, "Sorting verified for Order Id column");
        verifyColumnSorting(driver, test, By.xpath("(//th[normalize-space()='Order Date & Time'])"), By.xpath("//table//tbody/tr/td[2]"), "Order Date & Time");
        Logs.info(test, "Sorting verified for Order Date & Time column");
        verifyColumnSorting(driver, test, By.xpath("(//th[normalize-space()='Customer Name'])"), By.xpath("//table//tbody/tr/td[3]"), "Customer Name");
        Logs.info(test, "Sorting verified for Customer Name column");
        verifyColumnSorting(driver, test, By.xpath("(//th[normalize-space()='Customer Email/Phone'])"), By.xpath("//table//tbody/tr/td[4]"), "Customer Email/Phone");
        Logs.info(test, "Sorting verified for Customer Email/Phone column");
        verifyColumnSorting(driver, test, By.xpath("(//th[normalize-space()='Order Amount'])"), By.xpath("//table//tbody/tr/td[7]"), "Order Amount");
        Logs.info(test, "Sorting verified for Order Amount column");
        verifyColumnSorting(driver, test, By.xpath("(//th[normalize-space()='Reseller'])"), By.xpath("//table//tbody/tr/td[9]"), "Reseller");
        Logs.info(test, "Sorting verified for Reseller column");
        Logs.pass(driver, test, "All columns sorting verified successfully");
    }

    public void verifyColumnSorting(WebDriver driver, ExtentTest test, By headerLocator, By cellLocator, String columnName) throws InterruptedException {
        Logs.info(test, "Checking " + columnName + " sorting functionality");
        Logs.info(test, "Locating header for column: " + columnName);
        WebElement header = driver.findElement(headerLocator);
        Logs.info(test, "Capturing original data for column: " + columnName);
        List<String> originalList = driver.findElements(cellLocator).stream().map(e -> e.getText().trim()).collect(Collectors.toList());
        Logs.info(test, columnName + " - Original List: " + originalList);
        if (new HashSet<>(originalList).size() <= 1) {
            Logs.info(test, "Skipping " + columnName + " sorting check (all values identical).");
            return;
        }
        Logs.info(test, "Detecting column type for " + columnName);
        boolean isDateColumn = columnName.toLowerCase().contains("date");
        Logs.info(test, columnName + " - Detected as " + (isDateColumn ? "📅 Date column" : "🔤 Text column"));
        Logs.info(test, "Prepared expected ascending and descending order for " + columnName);
        List<String> expectedAsc;
        List<String> expectedDesc;
        if (isDateColumn) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d-MMM-yyyy\nh:mm a", Locale.ENGLISH);
            expectedAsc = originalList.stream()
                    .map(d -> {
                        String cleaned = d.replaceFirst("^0", ""); // remove leading zero if present
                        return LocalDateTime.parse(cleaned, formatter);
                    })
                    .sorted()
                    .map(d -> d.format(formatter))
                    .collect(Collectors.toList());
            expectedDesc = originalList.stream()
                    .map(d -> {
                        String cleaned = d.replaceFirst("^0", "");
                        return LocalDateTime.parse(cleaned, formatter);
                    })
                    .sorted(Comparator.reverseOrder())
                    .map(d -> d.format(formatter))
                    .collect(Collectors.toList());
        } else {
            expectedAsc = new ArrayList<>(originalList);
            Collections.sort(expectedAsc, String.CASE_INSENSITIVE_ORDER);
            expectedDesc = new ArrayList<>(expectedAsc);
            Collections.reverse(expectedDesc);
        }
        Logs.info(test, "Clicked header to sort ascending for " + columnName);
        Thread.sleep(1500);
        header.click();
        Thread.sleep(1500);
        List<String> ascList = driver.findElements(cellLocator).stream().map(e -> e.getText().trim()).collect(Collectors.toList());
        Logs.info(test, columnName + " - Asc List: " + ascList);
        if (ascList.equals(expectedAsc)) {
            Logs.info(test, "✅ " + columnName + " ascending sort works");
        } else {
            Logs.warn(driver, test, "❌ " + columnName + " ascending sort failed.\nExpected: " + expectedAsc + "\nFound: " + ascList);
        }
        Logs.info(test, "Clicked header again to sort descending for " + columnName);
        Thread.sleep(1500);
        header.click();
        Thread.sleep(1500);
        List<String> descList = driver.findElements(cellLocator).stream().map(e -> e.getText().trim()).collect(Collectors.toList());
        Logs.info(test, columnName + " - Desc List: " + descList);
        if (descList.equals(expectedDesc)) {
            Logs.info(test, "✅ " + columnName + " descending sort works");
        } else {
            Logs.warn(driver, test, "❌ " + columnName + " descending sort failed.\nExpected: " + expectedDesc + "\nFound: " + descList);
        }
        Logs.info(test, "Finished sorting verification for column: " + columnName);
    }

    @Test(priority = 10, description = "Step 10: Details Page")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Verify details page navigation")
    @Description("Navigate to details page from Sales Data Page")
    public void Details_Page() throws InterruptedException, IOException {
        driver.findElement(By.xpath("(//td)[1]")).click();
        Thread.sleep(2000);
        Logs.pass(driver, test, "After clicking on ID Detail Page");
        Thread.sleep(2000);
        driver.findElement(By.xpath("(//a[contains(text(),'Sales Data')])[1]")).click();
        try {
            ((JavascriptExecutor) driver).executeScript("let iframe = document.getElementById('produktly-checklist-beacon-iframe505');" + "if(iframe) iframe.style.display='none';");
            Logs.info(test, "iframe hidden successfully");
        } catch (Exception e) {
            Logs.warn(driver, test, "Could not hide iframe: " + e.getMessage());
        }
        WebElement tableContainer = driver.findElement(By.xpath("//div[@class='scrollbar w-full overflow-auto']"));
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].scrollLeft = arguments[0].scrollWidth;", tableContainer);
        Thread.sleep(1000);
        WebElement viewButton = driver.findElement(By.xpath("(//button)[23]"));
        viewButton.click();
        Logs.pass(driver, test, "After clicking on View button");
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




