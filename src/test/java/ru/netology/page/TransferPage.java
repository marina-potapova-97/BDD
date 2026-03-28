package ru.netology.page;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import ru.netology.data.DataHelper;

import static com.codeborne.selenide.Selenide.$;

public class TransferPage {
    private final SelenideElement transferHeader= $("h1.heading_size_xl");
    private final SelenideElement transferAmountField = $("[data-test-id='amount'] input");
    private final SelenideElement fromCardField = $("[data-test-id='from'] input");
    private final SelenideElement transferSubmitButton = $("[data-test-id='action-transfer']");

    public TransferPage() {
        // Проверяем, что мы на странице перевода
        transferHeader.shouldBe(Condition.visible);
        transferAmountField.shouldBe(Condition.visible);
        fromCardField.shouldBe(Condition.visible); // Проверяем поле "Откуда"
        transferSubmitButton.shouldBe(Condition.visible);
    }

    public DashboardPage makeTransfer(DataHelper.CardInfo cardFrom, int amount) {
        transferAmountField.setValue(String.valueOf(amount));
        fromCardField.setValue(cardFrom.getCardNumber());
        transferSubmitButton.click();
        return new DashboardPage(); // Возвращаем DashboardPage
    }

    public void verifyTransferError() {
        transferSubmitButton.shouldBe(Condition.visible); // Кнопка доступна для повторной попытки
    }

    public void checkTransferPageVisibility() {
        transferHeader.shouldBe(Condition.visible);
        transferAmountField.shouldBe(Condition.visible);
        fromCardField.shouldBe(Condition.visible);
        transferSubmitButton.shouldBe(Condition.visible);
    }
}
