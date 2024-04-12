package commons.finance;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import commons.Participant;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;

@Entity
public class Expense {
    //People who are paying afterward
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    Long id;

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
    //The date of a transaction
    @JsonProperty("timestamp")
    protected LocalDate date;
    protected String description;
    private String category;
    private boolean transfer;

    /**
     * Constructor for an expense object
     *
     * @param euroCents         money involved in an expense
     * @param payer         payer involved in an expense
     * @param date          date of an expense
     * @param beneficiaries people who are paying afterward in an expense
     */
    public Expense(double euroCents, Participant payer, LocalDate date
            , List<Participant> beneficiaries) {
        this.euroCents = euroCents;
        this.payer = payer;
        this.date = date;
        this.beneficiaries = beneficiaries;
        this.description = null;
    }
    public Expense(double euroCents, Participant payer, LocalDate date
            , List<Participant> beneficiaries, String description) {
        this.euroCents = euroCents;
        this.payer = payer;
        this.date = date;
        this.beneficiaries = beneficiaries;
        this.description = description;
    }
    public Expense(double euroCents, Participant payer, LocalDate date
            , List<Participant> beneficiaries, String description, String category) {
        this.euroCents = euroCents;
        this.payer = payer;
        this.date = date;
        this.beneficiaries = beneficiaries;
        this.description = description;
        this.category = category;
    }
    public Expense(double euroCents, Participant payer, LocalDate date
            , List<Participant> beneficiaries, boolean transfer) {
        this.euroCents = euroCents;
        this.payer = payer;
        this.date = date;
        this.beneficiaries = beneficiaries;
        this.description = null;
        this.transfer = transfer;
    }

    public Expense() {}

    @JsonIgnore
    public boolean isValidExpense(){
        if(isValidMoney(euroCents) && isValidPayer() && isValidDate() && isValidBeneficiaries()){
            return true;
        }
        return false;
    }
    public boolean isValidMoney(double money){
        return money >= 0;
    }
    @JsonIgnore
    public boolean isValidPayer(){
        return payer.isValidParticipant();
    }
    @JsonIgnore
    public boolean isValidDate(){
        return date != null;
    }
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

    public String getDescription() {
        return description;
    }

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
        return date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + " " +
                getPayer().getName() + " " + bundle.getString("paid") + euroCents+" "+ curSymbol +" "+ bundle.getString("for") + category
                + "\n" + included.substring(0,included.length()-1) + ")";
    }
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
        return date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + " " +
                getPayer().getName() + " paid " + euroCents + " for " + category
                + "\n" + included.substring(0,included.length()-1) + ")";
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public boolean isTransfer() {
        return transfer;
    }

    public void setTransfer(boolean transfer) {
        this.transfer = transfer;
    }

}