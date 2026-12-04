package workflows;

import extensions.*;
import io.qameta.allure.Allure;
import org.openqa.selenium.*;
import java.time.Instant;
import jakarta.mail.MessagingException;
import pageObjects.*;
import utilities.MailUtil;
import utilities.WaitForElement;

public class OtpFlow {
    private final LoginPage login;
    private final WelcomeBackPage welcomeBack;
    private final SignInWithCodePage signInWithCode;
    private final StoriesPage stories;

    public OtpFlow(WebDriver driver) {
        login = new LoginPage(driver);
        welcomeBack = new WelcomeBackPage(driver);
        signInWithCode = new SignInWithCodePage(driver);
        stories = new StoriesPage(driver);
    }

    public void userLogin(String email) {

		Allure.step("User login with OTP flow", () -> {
            WebElement emailLink = login.emailLink();
			MobileActions.click(emailLink);
            WebElement signInLink = login.signInLink();
			MobileActions.click(signInLink);
            WebElement signInWithCodeLink = welcomeBack.signInWithCodeLink();
            MobileActions.click(signInWithCodeLink);
            WebElement emailField = welcomeBack.emailField();
            MobileActions.enterText(emailField, email);
            WebElement sendCodeButton = signInWithCode.sendCode();
            Instant requested = Instant.now();
            MobileActions.click(sendCodeButton);
            // The code screen shows once the app has asked for the code; only then look for the email.
            WaitForElement.waitFor(() -> signInWithCode.otpField(), "element displayed", 40);
            String otpCode = "";
            try {
                // Fails the test if no new email from Heirloom with a code arrives within 60 seconds of the click.
                otpCode = MailUtil.findCodeSince(MailUtil.MAIL_SENDER, requested, 60);
            } catch (MessagingException e) {
                Verifications.assertFailed("Could not read the inbox: " + e.getMessage());
            }
            // Type the code digit by digit, like a user; the app signs in by itself after the last digit.
            WebElement codeField = signInWithCode.otpField();
            MobileActions.tap(codeField);
            MobileActions.enterText(codeField, otpCode, true);
            // The app signs in by itself after the last digit; wait for the home screen instead of looking once.
            WebElement title = WaitForElement.waitFor(() -> stories.title(), "element displayed", 40);
            Verifications.verifyText(MobileActions.getText(title), "Stories");
		});
    }
}
