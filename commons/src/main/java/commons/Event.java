package commons;

import commons.finance.Expense;
import commons.finance.ExpenseTypeEnum;

import java.util.*;


public class Event {
    private String eventName;
    private int inviteCode; //We will have to make sure this is unique for every Event by using a database
    private List<Participant> participants;
    private List<Expense> expenses;

    /**
     * this is the constructor for the even class
     * @param eventName the name of the event which should be unique
     */
    public Event(String eventName) {
        this.eventName = eventName;
        this.inviteCode = 10000 + (int) (Math.random() * 89999);
        this.participants = new ArrayList<>();
        this.expenses = new ArrayList<>();
    }

    /**
     * this is a getter for the event name
     * @return the event name as a string
     */
    public String getEventName() {
        return eventName;
    }

    /**
     * a getter with the invite code
     * @return the invite code as a String
     */
    public int getInviteCode() {
        return inviteCode;
    }

    /**
     * a getter to get all the participants in a list
     * @return a list of participants
     */
    public List<Participant> getParticipants() {
        return participants;
    }

    /**
     * this is a getter to get the expenses
     * @return a list with all the expenses
     */
    public List<Expense> getExpenses() {
        return expenses;
    }

    /**
     * a method to add a new expense to the list of expenses
     * @param newExpense the expense that will be added to the list
     */
    public void addExpense(Expense newExpense) {
        this.expenses.add(newExpense);
    }

    /**
     *  a method to remove an Expense to the list
     * @param oldExpense the expense that will be removed
     */
    public void removeExpense(Expense oldExpense){
        this.expenses.remove(oldExpense);
    }

    /**
     * a setter to set the list of expenses
     * @param expenses a list of expenses
     */
    public void setExpenses(List<Expense> expenses) {
        this.expenses = expenses;
    }

    /**
     *  a setter to change/edit the event name
     * @param eventName the new event name
     */
    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    /**
     *  a method to add a new participant to the list
     * @param newParticipant the new participant to be added
     */
    public  void addParticipant(Participant newParticipant){
        this.participants.add(newParticipant);
    }

    /**
     * a method to remove a participant from the list
     * @param oldParticipant the participant that will be removed
     */
    public  void removeParticipant(Participant oldParticipant){
        this.participants.remove(oldParticipant);
    }

    /**
     * a setter for the participant list
     * @param participants the new list of participants
     */
    public void setParticipants(List<Participant> participants) {
        this.participants = participants;
    }

    /**
     * method to get a List of Expenses made from a specific participant
     * @param participant the participant that made the expenses
     * @return List<Expense> a list of expenses
     */
    public List<Expense> individualExpensesMade(Participant participant){
        List<Expense> transactions = new ArrayList<>();
        for(Expense expense : expenses){
            if(expense.getPayer().equals(participant)){
                transactions.add(expense);
            }
        }
        return transactions;
    }

    /**
     * method to get a List of Expenses including specific participant
     * @param participant the participant that's included in the expenses
     * @return List<Expense> a list of expenses
     */
    public List<Expense> individualAllExpenses(Participant participant){
        List<Expense> transactions = new ArrayList<>();
        for(Expense expense : expenses){
            if(expense.getPayer().equals(participant) ||
                    expense.getBeneficiaries().contains(participant)){
                transactions.add(expense);
            }
        }
        return transactions;
    }

    /**
     * method to calculate the total expense of everyone combined
     * @return the total money that is spent as a double
     */
    public double calculateTotalExpense() {
        double totalExpense = 0;
        for (Expense expense : expenses) {
            totalExpense += expense.getMoney().getAmount();
        }
        return totalExpense;
    }

    /**
     * method to calculate how much money each person has spent
     * @return a map which contains each participant as a key and the amount of spended money as a value
     */
    public Map<Participant, Double> calculateIndividualExpenses() {
        Map<Participant, Double> individualExpenses = new HashMap<>();
        for (Participant participant : participants) {
            double totalExpense = 0;
            for (Expense expense : expenses) {
                if (expense.getPayer().equals(participant)) {
                    totalExpense += expense.getMoney().getAmount();
                }
            }
            individualExpenses.put(participant, totalExpense);
        }
        return individualExpenses;
    }

    /**
     * method to calculate the balance of each participant, can be useful to settle the detphs
     * @return a map of participants and their balance
     */
    public Map<Participant, Double> calculateBalances() {
        Map<Participant, Double> debts = new HashMap<>();
        for (Participant participant : participants) {
            double totalOwed = 0;
            double totalOwing = 0;
            for (Expense expense : expenses) {
                if (expense.getBeneficiaries().contains(participant)) {
                    totalOwed += expense.getMoney().getAmount() / expense.getBeneficiaries().size();
                } else if (expense.getPayer().equals(participant)) {
                    totalOwing += expense.getMoney().getAmount();
                }
            }
            debts.put(participant, totalOwing - totalOwed);
        }
        return debts;
    }

    /**
     * method to calculate the expense per tag which can be used to make the diagram
     * @return a map containing the tags with the expense
     */
    public Map<String, Double> expensePerTag(){
        Map<String, Double> statitcs = new HashMap<>();
        statitcs.put("food", 0.0);
        statitcs.put("travel", 0.0);
        statitcs.put("entrance fees", 0.0);
        statitcs.put("other", 0.0);
        for (Expense expense : expenses) {
            Enum<ExpenseTypeEnum> expenseType = expense.getType();
            double money = expense.getMoney().getAmount();
            switch (expenseType){

                case ExpenseTypeEnum.FOOD:
                    statitcs.replace("food", money+ statitcs.get("food"));
                    break;
                case ExpenseTypeEnum.TRAVEL:
                    statitcs.replace("travel", money+ statitcs.get("travel"));
                    break;
                case ExpenseTypeEnum.ENTRANCE_FEES:
                    statitcs.replace("entrance fees", money+ statitcs.get("entrance fees"));
                    break;
                default:
                    statitcs.replace("other", money+statitcs.get("other"));
            }

        }
        return statitcs;
    }

    /**
     * method to find if two Event objects are the same
     * return boolean indicating whether the two objects are the same
     */
    public boolean equals(Object obj) {
        return inviteCode == ((Event) obj).inviteCode;
    }

    /**
     * method to get the hash code of the object
     * @return a unique int hash code
     */
    public int hashCode() {
        return Objects.hash(inviteCode);
    }
}
