package com.hellcat.tpo3.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Извлечение списков групп, тем и сообщений с текущей страницы Google Groups
 * через DOM (XPath), без {@link WebDriver#getPageSource()}.
 */
public class PageGetter {

    private static final Pattern GROUP_SLUG = Pattern.compile("/g/([^/?#]+)");
    private static final Pattern CONVERSATION_ID = Pattern.compile("/c/([^/?#]+)");

    private static final By MY_GROUPS_LOADED = By.xpath(
            "//*[@data-response-type='mygroups']//a[contains(@href,'/g/') and not(contains(@href,'/c/'))]"
    );
    private static final By GROUP_LINKS = By.xpath(
            "//*[@data-response-type='mygroups']//a["
                    + "contains(@href,'/g/') and not(contains(@href,'/c/'))"
                    + " and not(contains(@href,'/members'))"
                    + " and not(contains(@href,'/settings'))"
                    + " and not(contains(@href,'/about'))"
                    + " and not(contains(@href,'/membership'))"
                    + " and not(contains(@href,'pending'))"
                    + " and not(contains(@href,'banned'))"
                    + "]"
    );
    private static final By TOPIC_ROWS = By.xpath(
            "//a[contains(@href,'/c/') and contains(@class,'ZLl54') and contains(@class,'Dysyo')]"
    );
    private static final By MESSAGE_CONTAINERS = By.xpath(
            "//*[contains(@class,'jX3HFe') and @data-message-id]"
    );

    private final WebDriver driver;
    private final WebDriverWait wait;

    public PageGetter(WebDriver driver) {
        this(driver, new WebDriverWait(driver, Duration.ofSeconds(15)));
    }

    public PageGetter(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public record GroupInfo(String name, String slug, String url) {
    }

    public record TopicInfo(String subject, String preview, String author, String conversationId, String url) {
    }

    public record MessageInfo(
            String messageId,
            String body,
            String author,
            String groupEmail,
            String conversationId
    ) {
    }

    /**
     * Страница «Мои группы» ({@code /my-groups}).
     */
    public List<GroupInfo> getGroups() {
        wait.until(ExpectedConditions.presenceOfElementLocated(MY_GROUPS_LOADED));

        Map<String, GroupInfo> unique = new LinkedHashMap<>();
        for (WebElement link : driver.findElements(GROUP_LINKS)) {
            String href = link.getDomAttribute("href");
            if (href == null || href.isBlank()) {
                continue;
            }
            String slug = extractGroupSlug(href);
            if (slug == null || slug.isBlank()) {
                continue;
            }
            String name = textOrEmpty(link);
            if (name.isBlank()) {
                name = slug;
            }
            unique.putIfAbsent(slug, new GroupInfo(name, slug, normalizeUrl(href)));
        }
        return List.copyOf(unique.values());
    }

    /**
     * Список обсуждений группы (страница {@code /g/{slug}}).
     */
    public List<TopicInfo> getTopics() {
        wait.until(ExpectedConditions.presenceOfElementLocated(TOPIC_ROWS));

        Map<String, TopicInfo> unique = new LinkedHashMap<>();
        for (WebElement row : driver.findElements(TOPIC_ROWS)) {
            String href = row.getDomAttribute("href");
            if (href == null || href.isBlank()) {
                continue;
            }
            String conversationId = extractConversationId(href);
            if (conversationId == null) {
                continue;
            }

            String subject = textOrEmpty(firstOrNull(row, By.xpath(".//span[contains(@class,'o1DPKc')]")));
            String preview = textOrEmpty(firstOrNull(row, By.xpath(".//motion/div[contains(@class,'WzoK')] | .//motion/div[@class='WzoK'] | .//div[contains(@class,'WzoK')]")));
            String author = textOrEmpty(firstOrNull(row, By.xpath(
                    "ancestor::div[contains(@class,'JO3DWd')]//span[contains(@class,'z0zUgf')]"
            )));

            unique.putIfAbsent(conversationId, new TopicInfo(
                    subject,
                    preview,
                    author,
                    conversationId,
                    normalizeUrl(href)
            ));
        }
        return List.copyOf(unique.values());
    }

    /**
     * Сообщения открытого обсуждения ({@code /g/{slug}/c/{id}}).
     */
    public boolean hasTopicWithSubject(String subject) {
        return getTopics().stream().anyMatch(t -> t.subject().contains(subject));
    }

    public boolean hasMessageContaining(String text) {
        return getMessages().stream().anyMatch(m -> m.body().contains(text));
    }

    public int topicCount() {
        return getTopics().size();
    }

    public List<MessageInfo> getMessages() {
        wait.until(ExpectedConditions.presenceOfElementLocated(MESSAGE_CONTAINERS));

        Set<String> seen = new LinkedHashSet<>();
        List<MessageInfo> messages = new ArrayList<>();

        for (WebElement container : driver.findElements(MESSAGE_CONTAINERS)) {
            String messageId = container.getDomAttribute("data-message-id");
            if (messageId == null || messageId.isBlank() || !seen.add(messageId)) {
                continue;
            }

            String groupEmail = container.getDomAttribute("data-group-email");
            String conversationId = container.getDomAttribute("data-conv-id");

            WebElement bodyEl = firstOrNull(container, By.xpath(".//div[@jsname='yjbGtf']"));
            String body = bodyEl != null ? textOrEmpty(bodyEl) : "";

            WebElement authorEl = firstOrNull(container, By.xpath(
                    ".//span[contains(@class,'z0zUgf')] | .//span[contains(@class,'qFQw9e')]"
            ));
            String author = authorEl != null ? textOrEmpty(authorEl) : "";

            messages.add(new MessageInfo(messageId, body, author, groupEmail, conversationId));
        }
        return List.copyOf(messages);
    }

    private static WebElement firstOrNull(WebElement root, By locator) {
        List<WebElement> found = root.findElements(locator);
        return found.isEmpty() ? null : found.getFirst();
    }

    private static String textOrEmpty(WebElement element) {
        if (element == null) {
            return "";
        }
        String text = element.getText();
        return text == null ? "" : text.trim();
    }

    private static String normalizeUrl(String href) {
        if (href.startsWith("http://") || href.startsWith("https://")) {
            return href;
        }
        if (href.startsWith("./")) {
            return "https://groups.google.com/" + href.substring(2);
        }
        if (href.startsWith("/")) {
            return "https://groups.google.com" + href;
        }
        return "https://groups.google.com/" + href;
    }

    private static String extractGroupSlug(String href) {
        Matcher matcher = GROUP_SLUG.matcher(href);
        return matcher.find() ? matcher.group(1) : null;
    }

    private static String extractConversationId(String href) {
        Matcher matcher = CONVERSATION_ID.matcher(href);
        return matcher.find() ? matcher.group(1) : null;
    }
}
