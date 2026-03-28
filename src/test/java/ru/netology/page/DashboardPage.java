package ru.netology.page;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import ru.netology.data.DataHelper;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

public class DashboardPage {
    private final SelenideElement header = $("[data-test-id='dashboard']");
    private ElementsCollection cards = $$(".list__item div");
    private final String balanceStart = "баланс: ";
    private final String balanceFinish = " р.";

    public DashboardPage() {
        header.should(Condition.visible);
    }

    private SelenideElement getCardElement(DataHelper.CardInfo cardInfo) {
        return cards.find(Condition.attribute("data-test-id", cardInfo.getTestId()));

    }

    public int getCardBalance(DataHelper.CardInfo cardInfo) {
        String text = getCardElement(cardInfo).getText();
        return extractBalance(text);

    }

    public TransferPage selectCard(DataHelper.CardInfo cardInfo) {
        getCardElement(cardInfo).$(".button__text", 0).click();
        return new TransferPage();
    }

    private int extractBalance(String text) {
        var start = text.indexOf(balanceStart);
        var finish = text.indexOf(balanceFinish);
        var value = text.substring(start + balanceStart.length(), finish);
        return Integer.parseInt(value);
    }

    private final SelenideElement reloadButton = $("[data-test-id='action-reload']");
    public DashboardPage reload() {
        reloadButton.click();
        return this;
    }

    public DashboardPage ensureCardBalance(DataHelper.CardInfo cardToManage, int desiredBalance) {
        int currentBalance = this.getCardBalance(cardToManage);

        // Если баланс уже такой, какой нужен — ничего не делаем
        if (currentBalance == desiredBalance) {
            return this;
        }

        DataHelper.CardInfo otherCard = getOtherCard(cardToManage);

        if (currentBalance > desiredBalance) {
            // На карте лишнее — нужно списать
            int amountToTransferAway = currentBalance - desiredBalance;
            this.selectCard(otherCard); // Выбираем получателя для списания
            TransferPage transferPage = new TransferPage();

            // Выполняем перевод и СРАЗУ обновляем страницу, чтобы получить свежие данные
            return transferPage.makeTransfer(cardToManage, amountToTransferAway).reload();

        } else {
            // На карте не хватает — нужно пополнить с другой карты
            int amountToAdd = desiredBalance - currentBalance;
            this.selectCard(cardToManage); // Выбираем получателя для пополнения
            TransferPage transferPage = new TransferPage();

            // Выполняем пополнение и обновляем страницу
            return transferPage.makeTransfer(otherCard, amountToAdd).reload();
        }
    }
    private DataHelper.CardInfo getOtherCard(DataHelper.CardInfo currentCard) {
        if (currentCard.equals(DataHelper.getFirstCardInfo())) {
            return DataHelper.getSecondCardInfo();
        } else {
            return DataHelper.getFirstCardInfo();
        }
    }

}