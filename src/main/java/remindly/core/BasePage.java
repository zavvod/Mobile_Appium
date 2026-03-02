package remindly.core;

import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Point;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;

import java.time.Duration;
import java.util.List;

public class BasePage {
    protected AppiumDriver driver;

    public BasePage(AppiumDriver driver) {
        this.driver = driver;
    }

    public boolean isElementPresent(By locator){
        return !driver.findElements(locator).isEmpty();
    }

    public void tap(By locator){
        // Находим элемент по локатору
        WebElement element = driver.findElement(locator);
        // Вычисляем координаты центра элемента
        Rectangle rect = element.getRect();
        int centerX = rect.getX() + rect.getWidth() / 2; // начало по оси `X` + половина ширины = центр по оси X
        int centerY = rect.getY() + rect.getHeight() / 2; // начало по оси `Y` + половина высоты = центр по оси Y
        // Выполняем тап в вычисленном центре элемента с помощью жестов
        tap(centerX, centerY);
    }

//    public void tap(By locator){
//        driver.findElement(locator).click();
//    }

    public void tap(int x, int y) {
        Point tapPoint = new Point(x,y);
        final PointerInput FINGER = new PointerInput(PointerInput.Kind.TOUCH, "FINGER");
        Sequence tap = new Sequence(FINGER, 1);
        tap.addAction(FINGER.createPointerMove(Duration.ofMillis(0),
                PointerInput.Origin.viewport(), tapPoint.x, tapPoint.y));
        // У виртуального указателя нет фиксированной начальной позиции. Поэтому указываем ту же точку, что и конечную
        tap.addAction(FINGER.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        // Если убрать первый pointerDown может вообще ничего не сделать, так как "палец" находится в неизвестной позиции.
        tap.addAction(FINGER.createPointerMove(Duration.ofMillis(100),
                PointerInput.Origin.viewport(), tapPoint.x, tapPoint.y));
        tap.addAction(FINGER.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(tap));
    }

    public void type(By locator, String text){
        if (text != null) {
            tap(locator);
            driver.findElement(locator).clear();
            driver.findElement(locator).sendKeys(text);
            driver.navigate().back();
        }
    }

    protected String getTextFromElement(By locator) {
        return driver.findElement(locator).getText();
    }

    public void swipe(Point startPoint, Point endPoint, int millis, int pause) {
        final var finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        var swipe = new Sequence(finger, 1);
        swipe.addAction(finger.createPointerMove(Duration.ofMillis(0),
                PointerInput.Origin.viewport(), startPoint.getX(), startPoint.getY()));
        swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        swipe.addAction(finger.createPointerMove(Duration.ofMillis(millis),
                PointerInput.Origin.viewport(), endPoint.getX(), endPoint.getY()));
        swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(swipe));
        pause(pause);
    }

    public static void pause(long milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
