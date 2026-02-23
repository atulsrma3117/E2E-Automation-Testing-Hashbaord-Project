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
@Feature("Add Invoice Templates With Product Test")
public class AddInvoiceTemplatesWithProduct_Test extends StartupCode {
    WebDriverWait wait;

    private Login_Page loginPage;
    private NavigationPage navigationPage;
    private InvoiceTemplatePage invoiceTemplatePage;
    private AddInvoiceTemplatePage addInvoiceTemplatePage;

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

        Logs.info(test, "🚀 Started Add Invoice Templates With Product Test");
    }

    @Test(priority = 1, description = "Step 01: Login Flow")
    @Step("Login Flow")
    @Description("admin should be able to login")
    public void Login() throws InterruptedException {
        loginPage.enterEmail("pnkj@yopmail.com");
        loginPage.enterPassword("Admine51%%!");
        loginPage.clickSignIn();
        Logs.pass(driver, test, "User logged in successfully");
    }

    @Test(priority = 2, description = "Step 2: Navigate to Invoice Template Page", dependsOnMethods = "Login")
    @Severity(SeverityLevel.NORMAL)
    @Step("Navigate to Invoice Template Page")
    @Description("Check the response when admin clicks save with selecting a product")
    public void Navigate_to_Invoice_Template() throws InterruptedException {
        navigationPage.navigateToInvoiceTemplates();
        Logs.pass(driver, test, "Navigated to Invoice Templates Page");
    }

    @Test(priority = 3, description = "Step 3: Fill basic invoice template details", dependsOnMethods = "Navigate_to_Invoice_Template")
    @Severity(SeverityLevel.NORMAL)
    @Step("Fill basic invoice template details")
    @Description("Verify that admin should be able to add invoice template")
    public void Add_Invoice_Template() throws InterruptedException {
        Thread.sleep(2000);
        Logs.info(test, "Clicking Add Invoice Template button");

        invoiceTemplatePage.clickAddInvoiceTemplate();
        addInvoiceTemplatePage.fillBasicDetails(firstName, lastName, TwoDigitNumber);

        Logs.pass(driver, test, "Invoice Template Basic Details Saved");
        addInvoiceTemplatePage.clickSaveNext();
    }

    @Test(priority = 4, description = "Step 4: Selected Product scenario", dependsOnMethods = "Add_Invoice_Template")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Attempt to save with selecting a product")
    @Description("Check the response when admin clicks save with selecting a product")
    public void With_selected_Product() throws InterruptedException {
        Logs.info(test, "Selecting products");
        addInvoiceTemplatePage.selectProducts("day", 2);
        Logs.pass(driver, test, "Product selected and saved successfully");
    }

    @Test(priority = 5, description = "Step 5: Fill Bank Details", dependsOnMethods = "With_selected_Product")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Add Bank Details")
    @Description("Verify that admin can fill bank details correctly")
    public void Fill_bank_details() throws InterruptedException {
        Logs.info(test, "Filling bank details fields");
        addInvoiceTemplatePage.fillBankDetails();
        Logs.pass(driver, test, "Bank Details Saved Successfully");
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
