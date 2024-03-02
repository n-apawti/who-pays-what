package server.api;

import commons.Event;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.database.EventRepository;

import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventController {
    protected final EventRepository eventRepo;

    /**
     * Constructor for the EventController
     *
     * @param eventRepo the repository for the events
     */
    public EventController(EventRepository eventRepo) {
        this.eventRepo = eventRepo;
    }

    /**
     * Gets all the Events in the repository
     *
     * @return List of all the events in the repository
     */
    @GetMapping(path = {"", "/"})
    public List<Event> getAllEvents() {
        return eventRepo.findAll();
    }

    /**
     * Adds an Event to the  repository
     *
     * @param event the Event to add
     * @return if the invitation code doesn't exist it returns the added Event,
     * otherwise bad request
     */
    @PostMapping(path = {"", "/"})
    public ResponseEntity<Event> addEvent(@RequestBody Event event) {

        do{
            event.setInviteCode(RandomStringUtils.randomAlphanumeric(6));
        } while (eventRepo.existsByInviteCode(event.getInviteCode()));

        Event saved = eventRepo.save(event);
        return ResponseEntity.ok(saved);
    }

    /**
     * Searches for an inviteCode in the repository
     *
     * @param inviteCode the code to search for
     * @return Bad request if it doesn't exist, otherwise returns the Event
     */
    @GetMapping("/{inviteCode}")
    public ResponseEntity<Event> existsByInviteCode(@PathVariable("inviteCode")
                                                    String inviteCode) {

        if (!eventRepo.existsById(inviteCode) || eventRepo.findById(inviteCode).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(eventRepo.findById(inviteCode).get());
    }

    /**
     * @param inviteCode invite code of the event
     * @return Confirmation message and code 200 if successful,
     * code 404 otherwise
     */
    @DeleteMapping("/{inviteCode}")
    public ResponseEntity<String> deleteEventByInviteCode(@PathVariable("inviteCode") String inviteCode) {
        if (eventRepo.existsById(inviteCode)){
            eventRepo.deleteById(inviteCode);
            return ResponseEntity.ok("Successfully deleted");
        }
        return ResponseEntity.notFound().build();
    }



}
