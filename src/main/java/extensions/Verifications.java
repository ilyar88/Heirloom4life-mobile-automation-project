package extensions;

import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;
import io.qameta.allure.Allure;

public class Verifications {

    public static void verifyEquals(String actual, String expected) {
        Allure.step("Verify text: " + actual + " is equal to " + expected, () -> {
            Assert.assertEquals(actual, expected,
                    "Verify equals failed: " + actual + " is not equal to: " + expected);
        });
    }

    public static void verifyText(String actual, String expected) {
        Allure.step("Verify text: " + expected + " is in " + actual, () -> {
            Assert.assertTrue(actual.contains(expected),
                "Verify text failed: '" + actual + "', does not contain: '" + expected + "'");
        });
    }

    public static void assertFailed(String message) {
        Allure.step("Assert failed", () -> {
            Assert.fail(message);
        });
    }

    public static void isDisplayed(WebElement elem, boolean expected) {
        Allure.step("Verify display: " + WebActions.functionName(elem), () -> {
            boolean actual = elem != null && elem.isDisplayed();
            Assert.assertEquals(actual, expected,
                    "Verify display failed for: " + WebActions.functionName(elem));
        });
    }

    // Collects the soft failures of the running test; BasePage reports them when the test ends.
    private static SoftAssert softAssert = new SoftAssert();

    public static void verifyTextSoft(String actual, String expected) {
        Allure.step("Verify soft assert text: " + expected + " is in " + actual, () -> {
        	softAssert.assertTrue(actual.contains(expected),
                    "Verify text failed: '" + actual + "', does not contain: '" + expected + "'");
        });
    }

    // Fails if any soft verification failed since the previous call, and starts a new collection.
    public static void assertAllSoft() {
        SoftAssert collected = softAssert;
        softAssert = new SoftAssert();
        collected.assertAll();
    }
}
