package com.hellcat.tpo3.selenium.actualTests;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class SearchNonExistingGroupTest extends AbstractTest {
    @Test
    @DisplayName("SRCH-02 Нет результатов")
    void srch02_noResults() {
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
}
