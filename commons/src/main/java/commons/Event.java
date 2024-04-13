package commons;

import commons.finance.Expense;
import jakarta.persistence.*;
import org.apache.commons.lang3.RandomStringUtils;

import java.rmi.NoSuchObjectException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Entity
public class Event {

    private String eventName;
    @Id
    private String inviteCode;
    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "event_id")
    private List<Participant> participants;

    @OneToMany(targetEntity = Expense.class, cascade = CascadeType.ALL)
    @JoinColumn(name = "event_id")
    private List<Expense> expenses;
    private LocalDate creationDate;
    private LocalDateTime lastActivity;

    /**
     * this is the constructor for the even class
     *
     * @param eventName the name of the event which should be unique
     */
    public Event(String eventName) {
        this.eventName = eventName;
//        this.inviteCode = randomCode();
        this.inviteCode = RandomStringUtils.randomAlphanumeric(6);
        //We will have to make sure this is unique for every Event by using a database
        this.participants = new ArrayList<>();
        this.expenses = new ArrayList<>();
        this.creationDate = LocalDate.now();
        this.lastActivity = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
    }

    /**
     * this is a constructor for the event class
     */
    public Event() {

    }

    /**
     * this is a getter for the event name
     *
     * @return the event name as a string
     */
    public String getEventName() {
        return eventName;
    }

    /**
     * a getter with the invite code
     *
     * @return the invite code as a String
     */
    public String getInviteCode() {
        return inviteCode;
    }

    /**
     * a getter to get all the participants in a list
     *
     * @return a list of participants
     */
    public List<Participant> getParticipants() {
        return participants;
    }

    /**
     * this is a getter to get the expenses
     *
     * @return a list with all the expenses
     */
    public List<Expense> getExpenses() {
        return expenses;
    }

    /**
     * getter for the date when an event is created
     *
     * @return the date
     */
    public LocalDate getCreationDate() {
        return creationDate;
    }

    /**
     * get the lastActivity/ last time an expense was added
     *
     * @return the date when its added
     */
    public LocalDateTime getLastActivity() {
        return lastActivity;
    }

    /**
     * a method to add a new expense to the list of expenses
     *
     * @param newExpense the expense that will be added to the list
     */
    public void addExpense(Expense newExpense) {
        this.expenses.add(newExpense);
        lastActivity = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
    }

    /**
     * a method to remove an Expense to the list
     *
     * @param oldExpense the expense that will be removed
     */
    public void removeExpense(Expense oldExpense) {
        this.expenses.remove(oldExpense);
        lastActivity = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
    }

    /**
     * a setter to set the list of expenses
     *
     * @param expenses a list of expenses
     */
    public void setExpenses(List<Expense> expenses) {
        this.expenses = expenses;
    }

    /**
     * a setter to change/edit the event name
     *
     * @param eventName the new event name
     */
    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    /**
     * a method to add a new participant to the list
     *
     * @param newParticipant the new participant to be added
     * @return false iff another Participant with the same name exists
     */
    public boolean addParticipant(Participant newParticipant) {
        if (participants.stream()
                .anyMatch(x -> x.getName().equals(newParticipant.getName()))) {
            return false;
        }
        participants.add(newParticipant);
        lastActivity = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        return true;
    }

    /**
     * a method to remove a participant from the list
     *
     * @param oldParticipant the participant that will be removed
     */
    public void removeParticipant(Participant oldParticipant) throws NoSuchObjectException {
        if (participants.contains(oldParticipant)) {
            this.participants.remove(oldParticipant);
            lastActivity = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        } else {
            throw new NoSuchObjectException("Participant was not found in the event.");
        }
    }

    /**
     * a setter for the participant list
     *
     * @param participants the new list of participants
     */
    public void setParticipants(List<Participant> participants) {
        this.participants = participants;
    }


    /**
     * method to get a List of Expenses made from a specific participant
     *
     * @param participant the participant that made the expenses
     * @return List<Expense> a list of expenses
     */
    public List<Expense> individualExpensesMade(Participant participant) {
        List<Expense> transactions = new ArrayList<>();
        for (Expense expense : expenses) {
            if (expense.getPayer().equals(participant)) {
                transactions.add(expense);
            }
        }
        return transactions;
    }

    /**
     * method to get a List of Expenses including specific participant
     *
     * @param participant the participant that's included in the expenses
     * @return List<Expense> a list of expenses
     */
    public List<Expense> individualAllExpenses(Participant participant) {
        List<Expense> transactions = new ArrayList<>();
        for (Expense expense : expenses) {
            if (expense.getPayer().equals(participant) ||
                    expense.getBeneficiaries().contains(participant)) {
                transactions.add(expense);
            }
        }
        return transactions;
    }

    /**
     * method to calculate the total expense of everyone combined
     *
     * @return the total money that is spent as a double
     */
    public double calculateTotalExpense() {
        double totalExpense = 0;
        for (Expense expense : expenses) {
            totalExpense += expense.getEuroCents();
        }

        totalExpense = Math.round(totalExpense * 100.0) / 100.0;
        return totalExpense;
    }


    /**
     * method to calculate the total expense of a specific participant
     *
     * @return the money spent by each participant
     */
    public Map<Participant, Long> calculateIndividualExpenses() {
        Map<Participant, Long> individualExpenses = new HashMap<>();
        if (expenses.isEmpty()) {
            return initializeExpensesWithZero();
        }

        for (Participant participant : participants) {
            Long totalExpense = calculateTotalExpenseForParticipant(participant);
            individualExpenses.put(participant, totalExpense);
        }
        return individualExpenses;
    }


    /**
     * method to initialize the expenses with zero
     *
     *
     * @return a map with the participants and their expenses
     */
    private Map<Participant, Long> initializeExpensesWithZero() {
        Map<Participant, Long> individualExpenses = new HashMap<>();
        for (Participant participant : participants) {
            individualExpenses.put(participant, 0L);
        }
        return individualExpenses;
    }
    /**
     * method to get the currency of the first expense
     * @return the currency of the first expense
     */
//    private CurrencyEnum getCurrencyOfFirstExpense() {
//        return (CurrencyEnum) expenses.get(0).getMoney().getCurrency();
//    }


    /**
     * method to calculate the total expense of a specific participant
     *
     *
     * @param participant the participant that we want to calculate the expense for
     * @return the money spent by the participant
     */
    private long calculateTotalExpenseForParticipant(Participant participant) {
        long totalExpense = 0;
        for (Expense expense : expenses) {
            if (expense.getPayer().equals(participant)) {
                totalExpense += expense.getEuroCents();
            }
        }
        return totalExpense;
    }

//    private boolean isMatchingCurrency(Expense expense, CurrencyEnum currency) {
//        return currency.equals(expense.getMoney().getCurrency());
//    }

    /**
     * Setter for invite code
     *
     *
     * @param inviteCode the invite code
     * @throws RuntimeException if the code is empty
     */
    public void setInviteCode(String inviteCode) throws RuntimeException {
        if (inviteCode != "") {
            this.inviteCode = inviteCode;
        } else {
            throw new RuntimeException("You cannot set an empty invite code, please try again.");
        }
    }

    /**
     * method to calculate the balances of the participants
     *
     * @return a map with the participants and their balances
     */
    public Map<Participant, Long> calculateBalances() {
        Map<Participant, Long> debts = new HashMap<>();
        if (expenses.isEmpty()) {
            return initializeExpensesWithZero();
        }

        for (Participant participant : participants) {
            long totalOwed = calculateTotalOwedForParticipant(participant);
            long totalOwing = calculateTotalExpenseForParticipant(participant);
            debts.put(participant, totalOwing - totalOwed);
        }
        return debts;
    }


    /**
     * method to calculate the total money owed by a participant
     *
     * @param participant the participant that we want to calculate the money owed for
     * @return the money owed by the participant
     */
    private long calculateTotalOwedForParticipant(Participant participant) {
        long totalOwed = 0;
        for (Expense expense : expenses) {
            if (expense.getBeneficiaries().contains(participant)) {
                totalOwed += expense.getEuroCents() / expense.getBeneficiaries().size();
            }
        }
        return totalOwed;
    }


    /**
     * method to check equality
     *
     * @param obj
     * @return true if equal
     */
    public boolean equals(Object obj) {
        return inviteCode == ((Event) obj).inviteCode;
    }

    /**
     * method to get the hash code of the object
     *
     * @return a unique int hash code
     */
    public int hashCode() {
        return Objects.hash(inviteCode);
    }

    /**
     * method to get the expenses of a participant
     *  @param participantName the name of the participant
     * @return a list of expenses
     */
    public List<Expense> getExpensesFromParticipant(String participantName) {
        List<Expense> temp = new ArrayList<>();

        for (Expense expense : expenses) {
            if (expense.getPayer().getName().equals(participantName)) {
                temp.add(expense);
            }
        }
        return temp;
    }
    /**
     * method to get the expenses of a participant including him
     * @param participantName the name of the participant
     * @return a list of expenses
     */
    public List<Expense> getExpensesIncludingParticipant(String participantName) {
        List<Expense> temp = new ArrayList<>();
        int participantSize = participants.size();
        List<Participant> beneficiaries;

        for (Expense expense : expenses) {
            beneficiaries = expense.getBeneficiaries();
            if (beneficiaries.size() == participantSize
                    || expense.getPayer().getName().equals(participantName)
                    || beneficiaries.stream().anyMatch(x -> x.getName().equals(participantName))) {
                temp.add(expense);
            }
        }
        return temp;
    }
}