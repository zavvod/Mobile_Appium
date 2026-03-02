package remindly.core;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import lombok.Getter;
import org.openqa.selenium.By;
import org.testng.ITestResult;
import remindly.pages.MainScreenPage;
import remindly.pages.ReminderPage;

import java.time.Duration;

public class ApplicationManager extends EmulatorHelper {
    //* Задаём параметры запуска мобильного приложения:
    UiAutomator2Options options;

    @Getter
    MainScreenPage mainScreenPage;

    @Getter
    ReminderPage reminderPage;

    public void setUp() {
        start_appium("127.0.0.1", 4723, "info");
        console_idea("console_idea.log");
        console_appium("console_appium.log");
        console_device("console_device.log", "E");
        //! console_app(); Не тут потому что приложение на этом уровне ещё не запущено и собирать логин неоткуда
    }

    public void init() {
        options = new UiAutomator2Options()
                .setPlatformVersion("10")
                .setDeviceName("mob")
                .setAppPackage("com.blanyal.remindly")
                .setAppActivity("com.blanyal.remindme.MainActivity")
                .setAutomationName("UiAutomator2")
                // Отключает системные анимации Android во время теста.
                .amend("appium:disableWindowAnimation", "true") // true - отключить анимации, false - включить
                // Позволяет Appium автоматически выводить Page Source (XML-разметку текущего экрана) в лог, если поиск элемента завершился ошибкой.
                .amend("appium:printPageSourceOnFindFailure", "true") // true - сохранять ".xml" Page Source при ошибке поиска элемента, false - не печатать
                .amend("appium:ensureWebviewsHavePages", true)
                .amend("appium:nativeWebScreenshot", true)
                .amend("appium:newCommandTimeout", 3600)
                .amend("appium:connectHardwareKeyboard", true);

        driver = new AndroidDriver(service.getUrl(), options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        clear_logcat_buffer();
        start_video_recording();
        driver.findElement(By.id("android:id/button1")).click();
        mainScreenPage = new MainScreenPage(driver);
        reminderPage = new ReminderPage(driver);
    }

    public void stop(ITestResult result) {
        console_app("console_app.log", "W");
        take_screenshot(result);
        stop_video_recording(result);
        save_page_source_file(result);
        stop_device_logging();
    }

    public void tearDown() {
        stop_appium();
    }
}
