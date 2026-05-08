package com.hellcat.tpo3.selenium;

import com.hellcat.tpo3.selenium.pages.GoogleGroupsPage;
import com.hellcat.tpo3.selenium.pages.GoogleLoginPage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Вход и проверка сессии. Рекомендуется пароль приложения при 2FA.
 */
public final class GoogleSessionHelper {

    private GoogleSessionHelper() {
    }

    public static void loginFromCleanSession(Utils utils, WebDriver driver, WebDriverWait wait,
                                            String email, String password) {
        driver.manage().deleteAllCookies();
        loginFromCurrentLanding(utils, driver, wait, email, password);
    }

    public static void ensureLoggedIn(Utils utils, WebDriver driver, WebDriverWait wait,
                                     String email, String password) {
        GoogleLoginPage login = new GoogleLoginPage(driver, wait, utils);
        GoogleGroupsPage groups = new GoogleGroupsPage(driver, wait);
        login.openGroupsHome();
        groups.waitForGroupsShell();
        if (groups.looksLikeLoggedInDashboard()) {
            return;
        }
        login.clickSignInIfPresent();
        login.enterEmailInFrameIfNeeded(email);
        login.enterPasswordAndContinue(password);
        wait.until(ExpectedConditions.urlContains("groups.google.com"));
        wait.until(d -> groups.looksLikeLoggedInDashboard());
    }

    private static void loginFromCurrentLanding(Utils utils, WebDriver driver, WebDriverWait wait,
                                               String email, String password) {
        GoogleLoginPage login = new GoogleLoginPage(driver, wait, utils);
        GoogleGroupsPage groups = new GoogleGroupsPage(driver, wait);
        login.openGroupsHome();
        groups.waitForGroupsShell();
        login.clickSignInIfPresent();
        login.enterEmailInFrameIfNeeded(email);
        login.enterPasswordAndContinue(password);
        wait.until(ExpectedConditions.urlContains("groups.google.com"));
        wait.until(d -> groups.looksLikeLoggedInDashboard());
    }
}
