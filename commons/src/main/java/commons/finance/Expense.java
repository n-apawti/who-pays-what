package commons.finance;

import commons.Participant;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Objects;

public class Expense extends Transaction {
    //People who are paying afterward
    private ArrayList<Participant> beneficiaries;

    /**
     * Constructor for an expense object
     *
     * @param money         money involved in an expense
     * @param payer         payer involved in an expense
     * @param date          date of an expense
     * @param type          type of expense
     * @param beneficiaries people who are paying afterward in an expense
     */
    public Expense(Money money, Participant payer, LocalDate date,
                   Enum<ExpenseTypeEnum> type, ArrayList<Participant> beneficiaries) {
        super(money, payer, date, type);
        this.beneficiaries = beneficiaries;
    }

    /**
     * Getter for the beneficiaries
     *
     * @return the beneficiaries in List form
     */
    public ArrayList<Participant> getBeneficiaries() {
        return beneficiaries;
    }

    /**
     * Setter for the beneficiaries
     *
     * @param beneficiaries the beneficiaries
     */
    public void setBeneficiaries(ArrayList<Participant> beneficiaries) {
        this.beneficiaries = beneficiaries;
    }

    /**
     * Equals-method for an expense object
     *
     * @param o expense object to compare with
     * @return equality for expense object
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Expense expenses = (Expense) o;
        return Objects.equals(beneficiaries, expenses.beneficiaries);
    }

    /**
     * Hashcode generator for expense object
     *
     * @return hashcode
     */
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), beneficiaries);
    }

    /**
     * toString for an expense object
     *
     * @return an expense object, in String form
     */
    @Override
    public String toString() {
        return "Expenses{" +
                "beneficiaries=" + beneficiaries +
                ", money=" + money +
                ", payer=" + payer +
                ", date=" + date +
                ", type=" + type +
                '}';
    }
}