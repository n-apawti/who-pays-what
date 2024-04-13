package utils;

import client.utils.ServerConfig;
import client.utils.ServerUtils;
import commons.Event;
import commons.Participant;
import commons.finance.Expense;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import static org.mockito.Mockito.*;


public class ServerUtilsTest {

    private Client mockClient;
    private WebTarget mockWebTarget;
    private Invocation.Builder mockBuilder;
    private Response mockResponse;
    private ServerUtils serverUtils;
    private ServerConfig config;


    @BeforeEach
    public void setUp() {
        //mockClient = mock(Client.class);
        config = mock(ServerConfig.class);
        mockClient = mock(Client.class);
        mockWebTarget = mock(WebTarget.class);
        mockBuilder = mock(Invocation.Builder.class);
        mockBuilder = mock(Invocation.Builder.class);
        mockResponse = mock(Response.class);
        serverUtils = new ServerUtils(mockClient, config);

        when(config.getServer()).thenReturn("localhost:8080");


        when(mockClient.target(anyString())).thenReturn(mockWebTarget);
        when(mockWebTarget.path(anyString())).thenReturn(mockWebTarget);
        when(mockWebTarget.request(MediaType.APPLICATION_JSON)).thenReturn(mockBuilder);
        when(mockBuilder.accept(MediaType.APPLICATION_JSON)).thenReturn(mockBuilder);
    }

    /**
     * test for getting events
     */

    @Test
    public void testGetEvents() {
        List<Event> expectedEvents = List.of(new Event("Event 1"), new Event("Event 2"), new Event("Event 3"));
        when(mockWebTarget
                .path(anyString())
                .request(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .get(new GenericType<List<Event>>() {
                }))
                .thenReturn(expectedEvents);

        List<Event> actualEvents = serverUtils.getEvents();

        Assertions.assertEquals(expectedEvents, actualEvents);
    }

    /**
     * test for getting a single event
     */
    @Test
    public void testGetEvent() {
        // Mocking the response from the server
        Event expectedEvent = new Event("Event 1");
        expectedEvent.setInviteCode("eventCode");

        // Stubbing the readEntity method to return the expected event
        when(mockResponse.readEntity(new GenericType<Event>() {
        })).thenReturn(expectedEvent);

        // Stubbing the get method to return the mocked response
        when(mockWebTarget
                .path(anyString())
                .request(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .get(Response.class))
                .thenReturn(mockResponse);
        // Calling the method under test
        Event actualEvent = serverUtils.getEvent("eventCode");

        // Asserting the result
        Assertions.assertEquals(expectedEvent, actualEvent);
    }

    /**
     * test for adding an event
     */
    @Test
    public void testAddEvent() {
        Event event = new Event("Event 1");
        Event expectedEvent = new Event("Event 1");
        expectedEvent.setInviteCode("eventCode");

        when(mockWebTarget
                .path(anyString())
                .request(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .post(any(), eq(Event.class)))
                .thenReturn(expectedEvent);

        Event actualEvent = serverUtils.addEvent(event);

        Assertions.assertEquals(expectedEvent, actualEvent);
    }

    /**
     * test for removing an event
     */
    @Test
    public void testRemoveEvent() {
        when(mockWebTarget
                .path(anyString())
                .request(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .delete())
                .thenReturn(mockResponse);

        Response actualResponse = serverUtils.removeEvent("eventCode");

        Assertions.assertEquals(mockResponse, actualResponse);
    }

    /**
     * test for updating an event
     */
    @Test
    public void testUpdateEvent() {
        Event event = new Event("Event 1");
        Event expectedEvent = new Event("Event 1");
        expectedEvent.setInviteCode("eventCode");

        // Stubbing for the PUT request
        when(mockWebTarget
                .path(anyString())
                .request(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .put(any(), eq(Response.class))) // Stubbing the PUT request
                .thenReturn(mockResponse);

        // Stubbing for the response
        when(mockResponse.getStatus()).thenReturn(200); // Stubbing the HTTP status code
        when(mockResponse.readEntity(Event.class)).thenReturn(expectedEvent); // Stubbing the response entity

        Event actualEvent = serverUtils.updateEvent("eventCode", event);

        Assertions.assertEquals(expectedEvent, actualEvent);
    }

    /**
     * test for getting participants
     */

    @Test
    public void testAddParticipant() {
        Participant testParticipant = new Participant("Luca", "tompealuca20@gmail.com", "RO123456789", "INGB123456789");
        Event event = new Event("Event 1");
        event.setInviteCode("test");
        when(mockWebTarget
                .path(anyString())
                .request(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .post(any(), eq(Participant.class)))
                .thenReturn(testParticipant);

        Participant actualParticipant = serverUtils.addParticipant(event.getInviteCode(), testParticipant);
        Assertions.assertEquals(actualParticipant, testParticipant);
    }

    /**
     * test for getting participants
     */
    @Test
    public void testAddExpense() {
        Participant testParticipant = new Participant("Luca", "tompealuca20@gmail.com", "RO123456789", "INGB123456789");
        List<Participant> testList = List.of(testParticipant, new Participant("Nathaniel", "tompealuca20@gmail.com", "RO123456789", "INGB123456789"));
        Event event = new Event("Event 1");
        event.setInviteCode("eventCode");
        Expense testExpense = new Expense(10, testParticipant, new Date(), testList);
        when(mockWebTarget
                .path(anyString())
                .request(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .post(any(), eq(Expense.class)))
                .thenReturn(testExpense);

        Expense actualExpense = serverUtils.addExpense(event.getInviteCode(), testExpense);
        Assertions.assertEquals(testExpense, actualExpense);
    }

/**
     * test for getting participants
     */
    @Test
    public void testRemoveParticipant() {
        Participant testParticipant = new Participant("Luca", "tompealuca20@gmail.com", "RO123456789", "INGB123456789");
        testParticipant.setId(1);
        Event event = new Event("Event 1");
        event.setInviteCode("test");
        when(mockWebTarget
                .path(anyString())
                .request(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .delete(Participant.class))
                .thenReturn(testParticipant);
        Participant actualParticipant = serverUtils.removeParticipant(event.getInviteCode(), testParticipant.getId());
        Assertions.assertEquals(actualParticipant, testParticipant);


    }
    /**
     * test for getting participants
     */
    @Test
    public void testUpdateParticipant() {
        Participant testParticipant = new Participant("Luca", "tompealuca20@gmail.com", "RO123456789", "INGB123456789");
        testParticipant.setId(1);
        testParticipant.setName("Nathaniel");
        when(mockWebTarget
                .path(anyString())
                .request(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .put(any(), eq(Participant.class)))
                .thenReturn(testParticipant);

        Participant actualParticipant = serverUtils.updateParticipant("eventCode", testParticipant.getId(), testParticipant);
        Assertions.assertEquals(actualParticipant, testParticipant);
    }

    /**
     * test for transforming USD to EUR
     */
    @Test
    public void testUSDToEUR() {
        double expected = 8.5;
        when(mockWebTarget
                .path(anyString())
                .request(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .get(Double.class))
                .thenReturn(expected);
        double actual = serverUtils.USDToEUR();
        Assertions.assertEquals(expected, actual);
    }

    /**
     * test for transforming CHF to EUR
     */
    @Test
    public void testCHFToEUR() {
        double expected = 7.5;
        when(mockWebTarget
                .path(anyString())
                .request(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .get(Double.class))
                .thenReturn(expected);
        double actual = serverUtils.CHFToEUR();
        Assertions.assertEquals(expected, actual);
    }

    /**
     * test for transforming USD to EUR by date
     */
    @Test
    public void testUSDtoEURbyDate() {
        double expected = 8.5;
        when(mockWebTarget
                .path(anyString())
                .request(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .get(Double.class))
                .thenReturn(expected);
        double actual = serverUtils.USDtoEURbyDate("2021-12-12");
        Assertions.assertEquals(expected, actual);
    }

    /**
     * test for transforming CHF to EUR by date
     */
    @Test
    public void testCHFtoEURbyDate() {
        double expected = 7.5;
        when(mockWebTarget
                .path(anyString())
                .request(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .get(Double.class))
                .thenReturn(expected);
        double actual = serverUtils.CHFtoEURbyDate("2021-12-12");
        Assertions.assertEquals(expected, actual);
    }

    /**
     * test for getting the password
     */
    @Test
    public void testGetPassword() {
        String expected = "password";
        when(mockWebTarget
                .path(anyString())
                .request(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .get(String.class))
                .thenReturn(expected);
        String actual = serverUtils.getPassword();
        Assertions.assertEquals(expected, actual);
    }

}
