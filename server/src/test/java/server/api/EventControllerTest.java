package server.api;

import commons.Event;
import commons.Participant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import server.database.EventRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@ExtendWith(MockitoExtension.class)
public class EventControllerTest {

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
        eventCode = testEvent.getInviteCode();
        controller = new EventController(mockEventRepository, new SimpMessagingTemplate(new MessageChannel() {
            @Override
            public boolean send(Message<?> message, long timeout) {
                return false;
            }
        }));

        eventCode = testEvent.getInviteCode();
        controller.addEvent(testEvent);
    }

    /**   This test checks if the existsByInviteCode is called with the given repository
     *  and returns the correct Event */
    @Test
    void mockTestExistsByInviteCode() {
        when(mockEventRepository.existsById(eventCode)).thenReturn(true);
        when(mockEventRepository.findById(eventCode)).thenReturn(Optional.of(testEvent));

        ResponseEntity<Event> result = controller.getEvent(eventCode);
        assertEquals(testEvent, result.getBody());

        ResponseEntity<Event> badRequest = controller.getEvent("Nope");
        assertEquals(NOT_FOUND, badRequest.getStatusCode());
    }
    
    @Test
    void mockTestUpdateEvent(){
        Mockito.reset(mockEventRepository);
        Event updatedEvent = new Event("updatedEventName");

        when(mockEventRepository.findById(eventCode)).thenReturn(Optional.of(testEvent));
        when(mockEventRepository.save(any(Event.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ResponseEntity<Event> response = controller.updateEvent(eventCode, updatedEvent);

        assertEquals(testEvent, response.getBody());
        assertEquals("updatedEventName", response.getBody().getEventName());
        verify(mockEventRepository).save(testEvent);
    }

    @Test
    void mockTestDeleteEvent() {
        when(mockEventRepository.existsById(eventCode)).thenReturn(true);
        when(mockEventRepository.findById(eventCode)).thenReturn(Optional.of(testEvent));

        ResponseEntity<Event> response = controller.deleteEventByInviteCode(eventCode);

        assertEquals(testEvent, response.getBody());
        verify(mockEventRepository).deleteById(eventCode);

        ResponseEntity<Event> notFound = controller.deleteEventByInviteCode("Random");
        assertEquals(NOT_FOUND, notFound.getStatusCode());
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
