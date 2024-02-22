package commons.finance;

import commons.Participant;
import java.time.LocalDate;
import java.util.Objects;

public abstract class Transaction {
    protected Money money;
    protected Participant payer;
    protected LocalDate date;
    protected Enum<ExpenseTypeEnum> type;

    public Transaction(Money money, Participant payer, LocalDate date, Enum<ExpenseTypeEnum> type) {
        this.money = money;
        this.payer = payer;
        this.date = date;
        this.type = type;
    }

    public Money getMoney() {
        return money;
    }

    public void setMoney(Money money) {
        this.money = money;
    }

    public Participant getPayer() {
        return payer;
    }

    public void setPayer(Participant payer) {
        this.payer = payer;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Enum<ExpenseTypeEnum> getType() {
        return type;
    }

    public void setType(Enum<ExpenseTypeEnum> type) {
        this.type = type;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Transaction that = (Transaction) o;
        return Objects.equals(money, that.money) && Objects.equals(payer, that.payer) && Objects.equals(date, that.date) && Objects.equals(type, that.type);
    }

    @Override
    public int hashCode() {
        return Objects.hash(money, payer, date, type);
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "money=" + money +
                ", payer=" + payer +
                ", date=" + date +
                ", type=" + type +
                '}';
    }
}
