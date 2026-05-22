package com.hellcat.tpo3.selenium.actualTests;

import com.hellcat.tpo3.selenium.Credentials;
import org.junit.jupiter.api.*;

public class PublicGroupTest extends AbstractTest{
    @Test
    @Order(1)
    @DisplayName("GRP-01 Вступление в публичную группу")
    void grp01_join() {
        Assumptions.assumeTrue(
                Credentials.getPublicGroupUrl() != null,
                "Для присоединения укажите TEST_PUBLIC_GROUP_URL или -DtestPublicGroupUrl"
        );
        groups.openGroupUrl(Credentials.getPublicGroupUrl());

        groups.clickJoinGroup();

        login.openGroupsHome();

        Assertions.assertTrue(pageGetter.hasGroup("hellcat_publictestgroup"), "К группе надо уметь присоединяться!");
    }

    @Test
    @Order(2)
    @DisplayName("GRP-02 Выход из группы")
    void grp02_leave() {
        Assumptions.assumeTrue(
                Credentials.getPublicGroupUrl() != null,
                "Для выхода укажите TEST_PUBLIC_GROUP_URL"
        );
        groups.openGroupUrl(Credentials.getPublicGroupUrl());

        groups.leaveGroupFromMembershipSettings();

        groups.openGroupUrl(Credentials.getPublicGroupUrl());
        Assertions.assertTrue(
                driver.getCurrentUrl().contains("my-groups") || groups.isJoinButtonVisible(),
                "Мы должны оказаться на странице my-groups или снова увидеть кнопку Присоединиться!"
        );
        login.openGroupsHome();
        Assertions.assertFalse(
                pageGetter.hasGroup("hellcat_publictestgroup"),
                "Группа должна пропадать с основной страницы, когда из неё вышли!"
        );
    }

}
