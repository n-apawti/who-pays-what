package server.api;

import commons.Event;
import commons.Participant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import server.database.EventRepository;
import server.database.ParticipantRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.springframework.http.HttpStatus.BAD_REQUEST;

@ExtendWith(MockitoExtension.class)
public class ParticipantControllerTest {

    @Mock
    private EventRepository mockEventRepository;
    @Mock
    private ParticipantRepository mockParticipantRepository;

    @InjectMocks
    private ParticipantController controller;

    private Event testEvent;
    private Participant testParticipant;
    private String eventCode;

    @BeforeEach
    void setup() {
        testEvent = new Event("event1");
        controller = new ParticipantController(mockEventRepository, mockParticipantRepository);

        eventCode = testEvent.getInviteCode();
        controller.addEvent(testEvent);

        testParticipant = new Participant("John", "Johnvdb@gmail.com", "GB82WEST12345698765432", "ABCDXY12AB1");
        controller.addParticipant(testParticipant, eventCode);

        testEvent.addParticipant(testParticipant);

    }

    /**
     * This test checks if the existsByInviteCode is called with the given repository
     *  and returns the correct Event
     */
    @Test
    public void mockTestExistsByParticipantId() {
        when(mockEventRepository.findById(eventCode)).thenReturn(Optional.of(testEvent));

        Optional<Participant> response = Optional.of(testParticipant);

        when(mockParticipantRepository.findById(testParticipant.getId())).thenReturn(response);

        ResponseEntity<Participant> result = controller.getParticipantById(eventCode, testParticipant.getId());

        assertEquals(testParticipant, result.getBody());

        ResponseEntity<Participant> badRequest = controller.getParticipantById(eventCode, (long) -394494);
        assertEquals(BAD_REQUEST, badRequest.getStatusCode());
    }
}




//package server.api;
//
//import commons.Event;
//import commons.Participant;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.springframework.http.HttpStatus.BAD_REQUEST;
//import static org.springframework.http.HttpStatus.OK;
//
//public class ParticipantControllerTest {
//    private ParticipantController pController;
//
//    private TestParticipantRepository participantRepo;
//    private TestEventRepository eventRepo;
//    private Event event;
//
//    @BeforeEach
//    public void setup(){
//        event = new Event("testEvent");
//        participantRepo = new TestParticipantRepository();
//        eventRepo = new TestEventRepository();
//        pController = new ParticipantController(eventRepo, participantRepo);
//    }
//
//    @Test
//    public void cannotAddNullParticipant() {
//        eventRepo.save(event);
//        var actual = pController.addParticipant(getParticipant(null, null, null, null), event.getInviteCode());
//        assertEquals(BAD_REQUEST, actual.getStatusCode());
//    }
//
//
//    @Test
//    public void addValidParticipant(){
//        eventRepo.save(event);
//        var actual = pController.addParticipant(getParticipant("John", "Johnvdb@gmail.com", "GB82WEST12345698765432", "ABCDXY12AB1"), event.getInviteCode());
//        assertEquals(OK, actual.getStatusCode());
//    }
//
//    private static Participant getParticipant(String name, String email, String iban, String bic){
//        return new Participant(name, email, iban, bic);
//    }
//}