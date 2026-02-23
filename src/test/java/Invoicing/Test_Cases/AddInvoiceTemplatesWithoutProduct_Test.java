package Invoicing.Test_Cases;

import Invoicing.Pages.AddInvoiceTemplatePage;
import Invoicing.Pages.InvoiceTemplatePage;
import Invoicing.Pages.NavigationPage;
import Login.Pages.Login_Page;
import io.qameta.allure.*;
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
@Feature("Add Invoice Templates Without Product Test")
public class AddInvoiceTemplatesWithoutProduct_Test extends StartupCode {

    private Login_Page loginPage;
    private NavigationPage navigationPage;
    private InvoiceTemplatePage invoiceTemplatePage;
    private AddInvoiceTemplatePage addInvoiceTemplatePage;
    WebDriverWait wait;

    @BeforeClass
    @Step("Launch browser")
    public void setup() throws InterruptedException {
        AllureEnvWriter.createEnvFile();
        driver = setup1();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        loginPage = new Login_Page(driver);
        navigationPage = new NavigationPage(driver, test);
        invoiceTemplatePage = new InvoiceTemplatePage(driver, test);
        addInvoiceTemplatePage = new AddInvoiceTemplatePage(driver, test);

        Logs.info(test, "🚀 Started Add Invoice Templates Without Product Test");
    }

    @Test(priority = 1, description = "Step 1: Login with user")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Login with valid user credentials")
    @Description("Login with user and navigate to the Invoice Templates")
    public void Login() throws InterruptedException {
        loginPage.enterEmail("pnkj@yopmail.com");
        loginPage.enterPassword("Admine51%%!");
        loginPage.clickSignIn();
        Logs.pass(driver, test, "✅ User logged in successfully");
    }

    @Test(priority = 2, description = "Step 2: Navigate to Invoice Template Page", dependsOnMethods = "Login")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Navigate to Invoice Template Page")
    @Description("After login, navigate to the Invoice Templates Page")
    public void Navigate_to_Invoice_Template() throws InterruptedException {
        navigationPage.navigateToInvoiceTemplates();
        Logs.pass(driver, test, "✅ Navigated to Invoice Templates Page");
    }

    @Test(priority = 3, description = "Step 3: Fill basic invoice template details", dependsOnMethods = "Navigate_to_Invoice_Template")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Enter Invoice Template details")
    @Description("Verify that the admin is able to add an invoice template")
    public void Add_Invoice_Template() throws InterruptedException {
        Thread.sleep(2000);
        Logs.info(test, "Clicking Add Invoice Template");

        invoiceTemplatePage.clickAddInvoiceTemplate();
        addInvoiceTemplatePage.fillBasicDetails(firstName, lastName, TwoDigitNumber);

        Logs.pass(driver, test, "✅ Invoice Template Basic Details Saved");
        addInvoiceTemplatePage.clickSaveNext();
    }

    @Test(priority = 4, description = "Step 4: Not Selected Product scenario", dependsOnMethods = "Add_Invoice_Template")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Attempt to save without selecting a product")
    @Description("Check the response when admin clicks save without selecting a product")
    public void Withnot_selected_Product() throws InterruptedException {
        Logs.info(test, "ℹ Clicking Save & Next without selecting product");
        addInvoiceTemplatePage.skipProductSelection();
        Logs.pass(driver, test, "✅ System saving without product selection");
    }

    @Test(priority = 5, description = "Step 5: Fill Bank Details", dependsOnMethods = "Withnot_selected_Product")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Add Bank Details")
    @Description("Verify that admin can fill bank details correctly")
    public void Fill_bank_details() throws InterruptedException {
        Logs.info(test, "ℹ Filling bank details fields");
        addInvoiceTemplatePage.fillBankDetails();
        Logs.pass(driver, test, "✅ Bank Details Saved Successfully");
    }

    @AfterMethod
    public void takescreenshot(ITestResult result) throws IOException {
        tearDown1(result);
    }

    @AfterClass
    public void QuitBrowser() throws InterruptedException {
        quitDriver();
        finalizeReport();
        Logs.info(test, "ℹ Browser closed and report finalized");
    }
}
