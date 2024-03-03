package server.api;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import commons.Event;
import org.springframework.http.ResponseEntity;
import server.database.EventRepository;
import server.database.ParticipantRepository;

@ExtendWith(MockitoExtension.class)
public class EventControllerTest {

    @Mock
    private EventRepository mockEventRepository;
    @Mock
    private ParticipantRepository mockParticipantRepository;

    @InjectMocks
    private EventController controller;

    /**   This test checks if the existsByInviteCode is called with the given repository
     *  and returns the correct Event */
    @Test
    public void mockTestExistsByInviteCode() {
        Event existingEvent = new Event("event1");
        String existingCode = existingEvent.getInviteCode();
        controller = new EventController(mockEventRepository);

        Optional<Event> response = Optional.of(existingEvent);
        controller.addEvent(existingEvent);
        when(mockEventRepository.existsById(existingCode)).thenReturn(true);
        when(mockEventRepository.findById(existingCode)).thenReturn(response);

        ResponseEntity<Event> result = controller.existsByInviteCode(existingCode);
        assertEquals(existingEvent, result.getBody());

        ResponseEntity<Event> badRequest = controller.existsByInviteCode("Nope");
        assertEquals(NOT_FOUND, badRequest.getStatusCode());
    }

//    @Test
//    public void testExistsByInviteCode() {
//
//        TestEventRepository eventRepository = new TestEventRepository();
//        EventController eventController = new EventController(eventRepository);
//
//        Event event = new Event("event1");
//        String code = event.getInviteCode();
//        eventController.add(event);
//
//        ResponseEntity<Boolean> result = eventController.existsByInviteCode(code);
//        boolean exists = result.getBody() != null && result.getBody();
//
//        ResponseEntity<Boolean> falseResult = eventController.existsByInviteCode("Nope");
//        boolean dne = falseResult.getBody() != null && falseResult.getBody();
//
//        assertTrue(exists);
//        assertFalse(dne);
//    }
}
