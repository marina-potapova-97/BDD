package ru.netology.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.netology.data.DataHelper;
import ru.netology.page.DashboardPage;
import ru.netology.page.LoginPage;
import ru.netology.page.TransferPage;

import static com.codeborne.selenide.Selenide.open;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class MoneyTransferTest {

    @BeforeEach
    void setup() {
        open("http://localhost:9999");
    }

    // 1. Вспомогательный метод для логина (красивый и чистый)
    private DashboardPage loginAndGetDashboard() {
        var authInfo = DataHelper.getAuthInfo();
        var verificationPage = new LoginPage().validLogin(authInfo);
        var verificationCode = DataHelper.getVerificationCodeFor(authInfo);
        return verificationPage.validVerify(verificationCode);
    }

    @Test
    void shouldTransferFromFirstCardToSecondCard() {
        var authInfo = DataHelper.getAuthInfo();

        var loginPage = new LoginPage();
        var verificationPage = loginPage.validLogin(authInfo);
        var verificationCode = DataHelper.getVerificationCodeFor(authInfo);

        var dashboardPage = verificationPage.validVerify(verificationCode);

        var firstCardInfo = DataHelper.getFirstCardInfo(); // Карта №1
        var secondCardInfo = DataHelper.getSecondCardInfo(); // Карта №2

        int balanceBeforeSecondCard = dashboardPage.getCardBalance(secondCardInfo);
        int balanceBeforeFirstCard = dashboardPage.getCardBalance(firstCardInfo);

        int transferAmount = 500;

        // Выбираем КАРТУ-ПОЛУЧАТЕЛЬ (первую)
        dashboardPage.selectCard(firstCardInfo);

        // На странице перевода указываем КАРТУ-ОТПРАВИТЕЛЬ (вторую) и сумму
        var transferPage = new TransferPage();
        var dashboardPageAfterTransfer = transferPage.makeTransfer(secondCardInfo, transferAmount);

        // Проверяем балансы ПОСЛЕ перевода
        int balanceAfterSecondCard = dashboardPageAfterTransfer.getCardBalance(secondCardInfo);
        int balanceAfterFirstCard = dashboardPageAfterTransfer.getCardBalance(firstCardInfo);

        assertEquals(balanceBeforeSecondCard - transferAmount, balanceAfterSecondCard);
        assertEquals(balanceBeforeFirstCard + transferAmount, balanceAfterFirstCard);
    }

    @Test
    void shouldTransferFromSecondCardToFirst() {
        var authInfo = DataHelper.getAuthInfo();

        var loginPage = new LoginPage();
        var verificationPage = loginPage.validLogin(authInfo);
        var verificationCode = DataHelper.getVerificationCodeFor(authInfo);

        var dashboardPage = verificationPage.validVerify(verificationCode);

        var firstCardInfo = DataHelper.getFirstCardInfo(); // Карта №1
        var secondCardInfo = DataHelper.getSecondCardInfo(); // Карта №2

        int balanceBeforeSecondCard = dashboardPage.getCardBalance(secondCardInfo);
        int balanceBeforeFirstCard = dashboardPage.getCardBalance(firstCardInfo);

        int transferAmount = 500;

        // Выбираем КАРТУ-ПОЛУЧАТЕЛЬ (вторую)
        dashboardPage.selectCard(secondCardInfo);

        // На странице перевода указываем КАРТУ-ОТПРАВИТЕЛЬ (первую) и сумму
        var transferPage = new TransferPage();
        var dashboardPageAfterTransfer = transferPage.makeTransfer(firstCardInfo, transferAmount);

        // Проверяем балансы ПОСЛЕ перевода
        int balanceAfterSecondCard = dashboardPageAfterTransfer.getCardBalance(secondCardInfo);
        int balanceAfterFirstCard = dashboardPageAfterTransfer.getCardBalance(firstCardInfo);

        assertEquals(balanceBeforeFirstCard - transferAmount, balanceAfterFirstCard);
        assertEquals(balanceBeforeSecondCard + transferAmount, balanceAfterSecondCard);
    }

    @Test
    void shouldTransferFromFirstCardToSecondCardZeroAmount() {
        var authInfo = DataHelper.getAuthInfo();

        var loginPage = new LoginPage();
        var verificationPage = loginPage.validLogin(authInfo);
        var verificationCode = DataHelper.getVerificationCodeFor(authInfo);

        var dashboardPage = verificationPage.validVerify(verificationCode);

        var firstCardInfo = DataHelper.getFirstCardInfo(); // Карта №1
        var secondCardInfo = DataHelper.getSecondCardInfo(); // Карта №2

        int balanceBeforeSecondCard = dashboardPage.getCardBalance(secondCardInfo);
        int balanceBeforeFirstCard = dashboardPage.getCardBalance(firstCardInfo);

        int transferAmount = 0;

        // Выбираем КАРТУ-ПОЛУЧАТЕЛЬ (первую)
        dashboardPage.selectCard(firstCardInfo);

        // На странице перевода указываем КАРТУ-ОТПРАВИТЕЛЬ (вторую) и сумму
        var transferPage = new TransferPage();
        var dashboardPageAfterTransfer = transferPage.makeTransfer(secondCardInfo, transferAmount);

        // Проверяем балансы ПОСЛЕ перевода
        int balanceAfterSecondCard = dashboardPageAfterTransfer.getCardBalance(secondCardInfo);
        int balanceAfterFirstCard = dashboardPageAfterTransfer.getCardBalance(firstCardInfo);

        assertEquals(balanceBeforeSecondCard, balanceAfterSecondCard);
        assertEquals(balanceBeforeFirstCard, balanceAfterFirstCard);
    }

    @Test
    void shouldTransferFromSecondCardToFirstZeroAmount() {
        var authInfo = DataHelper.getAuthInfo();

        var loginPage = new LoginPage();
        var verificationPage = loginPage.validLogin(authInfo);
        var verificationCode = DataHelper.getVerificationCodeFor(authInfo);

        var dashboardPage = verificationPage.validVerify(verificationCode);

        var firstCardInfo = DataHelper.getFirstCardInfo(); // Карта №1
        var secondCardInfo = DataHelper.getSecondCardInfo(); // Карта №2

        int balanceBeforeSecondCard = dashboardPage.getCardBalance(secondCardInfo);
        int balanceBeforeFirstCard = dashboardPage.getCardBalance(firstCardInfo);

        int transferAmount = 0;

        // Выбираем КАРТУ-ПОЛУЧАТЕЛЬ (вторую)
        dashboardPage.selectCard(secondCardInfo);

        // На странице перевода указываем КАРТУ-ОТПРАВИТЕЛЬ (первую) и сумму
        var transferPage = new TransferPage();
        var dashboardPageAfterTransfer = transferPage.makeTransfer(firstCardInfo, transferAmount);

        // Проверяем балансы ПОСЛЕ перевода
        int balanceAfterSecondCard = dashboardPageAfterTransfer.getCardBalance(secondCardInfo);
        int balanceAfterFirstCard = dashboardPageAfterTransfer.getCardBalance(firstCardInfo);

        assertEquals(balanceBeforeFirstCard, balanceAfterFirstCard);
        assertEquals(balanceBeforeSecondCard, balanceAfterSecondCard);
    }

    @Test
    void shouldAllowOverdraftAndSetNegativeBalance() {
        var authInfo = DataHelper.getAuthInfo();
        var loginPage = new LoginPage();
        var verificationPage = loginPage.validLogin(authInfo);
        var verificationCode = DataHelper.getVerificationCodeFor(authInfo);
        var dashboardPage = verificationPage.validVerify(verificationCode);

        var firstCardInfo = DataHelper.getFirstCardInfo(); // Карта №1 (отправитель)
        var secondCardInfo = DataHelper.getSecondCardInfo(); // Карта №2 (получатель)

        // 1. Запоминаем исходные балансы
        int balanceBeforeFirstCard = dashboardPage.getCardBalance(firstCardInfo);
        int balanceBeforeSecondCard = dashboardPage.getCardBalance(secondCardInfo);

        // 2. Определяем сумму перевода (больше, чем есть на карте)
        int transferAmount = balanceBeforeFirstCard + 500;

        // 3. Выполняем действия
        dashboardPage.selectCard(secondCardInfo); // Выбираем получателя
        var transferPage = new TransferPage();

        // Метод makeTransfer вернет новую страницу Dashboard после попытки перевода
        var dashboardAfterTransfer = transferPage.makeTransfer(firstCardInfo, transferAmount);

        // 4. Проверяем результаты (Assertions)
        // Баланс отправителя должен стать отрицательным
        int balanceAfterFirstCard = dashboardAfterTransfer.getCardBalance(firstCardInfo);
        assertEquals(balanceBeforeFirstCard - transferAmount, balanceAfterFirstCard);

        // Баланс получателя должен увеличиться на полную сумму перевода
        int balanceAfterSecondCard = dashboardAfterTransfer.getCardBalance(secondCardInfo);
        assertEquals(balanceBeforeSecondCard + transferAmount, balanceAfterSecondCard);
    }

    @Test
    void shouldNotTransferNegativeAmountDueToBackendValidation() {
        var authInfo = DataHelper.getAuthInfo();
        var loginPage = new LoginPage();
        var verificationPage = loginPage.validLogin(authInfo);
        var verificationCode = DataHelper.getVerificationCodeFor(authInfo);
        var dashboardPage = verificationPage.validVerify(verificationCode);

        var firstCardInfo = DataHelper.getFirstCardInfo(); // Получатель (Карта №1)
        var secondCardInfo = DataHelper.getSecondCardInfo(); // Отправитель (Карта №2)

        // 1. Запоминаем исходные балансы
        int balanceBeforeFirstCard = dashboardPage.getCardBalance(firstCardInfo);
        int balanceBeforeSecondCard = dashboardPage.getCardBalance(secondCardInfo);

        int transferAmount = -500; // Мы вводим отрицательное число

        // 2. Выполняем действия
        dashboardPage.selectCard(firstCardInfo); // Выбираем получателя
        var transferPage = new TransferPage();

        var dashboardAfterTransfer = transferPage.makeTransfer(secondCardInfo, transferAmount);

        // 3. Проверяем результат
        // Ожидается, что из-за ошибки валидации (или её отсутствия) перевод НЕ СОСТОИТСЯ.
        // Балансы должны остаться прежними.

        int balanceAfterFirstCard = dashboardAfterTransfer.getCardBalance(firstCardInfo);
        int balanceAfterSecondCard = dashboardAfterTransfer.getCardBalance(secondCardInfo);

        // Проверяем, что балансы НЕ ИЗМЕНИЛИСЬ.
        assertEquals(balanceBeforeFirstCard, balanceAfterFirstCard);
        assertEquals(balanceBeforeSecondCard, balanceAfterSecondCard);
    }

    @Test
    void shouldTransferExactBalanceToZero() {
        // 1. Авторизация и получение доступа к дашборду
        var authInfo = DataHelper.getAuthInfo();
        var loginPage = new LoginPage();
        var verificationPage = loginPage.validLogin(authInfo);
        var verificationCode = DataHelper.getVerificationCodeFor(authInfo);
        var dashboardPage = verificationPage.validVerify(verificationCode);

        // 2. Подготовка данных о картах
        var firstCardInfo = DataHelper.getFirstCardInfo(); // Карта №1 (будет Получателем)
        var secondCardInfo = DataHelper.getSecondCardInfo(); // Карта №2 (будет Отправителем)

        // 3. Получение балансов ДО перевода
        int balanceBeforeFirstCard = dashboardPage.getCardBalance(firstCardInfo); // Например, 10000
        int balanceBeforeSecondCard = dashboardPage.getCardBalance(secondCardInfo); // Например, 10000

        // 4. Определение суммы перевода
        // Мы переводим ВСЮ сумму, которая есть на второй карте
        int transferAmount = balanceBeforeSecondCard;

        // 5. Выполнение действий
        // Выбираем на дашборде карту-получатель (первую)
        dashboardPage.selectCard(firstCardInfo);

        // На странице перевода указываем карту-отправитель (вторую) и сумму
        var transferPage = new TransferPage();
        var dashboardPageAfterTransfer = transferPage.makeTransfer(secondCardInfo, transferAmount);

        // 6. Проверка результатов (Assertions)

        // Баланс отправителя (вторая карта) должен стать равен 0
        int balanceAfterSecondCard = dashboardPageAfterTransfer.getCardBalance(secondCardInfo);
        assertEquals(0, balanceAfterSecondCard);

        // Баланс получателя (первая карта) должен увеличиться на сумму перевода
        int balanceAfterFirstCard = dashboardPageAfterTransfer.getCardBalance(firstCardInfo);
        assertEquals(balanceBeforeFirstCard + transferAmount, balanceAfterFirstCard);
    }

    @Test
    void shouldBlockTransferWhenAmountExceedsLimit() {
        var authInfo = DataHelper.getAuthInfo();
        var loginPage = new LoginPage();
        var verificationPage = loginPage.validLogin(authInfo);
        var verificationCode = DataHelper.getVerificationCodeFor(authInfo);
        var dashboardPage = verificationPage.validVerify(verificationCode);

        var firstCardInfo = DataHelper.getFirstCardInfo(); // Получатель (Карта №1)
        var secondCardInfo = DataHelper.getSecondCardInfo(); // Отправитель (Карта №2)

        // 1. Запоминаем исходные балансы
        int balanceBeforeFirstCard = dashboardPage.getCardBalance(firstCardInfo);
        int balanceBeforeSecondCard = dashboardPage.getCardBalance(secondCardInfo);

        // 2. Определяем сумму, превышающую лимит
        int transferAmount = 1_000_001;

        // 3. Выполняем действия
        dashboardPage.selectCard(firstCardInfo); // Выбираем получателя

        var transferPage = new TransferPage();
        var dashboardPageAfterTransfer = transferPage.makeTransfer(secondCardInfo, transferAmount);

        // 4. Проверка результатов (Assertions)

        // --- Проверка: Баланс отправителя НЕ должен измениться
        int balanceAfterSecondCard = dashboardPageAfterTransfer.getCardBalance(secondCardInfo);

        // Мы ожидаем, что баланс останется прежним.
        assertEquals(
                balanceBeforeSecondCard,
                balanceAfterSecondCard
                );

        // --- Проверка: Баланс получателя НЕ должен измениться
        int balanceAfterFirstCard = dashboardPageAfterTransfer.getCardBalance(firstCardInfo);

        assertEquals(
                balanceBeforeFirstCard,
                balanceAfterFirstCard
                );
    }
}