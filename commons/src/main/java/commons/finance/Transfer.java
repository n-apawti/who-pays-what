package commons.finance;

import commons.Participant;

import java.time.LocalDate;
import java.util.Objects;

public class Transfer extends Transaction {
    private Participant receiver;

    public Transfer(Money money, Participant payer, LocalDate date, Enum<ExpenseTypeEnum> type, Participant receiver) {
        super(money, payer, date, type);
        this.receiver = receiver;
    }

    public Participant getReceiver() {
        return receiver;
    }

    public void setReceiver(Participant receiver) {
        this.receiver = receiver;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Transfer transfer = (Transfer) o;
        return Objects.equals(receiver, transfer.receiver);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), receiver);
    }

    @Override
    public String toString() {
        return "Transfer{" +
                "receiver=" + receiver +
                ", money=" + money +
                ", payer=" + payer +
                ", date=" + date +
                ", type=" + type +
                '}';
    }
}