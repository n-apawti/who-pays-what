package server.api;

import commons.Event;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.database.EventRepository;

import java.util.List;
import java.util.Optional;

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

        while (eventRepo.existsById(event.getInviteCode())) {
            event.setInviteCode(RandomStringUtils.randomAlphanumeric(6));
        }
        Event saved = eventRepo.save(event);
        return ResponseEntity.ok(saved);
    }

    /**
     * Searches for an inviteCode in the repository
     *
     * @param inviteCode the code to search for
     * @return Bad request if it doesn't exist, otherwise returns the Event
     */
    @GetMapping("/{id}")
    public ResponseEntity<Event> getEvent(@PathVariable("id")
                                                    String inviteCode) {
        if (!eventRepo.existsById(inviteCode)) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(eventRepo.findById(inviteCode).get());
    }

    @PutMapping("/{inviteCode}")
    public ResponseEntity<Event> updateEvent(@PathVariable("inviteCode") String inviteCode,
                                             @RequestBody Event updatedEvent) {
        Optional<Event> eventOptional = eventRepo.findById(inviteCode);
        if (eventOptional.isPresent()) {
            Event event = eventOptional.get();

            event.setInviteCode(inviteCode);
            event.setEventName(updatedEvent.getEventName());
            event.setParticipants(updatedEvent.getParticipants());
            event.setExpenses(updatedEvent.getExpenses());

            eventRepo.save(event);

            return ResponseEntity.ok(event);
        }
        return ResponseEntity.notFound().build();
    }
    @DeleteMapping("/{inviteCode}")
    public ResponseEntity<Event> deleteEvent(@PathVariable("inviteCode") String inviteCode) {
        if (eventRepo.existsById(inviteCode)) {
            ResponseEntity<Event> response = getEvent(inviteCode);
            eventRepo.deleteById(inviteCode);
            return response;
        }
        return ResponseEntity.notFound().build();
    }
}
