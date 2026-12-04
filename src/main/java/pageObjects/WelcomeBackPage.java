package pageObjects;

import io.appium.java_client.MobileBy;
import org.openqa.selenium.*;

public class WelcomeBackPage {

	private WebDriver _driver;

	public WelcomeBackPage(WebDriver driver) {
		_driver = driver;
    }

    public WebElement title() {
        return _driver.findElement(MobileBy.AndroidUIAutomator("new UiSelector().text(\"Welcome Back\")"));
    }

   
    // The input fields are found by their placeholder text.
    public WebElement emailField() {
        return _driver.findElement(MobileBy.AndroidUIAutomator("new UiSelector().text(\"you@example.com\")"));
    }

    public WebElement passwordField() {
        return _driver.findElement(MobileBy.AndroidUIAutomator("new UiSelector().text(\"At least 6 characters\")"));
    }

    // The round button to the right of the password field.
    public WebElement signInButton() {
        return _driver.findElement(MobileBy.AccessibilityId("Sign In"));
    }

    public WebElement forgotPasswordLink() {
        return _driver.findElement(MobileBy.AccessibilityId("Forgot password?"));
    }

    public WebElement signInWithCodeLink() {
        return _driver.findElement(MobileBy.AccessibilityId("Sign in with a code instead"));
    }

    public WebElement createAccountLink() {
        return _driver.findElement(MobileBy.AccessibilityId("Don't have an account? Create one"));
    }
}
