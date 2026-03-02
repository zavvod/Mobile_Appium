package remindly.pages;

import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import remindly.core.BasePage;

import java.nio.charset.Charset;

public class MainScreenPage extends BasePage {

    public MainScreenPage(AppiumDriver driver) {
        super(driver);
    }

    public boolean isNoReminderTextPresent() {
        return isElementPresent(By.id("no_reminder_text"));
    }

    public void tapOnAddReminderButton() {
        tap(By.id("add_reminder"));
    }

    public String isReminderTitlePresent() {
        return isTextPresent(By.id("recycle_title"));
    }

    // Метод проверки текста в локаторе
    public String isTextPresent(By text) {
        return driver.findElement(text).getText();
    }

    public String isReminderDateTimePresent() {
        return getTextFromElement(By.id("recycle_date_time"));
    }
}
