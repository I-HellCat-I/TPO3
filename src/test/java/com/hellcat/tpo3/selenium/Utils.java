package com.hellcat.tpo3.selenium;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import io.github.bonigarcia.wdm.WebDriverManager;

import java.io.File;
import java.time.Duration;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.NoSuchElementException;

public class Utils {

    private WebDriver driver;
    private WebDriverWait wait;

    public void setupDriver() {
        String browser = System.getProperty("browser", "chrome").trim().toLowerCase();
        Duration implicit = Duration.ofSeconds(1);
        Duration waitDuration = Duration.ofSeconds(10);

        if ("firefox".equals(browser)) {
            WebDriverManager.firefoxdriver().setup();
            FirefoxOptions options = new FirefoxOptions();
            options.addArguments("-width", "1280", "-height", "900");
            options.addPreference("dom.webdriver.enabled", false);
            options.addPreference("useAutomationExtension", false);

            String userAgent = "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:125.0) Gecko/20100101 Firefox/125.0";
            options.addPreference("general.useragent.override", userAgent);

            options.addPreference("media.peerconnection.enabled", false);

            options.addPreference("intl.accept_languages", "ru-RU, ru, en-US, en");
            String firefoxBinary = System.getProperty("firefox.binary");
            if (firefoxBinary == null || firefoxBinary.isBlank()) {
                // На некоторых окружениях передача -D... с точками через PowerShell парсится криво,
                // поэтому даём альтернативное имя без точки.
                firefoxBinary = System.getProperty("firefoxBinary");
            }
            if (firefoxBinary == null || firefoxBinary.isBlank()) {
                firefoxBinary = System.getenv("FIREFOX_BINARY");
            }
            if (firefoxBinary != null && !firefoxBinary.isBlank()) {
                options.setBinary(firefoxBinary.trim());
            }
            driver = new FirefoxDriver(options);
        } else {
            WebDriverManager.chromedriver().setup();
            ChromeOptions options = new ChromeOptions();
            options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
            options.setExperimentalOption("useAutomationExtension", false);

            options.addArguments("--disable-blink-features=AutomationControlled");
            options.addArguments("--window-size=1920,900");
            options.addArguments("--lang=ru-RU");
//            try {
//                Path userDataDir = Files.createTempDirectory("selenium-chrome-profile-");
//                options.addArguments("--user-data-dir=" + userDataDir.toAbsolutePath());
//            } catch (Exception ignored) {
//                // Если не смогли создать temp-профиль — ChromeOptions всё равно продолжат использоваться.
//            }
            // Включаем более надёжный канал DevTools через pipe.
            // Это помогает обойти проблему, когда DevToolsActivePort не появляется.
            options.addArguments("--remote-debugging-pipe");
            options.addArguments("--remote-allow-origins=*");
            options.addArguments("--no-first-run");
            options.addArguments("--no-default-browser-check");
            options.addArguments("--disable-notifications");
            options.addArguments("--disable-extensions");
            // Не добавляем агрессивные флаги вроде --no-sandbox/--disable-gpu по умолчанию.
            // Они иногда могут приводить к нестабильному старту на некоторых конфигурациях.
            String logPath = System.getProperty("chromedriver.log.path", "build/chromedriver.log");
            ChromeDriverService service = new ChromeDriverService.Builder()
                    .withLogFile(new File(logPath))
                    .withVerbose(true)
                    .build();

            driver = new ChromeDriver(service, options);
        }

        driver.manage().timeouts().implicitlyWait(implicit);
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, waitDuration);
    }

    public WebDriver getDriver() {
        return driver;
    }

    public WebDriverWait getWait() {
        return wait;
    }

    public void quitDriver() {
        if (driver != null) {
            driver.quit();
            driver = null;
            wait = null;
        }
    }

    /**
     * Поиск iframe, в котором есть элемент с заданным локатором (как в примере из ТЗ).
     */
    public void switchToFrameWithLocator(By element) {
        driver.switchTo().defaultContent();
        List<WebElement> frames = driver.findElements(By.xpath("//iframe"));
        for (WebElement frame : frames) {
            driver.switchTo().frame(frame);
            List<WebElement> found = driver.findElements(element);
            if (!found.isEmpty()) {
                return;
            }
            driver.switchTo().defaultContent();
        }
        throw new NoSuchElementException("Iframe с элементом не найден: " + element);
    }
}
