package remindly.core;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.screenrecording.CanRecordScreen;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.output.TeeOutputStream;
import org.openqa.selenium.OutputType;
import org.testng.ITestResult;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.logging.Level;
import java.util.logging.Logger;

public class EmulatorHelper {
    private static final Logger logger = Logger.getLogger(EmulatorHelper.class.getName());
    private Process logcatProcess;
    protected AppiumDriver driver;
    protected AppiumDriverLocalService service;
    public static final String REPORT_PATH = "src/test_reports";

    /**
     * Ensures that the report directory exists, creating it if necessary.
     * Throws RuntimeException if directory creation fails.
     */
    private void ensureReportDirectoryExists() {
        File dir = new File(REPORT_PATH);
        if (!dir.exists()) {
            if (!dir.mkdirs()) {
                throw new RuntimeException("Failed to create directory: " + dir.getAbsolutePath());
            }
        }
    }

    /**
     * <strong>English:</strong><br>
     * <code>start_appium</code> starts an Appium server with the specified IP address, port, and logging level.
     * <br><br>
     * <strong>Parameters:</strong><br>
     * <code>ip</code> – The IP address the Appium server should bind to. <br>
     * <code>port</code> – The port number the Appium server should listen on. <br>
     * <code>logging</code> – Log level configuration. Must be one of the allowed values:
     * <ul>
     *   <li>info</li>
     *   <li>info:debug, info:info, info:warn, info:error</li>
     *   <li>warn, warn:debug, warn:info, warn:warn, warn:error</li>
     *   <li>error, error:debug, error:info, error:warn, error:error</li>
     *   <li>debug, debug:debug, debug:info, debug:warn, debug:error</li>
     * </ul>
     *
     * <br>
     * <strong>Русский:</strong><br>
     * <code>start_appium</code> Запускает сервер Appium с заданными IP-адресом, портом и уровнем логирования.
     * <br><br>
     * <strong>Параметры:</strong><br>
     * <code>ip</code> – IP-адрес, к которому должен привязаться сервер Appium. <br>
     * <code>port</code> – Номер порта, на котором будет работать сервер. <br>
     * <code>logging</code> – Уровень логирования. Должен соответствовать одному из допустимых значений:
     */
    protected void start_appium(String ip, int port, String logging) {
        service = new AppiumServiceBuilder().withIPAddress(ip).usingPort(port).withArgument(GeneralServerFlag.LOG_LEVEL, logging).build();
        service.start();
    }

    protected void console_idea(String fileName) {
        try {
            ensureReportDirectoryExists();
            File logFile = new File(REPORT_PATH, fileName);
            PrintStream logStream = new PrintStream(new FileOutputStream(logFile));
            TeeOutputStream teeOut = new TeeOutputStream(System.out, logStream); // для отображения в консоли IDEA
            TeeOutputStream teeErr = new TeeOutputStream(System.err, logStream);
            System.setOut(new PrintStream(teeOut));
            System.setErr(new PrintStream(teeErr));
            System.out.println("IDEA logging to: " + fileName);
        } catch (FileNotFoundException e) {
            logger.log(Level.SEVERE, "Failed to initialize IDEA logging: " + fileName, e);
        }
    }

    protected void console_appium(String fileName) {
        try {
            ensureReportDirectoryExists();
            File logFile = new File(REPORT_PATH, fileName);
            OutputStream outputStream = new FileOutputStream(logFile);
            service.addOutPutStream(outputStream);
            service.sendOutputTo(outputStream);
            System.out.println("APPIUM logging to: " + fileName);
        } catch (FileNotFoundException e) {
            logger.log(Level.SEVERE, "Failed to create/open Appium log file: " + fileName, e);
        }
    }

    public void console_device(String logFileName, String logLevel) {
        try {
            ensureReportDirectoryExists();
            File logFile = new File(REPORT_PATH, logFileName);
            //* Пример команды урока 37: adb logcat *:I
            ProcessBuilder pb = new ProcessBuilder("adb", "logcat", "*:" + logLevel.toUpperCase()); //! MacOS "*:E"
            pb.redirectOutput(logFile);
            pb.redirectErrorStream(true);
            logcatProcess = pb.start();
            System.out.println("Device logcat logging started to: " + logFileName + " with level: " + logLevel);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to start device logcat logging. File: " + logFileName + ", Level: " + logLevel, e);
        }
    }

    public void clear_logcat_buffer() {
        try {
            Process process = Runtime.getRuntime().exec("adb logcat -c");
            int exitCode = process.waitFor();

            if (exitCode == 0) {
                System.out.println("Logcat buffer cleared.");
            } else {
                logger.log(Level.WARNING, "Failed to clear logcat buffer. Exit code: " + exitCode);
            }

        } catch (IOException e) {
            logger.log(Level.SEVERE, "IOException while clearing logcat buffer", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.log(Level.SEVERE, "Logcat clear process was interrupted", e);
        }
    }

    protected void start_video_recording() {
        ((CanRecordScreen) driver).startRecordingScreen();
    }

    public void console_app(String fileName, String level) {
        try {
            ensureReportDirectoryExists();
            File logFile = new File(REPORT_PATH, fileName);
            Process process = Runtime.getRuntime().exec("adb logcat *:" + level + " -d"); //*  -d означает «dump», то есть "вывести накопленные логи и завершить работу", а не оставаться в режиме постоянного вывода.
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream())); PrintWriter writer = new PrintWriter(new FileOutputStream(logFile, false))) { //* true - дописать в файл лога, false - перезаписать файл
                String line;
                while ((line = reader.readLine()) != null) {
                    writer.println(line);
                }
            }
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                logger.log(Level.WARNING, "adb logcat finished with exit code: " + exitCode);
            }
            System.out.println("APP logs are saved: " + fileName);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to save app logs: " + fileName, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.log(Level.SEVERE, "adb logcat process was interrupted", e);
        }
    }

    public void take_screenshot(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE && driver != null) {
            // Получаем скриншот как файл
            File scrFile = driver.getScreenshotAs(OutputType.FILE);
            // Формируем имя файла для скриншота
            String screenshotName = result.getName() + ".png";
            ensureReportDirectoryExists();
            try {
                // Создаем файл в указанной папке с заданным именем
                File screenshotFile = new File(REPORT_PATH, screenshotName);
                // Сохраняем скриншот в файл
                FileUtils.copyFile(scrFile, screenshotFile);
                System.out.println("Screenshot saved: " + screenshotFile.getAbsolutePath());
            } catch (IOException e) {
                logger.log(Level.SEVERE, "Failed to save screenshot: " + screenshotName, e);
            }
        }
    }

    protected void stop_video_recording(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE && driver != null) {
            // Останавливаем запись и получаем видео в виде Base64 строки
            String base64Video = ((CanRecordScreen) driver).stopRecordingScreen();
            // Декодируем строку в массив байтов
            byte[] data = Base64.getDecoder().decode(base64Video);
            ensureReportDirectoryExists();
            String videoPath = REPORT_PATH + "/" + result.getName() + ".mp4";
            try {
                Files.write(Paths.get(videoPath), data);
                System.out.println("Video saved: " + videoPath);
            } catch (IOException e) {
                logger.log(Level.SEVERE, "Failed to save video file: " + videoPath, e);
            }
        }
    }

    public void save_page_source_file(ITestResult result) {  // Если тест упал — сохранить Page Source
        if (result.getStatus() == ITestResult.FAILURE && driver != null) { // Если статус результата теста равен FAILURE (т.е. тест упал) и объект driver не равен null
            try {
                ensureReportDirectoryExists();
                String pageSource = driver.getPageSource();
                String filename = result.getName() + ".xml"; // Имя упавшего теста
                // Создаем файл внутри папки logDir
                File pageSourceFile = new File(REPORT_PATH, filename);
                try (PrintWriter writer = new PrintWriter(new FileOutputStream(pageSourceFile, false))) {
                    writer.println(pageSource);
                }
                System.out.println("PageSource file on error saved in: " + pageSourceFile.getAbsolutePath());
            } catch (IOException e) {
                logger.log(Level.SEVERE,
                        "Failed to save page source for test: " + result.getName(),
                        e);
            }
        }
    }

    public void stop_device_logging() {
        if (logcatProcess != null) {
            logcatProcess.destroy();
            try {
                logcatProcess.waitFor();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.log(Level.SEVERE, "Interrupted while waiting for logcat process to stop", e);
            }
            String os = System.getProperty("os.name").toLowerCase();
            try {
                ProcessBuilder pb;
                if (os.contains("win")) {
                    pb = new ProcessBuilder("taskkill", "/F", "/IM", "adb.exe");
                } else {
                    //* macOS и Linux
                    pb = new ProcessBuilder("killall", "-9", "adb");
                }
                Process killProcess = pb.start();
                int exitCode = killProcess.waitFor();

                if (exitCode == 0) {
                    System.out.println("adb process terminated via system command.");
                } else {
                    logger.log(Level.WARNING, "Forced adb termination finished with exit code: " + exitCode);
                }

            } catch (IOException e) {
                logger.log(Level.SEVERE, "IOException while forcibly terminating adb process", e);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.log(Level.SEVERE, "Interrupted while terminating adb process", e);
            }
            logcatProcess = null;
        }
    }

    protected void stop_appium() {
        if (service == null) {
            logger.log(Level.WARNING, "Appium service is null. Nothing to stop.");
            return;
        }
        boolean running = service.isRunning();
        System.out.println("Appium running: " + running);
        if (running) {
            service.stop(); // Останавливаем сервис Appium после всех тестов
            System.out.println("APPIUM server on: " + service.getUrl() + " is stopped");
        } else {
            logger.log(Level.WARNING, "Appium service was not running.");
        }
    }
}
