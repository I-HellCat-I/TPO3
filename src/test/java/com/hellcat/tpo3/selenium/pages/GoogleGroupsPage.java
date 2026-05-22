package com.hellcat.tpo3.selenium.pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Действия на groups.google.com после/во время входа. Все локаторы — XPath.
 */
public class GoogleGroupsPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public GoogleGroupsPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    private static final By SIGN_IN = By.xpath(
            "//a[contains(.,'Войти') or contains(.,'Далее') or contains(.,'Создать аккаунт')]"
    );
    private static final By MY_GROUPS = By.xpath(
            "//a[contains(.,'My groups') or contains(.,'Мои группы')]"
    );
    private static final By STARRED_GROUPS = By.xpath(
            "//a[contains(.,'Starred') or contains(.,'Избран')]"
    );
    private static final By PROFILE_AVATAR = By.xpath(
            "//a[contains(@aria-label,'Google Account') or contains(@aria-label,'Аккаунт Google')]"
                    + " | //img[contains(@src,'googleusercontent.com')]/ancestor::a[1]"
                    + " | //header//button[contains(@aria-label,'Account') or contains(@aria-label,'аккаунт')]"
    );
    private static final By SEARCH_INPUT = By.xpath(
            "//input[@type='search' or contains(@aria-label,'Search') or contains(@aria-label,'Поиск') "
                    + "or contains(@placeholder,'Search') or contains(@placeholder,'Поиск')]"
    );
    private static final By STAR_ROW_BUTTON = By.xpath(
            "//*[(self::button or self::div[@role='button']) and "
                    + "(contains(@aria-label,'Star') or contains(@aria-label,'Избран') or @data-tooltip='Star')]"
    );
    private static final By JOIN_BUTTON = By.xpath(
            "//button[contains(.,'Join group') or contains(.,'Присоединиться')]"
                    + "|//*[@role='button'][contains(.,'Join') or contains(.,'Присоедин')]"
    );
    private static final By CREATE_GROUP = By.xpath(
            "//a[contains(.,'Create group') or contains(.,'Создать группу')]"
                    + " | //button[contains(.,'Create group') or contains(.,'Создать группу')]"
    );
    private static final By NEW_TOPIC = By.xpath(
            "//button[contains(.,'Начать обсуждение') or contains(.,'Новая тема') or contains(.,'New conversation')]"
                    + " | //div[@role='button'][contains(.,'Начать обсуждение') or contains(.,'Новая тема') or contains(.,'New conversation')]"
    );

    private static final By FAVOURITE_BUTTON = By.xpath(
            "//div[@role='button' and @aria-label='Добавить группу в избранное']"
    );

    private static final By FAVOURITE_BUTTON_CLICKED = By.xpath(
            "//div[@role='button' and @aria-label='Удалить группу из избранного']"
    );

    private void clickElement(WebElement element) {
        try {
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
            Thread.sleep(200);
            element.click();
        } catch (StaleElementReferenceException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].dispatchEvent(new MouseEvent('click', {bubbles: true}));",
                    element
            );
        }
    }

    public boolean isSignInVisible() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(SIGN_IN));
        } catch (TimeoutException e) {
            return false;
        }
        return true;
    }

    public boolean isJoinButtonVisible() {
        return !driver.findElements(JOIN_BUTTON).isEmpty();
    }

    public void waitForGroupsShell() {
        wait.until(ExpectedConditions.or(
                ExpectedConditions.urlContains("groups.google.com"),
                ExpectedConditions.presenceOfElementLocated(MY_GROUPS)
        ));
    }

    public boolean looksLikeLoggedInDashboard() {
        List<WebElement> nav = driver.findElements(MY_GROUPS);
        List<WebElement> profile = driver.findElements(PROFILE_AVATAR);
        return !nav.isEmpty() && !profile.isEmpty();
    }

    public void openMyGroupsFromSidebar() {
        wait.until(ExpectedConditions.elementToBeClickable(MY_GROUPS)).click();
        wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//*[contains(text(),'My groups') or contains(text(),'Мои группы')]")
        ));
    }

    public void openStarredGroupsFromSidebar() {
        wait.until(ExpectedConditions.elementToBeClickable(STARRED_GROUPS)).click();
    }

    public void starFirstListedGroupIfPossible() {
        List<WebElement> stars = driver.findElements(STAR_ROW_BUTTON);
        if (!stars.isEmpty()) {
            stars.getFirst().click();
        }
    }

    public void searchFromTopBar(String text) {
        WebDriverWait local = new WebDriverWait(driver, Duration.ofSeconds(15));
        WebElement field = local.until(ExpectedConditions.elementToBeClickable(SEARCH_INPUT));
        field.clear();
        field.sendKeys(text);
        field.sendKeys(Keys.ENTER);
    }

    public boolean hasSearchResultsList() {
        By results = By.xpath(
                "//*[contains(@role,'list') or contains(@role,'grid')]"
                        + "//a[contains(@href,'/g/')]"
        );
        return !new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(d -> d.findElements(results)).isEmpty();
    }

    public boolean showsNoResultsMessage() {
        By empty = By.xpath(
                "//*[contains(text(),'No results') or contains(text(),'Ничего не найдено') "
                        + "or contains(text(),'ничего не найдено') or contains(.,'0 results')]"
        );
        return !new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(d -> d.findElements(empty)).isEmpty();
    }

    public void openGroupUrl(String url) {
        driver.get(url);
        waitForGroupsShell();
    }

    // --- GRP-01 Вступление в публичную группу	 ---
    public void clickJoinGroup() {
        wait.until(ExpectedConditions.elementToBeClickable(JOIN_BUTTON)).click();

        By modalJoinBtn = By.xpath(
                "//div[@role='dialog']//button[contains(.,'Join group') or contains(.,'Присоединиться')]"
                        + " | //div[@role='dialog']//div[@role='button'][contains(.,'Join group') or contains(.,'Присоединиться')]"
        );

        WebElement confirmBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(modalJoinBtn));
        clickElement(confirmBtn);

        wait.until(ExpectedConditions.invisibilityOfElementLocated(modalJoinBtn));
        try { Thread.sleep(971); } catch (InterruptedException ignored) {}
    }

    public void startCreateGroupWizard() {
        wait.until(ExpectedConditions.elementToBeClickable(CREATE_GROUP)).click();
    }

    private void clickButtonContaining(String en, String ru) {
        By btn = By.xpath(
                "//div[@role='button' and .//span[text()='" + en + "' or text()='" + ru + "']]"
                        + " | //button[contains(.,'" + en + "') or contains(.,'" + ru + "')]"
        );

        WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(btn));
        clickElement(element);
    }

    // --- MSG-01 Новое обсуждение ---
    public void composeNewTopic(String subject, String body) throws InterruptedException {
        WebElement newTopicBtn = wait.until(ExpectedConditions.presenceOfElementLocated(NEW_TOPIC));
        clickElement(newTopicBtn);

        WebDriverWait w = new WebDriverWait(driver, Duration.ofSeconds(5));

        WebElement subj = w.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
                "//input[contains(@aria-label,'Subject') or contains(@placeholder,'Subject') "
                        + "or contains(@aria-label,'Тема')]"
        )));
        subj.sendKeys(subject);

        WebElement msg = driver.findElement(By.xpath(
                "//div[@role='textbox' or @contenteditable='true']"
        ));
        msg.click();
        msg.sendKeys(body);
        Thread.sleep(150);

        By sendBtnLoc = By.xpath(
                "//div[@role='button' and (contains(@aria-label,'Отправить сообщение') or contains(@aria-label,'Post message') or .//span[contains(text(),'Отправить сообщение') or contains(text(),'Post message') or contains(text(),'Опубликовать')])]"
        );

        WebElement postBtn = w.until(ExpectedConditions.elementToBeClickable(sendBtnLoc));
        clickElement(postBtn);
        Thread.sleep(2000);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(sendBtnLoc));
        Thread.sleep(2000);
    }

    // --- MSG-02 Отправка ответа ---
    public void replyThread(String topicToReply, String replyText) throws InterruptedException {
        WebDriverWait localWait = new WebDriverWait(driver, Duration.ofSeconds(10));

        WebElement thread = localWait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(
                "//a[contains(@href, '/c/')]//span[contains(.,'"+topicToReply+"')]"
        )));
        clickElement(thread);

        try { Thread.sleep(1500); } catch (InterruptedException ignored) {}

        WebElement reply = localWait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(
                "//div[@role='button' and (@jsname='IgWJu' or .//span[contains(text(), 'Ответить всем') or contains(text(), 'Reply all') or contains(text(), 'Ответить') or contains(text(), 'Reply')])] "
                        + " | //div[@role='button' and (contains(@aria-label, 'Ответить') or contains(@aria-label, 'Reply'))]"
        )));
        clickElement(reply);

        try { Thread.sleep(1000); } catch (InterruptedException ignored) {}

        WebElement box = localWait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
                "//div[@role='textbox' or @contenteditable='true']"
        )));
        box.click();
        try {
            box.sendKeys(replyText);
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].innerText = arguments[1];", box, replyText);
            ((JavascriptExecutor) driver).executeScript("arguments[0].dispatchEvent(new Event('input', { bubbles: true }));", box);
        }
        Thread.sleep(500);

        WebElement postBtn = localWait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(
                "//div[@role='button' and (contains(@aria-label,'Post message') or contains(@aria-label,'Отправить сообщение') or .//span[text()='Post message' or text()='Отправить сообщение' or text()='Post' or text()='Опубликовать'])]"
        )));
        clickElement(postBtn);
        handleCaptchaManuallyIfPresent();
    }

    // --- MSG-03 Удаление сообщения ---
    public void deleteOwnPostViaMoreMenu(String topicName) {
        WebDriverWait localWait = new WebDriverWait(driver, Duration.ofSeconds(10));

        WebElement firstThread = localWait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(
                "//a[contains(@href, '/c/')]//span[contains(.,'"+topicName+"')]"
        )));
        try {
            localWait.until(ExpectedConditions.elementToBeClickable(firstThread)).click();
        } catch (Exception e) {
            ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", firstThread);
        }

        WebElement directDelete = localWait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(
                "(//div[@role='button' and (contains(@aria-label, 'Удалить') or contains(@aria-label, 'Delete') or contains(@data-tooltip, 'Удалить') or contains(@data-tooltip, 'Delete'))])[last()]"
        )));

        try {
            localWait.until(ExpectedConditions.elementToBeClickable(directDelete)).click();
        } catch (Exception e) {
            ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", directDelete);
        }

        By confirmLeaveBtn = By.xpath(
                "//div[@role='alertdialog' or @role='dialog']//div[@role='button' and (@data-id='EBS5u' or .//span[contains(text(),'Leave') or contains(text(),'Покинуть') or contains(text(),'Выйти') or contains(text(),'Выход') or contains(text(),'ОК') or contains(text(),'Да')])]"
        );

        WebElement confirm = localWait.until(ExpectedConditions.presenceOfElementLocated(confirmLeaveBtn));
        try {
            confirm.click();
            localWait.until(ExpectedConditions.invisibilityOfElementLocated(confirmLeaveBtn));
        } catch (Exception e) {
            clickButtonContaining("OK", "ОК");
            ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", confirm);
        }

        localWait.until(ExpectedConditions.invisibilityOfElementLocated(By.xpath("//div[@role='alertdialog']")));

    }
    // --- AUTH-02 Логаут ---
    public void logoutViaProfileMenu() {
        wait.until(ExpectedConditions.elementToBeClickable(PROFILE_AVATAR)).click();
        try {
            WebElement accountFrame = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//iframe[contains(@name, 'account')]")
            ));
            driver.switchTo().frame(accountFrame);
        } catch (Exception ignored) {}

        By signOutBtn = By.xpath("//*[contains(@href,'Logout') or contains(@href,'logout') or contains(text(),'Sign out') or contains(text(),'Выйти')]");
        wait.until(ExpectedConditions.elementToBeClickable(signOutBtn)).click();

        driver.switchTo().defaultContent();
    }

    // --- GRP-02 Выход из группы ---
    public void leaveGroupFromMembershipSettings() {
        WebDriverWait localWait = new WebDriverWait(driver, Duration.ofSeconds(10));

        By leaveGroupBtnDirect = By.xpath(
                "//div[@role='button' and (contains(@aria-label, 'Выход из группы') or contains(@aria-label, 'Leave group') or .//span[contains(text(), 'Выход из группы') or contains(text(), 'Leave group')]) ]"
        );

        List<WebElement> directLeaveBtns = driver.findElements(leaveGroupBtnDirect);

        if (!directLeaveBtns.isEmpty() && directLeaveBtns.get(0).isDisplayed()) {
            WebElement leave = directLeaveBtns.get(0);
            try {
                localWait.until(ExpectedConditions.elementToBeClickable(leave)).click();
            } catch (Exception e) {
                ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", leave);
            }
        } else {
            By membershipLink = By.xpath(
                    "//a[contains(@href, '/membership') or contains(.,'My membership') or contains(.,'Моё участие') or contains(.,'Настройки моего участия')]"
                            + " | //div[@role='button'][contains(.,'My membership') or contains(.,'Моё участие')]"
            );
            WebElement menu = localWait.until(ExpectedConditions.presenceOfElementLocated(membershipLink));
            try {
                localWait.until(ExpectedConditions.elementToBeClickable(menu)).click();
            } catch (Exception e) {
                ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", menu);
            }

            try { Thread.sleep(1500); } catch (InterruptedException ignored) {}

            WebElement leave = localWait.until(ExpectedConditions.presenceOfElementLocated(leaveGroupBtnDirect));
            try {
                localWait.until(ExpectedConditions.elementToBeClickable(leave)).click();
            } catch (Exception e) {
                ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", leave);
            }
        }

        By confirmLeaveBtn = By.xpath(
                "//div[@role='dialog']//button[contains(.,'Leave') or contains(.,'Покинуть') or contains(.,'Выйти') or contains(.,'Выход') or contains(.,'Yes') or contains(.,'Да')]"
                        + " | //div[@role='dialog']//div[@role='button'][contains(.,'Leave') or contains(.,'Покинуть') or contains(.,'Выйти') or contains(.,'Выход') or contains(.,'Yes') or contains(.,'Да')]"
        );
        try {
            WebElement confirm = localWait.until(ExpectedConditions.presenceOfElementLocated(confirmLeaveBtn));
            try {
                localWait.until(ExpectedConditions.elementToBeClickable(confirm)).click();
            } catch (Exception e) {
                ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", confirm);
            }
            localWait.until(ExpectedConditions.invisibilityOfElementLocated(confirmLeaveBtn));
        } catch (Exception ignored) {
        }
    }

    public void clickCreateGroupButton() {
        By finalCreateBtn = By.xpath(
                "//div[@role='dialog']//div[@role='button'][.//span[contains(text(),'Create group') or contains(text(),'Создать группу')]]"
        );

        WebDriverWait sniperWait = new WebDriverWait(driver, Duration.ofSeconds(3));

        try {
            WebElement createBtnElement = sniperWait.until(ExpectedConditions.elementToBeClickable(finalCreateBtn));
            clickElement(createBtnElement);
        } catch (Exception e) {
            WebElement createBtnElement = driver.findElement(finalCreateBtn);
            clickElement(createBtnElement);
        }
    }
    // --- GRP-03 Создание группы ---
    public String createGroupWithCaptchaFlow(String displayName, String groupEmailLocalPart, String description) {
        WebDriverWait w = new WebDriverWait(driver, Duration.ofSeconds(15));

        WebElement name = w.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
                "//input[contains(@aria-label,'Name') or contains(@aria-label,'Название')]"
        )));
        name.clear();
        name.sendKeys(displayName);

        List<WebElement> emailParts = driver.findElements(By.xpath(
                "//input[contains(@aria-label,'Group email') or contains(@aria-label,'Адрес')]"
        ));
        if (!emailParts.isEmpty()) {
            emailParts.getFirst().clear();
            emailParts.getFirst().sendKeys(groupEmailLocalPart);
        }

        clickButtonContaining("Next", "Далее");
        try { Thread.sleep(1332); } catch (InterruptedException ignored) {}
        clickButtonContaining("Next", "Далее");
        clickCreateGroupButton();

        try {
            WebElement captchaFrame = new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.presenceOfElementLocated(By.xpath("//iframe[contains(@src, 'recaptcha')]")));
            driver.switchTo().frame(captchaFrame);

            WebElement captchaBox = w.until(ExpectedConditions.elementToBeClickable(By.id("recaptcha-anchor")));
            new WebDriverWait(driver, Duration.ofSeconds(25))
                    .until(ExpectedConditions.attributeToBe(captchaBox, "aria-checked", "true"));

            driver.switchTo().defaultContent();
        } catch (Exception e) {
            driver.switchTo().defaultContent();
        }

        try {
            clickCreateGroupButton();
        } catch (Exception ignored) {}

        try {
            By goToGroupBtn = By.xpath("//*[contains(text(),'Перейти в группу') or contains(text(),'Go to group')]");
            w.until(ExpectedConditions.elementToBeClickable(goToGroupBtn)).click();
        } catch (Exception ignored) {
        }

        w.until(ExpectedConditions.urlContains("/g/"));
        return driver.getCurrentUrl();
    }

    public void handleCaptchaManuallyIfPresent() {
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(1));
        List<WebElement> captchaFrames = driver.findElements(By.xpath("//iframe[contains(@src, 'recaptcha')]"));

        if (!captchaFrames.isEmpty() && captchaFrames.getFirst().isDisplayed()) {

            try {
                By captchaAnchor = By.id("recaptcha-anchor");

                WebDriverWait humanWait = new WebDriverWait(driver, Duration.ofSeconds(120));

                humanWait.until(ExpectedConditions.attributeToBe(captchaAnchor, "aria-checked", "true"));

                System.out.println("✅ Капча успешно пройдена! Автотест продолжает работу.");
            } catch (Exception e) {
                System.out.println("❌ Ошибка: Вы не успели решить капчу за 2 минуты или структура изменилась.");
            } finally {
            }
        } else {
            System.out.println("ℹ️ Капча не обнаружена, летим дальше.");
        }

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(1));
    }

    public void favouriteGroup(String groupName) {
        // Ищем строку (role='row'), внутри которой есть ссылка с именем нашей группы, а затем внутри этой строки ищем кнопку-звезду
        By starBtnLoc = By.xpath("//*[@role='row' and .//a[contains(.,'" + groupName + "')]]//div[@role='button' and @aria-label='Добавить группу в избранное']");
        driver.findElements(starBtnLoc).forEach(
                e -> {
                    try {
                        wait.until(ExpectedConditions.elementToBeClickable(e)).click();
                    } catch (Exception ignored) {}
                }
        );
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {

        }
        //wait.until(ExpectedConditions.presenceOfElementLocated(starBtnLoc)).click();
        // Ждем, пока кнопка не изменит состояние на "Удалить"
        // wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[@role='row' and .//a[contains(.,'" + groupName + "')]]//div[@role='button' and @aria-label='Удалить группу из избранного']")));
    }

    public void unfavouriteGroup(String groupName) {
        By unstarBtnLoc = By.xpath("//*[@role='row' and .//a[contains(.,'" + groupName + "')]]//div[@role='button' and @aria-label='Удалить группу из избранного']");
        driver.findElements(unstarBtnLoc).forEach(
                e -> {
                    try {
                        e.click();
                    } catch (Exception ignored) {}
                }
        );
        driver.navigate().refresh();
        // Ждем, пока кнопка не вернется в состояние "Добавить"
        // wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[@role='row' and .//a[contains(.,'" + groupName + "')]]//div[@role='button' and @aria-label='Добавить группу в избранное']")));
    }
}