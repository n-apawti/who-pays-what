package commons.finance;

import commons.Participant;

import java.time.LocalDate;
import java.util.Objects;

public abstract class Transaction {
    //Money object involved in a transaction
    protected Money money;
    //The person who paid in the transaction
    protected Participant payer;
    //The date of a transaction
    protected LocalDate date;
    //The type of the bought thing
    protected Enum<ExpenseTypeEnum> type;

    /**
     * Constructor for a transaction object
     *
     * @param money money object involved in a transaction
     * @param payer the person who paid in the transaction
     * @param date  the date of a transaction
     * @param type  the type of the bought thing
     */
    public Transaction(Money money, Participant payer, LocalDate date, Enum<ExpenseTypeEnum> type) {
        this.money = money;
        this.payer = payer;
        this.date = date;
        this.type = type;
    }

    /**
     * Getter for the money object in a transaction
     *
     * @return the money object in a transaction
     */
    public Money getMoney() {
        return money;
    }

    /**
     * Setter for the money object in a transaction
     *
     * @param money the money object in a transaction
     */
    public void setMoney(Money money) {
        this.money = money;
    }

    /**
     * Getter for the payer in a transaction
     *
     * @return the payer in a transaction
     */
    public Participant getPayer() {
        return payer;
    }

    /**
     * Setter for the payer in a transaction
     *
     * @param payer the payer in a transaction
     */
    public void setPayer(Participant payer) {
        this.payer = payer;
    }

    /**
     * Getter for the date of a transaction
     *
     * @return the date of a transaction
     */
    public LocalDate getDate() {
        return date;
    }

    /**
     * Setter for the date of a transaction
     *
     * @param date the date of a transaction
     */
    public void setDate(LocalDate date) {
        this.date = date;
    }

    /**
     * Getter for the type of expense
     *
     * @return the type of expense
     */
    public Enum<ExpenseTypeEnum> getType() {
        return type;
    }

    /**
     * Setter for the type of expenee
     *
     * @param type the type of expenee
     */
    public void setType(Enum<ExpenseTypeEnum> type) {
        this.type = type;
    }

    /**
     * Equals-method for transaction objects
     *
     * @param o transaction object to compare with
     * @return equality for transaction objects
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Transaction that = (Transaction) o;
        return Objects.equals(money, that.money) && Objects.equals(payer, that.payer)
                && Objects.equals(date, that.date) && Objects.equals(type, that.type);
    }

    /**
     * Hashcode for transaction objects
     *
     * @return hashcode
     */
    @Override
    public int hashCode() {
        return Objects.hash(money, payer, date, type);
    }

    /**
     * toString for transaction objects
     *
     * @return String version of transaction object
     */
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
