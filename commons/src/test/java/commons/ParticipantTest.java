package commons;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ParticipantTest {

    @Test
    void getName() {
        Participant participant1 = new Participant("Luca", "tompealuca20@gmail.com", "RO123456789", "INGB123456789");

        assertEquals("Luca", participant1.getName());
    }

    @Test
    void setName() {
        Participant participant1 = new Participant("Luca", "tompealuca20@gmail.com", "RO123456789", "INGB123456789");

        participant1.setName("Andrei");
        assertEquals("Andrei", participant1.getName());
    }

    @Test
    void getEmail() {
        Participant participant1 = new Participant("Luca", "tompealuca20@gmail.com", "RO123456789", "INGB123456789");

        assertEquals("tompealuca20@gmail.com", participant1.getEmail());
    }

    @Test
    void setEmail() {
        Participant participant1 = new Participant("Luca", "tompealuca20@gmail.com", "RO123456789", "INGB123456789");

        participant1.setEmail("example@gmail.com");
        assertEquals("example@gmail.com", participant1.getEmail());
    }

    @Test
    void getIban() {
        Participant participant1 = new Participant("Luca", "tompealuca20@gmail.com", "RO123456789", "INGB123456789");

        assertEquals("RO123456789", participant1.getIban());
    }

    @Test
    void setIban() {
        Participant participant1 = new Participant("Luca", "tompealuca20@gmail.com", "RO123456789", "INGB123456789");

        participant1.setIban("RO987654321");
        assertEquals("RO987654321", participant1.getIban());
    }

    @Test
    void getBic() {
        Participant participant1 = new Participant("Luca", "tompealuca20@gmail.com", "RO123456789", "INGB123456789");

        assertEquals("INGB123456789", participant1.getBic());
    }

    @Test
    void setBic() {
        Participant participant1 = new Participant("Luca", "tompealuca20@gmail.com", "RO123456789", "INGB123456789");

        participant1.setBic("INGB987654321");
        assertEquals("INGB987654321", participant1.getBic());
    }

    @Test
    void testEquals() {
        Participant participant1 = new Participant("Luca", "tompealuca20@gmail.com", "RO123456789", "INGB123456789");
        Participant participant2 = new Participant("Luca", "tompealuca20@gmail.com", "RO123456789", "INGB123456789");

        assertEquals(participant1, participant2);
    }

    @Test
    void testNotEquals() {
        Participant participant1 = new Participant("viggo1", "viggo1@gmail.com", "NL99BANK0123456789", "ABNANL2A");
        Participant participant2 = new Participant("viggo2", "viggo2@gmail.com", "NL11BANK9876543210", "ABNANL2A");

        assertNotEquals(participant1, participant2);
    }

    @Test
    void testHashCode() {
        Participant participant1 = new Participant("Luca", "tompealuca20@gmail.com", "RO123456789", "INGB123456789");
        Participant participant2 = new Participant("Luca", "tompealuca20@gmail.com", "RO123456789", "INGB123456789");

        assertEquals(participant1.hashCode(), participant2.hashCode());
    }

    @Test
    void testToString() {
        Participant participant1 = new Participant("Luca", "tompealuca20@gmail.com", "RO123456789", "INGB123456789");

        assertEquals("Participant{name='Luca', email='tompealuca20@gmail.com', iban='RO123456789', bic='INGB123456789'}", participant1.toString());
    }

    @Test
    void testIsValidEmail() {
        Participant participant = new Participant();
        assertTrue(participant.isValidEmail("zevsemail@bmail.nl"));
        assertTrue(participant.isValidEmail("zev2004@yahoo.com"));
        assertFalse(participant.isValidEmail("Thisisnotanemail@"));
        assertFalse(participant.isValidEmail(null));
    }

    @Test
    void testIsValidIban() {
        Participant participant = new Participant();
        assertTrue(participant.isValidIban("NL20INGB0001234567"));
        assertTrue(participant.isValidIban("NL67INGB1345229471"));
        assertFalse(participant.isValidIban("NL34IBAN1133"));
        assertFalse(participant.isValidIban("email@gmail.com"));
        assertFalse(participant.isValidIban("NL20IGB0236"));
        assertTrue(participant.isValidIban(null));
    }

    @Test
    void testIsValidName(){
        Participant participant = new Participant();
        assertTrue(participant.isValidName("Zev"));
        assertFalse(participant.isValidName(""));
        assertFalse(participant.isValidName("thisnameisgettingwaytoolongsoitshouldntbevalid"));
        assertFalse(participant.isValidName(null));
    }

    @Test
    void testIsValidBic(){
        Participant participant = new Participant();
        assertTrue(participant.isValidBic("HKBAAU2SXXX"));
        assertTrue(participant.isValidBic("OSDDDE81"));
        assertFalse(participant.isValidBic("NL20INGB0001234567"));
        assertTrue(participant.isValidBic(null));
    }
}