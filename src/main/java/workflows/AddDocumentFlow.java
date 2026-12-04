package workflows;

import extensions.*;
import io.qameta.allure.Allure;
import org.openqa.selenium.*;
import pageObjects.*;

public class AddDocumentFlow {
  private final MediaPage media;
  private final MemoirPage memoir;
  private final NavigationPage navigation;

    public AddDocumentFlow(WebDriver driver) {
      media = new MediaPage(driver);
      memoir = new MemoirPage(driver); 
      navigation = new NavigationPage(driver);
    }

    public void addDocument(String documentName, String chosenOption) {
		Allure.step("Add document " + documentName + " flow with " + chosenOption + " option", () -> {
      WebElement mediaTab = navigation.navigationBar("Media");
      MobileActions.click(mediaTab);
      WebElement plusIcon = media.plusIcon();
      MobileActions.click(plusIcon);
      WebElement addToMemoir = memoir.addToMemoir(chosenOption);
      MobileActions.click(addToMemoir);
      WebElement document = memoir.uploadFile(documentName);
      // Check the name before the click: the picker closes after a file is chosen.
      Verifications.verifyText(MobileActions.getText(document), documentName);
      MobileActions.click(document);
    });
  }
}
