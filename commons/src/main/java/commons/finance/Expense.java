package commons.finance;

import commons.Participant;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Objects;

public class Expense extends Transaction {
    //People who are paying afterward
    private ArrayList<Participant> beneficiaries;


    public Expense(Money money, Participant payer, LocalDate date, Enum<ExpenseTypeEnum> type, ArrayList<Participant> beneficiaries) {
        super(money, payer, date, type);
        this.beneficiaries = beneficiaries;
    }


    public ArrayList<Participant> getBeneficiaries() {
        return beneficiaries;
    }


    public void setBeneficiaries(ArrayList<Participant> beneficiaries) {
        this.beneficiaries = beneficiaries;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Expense expenses = (Expense) o;
        return Objects.equals(beneficiaries, expenses.beneficiaries);
    }


    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), beneficiaries);
    }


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