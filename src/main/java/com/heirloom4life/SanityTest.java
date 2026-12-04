package com.heirloom4life;

import java.io.IOException;
import org.testng.annotations.*;
import io.qameta.allure.*;
import workflows.*;
import base.BasePage;
import extensions.WebActions;
import utilities.TestData;

public class SanityTest extends BasePage {

	private LoginFlow loginFlow;
	private SignOutFlow signOutFlow;
	private OtpFlow otpFlow;
	private AddDocumentFlow addDocumentFlow;

	public SanityTest() throws IOException {
		super();
	}

	@BeforeClass(alwaysRun = true)
	public void initDriver() {
		setup(getDriver());
	}

	@AfterClass(alwaysRun = true)
	public void stopDriver() {
		teardown(driver);
	}

	@Feature("Login")
	@Severity(SeverityLevel.CRITICAL)
	@Description("Login to the app with email account.")
	@Test(priority = 1, dataProvider = "globalProvider", dataProviderClass = TestData.class)
	public void userLoginTest(String accountName) {
		loginFlow = new LoginFlow(driver);
		loginFlow.userLogin(accountName);
	}

	@Feature("Login")
	@Severity(SeverityLevel.CRITICAL)
	@Description("Login to the app with an email OTP.")
	@Test(priority = 2, enabled = false, dataProvider = "globalProvider", dataProviderClass = TestData.class)
	public void userLoginWithCodeTest(String accountName) {
		WebActions.maskTestParameters();
		otpFlow = new OtpFlow(driver);
		otpFlow.userLogin(accountName);
	}

	@Feature("Add document")
	@Severity(SeverityLevel.NORMAL)
	@Description("Add a document to the memoir.")
	@Test(priority = 3, dataProvider = "globalProvider", dataProviderClass = TestData.class)
	public void AddDocumentTest(String documentName, String chosenOption) {
		addDocumentFlow = new AddDocumentFlow(driver);
		addDocumentFlow.addDocument(documentName, chosenOption);
	}

	@Feature("Sign Out")
	@Severity(SeverityLevel.CRITICAL)
	@Description("Sign out of the app.")
	@Test(priority = 4)
	public void userSignOutTest() {
		signOutFlow = new SignOutFlow(driver);
		signOutFlow.SignOutFlow();
	}
}
