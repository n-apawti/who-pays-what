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
}
