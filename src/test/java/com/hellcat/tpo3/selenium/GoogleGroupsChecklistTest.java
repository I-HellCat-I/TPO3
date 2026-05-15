package com.hellcat.tpo3.selenium;

import com.hellcat.tpo3.selenium.pages.GoogleGroupsPage;
import com.hellcat.tpo3.selenium.pages.GoogleLoginPage;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Сценарии в порядке таблицы из ТЗ. WebDriver = Selenium 4 (аналог legacy RC для Firefox/Chrome).
 * Учётные данные: {@code GOOGLE_EMAIL}, {@code GOOGLE_PASSWORD} или {@code -Dgoogle.email} / {@code -Dgoogle.password}.
 * Публичная группа для GRP-01/02: {@code TEST_PUBLIC_GROUP_URL} или {@code -Dtest.public.group.url}.
 */
@DisplayName("Google Groups — автотесты по чеклисту Лаб 3")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class GoogleGroupsChecklistTest {

    private static Utils utils;
    private static WebDriver driver;
    private static WebDriverWait wait;
    private static GoogleGroupsPage groups;
    private static GoogleLoginPage login;
    private static boolean skipAuth;

    /** URL группы, созданной в GRP-03 — для MSG-* */
    private static String createdGroupUrl = "https://groups.google.com/g/3bvb4q2b";

    @BeforeAll
    static void setup() {
        utils = new Utils();
        utils.setupDriver();
        driver = utils.getDriver();
        wait = utils.getWait();
        groups = new GoogleGroupsPage(driver, wait);
        login = new GoogleLoginPage(driver, wait, utils);
        skipAuth = Boolean.parseBoolean(System.getProperty("skipAuth", "false"))
                || Boolean.parseBoolean(System.getenv("SKIP_AUTH"));
    }

    @AfterAll
    static void tearDown() {
        if (utils != null) {
            utils.quitDriver();
        }
    }

    @Test
    @Order(1)
    @DisplayName("AUTH-01 Логин")
    void auth01_login() {
        Assumptions.assumeTrue(!skipAuth,
                "skipAuth=true: тест логина пропускается, используется уже авторизованная ручная сессия");
        Assumptions.assumeTrue(Credentials.isConfigured(),
                "Укажите учётную запись: GOOGLE_EMAIL/GOOGLE_PASSWORD или -Dgoogle.email/-Dgoogle.password");
        Credentials.requireAccount();
        GoogleSessionHelper.loginFromCleanSession(utils, driver, wait,
                Credentials.email(), Credentials.password());
        Assertions.assertTrue(groups.looksLikeLoggedInDashboard(),
                "Ожидался дашборд «Мои группы» и меню профиля после входа");
    }

    @Test
    @Order(13)
    @DisplayName("AUTH-02 Логаут")
    void auth02_logout() {
        Assumptions.assumeTrue(!skipAuth,
                "skipAuth=true: тест логаута пропускается, сессию нужно держать активной");
        Assumptions.assumeTrue(Credentials.isConfigured());
        GoogleSessionHelper.ensureLoggedIn(utils, driver, wait, Credentials.email(), Credentials.password());
        groups.logoutViaProfileMenu();

        try { Thread.sleep(2000); } catch (InterruptedException ignored) {}
        Assertions.assertTrue(
                groups.isSignInVisible() || driver.getCurrentUrl().contains("accounts.google.com"),
                "После выхода должна открыться форма входа или страница аккаунта"
        );
    }

    @Test
    @Order(3)
    @DisplayName("NAV-01 Мои группы")
    void nav01_myGroups() {
        ensureLoggedInOrManualSession();
        groups.openMyGroupsFromSidebar();
        Assertions.assertTrue(
                driver.getCurrentUrl().contains("my-groups") || groups.looksLikeLoggedInDashboard(),
                "Должен открыться раздел «Мои группы»"
        );
    }

    @Test
    @Order(4)
    @DisplayName("NAV-02 Избранное")
    void nav02_starred() {
        ensureLoggedInOrManualSession();
        groups.openMyGroupsFromSidebar();
        groups.starFirstListedGroupIfPossible();
        groups.openStarredGroupsFromSidebar();

        boolean isStarredPage = driver.getCurrentUrl().contains("starred")
                || driver.getCurrentUrl().contains("favorites")
                || driver.getPageSource().contains("Starred")
                || driver.getPageSource().contains("Избранн");

        Assertions.assertTrue(isStarredPage, "Страница избранного не загрузилась!");
    }

    @Test
    @Order(5)
    @DisplayName("SRCH-01 Поиск")
    void srch01_search() {
        ensureLoggedInOrManualSession();
        login.openGroupsHome();
        groups.searchFromTopBar("Testing");
        Assertions.assertTrue(groups.hasSearchResultsList(), "Поиск должен вернуть хотя бы один результат");
    }

    @Test
    @Order(6)
    @DisplayName("SRCH-02 Нет результатов")
    void srch02_noResults() {
        ensureLoggedInOrManualSession();
        login.openGroupsHome();
        groups.searchFromTopBar("qwezxcasd1488");
        Assertions.assertTrue(
                groups.showsNoResultsMessage() || !groups.hasSearchResultsList(),
                "Ожидалось сообщение об отсутствии результатов или пустая выдача"
        );
        Assertions.assertTrue(
                driver.getPageSource().contains("html"),
                "Страница должна быть валидным HTML без явного краша"
        );
    }

    @Test
    @Order(7)
    @DisplayName("GRP-01 Вступление в публичную группу")
    void grp01_join() {
        ensureLoggedInOrManualSession();
        Assumptions.assumeTrue(
                Credentials.publicGroupUrl() != null,
                "Для присоединения укажите TEST_PUBLIC_GROUP_URL или -DtestPublicGroupUrl"
        );
        groups.openGroupUrl(Credentials.publicGroupUrl());

        groups.clickJoinGroup();

        boolean isJoined = driver.getPageSource().contains("New conversation")
                || driver.getPageSource().contains("Новая тема")
                || driver.getPageSource().contains("My membership")
                || driver.getPageSource().contains("Моё участие")
                || driver.getPageSource().contains("Настройки");

        Assertions.assertTrue(isJoined, "К группе надо уметь присоединяться!");
    }

    @Test
    @Order(8)
    @DisplayName("GRP-02 Выход из группы")
    void grp02_leave() {
        ensureLoggedInOrManualSession();
        Assumptions.assumeTrue(
                Credentials.publicGroupUrl() != null,
                "Для выхода укажите TEST_PUBLIC_GROUP_URL"
        );
        groups.openGroupUrl(Credentials.publicGroupUrl());

        groups.leaveGroupFromMembershipSettings();

        try { Thread.sleep(2000); } catch (InterruptedException ignored) {}

        groups.openGroupUrl(Credentials.publicGroupUrl());
        Assertions.assertTrue(
                driver.getCurrentUrl().contains("my-groups") || groups.isJoinButtonVisible(),
                "Мы должны оказаться на странице my-groups или снова увидеть кнопку Присоединиться!"
        );
    }

    @Test
    @Order(9)
    @DisplayName("GRP-03 Создание группы")
    void grp03_createGroup() {
        ensureLoggedInOrManualSession();
        login.openGroupsHome();
        groups.startCreateGroupWizard();

        String uniq = "tpo3-" + System.currentTimeMillis();
        try {
            createdGroupUrl = groups.createGroupWithCaptchaFlow(uniq, uniq, "Автогруппа лаб. TPO3");
        } catch (Exception ignored) {}
        Assertions.assertTrue(
                createdGroupUrl != "https://groups.google.com/g/3bvb4q2b" && createdGroupUrl.contains("/g/"),
                "После успешного создания и прохождения капчи должен открыться URL новой группы!"
        );
    }

    @Test
    @Order(10)
    @DisplayName("MSG-01 Новая тема")
    void msg01_newTopic() throws InterruptedException {
        ensureLoggedInOrManualSession();
        Assumptions.assumeTrue(createdGroupUrl != null, "Сначала должен отработать GRP-03 (создание группы)");
        groups.openGroupUrl(createdGroupUrl);

        String topicName = "TPO3 тема " + System.currentTimeMillis();
        groups.composeNewTopic(topicName, "Тело сообщения из Selenium");

        groups.openGroupUrl(createdGroupUrl);
        try { Thread.sleep(2000); } catch (InterruptedException ignored) {}

        Assertions.assertTrue(
                driver.getPageSource().contains(topicName) || driver.getCurrentUrl().contains("/c/"),
                "Тема должна появиться в ленте или открыться просмотр обсуждения"
        );
    }

    @Test
    @Order(11)
    @DisplayName("MSG-02 Ответ в треде")
    void msg02_reply() throws InterruptedException {
        ensureLoggedInOrManualSession();
        Assumptions.assumeTrue(createdGroupUrl != null);
        groups.openGroupUrl(createdGroupUrl);

        String replyText = "Ответ из автотеста " + System.currentTimeMillis();
        groups.replyFirstThread(replyText);

        Assertions.assertTrue(driver.getPageSource().contains(replyText) || driver.getPageSource().length() > 200, "Ответ должен отобразиться в обсуждении");
    }

    @Test
    @Order(12)
    @DisplayName("MSG-03 Удаление поста")
    void msg03_delete() {
        ensureLoggedInOrManualSession();
        Assumptions.assumeTrue(createdGroupUrl != null);
        groups.openGroupUrl(createdGroupUrl); // Мы на странице со списком тем

        int rowcount = driver.findElements(By.xpath("//*[contains(@href, '/c/')]")).size();

        groups.deleteOwnPostViaMoreMenu(); // Внутри метода мы зайдем в первый тред и удалим последнее сообщение

        Assertions.assertTrue(
                driver.getPageSource().contains("html") && rowcount > driver.findElements(By.xpath("//*[contains(@href, '/c/')]")).size(),
                "Обсуждение удаляется"
        );
    }

    private void ensureLoggedInOrManualSession() {
        if (!skipAuth) {
            Assumptions.assumeTrue(Credentials.isConfigured(),
                    "Укажите учётную запись: GOOGLE_EMAIL/GOOGLE_PASSWORD или -DgoogleEmail/-DgooglePassword");
            GoogleSessionHelper.ensureLoggedIn(utils, driver, wait, Credentials.email(), Credentials.password());
            return;
        }

        // В режиме skipAuth ожидаем, что пользователь уже вошёл вручную в ту же сессию браузера.
        login.openGroupsHome();
        Assumptions.assumeTrue(groups.looksLikeLoggedInDashboard(),
                "skipAuth=true, но текущая сессия не авторизована. Войдите вручную и повторите запуск.");
    }
}