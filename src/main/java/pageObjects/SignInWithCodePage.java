package pageObjects;

import io.appium.java_client.MobileBy;
import org.openqa.selenium.*;

public class SignInWithCodePage {

	private WebDriver _driver;

	public SignInWithCodePage(WebDriver driver) {
		_driver = driver;
    }

    public WebElement sendCode() {
        return _driver.findElement(MobileBy.AccessibilityId("Send code"));
    }

    // The code input: the screen's text field, which takes all 6 digits.
    public WebElement otpField() {
        return _driver.findElement(MobileBy.AndroidUIAutomator("new UiSelector().className(\"android.widget.EditText\")"));
    }

    public WebElement signInButton() {
        return _driver.findElement(MobileBy.AccessibilityId("Sign in"));
    }

    public WebElement signInWithPassword() {
        return _driver.findElement(MobileBy.AccessibilityId("Sign in with password instead"));
    }
}
