package Invoicing.Test_Cases;

import Invoicing.Pages.InvoiceTemplatePage;
import Invoicing.Pages.NavigationPage;
import Login.Pages.Login_Page;
import io.qameta.allure.*;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.ITestResult;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import utilities.AllureEnvWriter;
import utilities.Logs;
import utilities.StartupCode;

import java.io.IOException;
import java.time.Duration;

import static utilities.Screenshot.tearDown1;

@Epic("Invoice Templates")
@Feature("Invoice Template Page")
public class InvoiceTemplate_Test extends StartupCode {
    WebDriverWait wait;

    private Login_Page loginPage;
    private NavigationPage navigationPage;
    private InvoiceTemplatePage invoiceTemplatePage;

    @BeforeClass
    @Step("Launch browser")
    public void setup() throws InterruptedException {
        AllureEnvWriter.createEnvFile();
        driver = setup1();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        loginPage = new Login_Page(driver);
        navigationPage = new NavigationPage(driver, test);
        invoiceTemplatePage = new InvoiceTemplatePage(driver, test);

        Logs.info(test, "Started Test of Invoice Template Page");
    }

    @Test(priority = 1, description = "Step 1: Login with user")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Login with valid user credentials")
    @Description("Login with user and navigate to the Invoice Templates")
    public void Login() throws InterruptedException {
        loginPage.enterEmail("pnkj@yopmail.com");
        loginPage.enterPassword("Admine51%%!");
        loginPage.clickSignIn();
    }

    @Test(priority = 2, description = "Step 2: Navigate to Invoice Template Page", dependsOnMethods = "Login")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Navigate to Invoice Template Page")
    @Description("After login, navigate to the Invoice Templates Page")
    public void Navigate_to_Invoice_Template() throws InterruptedException {
        Thread.sleep(5000);
        navigationPage.navigateToInvoiceTemplates();
    }

    @Test(priority = 3, description = "Step 3: Sorting functionality on Invoice Template Page", dependsOnMethods = "Navigate_to_Invoice_Template")
    @Severity(SeverityLevel.MINOR)
    @Story("Verify sorting functionality")
    @Description("Check that columns in Invoice Templates Page can be sorted")
    public void Sorting_Functionality() throws InterruptedException {
        Logs.info(test, "Checking sorting functionality");

        invoiceTemplatePage.verifyColumnSorting(By.xpath("(//th[normalize-space()='Internal Name'])[1]"), By.xpath("//table//tbody/tr/td[1]"), "Internal Name");

        invoiceTemplatePage.verifyColumnSorting(By.xpath("(//th[normalize-space()='External Name'])[1]"), By.xpath("//table//tbody/tr/td[2]"), "External Name");

        invoiceTemplatePage.verifyColumnSorting(By.xpath("(//th[normalize-space()='Date Created'])[1]"), By.xpath("//table//tbody/tr/td[5]"), "Date Created");

        invoiceTemplatePage.verifyColumnSorting(By.xpath("(//th[normalize-space()='Created By'])[1]"), By.xpath("//table//tbody/tr/td[6]"), "Created By");

        invoiceTemplatePage.verifyColumnSorting(By.xpath("(//th[normalize-space()='Date Updated'])[1]"), By.xpath("//table//tbody/tr/td[7]"), "Date Updated");

        Logs.pass(driver, test, "All columns sorting verified successfully");
    }

    @Test(priority = 4, description = "Step 4: Action icons visibility", dependsOnMethods = "Navigate_to_Invoice_Template")
    @Severity(SeverityLevel.NORMAL)
    @Story("Verify action icons visibility")
    @Description("Ensure all action icons are visible on Invoice Templates Page")
    public void Action_icons_visibility() throws InterruptedException {
        invoiceTemplatePage.verifyActionIcons();
    }

    @Test(priority = 5, description = "Step 5: Verify delete functionality", dependsOnMethods = "Navigate_to_Invoice_Template")
    @Severity(SeverityLevel.NORMAL)
    @Story("Verify delete functionality")
    @Description("Check the response when admin click on delete")
    public void delete_Functionality() throws InterruptedException {
        invoiceTemplatePage.deleteFirstRecord();
    }

    @Test(priority = 6, description = "Step 6: Edit functionality", dependsOnMethods = "Navigate_to_Invoice_Template")
    @Severity(SeverityLevel.NORMAL)
    @Story("Verify edit functionality")
    @Description("Verify that Invoice Templates can be edited")
    public void Edit_Functionality() throws InterruptedException {
        invoiceTemplatePage.editFirstRecord(firstName, lastName);
    }

    @Test(priority = 7, description = "Step 7: Copy functionality", dependsOnMethods = "Navigate_to_Invoice_Template")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Verify Copy functionality")
    @Description("Verify Copy/updates are correctly saved in Invoice Templates")
    public void Copy_Functionality() throws InterruptedException {
        invoiceTemplatePage.copyFirstRecord();
    }

    @Test(priority = 8, description = "Step 8: Toggle status functionality", dependsOnMethods = "Navigate_to_Invoice_Template")
    @Severity(SeverityLevel.NORMAL)
    @Story("Verify toggle status functionality")
    @Description("Verify status can be toggled between Active/Inactive")
    public void Toggle_Status_Functionality() throws InterruptedException {
        invoiceTemplatePage.toggleStatusTwice();
    }

    @Test(priority = 9, description = "Step 9: Search functionality", dependsOnMethods = "Navigate_to_Invoice_Template")
    @Severity(SeverityLevel.NORMAL)
    @Story("Verify search functionality")
    @Description("Test positive and negative search scenarios")
    public void Search_Functionality() throws InterruptedException {
        // Positive search
        invoiceTemplatePage.performSearch("Pnkj");
        Thread.sleep(2000);

        // Negative search
        invoiceTemplatePage.performSearch("RandomTextNotExist");
        Thread.sleep(2000);
        if (!invoiceTemplatePage.isNoDataDisplayed()) {
            Logs.warn(driver, test, "No data message not displayed for invalid search");
        }

        // Reset search
        invoiceTemplatePage.clearSearch();
    }

    @Test(priority = 10, description = "Step 10: Filter functionality", dependsOnMethods = "Navigate_to_Invoice_Template")
    @Severity(SeverityLevel.NORMAL)
    @Story("Verify filter functionality")
    @Description("Test status filter functionality")
    public void Filter_Functionality() throws InterruptedException {
        // Test Active filter
        invoiceTemplatePage.selectStatusFilter("Active");
        invoiceTemplatePage.verifyStatusFilter("Active");

        // Test Inactive filter
        invoiceTemplatePage.selectStatusFilter("Inactive");
        invoiceTemplatePage.verifyStatusFilter("Inactive");

        // Test All Status filter
        invoiceTemplatePage.selectStatusFilter("All Status");
        invoiceTemplatePage.verifyStatusFilter("All Status");
    }

    @Test(priority = 11, description = "Step 11: Add Invoice Template functionality", dependsOnMethods = "Navigate_to_Invoice_Template")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Verify add invoice template functionality")
    @Description("Check the response when admin click on Add invoice template")
    public void Add_Invoice_Template_Functionality() throws InterruptedException {
        invoiceTemplatePage.verifyAddInvoiceTemplateNavigation();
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
