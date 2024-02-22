package commons;

import commons.finance.Expense;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Event {
    private String eventName;
    private String inviteCode;
    private List<Participant> participants;
    private List<Expense> expenses;

    /**
     * this is the constructor for the even class
     * @param eventName the name of the event which should be unique
     * @param inviteCode a invite code which other users can use to join the event
     */
    public Event(String eventName, String inviteCode) {
        this.eventName = eventName;
        this.inviteCode = inviteCode;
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
    public String getInviteCode() {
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
}
