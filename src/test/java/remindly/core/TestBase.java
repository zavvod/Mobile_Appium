package remindly.core;

import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;

public class TestBase {
    protected final ApplicationManager app = new ApplicationManager();

    @BeforeSuite
    public void globalSetUp() {
        app.setUp();
    }

    @BeforeMethod
    public void setUp() {
        app.init();
    }

    @AfterMethod(enabled = true)
    public void tearDown(ITestResult result) {
        app.stop(result);
    }

    @AfterSuite
    public void globalTearDown() {
        app.tearDown();
    }
}
