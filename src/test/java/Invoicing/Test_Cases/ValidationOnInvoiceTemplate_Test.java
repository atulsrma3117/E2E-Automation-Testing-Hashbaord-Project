package Invoicing.Test_Cases;

import Invoicing.Pages.AddInvoiceTemplatePage;
import Invoicing.Pages.InvoiceTemplatePage;
import Invoicing.Pages.NavigationPage;
import Login.Pages.Login_Page;
import io.qameta.allure.*;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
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
@Feature("Validation on Invoice Template")
public class ValidationOnInvoiceTemplate_Test extends StartupCode {

    private Login_Page loginPage;
    private NavigationPage navigationPage;
    private InvoiceTemplatePage invoiceTemplatePage;
    private AddInvoiceTemplatePage addInvoiceTemplatePage;
    WebDriverWait wait;

    @BeforeClass
    @Step("Step 1: Launch browser")
    public void setup() throws InterruptedException {
        AllureEnvWriter.createEnvFile();
        driver = setup1();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        loginPage = new Login_Page(driver);
        navigationPage = new NavigationPage(driver, test);
        invoiceTemplatePage = new InvoiceTemplatePage(driver, test);
        addInvoiceTemplatePage = new AddInvoiceTemplatePage(driver, test);

        Logs.info(test, "Started Validation on Invoice Template Test");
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
        navigationPage.navigateToInvoiceTemplates();
    }

    @Test(priority = 3, description = "Step 3: Navigate to Add Invoice Template Page", dependsOnMethods = "Navigate_to_Invoice_Template")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Navigate to Add Invoice Template Page")
    @Description("After login, navigate to the Add Invoice Templates Page and then clicked on back button")
    public void Template_creation_cancelled() throws InterruptedException {
        Logs.info(test, "Navigating to Add Invoice Template page");
        invoiceTemplatePage.clickAddInvoiceTemplate();

        // Fill some data and then go back
        addInvoiceTemplatePage.fillBasicDetails(firstName, lastName, "13");

        Logs.info(test, "🔙 Clicked Back, navigated to Invoice Templates Page");
        addInvoiceTemplatePage.clickBack();
        Thread.sleep(1500);

        // Navigate back to add template page
        invoiceTemplatePage.clickAddInvoiceTemplate();
        Logs.info(test, "🔄 Reopened Add Invoice Template Page");
        Thread.sleep(2000);

        // Verify fields are empty (fresh start)
        String internalName = addInvoiceTemplatePage.getInternalNameValue();
        String externalName = addInvoiceTemplatePage.getExternalNameValue();
        String gstValue = addInvoiceTemplatePage.getGstValue();

        if (internalName.isEmpty() && externalName.isEmpty() && gstValue.isEmpty()) {
            Logs.info(test, "✅ Fresh start verified: All fields are empty after reopening Add Invoice Template.");
        } else {
            Logs.warn(driver, test, "❌ Fields are not reset! Internal='" + internalName + "', External='" + externalName + "', GST='" + gstValue + "'");
        }

        Assert.assertTrue(internalName.isEmpty(), "❌ Internal Name should be empty on fresh start!");
        Assert.assertTrue(externalName.isEmpty(), "❌ External Name should be empty on fresh start!");
        Assert.assertTrue(gstValue.isEmpty(), "❌ GST field should be empty on fresh start!");
    }

    @Test(priority = 4, description = "Step 4: Fill basic invoice template details", dependsOnMethods = "Template_creation_cancelled")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Enter Invoice Template details")
    @Description("Verify that the admin is able to add an invoice template")
    public void Add_Invoice_Template() throws InterruptedException {
        Thread.sleep(2000);
        Logs.info(test, "Testing validation workflow");

        // Test validation workflow
        addInvoiceTemplatePage.validateRequiredFields(firstName, lastName, TwoDigitNumber);

        // Go back and verify data persistence
        Thread.sleep(1500);
        addInvoiceTemplatePage.clickBack();
        Logs.info(test, "Navigated Back to verify persisted data");

        // Validate data persistence
        addInvoiceTemplatePage.validateDataPersistence(firstName, lastName, TwoDigitNumber);

        // Continue with save
        addInvoiceTemplatePage.clickSaveNext();
        Thread.sleep(1500);
    }

    @Test(priority = 5, description = "Step 5: Not Selected Product scenario", dependsOnMethods = "Add_Invoice_Template")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Attempt to save without selecting a product")
    @Description("Check the response when admin clicks save without selecting a product")
    public void Not_selected_Product() throws InterruptedException {
        Logs.info(test, "Testing product selection");
        addInvoiceTemplatePage.selectProducts("day", 2);
        Logs.info(test, "Clicked Save & Next to go to Bank Details page");
    }

    @Test(priority = 6, description = "Step 6: Fill Bank Details", dependsOnMethods = "Not_selected_Product")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Add Bank Details")
    @Description("Verify that admin can fill bank details correctly")
    public void Fill_bank_details() throws InterruptedException {
        addInvoiceTemplatePage.fillBankDetailsWithValidation();
        Logs.info(test, "Clicked final Save & Next to complete Bank Details step");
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
