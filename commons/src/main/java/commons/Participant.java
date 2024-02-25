/*
 * Copyright 2021 Delft University of Technology
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package commons;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Entity
public class Participant {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)

    private String name;
    private String email;
    private String iban;
    private String bic;

    /**
     * Constructor for the participant
     * @param name
     * @param email
     * @param iban
     * @param bic
     */
    public Participant(String name, String email, String iban, String bic) {
        this.name = name;
        this.email = email;
        this.iban = iban;
        this.bic = bic;
    }

    /**
     * Empty constructor for the participant
     */
    public Participant() {

    }

    /**
     * @param email
     * @return if the string is a valid email address
     */
    public static boolean isValidEmail(String email){
        if (email == null){
            return false;
        }
        String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";

        Pattern pattern = Pattern.compile(emailRegex);

        Matcher matcher = pattern.matcher(email);

        return matcher.matches();
    }

    /**
     * @param name
     * @return if the string is not empty and less than 25 characters
     */
    public static boolean isValidName(String name){
        return (name != null && !name.isEmpty() && name.length() < 25);
    }


    /**
     * @param iban
     * @return if the input string is a valid iban number
     */
    public static boolean isValidIban(String iban){
        if (iban == null){
            return false;
        }
        String ibanRegex = "^([A-Z]{2}[ '+'\\'+'-]?[0-9]{2})(?=(?:[ '+'\\'+'-]?[A-Z0-9]){9,30}$)((?:[ '+'\\'+'-]?[A-Z0-9]{3,5}){2,7})([ '+'\\'+'-]?[A-Z0-9]{1,3})?$";

        Pattern pattern = Pattern.compile(ibanRegex);

        Matcher matcher = pattern.matcher(iban);

        return matcher.matches();
    }

    /**
     * @param bic
     * @return if the input string is a valid bic number
     */
    public static boolean isValidBic(String bic){
        if (bic == null){
            return false;
        }
        String bicRegex = "[A-Z]{4}([A-Z]{2})[A-Z0-9]{2}([A-Z0-9]{3})?$";

        Pattern pattern = Pattern.compile(bicRegex);

        Matcher matcher = pattern.matcher(bic);

        return matcher.matches();
    }

    /**
     * getter for the name
     * @return name
     */
    public String getName() {
        return name;
    }
    /**
     * setter for the name
     * @param name
     */
    public void setName(String name) {
        this.name = name;
    }
    /**
     * getter for the email
     * @return email
     */
    public String getEmail() {
        return email;
    }
    /**
     * setter for the email
     * @param email
     */
    public void setEmail(String email) {
        this.email = email;
    }
    /**
     * getter for the iban
     * @return iban
     */
    public String getIban() {
        return iban;
    }
    /**
     * setter for the iban
     * @param iban
     */
    public void setIban(String iban) {
        this.iban = iban;
    }
    /**
     * getter for the bic
     * @return bic
     */
    public String getBic() {
        return this.bic;
    }
    /**
     * setter for the bic
     * @param bic
     */
    public void setBic(String bic) {
        this.bic = bic;
    }
    /**
     * Equals method for the participant
     * @param o
     * @return equality for participant
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Participant that = (Participant) o;
        return Objects.equals(name, that.name) && Objects.equals(email, that.email)
                && Objects.equals(iban, that.iban) && Objects.equals(bic, that.bic);
    }
    /**
     * Hashcode generator for participant
     * @return hashcode
     */
    @Override
    public int hashCode() {
        return Objects.hash(name, email, iban, bic);
    }
    /**
     * toString for participant
     * @return participant in string form
     */
    @Override
    public String toString() {
        return "Participant{" +
                "name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", iban='" + iban + '\'' +
                ", bic='" + bic + '\'' +
                '}';
    }
}