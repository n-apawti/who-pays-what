package commons.finance;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import commons.Participant;
import jakarta.persistence.*;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;

@Entity
public class Expense {
    //People who are paying afterward
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @ManyToMany
    @JoinTable(
            name = "expense_beneficiaries",
            joinColumns = @JoinColumn(name = "expense_id"),
            inverseJoinColumns = @JoinColumn(name = "participant_id"))
    private List<Participant> beneficiaries;

    private double euroCents;
    //int money;
    //The person who paid in the transaction

    @ManyToOne
    protected Participant payer;

    @JsonProperty("timestamp")
    protected Date date;
    protected String description;
    private String category;
    private boolean transfer;

    private static final SimpleDateFormat DATEFORMAT = new SimpleDateFormat("dd/MM/yyyy");

    /**
     * Constructor for an expense object
     *
     * @param euroCents         money involved in an expense
     * @param payer         payer involved in an expense
     * @param date          date of an expense
     * @param beneficiaries people who are paying afterward in an expense
     */
    public Expense(double euroCents, Participant payer, Date date
            , List<Participant> beneficiaries) {
        this.euroCents = euroCents;
        this.payer = payer;
        this.date = date;
        this.beneficiaries = beneficiaries;
        this.description = null;
    }

    /**
     * Constructor for an expense object
     * @param euroCents money involved in an expense
     * @param payer payer involved in an expense
     * @param date date of an expense
     * @param beneficiaries people who are paying afterward in an expense
     * @param description description of the expense
     */
    public Expense(double euroCents, Participant payer, Date date
            , List<Participant> beneficiaries, String description) {
        this.euroCents = euroCents;
        this.payer = payer;
        this.date = date;
        this.beneficiaries = beneficiaries;
        this.description = description;
    }

    /**
     * Constructor for an expense object
     * @param euroCents money involved in an expense
     * @param payer payer involved in an expense
     * @param date date of an expense
     * @param beneficiaries people who are paying afterward in an expense
     * @param description description of the expense
     * @param category category of the expense
     */
    public Expense(double euroCents, Participant payer, Date date
            , List<Participant> beneficiaries, String description, String category) {
        this.euroCents = euroCents;
        this.payer = payer;
        this.date = date;
        this.beneficiaries = beneficiaries;
        this.description = description;
        this.category = category;
    }
    /**
     * Constructor for an expense object
     * @param euroCents money involved in an expense
     * @param payer payer involved in an expense
     * @param date date of an expense
     * @param beneficiaries people who are paying afterward in an expense
     * @param transfer boolean if the expense is a transfer
     */
    public Expense(double euroCents, Participant payer, Date date
            , List<Participant> beneficiaries, boolean transfer) {
        this.euroCents = euroCents;
        this.payer = payer;
        this.date = date;
        this.beneficiaries = beneficiaries;
        this.description = null;
        this.transfer = transfer;
    }

    /**
     * Constructor for an expense object
     */
    public Expense() {}

    /**
     * Method to check if an expense is valid
     * @return boolean if the expense is valid
     */
    @JsonIgnore
    public boolean isValidExpense(){
        if(isValidMoney(euroCents) && isValidPayer() && isValidDate() && isValidBeneficiaries()){
            return true;
        }
        return false;
    }
    /**
     * Method to check if the money in an expense is valid
     * @param money money to check
     * @return boolean if the money is valid
     */
    public boolean isValidMoney(double money){
        return money >= 0;
    }
    /**
     * Method to check if the payer in an expense is valid
     * @return boolean if the payer is valid
     */
    @JsonIgnore
    public boolean isValidPayer(){
        return payer.isValidParticipant();
    }
    /**
     * Method to check if the date in an expense is valid
     * @return boolean if the date is valid
     */
    @JsonIgnore
    public boolean isValidDate(){
        return date != null;
    }
    /**
     * Method to check if the beneficiaries in an expense are valid
     * @return boolean if the beneficiaries are valid
     */
    @JsonIgnore
    public boolean isValidBeneficiaries(){
        for(Participant p : beneficiaries){
            if(!p.isValidParticipant()){
                return false;
            }
        }
        return beneficiaries != null && !beneficiaries.isEmpty();
    }

    /**
     * Getter dor the id of the Event
     *
     * @return long id of the Event
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the id of the Event
     *
     * @param id the new id of the Event
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Getter for the money object in a transaction
     *
     * @return the money object in a transaction
     */
    public double getEuroCents() {
        return euroCents;
    }

    /**
     * Setter for the money object in a transaction
     *
     * @param euroCents the money object in a transaction
     */
    public void setEuroCents(double euroCents) {
        this.euroCents = euroCents;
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
    public Date getDate() {
        return date;
    }

    /**
     * Setter for the date of a transaction
     *
     * @param date the date of a transaction
     */
    public void setDate(Date date) {
        this.date = date;
    }

    /**
     * Getter for the beneficiaries
     *
     * @return the beneficiaries in List form
     */
    public List<Participant> getBeneficiaries() {
        return beneficiaries;
    }

    /**
     * Setter for the beneficiaries
     *
     * @param beneficiaries the beneficiaries
     */
    public void setBeneficiaries(List<Participant> beneficiaries) {
        this.beneficiaries = beneficiaries;
    }

    /**
     * Getter for the description of the expense
     *
     * @return the description of the expense
     */
    public String getDescription() {
        return description;
    }
    /**
     * Setter for the description of the expense
     *
     * @param description the description of the expense
     */
    public void setDescription(String description) {
        this.description = description;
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
        Expense expense = (Expense) o;
        return Objects.equals(id, expense.id);
    }

    /**
     * Hashcode generator for expense object
     *
     * @return hashcode
     */
    @Override
    public int hashCode() {
        return Objects.hash(beneficiaries, euroCents, payer, date);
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
                ", money=" + euroCents +
                ", payer=" + payer +
                ", date=" + date +
                '}';
    }
    /**
     * Method to list an expense
     * @param isAll boolean if all participants are included
     * @param bundle ResourceBundle for the language
     * @param rate rate of the currency on the date of the expense
     * @param curSymbol symbol of the currency
     * @return a string of the expense
     */
    public String listExpense(boolean isAll, ResourceBundle bundle, double rate, String curSymbol){
        euroCents = euroCents*rate;
        euroCents = Math.round(euroCents * 100.0) / 100.0;
        String included = "(" + bundle.getString("all");
        if(!isAll){
            included = "(";
            for(Participant participant : getBeneficiaries()){
                included += participant.getName() + ",";
            }
        }
        return DATEFORMAT.format(date) + " " +
                getPayer().getName() + " " + bundle.getString("paid")
                + euroCents +" "+ curSymbol + " " + bundle.getString("for") + category
                + "\n" + included.substring(0,included.length()-1) + ")";
    }
    /**
     * Method to list an expense
     * @param participantSize nr of the participants
     * @return a string of the expense
     */
    public String listExpense(int participantSize){
        euroCents = Math.round(euroCents * 100.0) / 100.0;
        String included = "(all)";
        List<Participant> beneficiaries = getBeneficiaries();
        if(beneficiaries.size() < participantSize){
            included = "(";
            for(Participant participant : beneficiaries){
                included += participant.getName() + ",";
            }
        }
        return DATEFORMAT.format(date) + " " +
                getPayer().getName() + " paid " + euroCents + " for " + category
                + "\n" + included.substring(0,included.length()-1) + ")";
    }

    /**
     * Getter for the category of the expense
     * @return the category of the expense
     */
    public String getCategory() {
        return category;
    }

    /**
     * Setter for the category of the expense
     * @param category the category of the expense
     */
    public void setCategory(String category) {
        this.category = category;
    }
    /**
     * Check if the expense is a transfer
     * @return the true if the expense is a transfer
     */
    public boolean isTransfer() {
        return transfer;
    }

    /**
     * Set the boolean if the expense is a transfer
     * @param transfer the boolean if the expense is a transfer
     */
    public void setTransfer(boolean transfer) {
        this.transfer = transfer;
    }

}