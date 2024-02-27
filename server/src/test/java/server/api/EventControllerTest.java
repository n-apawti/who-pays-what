//package server.api;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.when;
//
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//
//import commons.Event;
//import org.springframework.http.ResponseEntity;
//import server.database.EventRepository;
//
//@ExtendWith(MockitoExtension.class)
//public class EventControllerTest {
//
//    @Mock
//    private EventRepository mockRepository;
//
//    @InjectMocks
//    private EventController controller;
//
//**   This test only checks if the existsByInviteCode is called with the given repository */
//
//    @Test
//    public void testExistsByInviteCodeMock() {
//        Event existingEvent = new Event("event1");
//        String existingCode = existingEvent.getInviteCode();
//        controller = new EventController(mockRepository);
//
//        controller.add(existingEvent);
//        when(mockRepository.existsByInviteCode(existingCode)).thenReturn(true);
//
//        ResponseEntity<Boolean> resultTrue = controller.existsByInviteCode(existingCode);
//        boolean resTrue = resultTrue.getBody()!=null && resultTrue.getBody();
//        assertTrue(resTrue);
//
//        ResponseEntity<Boolean> resultFalse = controller.existsByInviteCode("Nope");
//        boolean resFalse = resultFalse.getBody()!=null && resultFalse.getBody();
//        assertFalse(resFalse);
//    }
//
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
//}
