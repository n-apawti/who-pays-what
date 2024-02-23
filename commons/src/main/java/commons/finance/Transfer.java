package commons.finance;

import commons.Participant;

import java.time.LocalDate;
import java.util.Objects;

public class Transfer extends Transaction {
    private Participant receiver;

    /**
     * Constructor for a transfer object
     *
     * @param money     money involved in a transfer
     * @param payer     payer involved in a transfer
     * @param date      date of a transfer
     * @param type      type of transfer
     * @param receiver  participant that receives the money in the transfer
     */
    public Transfer(Money money, Participant payer, LocalDate date,
                    Enum<ExpenseTypeEnum> type, Participant receiver) {
        super(money, payer, date, type);
        this.receiver = receiver;
    }

    /**
     * Getter for the receiver
     *
     * @return the receiver
     */
    public Participant getReceiver() {
        return receiver;
    }

    /**
     * Setter for the receiver
     *
     * @param receiver the receiver
     */
    public void setReceiver(Participant receiver) {
        this.receiver = receiver;
    }

    /**
     * Equals-method for a transfer object
     *
     * @param o transaction object to compare with
     * @return equality for transfer object
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Transfer transfer = (Transfer) o;
        return Objects.equals(receiver, transfer.receiver);
    }

    /**
     * Hashcode generator for a transfer object
     *
     * @return hashcode
     */
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), receiver);
    }

    /**
     * toString for a transfer object
     *
     * @return a transfer object, in String form
     */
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