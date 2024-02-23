package commons.finance;

import java.util.Objects;

public class Money {
    //The amount of money
    private double amount;
    //The currency of money
    private Enum<CurrencyEnum> currency;

    /**
     * Constructor for the money object
     *
     * @param amount   the amount of money
     * @param currency the currency of money
     */
    public Money(double amount, Enum<CurrencyEnum> currency) {
        this.amount = amount;
        this.currency = currency;
    }

    /**
     * Getter for the amount of money
     *
     * @return the amount of money
     */
    public double getAmount() {
        return amount;
    }

    /**
     * Setter for the amount of money
     *
     * @param amount the amount of money
     */
    public void setAmount(double amount) {
        this.amount = amount;
    }

    /**
     * Getter for the currency of money
     *
     * @return the currency of money
     */
    public Enum<CurrencyEnum> getCurrency() {
        return currency;
    }

    /**
     * Setter for the currency of money
     *
     * @param currency the currency of money
     */
    public void setCurrency(Enum<CurrencyEnum> currency) {
        this.currency = currency;
    }

    /**
     * Equals-method for money object
     *
     * @param o money object to compare with
     * @return equality as boolean
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Money money = (Money) o;
        return Double.compare(amount, money.amount) == 0 &&
                Objects.equals(currency, money.currency);
    }

    /**
     * Hashcode for money object
     *
     * @return hashcode
     */
    @Override
    public int hashCode() {
        return Objects.hash(amount, currency);
    }

    /**
     * toString for money object
     *
     * @return String for money object
     */
    @Override
    public String toString() {
        return getCurrency().toString() + getAmount();
    }
}
