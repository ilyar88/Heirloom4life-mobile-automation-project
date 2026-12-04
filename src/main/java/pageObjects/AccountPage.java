package pageObjects;

import io.appium.java_client.MobileBy;
import org.openqa.selenium.*;

public class AccountPage {

	private WebDriver _driver;

	public AccountPage(WebDriver driver) {
		_driver = driver;
    }

    // Any Account menu item or button, found by its exact visible text (e.g. "Notifications", "Sign Out").
    public WebElement byName(String name) {
        return _driver.findElement(MobileBy.AndroidUIAutomator("new UiSelector().text(\"" + name + "\")"));
    }
    // Same lookup for an item further down the Account page: the page is scrolled until the text shows.
    public WebElement scrollToName(String name) {
        return _driver.findElement(MobileBy.AndroidUIAutomator(
                "new UiScrollable(new UiSelector().className(\"android.widget.ScrollView\")).scrollIntoView(new UiSelector().text(\"" + name + "\"))"));
    }
}
