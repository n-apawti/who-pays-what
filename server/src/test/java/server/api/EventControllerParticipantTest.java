package server.api;

import commons.Event;
import commons.Participant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import server.database.EventRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.http.HttpStatus.*;

@ExtendWith(MockitoExtension.class)
public class EventControllerParticipantTest {

    @Mock
    private EventRepository mockEventRepository;
    @InjectMocks
    private EventController controller;

    private Event testEvent;
    private Participant testParticipant;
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

        testParticipant = new Participant("John", "Johnvdb@gmail.com", "GB82WEST12345698765432", "ABCDXY12AB1");
        controller.addParticipant(testParticipant, eventCode);

        testEvent.addParticipant(testParticipant);
    }

    @Test
    public void testGetAllParticipants() {
        List<Participant> participants = new ArrayList<>();
        participants.add(testParticipant);

        when(mockEventRepository.existsById(eventCode)).thenReturn(true);
        when(mockEventRepository.findById(eventCode)).thenReturn(Optional.of(testEvent));

        ResponseEntity<List<Participant>> okResponse = controller.getAllParticipants(eventCode);
        assertEquals(participants, okResponse.getBody());

        ResponseEntity<List<Participant>> badResponse = controller.getAllParticipants("randomCode");
        assertEquals(BAD_REQUEST, badResponse.getStatusCode());
    }

    @Test
    public void testGetParticipantById() {
        // Test successful retrieval of participant by ID
        when(mockEventRepository.existsById(eventCode)).thenReturn(true);
        when(mockEventRepository.findById(eventCode)).thenReturn(Optional.of(testEvent));

        ResponseEntity<Participant> okResponse = controller.getParticipantById(eventCode, testParticipant.getId());
        assertEquals(testParticipant, okResponse.getBody());

        // Invalid event code
        ResponseEntity<Participant> badResponse1 = controller.getParticipantById("randomCode", testParticipant.getId());
        assertEquals(BAD_REQUEST, badResponse1.getStatusCode());

        // Invalid participant ID
        ResponseEntity<Participant> badResponse2 = controller.getParticipantById(eventCode, 999L);
        assertEquals(BAD_REQUEST, badResponse2.getStatusCode());
    }

    @Test
    public void testAddParticipant() {
        // Test successful addition of participant
        when(mockEventRepository.existsById(anyString())).thenAnswer(invocation -> {
            String codeArgument = invocation.getArgument(0);
            return codeArgument.equals(eventCode);
        });
        when(mockEventRepository.findById(eventCode)).thenReturn(Optional.of(testEvent));

        Participant newParticipant = new Participant("Jane", "jane@example.com", "GB82WEST12345698765432", "ABCDXY12AB1");
        ResponseEntity<Participant> okResponse = controller.addParticipant(newParticipant, eventCode);
        assertEquals(newParticipant, okResponse.getBody());

        // Checks if the participant can be accessed using getter
        ResponseEntity<Participant> okResponse2 = controller.getParticipantById(eventCode, testParticipant.getId());
        assertEquals(testParticipant, okResponse2.getBody());

        // Invalid event code
        ResponseEntity<Participant> badResponse1 = controller.addParticipant(newParticipant, "randomCode");
        assertEquals(BAD_REQUEST, badResponse1.getStatusCode());

        /** Convenient testing add it later */
//        // Invalid participant data
//        Participant invalidParticipant = new Participant("Invalid", "invalidEmail", "invalidIBAN", "invalidBIC");
//        ResponseEntity<Participant> badResponse2 = controller.addParticipant(invalidParticipant, eventCode);
//        assertEquals(BAD_REQUEST, badResponse2.getStatusCode());
    }
    @SuppressWarnings("MockitoStubbing")
    @Test
    @MockitoSettings(strictness = Strictness.LENIENT)
    public void testUpdateParticipant() {
        when(mockEventRepository.existsById(anyString())).thenAnswer(invocation -> {
            String codeArgument = invocation.getArgument(0);
            return codeArgument.equals(eventCode);
        });
        when(mockEventRepository.findById(eventCode)).thenReturn(Optional.of(testEvent));

        Participant updatedParticipant = new Participant("Updated", "updated@example.com", "GB82WEST12345698765432", "ABCDXY12AB1");

        // Test update with invalid event code
        ResponseEntity<Participant> badResponse1 = controller.updateParticipant("randomCode", testParticipant.getId(), updatedParticipant);
        assertEquals(BAD_REQUEST, badResponse1.getStatusCode());

        // Test update with invalid participant data
//        Participant invalidParticipant = new Participant("Invalid", "invalidEmail", "invalidIBAN", "invalidBIC");
//        ResponseEntity<Participant> badResponse2 = controller.updateParticipant(eventCode, testParticipant.getId(), invalidParticipant);
//        assertEquals(BAD_REQUEST, badResponse2.getStatusCode());

        // Test update with non-existing participant ID
        ResponseEntity<Participant> badResponse3 = controller.updateParticipant(eventCode, 999L, updatedParticipant);
        assertEquals(BAD_REQUEST, badResponse3.getStatusCode());

        // Check if the participant is not updated so far
        ResponseEntity<Participant> okResponse1 = controller.getParticipantById(eventCode, testParticipant.getId());
        assertEquals(testParticipant, okResponse1.getBody());

        ResponseEntity<Participant> okResponse2 = controller.updateParticipant(eventCode, testParticipant.getId(), updatedParticipant);
        assertEquals(updatedParticipant, okResponse2.getBody());

        // Check if the participant is updated correctly
        ResponseEntity<Participant> okResponse3 = controller.getParticipantById(eventCode, testParticipant.getId());
        assertEquals(testParticipant, okResponse3.getBody());
    }

    @SuppressWarnings("MockitoStubbing")
    @Test
    public void testDeleteParticipant() {
        // Test successful deletion of participant
        when(mockEventRepository.existsById(anyString())).thenAnswer(invocation -> {
            String codeArgument = invocation.getArgument(0);
            return codeArgument.equals(eventCode);
        });
        when(mockEventRepository.findById(eventCode)).thenReturn(Optional.of(testEvent));

        // Test deletion with invalid event code
        ResponseEntity<Participant> badResponse1 = controller.deleteParticipant("randomCode", testParticipant.getId());
        assertEquals(NOT_FOUND, badResponse1.getStatusCode());

        // Test deletion with non-existing participant ID
        ResponseEntity<Participant> badResponse2 = controller.deleteParticipant(eventCode, 999L);
        assertEquals(NOT_FOUND, badResponse2.getStatusCode());

        //Checks if the Participant is not deleted so far
        ResponseEntity<Participant> okResponse1 = controller.getParticipantById(eventCode, testParticipant.getId());
        assertEquals(testParticipant, okResponse1.getBody());

        ResponseEntity<Participant> okResponse2 = controller.deleteParticipant(eventCode, testParticipant.getId());
        assertEquals(testParticipant, okResponse2.getBody());

        //Checks if the Participant is deleted succesfully
        ResponseEntity<Participant> badResponse3 = controller.getParticipantById(eventCode, testParticipant.getId());
        assertEquals(BAD_REQUEST, badResponse3.getStatusCode());
    }
}