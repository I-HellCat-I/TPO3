package com.hellcat.tpo3.selenium.actualTests;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;

public final class FavouriteTest extends AbstractTest{
    private static final String favourite = "Testing_1april.troller";
    private static final String favourite2 = "45b3wgf544vge";
    private static final String notFavourite = "3bvb4q2b";

    @Test
    @Order(1)
    public void favouriteTest() {
        login.openGroupsHome();
        groups.openMyGroupsFromSidebar(); // Убедимся, что мы в "Моих группах", чтобы видеть звезды

        groups.favouriteGroup(favourite); // Вызов обновленного метода

        driver.navigate().refresh();
        login.openGroupsHome();
        var favourites = pageGetter.getFavouritedGroupsMap();
        Assertions.assertTrue(
                favourites.containsKey(favourite2)
                        && favourites.containsKey(favourite)
                        && !favourites.containsKey(notFavourite),
                "В избранных должна появиться нужная группа"
        );
    }

    @Test
    @Order(2)
    public void unfavouriteTest() {
        login.openGroupsHome();
        groups.openMyGroupsFromSidebar();

        groups.unfavouriteGroup(favourite); // Вызов обновленного метода
        driver.navigate().refresh();
        login.openGroupsHome();
        var favourites = pageGetter.getFavouritedGroupsMap();
        Assertions.assertTrue(
                favourites.containsKey(favourite2)
                        && !favourites.containsKey(favourite)
                        && !favourites.containsKey(notFavourite),
                "Группа должна пропасть из избранного"
        );
    }
}