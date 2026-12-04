package workflows;

import extensions.*;
import io.qameta.allure.Allure;
import org.openqa.selenium.*;
import pageObjects.*;
import utilities.WaitForElement;

public class LoginFlow {

    private final LoginPage login;
    private final StoriesPage stories;

    public LoginFlow(WebDriver driver) {
        login = new LoginPage(driver);
        stories = new StoriesPage(driver);
    }

    public void userLogin(String email) {
		WebActions.maskTestParameters();

		Allure.step("User login flow", () -> {

			WebElement googleLink = login.googleLink();
			MobileActions.click(googleLink);
			WebElement account = login.chooseAccount(email);
			MobileActions.click(account);
			// The splash screen shows while the app signs in, so wait for the home screen.
			WebElement title = WaitForElement.waitFor(() -> stories.title(), "element displayed", 40);
			Verifications.verifyText(MobileActions.getText(title), "Stories");
		});
    }
}
