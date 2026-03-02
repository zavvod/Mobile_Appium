package remindly.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import remindly.core.TestBase;

public class ReminderTests extends TestBase {
    @BeforeMethod
    public void precondition(){
        // Шаг 1: Нажатие на кнопку добавления напоминания
        app.getMainScreenPage().tapOnAddReminderButton();
    }

    @Test
    public void addReminderTitlePositiveTest() {
        // Шаг 2: Ввод названия напоминания
        app.getReminderPage().addReminderTitle("PORTISHEAD");
        // Шаг 3: Сохранение напоминания
        app.getReminderPage().tapOnSaveReminder();
        // Проверка наличия созданного напоминания
        Assert.assertTrue(app.getMainScreenPage().isReminderTitlePresent().contains("PORTISHEAD2"));
    }

    @Test
    public void addReminderWithDatePositiveTest(){
        app.getReminderPage()
                .addReminderTitle("PORTISHEAD2") // Шаг 2: Ввод названия напоминания
                .tapOnDateField() // Шаг 3: Открытие поля выбора даты
                .chooseDate("2022", "November", 8) // Шаг 4: Выбор заданной даты
                .tapOnOk() // Шаг 5: Подтверждение выбора даты и времени
                .tapOnSaveReminder(); // Шаг 6: Сохранение напоминания;
                // Шаг 7: Проверка наличия созданного напоминания с датой
        Assert.assertTrue(app.getMainScreenPage().isReminderDateTimePresent().contains("8/11/2022"));
    }
}
