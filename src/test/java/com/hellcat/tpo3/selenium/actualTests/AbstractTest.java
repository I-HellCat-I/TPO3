package com.hellcat.tpo3.selenium.actualTests;

import com.hellcat.tpo3.selenium.Credentials;
import com.hellcat.tpo3.selenium.GoogleSessionHelper;
import com.hellcat.tpo3.selenium.Utils;
import com.hellcat.tpo3.selenium.pages.GoogleGroupsPage;
import com.hellcat.tpo3.selenium.pages.GoogleLoginPage;
import com.hellcat.tpo3.selenium.pages.PageGetter;
import org.junit.jupiter.api.*;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;


@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public abstract class AbstractTest {
    protected static Utils utils;
    protected static WebDriver driver;
    protected static WebDriverWait wait;
    protected static GoogleGroupsPage groups;
    protected static GoogleLoginPage login;
    protected static PageGetter pageGetter;

    protected static String createdGroupUrl = "https://groups.google.com/g/3bvb4q2b";

    @BeforeAll
    static void setup() {
        utils = new Utils();
        utils.setupDriver();
        driver = utils.getDriver();
        wait = utils.getWait();
        groups = new GoogleGroupsPage(driver, wait);
        login = new GoogleLoginPage(driver, wait, utils);
        pageGetter = new PageGetter(driver, wait);
    }

    @AfterAll
    static void tearDown() {
        if (utils != null) {
            utils.quitDriver();
        }
    }

    @BeforeEach
    void beforeEach() {
        try {
            GoogleSessionHelper.ensureLoggedIn(utils, driver, wait, Credentials.getEmail(), Credentials.getPassword());
        } catch (Exception ex) {
            System.out.println(ex.getMessage());
            throw new RuntimeException(ex);
        }
    }

}
