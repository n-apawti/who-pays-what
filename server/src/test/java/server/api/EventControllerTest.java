package server.api;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import commons.Event;
import org.springframework.http.ResponseEntity;
import server.database.EventRepository;

@ExtendWith(MockitoExtension.class)
public class EventControllerTest {

    @Mock
    private EventRepository mockRepository;

    @InjectMocks
    private EventController mockController;

    @Test
    public void testExistsByInviteCodeMock() {
        String existingCode = "code1";
        Event existingEvent = new Event("event1");
        existingEvent.setInviteCode(existingCode);
        when(mockRepository.existsByInviteCode(existingCode)).thenReturn(true);

        ResponseEntity<Boolean> resultTrue = mockController.existsByInviteCode(existingCode);
        boolean resTrue = resultTrue.getBody()!=null && resultTrue.getBody();
        assertTrue(resTrue);

        ResponseEntity<Boolean> resultFalse = mockController.existsByInviteCode("Nope");
        boolean resFalse = resultFalse.getBody()!=null && resultFalse.getBody();
        assertFalse(resFalse);
    }

    @Test
    public void testExistsByInviteCode() {
        String code = "Any Code42";

        TestEventRepository eventRepository = new TestEventRepository();
        EventController eventController = new EventController(eventRepository);

        Event event = new Event("event1");
        event.setInviteCode(code);
        eventRepository.save(event);

        ResponseEntity<Boolean> result = eventController.existsByInviteCode(code);
        boolean exists = result.getBody() != null && result.getBody();

        ResponseEntity<Boolean> falseResult = eventController.existsByInviteCode("Nope");
        boolean dne = falseResult.getBody() != null && falseResult.getBody();

        assertTrue(exists);
        assertFalse(dne);
    }
}
