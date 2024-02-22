package commons.finance;

import java.util.Objects;

public class Money {
    private double amount;
    private Enum<CurrencyEnum> currency;

    public Money(double amount, Enum<CurrencyEnum> currency) {
        this.amount = amount;
        this.currency = currency;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public Enum<CurrencyEnum> getCurrency() {
        return currency;
    }

    public void setCurrency(Enum<CurrencyEnum> currency) {
        this.currency = currency;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Money money = (Money) o;
        return Double.compare(amount, money.amount) == 0 && Objects.equals(currency, money.currency);
    }

    @Override
    public int hashCode() {
        return Objects.hash(amount, currency);
    }

    @Override
    public String toString() {
        return getCurrency().toString() + getAmount();
    }
}
