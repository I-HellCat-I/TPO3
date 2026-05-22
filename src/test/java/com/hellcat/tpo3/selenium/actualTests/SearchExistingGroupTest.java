package com.hellcat.tpo3.selenium.actualTests;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class SearchExistingGroupTest extends AbstractTest {
    @Test
    @DisplayName("SRCH-01 Поиск")
    void srch01_search() {
        login.openGroupsHome();
        groups.searchFromTopBar("3bvb4q2b");
        Assertions.assertTrue(
                pageGetter.hasGroup("3bvb4q2b"),
                "Поиск должен вернуть хотя бы один результат"
        );
    }
}
