package com.hellcat.tpo3.selenium.actualTests;

import com.hellcat.tpo3.selenium.Credentials;
import com.hellcat.tpo3.selenium.GoogleSessionHelper;
import org.junit.jupiter.api.*;

public final class AuthTests extends AbstractTest {
    @Override
    void beforeEach() {
        // nothing for login
    }

    @Test
    @Order(1)
    @DisplayName("AUTH-01 Некорректный пароль")
    void auth00_incorrect_password() {
        GoogleSessionHelper.loginWithWrongPassword(utils, driver, wait,
                Credentials.getEmail());
        Assertions.assertTrue(login.isWrongPassword(),
                "Ожидается надпись 'Неверный пароль'");
    }

    @Test
    @Order(2)
    @DisplayName("AUTH-02 Логин")
    void auth01_login() {
        GoogleSessionHelper.loginFromCleanSession(utils, driver, wait,
                Credentials.getEmail(), Credentials.getPassword());
        Assertions.assertTrue(groups.looksLikeLoggedInDashboard(),
                "Ожидался дашборд «Мои группы» и меню профиля после входа");
    }

    @Test
    @Order(3)
    @DisplayName("AUTH-03 Логаут")
    void auth02_logout() {
        GoogleSessionHelper.ensureLoggedIn(utils, driver, wait, Credentials.getEmail(), Credentials.getPassword());
        groups.logoutViaProfileMenu();
        Assertions.assertTrue(
                login.isOnLoginPage(),
                "После выхода должна открыться форма входа"
        );
    }
}
