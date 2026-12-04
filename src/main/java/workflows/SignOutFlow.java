package workflows;

import extensions.*;
import io.qameta.allure.Allure;
import org.openqa.selenium.*;
import pageObjects.*;

public class SignOutFlow {

    private final NavigationPage navigation;
    private final AccountPage account;
    private final LoginPage login;

    public SignOutFlow(WebDriver driver) {
        navigation = new NavigationPage(driver);
        account = new AccountPage(driver);
        login = new LoginPage(driver);
    }

    public void SignOutFlow() {

		Allure.step("Sign out flow", () -> {

            WebElement accountTab = navigation.navigationBar("Account");
            MobileActions.click(accountTab);
            WebElement signOut = account.scrollToName("Sign Out");
            MobileActions.click(signOut);
            WebElement signOutConfirm = account.byName("Sign Out");
            MobileActions.click(signOutConfirm);
            String title = MobileActions.getText(login.title());
            Verifications.verifyText(title, "Heirloom");
		});
  }
}
