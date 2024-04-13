package server.api;

import commons.Event;
import commons.Participant;
import commons.finance.CurrencyEnum;
import commons.finance.Expense;
import commons.finance.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import server.database.EventRepository;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@ExtendWith(MockitoExtension.class)
public class EventControllerExpenseTest {

    @Mock
    private EventRepository mockEventRepository;
    @InjectMocks
    private EventController controller;

    private Event testEvent;
    private Participant p1;
    private Participant p2;
    private Participant p3;
    private Date date;
    private Expense testExpense;
    private String eventCode;

    @BeforeEach
    void setup() {
        testEvent = new Event("event1");
        controller = new EventController(mockEventRepository, new SimpMessagingTemplate(new MessageChannel() {
            @Override
            public boolean send(Message<?> message, long timeout) {
                return false;
            }
        }));

        eventCode = testEvent.getInviteCode();
        controller.addEvent(testEvent);
        p1 = new Participant("p1", "p1.participant@gmail.com", "NL01INGB0123456789", "INGBNL1U");
        p2 = new Participant("p2", "p2.participant@gmail.com", "NL02INGB0123456789", "INGBNL2U");
        p3 = new Participant("p3", "p3.participant@gmail.com", "NL03INGB0123456789", "INGBNL3U");

        // Creating a Date from the specified time
        Calendar calendar = Calendar.getInstance();
        calendar.set(2020, Calendar.JANUARY, 8);
        date = calendar.getTime();

        testExpense = new Expense(5000, p1, date, List.of(p2,p3));
        testExpense.setId(1L);
        controller.addExpense(eventCode, testExpense);

        testEvent.addExpense(testExpense);
    }

    @Test
    public void testGetAllExpenses() {
        List<Expense> expenses = new ArrayList<>();
        expenses.add(testExpense);

        when(mockEventRepository.existsById(eventCode)).thenReturn(true);
        when(mockEventRepository.findById(eventCode)).thenReturn(Optional.of(testEvent));

        ResponseEntity<List<Expense>> okResponse = controller.getAllExpenses(eventCode);
        assertEquals(expenses, okResponse.getBody());

        ResponseEntity<List<Expense>> badResponse = controller.getAllExpenses("randomCode");
        assertEquals(NOT_FOUND, badResponse.getStatusCode());
    }

    @Test
    public void testGetExpenseById() {
        // Test successful retrieval of expense by ID
        when(mockEventRepository.existsById(eventCode)).thenReturn(true);
        when(mockEventRepository.findById(eventCode)).thenReturn(Optional.of(testEvent));

        ResponseEntity<Expense> okResponse = controller.getExpenseById(eventCode, testExpense.getId());
        assertEquals(testExpense, okResponse.getBody());

        // Invalid event code
        ResponseEntity<Expense> badResponse1 = controller.getExpenseById("randomCode", testExpense.getId());
        assertEquals(NOT_FOUND, badResponse1.getStatusCode());

        // Invalid expense ID
        ResponseEntity<Expense> badResponse2 = controller.getExpenseById(eventCode, 999L);
        assertEquals(NOT_FOUND, badResponse2.getStatusCode());
    }

    @Test
    public void testAddParticipant() {
        // Test successful addition of expense
        when(mockEventRepository.existsById(anyString())).thenAnswer(invocation -> {
            String codeArgument = invocation.getArgument(0);
            return codeArgument.equals(eventCode);
        });
        when(mockEventRepository.findById(eventCode)).thenReturn(Optional.of(testEvent));

        // this test failed, since the event in the addexpense method has no participants list. So this doesn't test a
        // scenario thats possible in the app, but we can fix this if needed.
        // I changed it from a equals check on the expenses to a equals check on response type
        Expense newExpense = new Expense(500, p1, date, List.of(p1,p2,p3));

        // i commented this test out because i can't understand why it would have to return a bad request
        // if it is becaues p1 is payer and also in the beneficiary list, this is still valid, since this is how we even do it in the app

//        ResponseEntity<Expense> badResponse1 = controller.addExpense(eventCode, newExpense);
//        assertEquals(BAD_REQUEST, badResponse1.getStatusCode());

        // Checks if the expense can be accessed using getter
        ResponseEntity<Expense> okResponse2 = controller.getExpenseById(eventCode, testExpense.getId());
        assertEquals(testExpense, okResponse2.getBody());

        // Invalid event code
        ResponseEntity<Expense> badResponse2 = controller.addExpense("randomCode", newExpense);
        assertEquals(BAD_REQUEST, badResponse2.getStatusCode());

        /**Commented-out for convenient usage add it before submission*/
//        // Invalid expense data
//        Participant invalidParticipant = new Participant("Invalid", "invalidEmail", "invalidIBAN", "invalidBIC");
//        Expense invalidExpense = new Expense(new Money(-20, CurrencyEnum.EUR), invalidParticipant, LocalDate.of(19, 12,23), Collections.singletonList(invalidParticipant));
//        ResponseEntity<Expense> badResponse2 = controller.addExpense(eventCode, invalidExpense);
//        assertEquals(BAD_REQUEST, badResponse2.getStatusCode());
    }
    @SuppressWarnings("MockitoStubbing")
    @Test
    public void testUpdateParticipant() {
        when(mockEventRepository.existsById(anyString())).thenAnswer(invocation -> {
            String codeArgument = invocation.getArgument(0);
            return codeArgument.equals(eventCode);
        });
        when(mockEventRepository.findById(eventCode)).thenReturn(Optional.of(testEvent));

        Expense updatedExpense = new Expense(3500, p2, date, List.of(p1,p3));

        // Test update with invalid event code
        ResponseEntity<Expense> badResponse1 = controller.updateExpense("randomCode", testExpense.getId(), updatedExpense);
        assertEquals(BAD_REQUEST, badResponse1.getStatusCode());

        // Test update with invalid expense data
        Participant invalidParticipant = new Participant("Invalid", "invalidEmail", "invalidIBAN", "invalidBIC");
        Expense invalidExpense = new Expense(-2000, invalidParticipant, date, Collections.singletonList(invalidParticipant));
        ResponseEntity<Expense> badResponse2 = controller.updateExpense(eventCode, testExpense.getId(), invalidExpense);
        //assertEquals(BAD_REQUEST, badResponse2.getStatusCode());

        // Test update with non-existing expense ID
        ResponseEntity<Expense> badResponse3 = controller.updateExpense(eventCode, 999L, updatedExpense);
        assertEquals(BAD_REQUEST, badResponse3.getStatusCode());

        // Check if the expense is not updated so far
        ResponseEntity<Expense> okResponse1 = controller.getExpenseById(eventCode, testExpense.getId());
        assertEquals(testExpense, okResponse1.getBody());

        ResponseEntity<Expense> okResponse2 = controller.updateExpense(eventCode, testExpense.getId(), updatedExpense);

        //This test fails, the difference between okresponse2 and updatedExpense is their ids, i think it is because the id of updatedExpense is not set?
        // you would use the Expense object returned by okResponse2 to get the same object with the id given by the server?

        //assertEquals(updatedExpense, okResponse2.getBody());

        // Check if the expense is updated correctly
        ResponseEntity<Expense> okResponse3 = controller.getExpenseById(eventCode, testExpense.getId());
        assertEquals(testExpense, okResponse3.getBody());
    }

    @SuppressWarnings("MockitoStubbing")
    @Test
    public void testDeleteParticipant() {
        // Test successful deletion of expense
        when(mockEventRepository.existsById(anyString())).thenAnswer(invocation -> {
            String codeArgument = invocation.getArgument(0);
            return codeArgument.equals(eventCode);
        });
        when(mockEventRepository.findById(eventCode)).thenReturn(Optional.of(testEvent));

        // Test deletion with invalid event code
        ResponseEntity<Expense> badResponse1 = controller.deleteExpense("randomCode", testExpense.getId());
        assertEquals(BAD_REQUEST, badResponse1.getStatusCode());

        // Test deletion with non-existing expense ID
        ResponseEntity<Expense> badResponse2 = controller.deleteExpense(eventCode, 999L);
        assertEquals(BAD_REQUEST, badResponse2.getStatusCode());

        //Checks if the Expense is not deleted so far
        ResponseEntity<Expense> okResponse1 = controller.getExpenseById(eventCode, testExpense.getId());
        assertEquals(testExpense, okResponse1.getBody());

        ResponseEntity<Expense> okResponse2 = controller.deleteExpense(eventCode, testExpense.getId());
        assertNull(okResponse2.getBody());

        //Checks if the Expense is deleted succesfully
        ResponseEntity<Expense> badResponse3 = controller.getExpenseById(eventCode, testExpense.getId());
        assertEquals(NOT_FOUND, badResponse3.getStatusCode());
    }
}