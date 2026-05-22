package com.hellcat.tpo3.selenium.pages;

import com.hellcat.tpo3.selenium.Utils;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.NoSuchElementException;


/**
 * Многошаговый вход Google Accounts. Локаторы — только XPath (требование ТЗ).
 */
public class GoogleLoginPage {

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final Utils utils;

    private static final By EMAIL_INPUT = By.xpath(
            "//input[@type='email' or @name='identifier']"
    );
    private static final By ACCOUNT_CHANGE =  By.xpath(
            "//*[contains(., Change) or contains(., 'Сменить')]"
    );
    private static final By PASSWORD_INPUT = By.xpath("//input[@type='password' and not(@aria-hidden='true')]");
    private static final By NEXT_BUTTON = By.xpath(
            "//button[.//span[contains(.,'Next') or contains(.,'Далее')]]"
            + " | //div[@role='button' and (.//span[contains(.,'Next') or contains(.,'Далее')])]"
    );

    private static final By WRONG_PASSWORD = By.xpath("//span[contains(.,'Wrong Password') or contains(., 'Неправильный пароль.')]");

    public GoogleLoginPage(WebDriver driver, WebDriverWait wait, Utils utils) {
        this.driver = driver;
        this.wait = wait;
        this.utils = utils;
    }
    public boolean isOnLoginPage() {
        try {
            wait.until( ExpectedConditions.or(
                    ExpectedConditions.visibilityOfElementLocated(EMAIL_INPUT),
                    ExpectedConditions.visibilityOfElementLocated(ACCOUNT_CHANGE))
            );
        } catch (TimeoutException e) {
            return false;
        }
        return true;
    }

    public void openGroupsHome() {
        driver.get("https://groups.google.com/");
    }

    public void clickSignInIfPresent() {
        WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(8));
        try {
            WebElement signIn = shortWait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                    "//a[contains(.,'Sign in') or contains(.,'Войти')]"
                            + " | //*[self::a or self::button][contains(@href,'ServiceLogin')]"
            )));
            signIn.click();
        } catch (Exception ignored) {
            // уже на странице аккаунта
        }
    }

    public boolean isWrongPassword() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(WRONG_PASSWORD));
        } catch (TimeoutException ex) {
            return false;
        }
        return true;
    }

    public void enterEmailAndContinue(String email) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(EMAIL_INPUT));
        WebElement emailInput = driver.findElement(EMAIL_INPUT);
        emailInput.clear();
        emailInput.sendKeys(email);
        clickNextOrPressEnter(emailInput);
    }

    public void enterPasswordAndContinue(String password) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(PASSWORD_INPUT));
        WebElement pass = driver.findElement(PASSWORD_INPUT);
        pass.clear();
        pass.sendKeys(password);
        clickNextOrPressEnter(pass);
    }

    private void clickNextOrPressEnter(WebElement contextField) {
        try {
            WebElement next = new WebDriverWait(driver, Duration.ofSeconds(6))
                    .until(ExpectedConditions.elementToBeClickable(NEXT_BUTTON));
            next.click();
        } catch (Exception e) {
            contextField.sendKeys(Keys.ENTER);
        }
    }

    /**
     * Пытается переключиться на iframe с полем email (частый кейс Google).
     */
    public void enterEmailInFrameIfNeeded(String email) {
        driver.switchTo().defaultContent();
        try {
            utils.switchToFrameWithLocator(EMAIL_INPUT);
            WebElement emailInput = driver.findElement(EMAIL_INPUT);
            emailInput.clear();
            emailInput.sendKeys(email);
            clickNextOrPressEnter(emailInput);
        } catch (NoSuchElementException e) {
            enterEmailAndContinue(email);
        } finally {
            driver.switchTo().defaultContent();
        }
    }
}
