package com.hellcat.tpo3.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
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
            "//a[contains(.,'Sign in') or contains(.,'Войти')]"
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
    private static final By SIGN_OUT = By.xpath(
            "//*[contains(text(),'Sign out') or contains(text(),'Выйти')]"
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
    private static final By LEAVE_GROUP = By.xpath(
            "//*[contains(text(),'Leave group') or contains(text(),'Выход из группы')]"
    );
    private static final By MEMBERSHIP_MENU = By.xpath(
            "//div[@role='button' and (contains(@aria-label,'membership') or contains(@aria-label,'участ') or contains(@aria-label,'настрой') or contains(@data-tooltip,'Настройки') or contains(@aria-label,'settings'))]"
                    + " | //button[contains(.,'My membership') or contains(.,'Моё участие') or contains(.,'Настройки')]"
                    + " | //span[contains(text(),'Моё участие') or contains(text(),'My membership') or contains(text(),'Настройки')]/ancestor::div[@role='button']"
    );
    private static final By CREATE_GROUP = By.xpath(
            "//a[contains(.,'Create group') or contains(.,'Создать группу')]"
                    + " | //button[contains(.,'Create group') or contains(.,'Создать группу')]"
    );
    private static final By NEW_TOPIC = By.xpath(
            "//button[contains(.,'Начать обсуждение') or contains(.,'Новая тема') or contains(.,'New conversation')]"
                    + " | //div[@role='button'][contains(.,'Начать обсуждение') or contains(.,'Новая тема') or contains(.,'New conversation')]"
    );

    public boolean isSignInVisible() {
        return !driver.findElements(SIGN_IN).isEmpty();
    }

    public void waitForGroupsShell() {
        wait.until(ExpectedConditions.or(
                ExpectedConditions.urlContains("groups.google.com"),
                ExpectedConditions.presenceOfElementLocated(MY_GROUPS)
        ));
    }

    /** Признак дашборда: пункт «Мои группы» и аватар/меню аккаунта. */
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

    /**
     * Помечает первую доступную группу звёздочкой (если кнопка есть в списке).
     */
    public void starFirstListedGroupIfPossible() {
        List<WebElement> stars = driver.findElements(STAR_ROW_BUTTON);
        if (!stars.isEmpty()) {
            stars.get(0).click();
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

    public void clickJoinGroup() {
        wait.until(ExpectedConditions.elementToBeClickable(JOIN_BUTTON)).click();

        By modalJoinBtn = By.xpath(
                "//div[@role='dialog']//button[contains(.,'Join group') or contains(.,'Присоединиться')]"
                        + " | //div[@role='dialog']//div[@role='button'][contains(.,'Join group') or contains(.,'Присоединиться')]"
        );

        WebElement confirmBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(modalJoinBtn));

        try {
            wait.until(ExpectedConditions.elementToBeClickable(confirmBtn)).click();
        } catch (Exception e) {
            ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", confirmBtn);
        }

        wait.until(ExpectedConditions.invisibilityOfElementLocated(modalJoinBtn));

        try {
            Thread.sleep(971);
        } catch (InterruptedException ignored) {}
    }

    public void openMembershipMenuAndLeave() {
        wait.until(ExpectedConditions.elementToBeClickable(MY_GROUPS)).click();
        wait.until(ExpectedConditions.elementToBeClickable(LEAVE_GROUP)).click();
        // подтверждение, если появится
        List<WebElement> confirm = driver.findElements(By.xpath(
                "//button[contains(.,'Leave') or contains(.,'Покинуть')]"
        ));
        if (!confirm.isEmpty()) {
            confirm.get(confirm.size() - 1).click();
        }
    }

    public void startCreateGroupWizard() {
        wait.until(ExpectedConditions.elementToBeClickable(CREATE_GROUP)).click();
    }

    public String createGroupMinimalFlow(String displayName, String groupEmailLocalPart, String description) {
        WebDriverWait w = new WebDriverWait(driver, Duration.ofSeconds(25));
        WebElement name = w.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
                "//input[contains(@aria-label,'Name') or contains(@aria-label,'Название') "
                        + "or contains(@placeholder,'Name') or contains(@placeholder,'Название')]"
        )));
        name.clear();
        name.sendKeys(displayName);

        List<WebElement> emailParts = driver.findElements(By.xpath(
                "//input[contains(@aria-label,'Group email') or contains(@aria-label,'Адрес') "
                        + "or contains(@placeholder,'Email')]"
        ));
        if (!emailParts.isEmpty()) {
            WebElement e = emailParts.get(0);
            e.clear();
            e.sendKeys(groupEmailLocalPart);
        }

        List<WebElement> desc = driver.findElements(By.xpath(
                "//textarea[contains(@aria-label,'Description') or contains(@aria-label,'Описание')]"
        ));
        if (!desc.isEmpty()) {
            desc.get(0).clear();
            desc.get(0).sendKeys(description);
            desc.get(0).sendKeys(Keys.TAB);
        }

        try {
            Thread.sleep(1000);
        } catch (InterruptedException ignored) {}

        clickButtonContaining("Next", "Далее");
        clickButtonContaining("Next", "Далее");

        WebDriverWait w2 = new WebDriverWait(driver, Duration.ofSeconds(25));
        w2.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//button[contains(.,'Create') or contains(.,'Создать')]"
                        + " | //*[@role='button'][contains(.,'Create') or contains(.,'Создать')]"
        ))).click();

        w.until(ExpectedConditions.or(
                ExpectedConditions.presenceOfElementLocated(By.xpath(
                        "//*[contains(text(),'created') or contains(text(),'создана') or contains(text(),'Owner')]"
                )),
                ExpectedConditions.urlContains("/g/")
        ));

        return driver.getCurrentUrl();
    }

    private void clickButtonContaining(String en, String ru) {
        By btn = By.xpath(
                "//div[@role='button' and .//span[text()='" + en + "' or text()='" + ru + "']]"
                        + " | //button[contains(.,'" + en + "') or contains(.,'" + ru + "')]"
        );

        WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(btn));

        try {
            wait.until(ExpectedConditions.elementToBeClickable(element)).click();
        } catch (Exception e) {
            ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
    }
    public void composeNewTopic(String subject, String body) throws InterruptedException {
        // 1. Атакуем кнопку создания темы
        WebElement newTopicBtn = wait.until(ExpectedConditions.presenceOfElementLocated(NEW_TOPIC));
        try {
            wait.until(ExpectedConditions.elementToBeClickable(newTopicBtn)).click();
        } catch (Exception e) {
            System.out.println("Враг активировал силовое поле! Вызываю авиаподдержку (JS Click)!");
            ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", newTopicBtn);
        }

        WebDriverWait w = new WebDriverWait(driver, Duration.ofSeconds(5));

        // Поле ввода темы (Subject)
        WebElement subj = w.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
                "//input[contains(@aria-label,'Subject') or contains(@placeholder,'Subject') "
                        + "or contains(@aria-label,'Тема')]"
        )));
        subj.sendKeys(subject);

        // Поле ввода текста (Тело сообщения). Гугл использует div contenteditable
        WebElement msg = driver.findElement(By.xpath(
                "//div[@role='textbox' or @contenteditable='true']"
        ));
        msg.click(); // Обязательный клик для фокуса
        msg.sendKeys(body);
        Thread.sleep(150);

        // 3. Финальный выстрел - кнопка "Опубликовать"
        By sendBtnLoc = By.xpath(
                "//div[@role='button' and (contains(@aria-label,'Отправить сообщение') or .//span[contains(text(),'Отправить сообщение')])]"
        );

        WebElement postBtn = w.until(ExpectedConditions.elementToBeClickable(sendBtnLoc));

        try {
            postBtn.click();
        } catch (Exception e) {
            ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", postBtn);
        }

        // Ждем, пока модальное окно закроется и мы вернемся к списку тем
        wait.until(ExpectedConditions.invisibilityOfElementLocated(sendBtnLoc));
    }

    public void replyFirstThread(String replyText) throws InterruptedException {
        WebElement reply = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//*[self::button or self::a or self::div[@role='button']]"
                        + "[contains(.,'Reply all') or contains(.,'Ответить') or contains(.,'Reply')]"
        )));
        reply.click();
        WebElement box = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
                "//div[@role='textbox' or @contenteditable='true']"
        )));
        box.sendKeys(replyText);
        Thread.sleep(167);
        driver.findElement(By.xpath(
                "//button[contains(.,'Post') or contains(.,'Отправить')]"
        )).click();
    }

    public void deleteOwnPostViaMoreMenu() {
        WebElement more = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//*[@role='button' or self::button][contains(@aria-label,'More') "
                        + "or contains(@aria-label,'Ещё') or contains(.,'More')]"
        )));
        more.click();
        WebElement del = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//*[contains(text(),'Delete') or contains(text(),'Удалить')]"
        )));
        del.click();
        List<WebElement> confirm = driver.findElements(By.xpath(
                "//button[contains(.,'Delete') or contains(.,'Удалить')]"
        ));
        if (!confirm.isEmpty()) {
            confirm.get(confirm.size() - 1).click();
        }
    }

    public void logoutViaProfileMenu() {
        wait.until(ExpectedConditions.elementToBeClickable(PROFILE_AVATAR)).click();

        try {
            WebElement accountFrame = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//iframe[contains(@name, 'account')]")
            ));
            driver.switchTo().frame(accountFrame);
        } catch (Exception ignored) {
        }

        By signOutBtn = By.xpath("//*[contains(@href,'Logout') or contains(@href,'logout') or contains(text(),'Sign out') or contains(text(),'Выйти')]");
        wait.until(ExpectedConditions.elementToBeClickable(signOutBtn)).click();

        driver.switchTo().defaultContent();
    }

    public void leaveGroupFromMyGroupsList() {
        By leaveDoorBtn = By.xpath(
                "(//div[@role='button' and (contains(@aria-label,'Выход из группы') or contains(@aria-label,'Leave group'))])[1]"
        );

        WebElement doorIcon = wait.until(ExpectedConditions.elementToBeClickable(leaveDoorBtn));
        doorIcon.click();

        By confirmLeaveBtn = By.xpath(
                "//div[@role='dialog']//button[contains(.,'leave') or contains(.,'покинуть') or contains(.,'Выйти')]"
        );
        wait.until(ExpectedConditions.elementToBeClickable(confirmLeaveBtn)).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(confirmLeaveBtn));
    }

    public void clickCreateGroupButton() {
        By finalCreateBtn = By.xpath(
                "//div[@role='dialog']//div[@role='button'][.//span[contains(text(),'Create group') or contains(text(),'Создать группу')]]"
        );

        WebDriverWait sniperWait = new WebDriverWait(driver, Duration.ofSeconds(3));

        try {
            WebElement createBtnElement = sniperWait.until(ExpectedConditions.elementToBeClickable(finalCreateBtn));
            createBtnElement.click();
        } catch (Exception e) {
            WebElement createBtnElement = driver.findElement(finalCreateBtn);
            ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", createBtnElement);
        }
    }
    // --- ПОЛНЫЙ ЦИКЛ СОЗДАНИЯ С ОБХОДОМ КАПЧИ (GRP-03) ---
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
            emailParts.get(0).clear();
            emailParts.get(0).sendKeys(groupEmailLocalPart);
        }

        // 2. Жмем первый "Далее"
        clickButtonContaining("Next", "Далее");

        // 3. Жмем второй "Далее" (Настройки конфиденциальности)
        try { Thread.sleep(1332); } catch (InterruptedException ignored) {}
        clickButtonContaining("Next", "Далее");

        // 4. Жмем "Создать группу" первый раз
        clickCreateGroupButton();

        // 5. ВСТРЕЧА С КАПЧЕЙ (МИННОЕ ПОЛЕ!)
        try {
            WebElement captchaFrame = new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.presenceOfElementLocated(By.xpath("//iframe[contains(@src, 'recaptcha')]")));
            driver.switchTo().frame(captchaFrame);

            // Кликаем по галочке "Я не робот" (твой id="recaptcha-anchor")
            WebElement captchaBox = w.until(ExpectedConditions.elementToBeClickable(By.id("recaptcha-anchor")));
            new WebDriverWait(driver, Duration.ofSeconds(25))
                    .until(ExpectedConditions.attributeToBe(captchaBox, "aria-checked", "true"));

            driver.switchTo().defaultContent(); // Возвращаемся на главную страницу
        } catch (Exception e) {
            driver.switchTo().defaultContent();
        }

        // 6. Жмем "Создать группу" ВТОРОЙ РАЗ (после капчи Гугл часто требует это)
        try {
            clickCreateGroupButton();
        } catch (Exception ignored) {}

        try {
            By goToGroupBtn = By.xpath("//*[contains(text(),'Перейти в группу') or contains(text(),'Go to group')]");
            w.until(ExpectedConditions.elementToBeClickable(goToGroupBtn)).click();
        } catch (Exception ignored) {

        }


        // Убеждаемся, что мы внутри созданной группы
        w.until(ExpectedConditions.urlContains("/g/"));
        return driver.getCurrentUrl();
    }
}
