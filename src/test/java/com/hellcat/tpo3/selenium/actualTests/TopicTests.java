package com.hellcat.tpo3.selenium.actualTests;

import org.junit.jupiter.api.*;

public final class TopicTests extends AbstractTest {

    private static String topicName;
    private String topicUrl;

    @BeforeAll
    public static void beforeAll() {
        topicName = "TPO3 тема " + System.currentTimeMillis();
    }


    @Test
    @Order(1)
    @DisplayName("MSG-01 Новая тема")
    void msg01_newTopic() throws InterruptedException {
        groups.openGroupUrl(createdGroupUrl);

        groups.composeNewTopic(topicName, "Тело сообщения из Selenium");

        groups.openGroupUrl(createdGroupUrl);

        Assertions.assertTrue(
                pageGetter.hasTopicWithSubject(topicName),
                "Тема должна появиться в ленте или открыться просмотр обсуждения"
        );
    }

    @Test
    @Order(2)
    @DisplayName("MSG-02 Ответ в треде")
    void msg02_reply() throws InterruptedException {
        groups.openGroupUrl(createdGroupUrl);

        String replyText = "Ответ из автотеста " + System.currentTimeMillis();
        groups.replyThread(topicName, replyText);

        Assertions.assertTrue(
                pageGetter.hasMessageContaining(replyText),
                "Ответ должен отобразиться в обсуждении"
        );
    }

    @Test
    @Order(3)
    @DisplayName("MSG-03 Удаление поста")
    void msg03_delete() {
        groups.openGroupUrl(createdGroupUrl); // Мы на странице со списком тем

        groups.deleteOwnPostViaMoreMenu(topicName); // Внутри метода мы зайдем в первый тред и удалим последнее сообщение

        Assertions.assertFalse(
                pageGetter.hasTopicWithSubject(topicName),
                "Обсуждение удаляется"
        );
    }
}
