package remindly.pages;

import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebElement;
import remindly.core.BasePage;

import java.util.Arrays;
import java.util.Collection;

public class ReminderPage extends BasePage {
    public ReminderPage(AppiumDriver driver) {
        super(driver);
    }

    public ReminderPage addReminderTitle(String text) {
        type(By.id("reminder_title"),text);
        return this;
    }

    public ReminderPage tapOnDateField() {
        tap(By.id("set_date"));
        return this;
    }

    // * ***************************** chooseDate *********************************
    public ReminderPage chooseDate(String targetYear, String targetMonth, int targetDay) {
        chooseYear(targetYear);
        chooseMonth(targetMonth);
        // android.view.View[@content-desc="03 July 2025"]
        choseDay(targetDay, targetMonth, targetYear);
        return this;
    }


    // * ***************************** chooseYear *********************************
    public void chooseYear(String targetYear) {
        // Находим элемент где отображается текущий год
        By selectedYearElement = By.id("date_picker_year");

        // Извлекаем текущий год
        int currentYearInt = Integer.parseInt(getTextFromElement(selectedYearElement));
        System.out.println("Текущий год: " + currentYearInt);

        // Преобразуем заданный год в число
        int targetYearInt = Integer.parseInt(targetYear);
        System.out.println("Выбранный год: " + targetYearInt);

        if (targetYearInt == currentYearInt) {
            System.out.println("Уже выбран нужный год. Заданный год: " + targetYear + ", фактический год: " + currentYearInt);
            return; // Уже выбран нужный год
        }

        // Вычисляем разницу
        int diffCount = targetYearInt - currentYearInt;
        System.out.println("Разница между " + currentYearInt + " и " + targetYear + " = " + diffCount + ", движемся: " + (diffCount > 0 ? "вперёд" : "назад"));

        // Нажимаем на поле выбора года
        tap(By.id("date_picker_year"));

        // Если diff > 0 – целевой год больше текущего: свайп вверх diff раз
        for (int i = 0; i < Math.abs(diffCount); i++) {
            if (diffCount > 0) {
                swipeYearUp();
            } else {
                swipeYearDown();
            }
        }
        // После свайпов находим нужный элемент года (он теперь должен иметь "selected")
        tap(By.xpath("//android.widget.TextView[@content-desc='" + targetYearInt + "']"));
    }

    public void swipeYearDown() {
        // Пример: свайп от нижней части списка к верхней
        Point start = new Point(530, 1200);
        Point end = new Point(530, 1350);
        swipe(start, end,200,1000);
    }

    public void swipeYearUp() {
        // Пример: свайп от верхней части списка к нижней
        Point start = new Point(530, 1350);
        Point end = new Point(530, 1200);
        swipe(start, end,200,1000);
    }

    // * ***************************** chooseMonth *********************************

    /**
     * Выбирает целевой месяц, сравнивая его с текущим выбранным месяцем.
     * Если текущий месяц не равен целевому, выполняет нужное число свайпов.
     * Если разница положительная – свайпает вниз, если отрицательная – вверх.
     */
    public void chooseMonth(String targetMonth) {
        System.out.println("Выбранный месяц: " + targetMonth);
        // Получаем текущий выбранный месяц через наш новый метод
        String currentMonth = getCurrentMonth();
        System.out.println("Текущий месяц: " + currentMonth);

        // Получаем индекс текущего месяца
        int currentMonthIndex = getMonthIndex(currentMonth);
        // Получаем индекс целевого месяца
        int targetMonthIndex = getMonthIndex(targetMonth);

        if (targetMonthIndex == currentMonthIndex) {
            System.out.println("Уже выбран нужный месяц: " + targetMonth);
            return;
        }

        // Вычисляем разницу между текущим и целевым месяцами
        int diff = targetMonthIndex - currentMonthIndex;
        System.out.println("Разница между `" + currentMonth + "` и `" + targetMonth + "` = `" + diff + "` месяцев, движемся: " + (diff > 0 ? "вперёд" : "назад"));

        for (int i = 0; i < Math.abs(diff); i++) {
            if (diff > 0) {
                swipeMonthDown();
            } else {
                swipeMonthUp();
            }
        }
    }

    public String getCurrentMonth() {
        // Находим элемент с выбранным месяцем
        By selectedDateLocator = By.xpath("//android.view.View[contains(@content-desc, 'selected')]");
        // Получаем атрибут content-desc
        String selectedDateContentDesc = driver.findElement(selectedDateLocator).getAttribute("content-desc");
        // Разбиваем строку по пробелам: ожидается формат "DD Month YYYY"
        String[] date = selectedDateContentDesc.split(" ");
        System.out.println("Локатор выбранного дня: " + Arrays.toString(date));
        System.out.println("Локатор выбранного дня: " + date[0] + " " + date[1] + " " + date[2] + " " + date[3]);
        // date[1] – это название месяца
        return date[1];
    }

    /* Получение порядкового номера месяца по его названию */
    private int getMonthIndex(String monthName) {
        switch (monthName.toLowerCase()) {
            case "january":
                return 1;
            case "february":
                return 2;
            case "march":
                return 3;
            case "april":
                return 4;
            case "may":
                return 5;
            case "june":
                return 6;
            case "july":
                return 7;
            case "august":
                return 8;
            case "september":
                return 9;
            case "october":
                return 10;
            case "november":
                return 11;
            case "december":
                return 12;
            default:
                throw new IllegalArgumentException("Неизвестный месяц: " + monthName);
        }
    }
    public void swipeMonthDown() {
        // Свайп для перехода к следующему месяцу:
        Point start = new Point(530, 1400);
        Point end = new Point(530, 1000);
        swipe(start, end,200,1000);
    }

    public void swipeMonthUp() {
        // Свайп для перехода к предыдущему месяцу:
        Point start = new Point(530, 1000);
        Point end = new Point(530, 1400);
        swipe(start, end,200,1000);
    }

    // * ***************************** chooseDay *********************************
    public void choseDay(int targetDay, String targetMonth, String targetYear) {
        // Формируем строку дня с ведущим нулем, если требуется
        System.out.println("Выбранный день: `" + targetDay + "`");
        String currentYear = getCurrentYear(targetMonth);
        System.out.println("Выбранный год: `" + currentYear + "`");
        String currentMonth = getChosenMonth(targetMonth);
        System.out.println("Выбранный месяц: `" + currentMonth + "`");
        String chosenDate = getCurrentDay(targetDay, targetMonth, targetYear);
        System.out.println("Выбранная дата: `" + chosenDate + "`");
        // Локатор для дня
        By dayLocator = By.xpath("//android.view.View[contains(@content-desc,'" + chosenDate + "')]");
        WebElement dayElement = driver.findElement(dayLocator);
        dayElement.click();
        System.out.println("Локатор `" + dayElement.getAttribute("content-desc") + "` выбран.");
    }
    public String getCurrentYear(String targetMonth) {
        pause(1000);
        // Находим элемент с выбранным месяцем
        By currentYearLocator = By.xpath("//android.view.View[contains(@content-desc, '" + targetMonth + "')]");
        // Получаем атрибут content-desc
        String selectedDateContentDesc = driver.findElement(currentYearLocator).getAttribute("content-desc");
        // Разбиваем строку по пробелам: ожидается формат "DD Month YYYY" и создаём массив из 3 частей
        String[] date = selectedDateContentDesc.split(" ");
        // currentYear[2] – это год
        return date[2];
    }

    private String getChosenMonth(String targetMonth) {
        // Находим элемент с выбранным месяцем
        By currentMonthLocator = By.xpath("//android.view.View[contains(@content-desc, '" + targetMonth + "')]");
        // Получаем атрибут content-desc
        String selectedDateContentDesc = driver.findElement(currentMonthLocator).getAttribute("content-desc");
        // Разбиваем строку по пробелам: ожидается формат "DD Month YYYY"
        String[] date = selectedDateContentDesc.split(" ");
        // currentYear[1] – это год
        return date[1];
    }

    public String getCurrentDay(int targetDay, String targetMonth, String targetYear) {
        By dayLocator = By.xpath("//android.view.View[contains(@content-desc, '" + targetDay + " " + targetMonth + " " + targetYear + "')]");
        WebElement dayElement = driver.findElement(dayLocator);
        return dayElement.getAttribute("content-desc");
    }

    public ReminderPage tapOnOk() {
        tap(By.id("ok"));
        return this;
    }

    public void tapOnSaveReminder() {
        tap(By.id("save_reminder"));
    }
}
