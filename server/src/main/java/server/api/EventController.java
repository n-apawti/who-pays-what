package server.api;

import commons.Event;
import commons.Participant;
import commons.finance.Expense;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.database.EventRepository;

import java.util.List;
import java.util.Optional;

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

        do {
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
    public ResponseEntity<Event> getEvent(@PathVariable("inviteCode")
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
    public ResponseEntity<Event> deleteEventByInviteCode(@PathVariable("inviteCode") String inviteCode) {
        if (eventRepo.existsById(inviteCode)) {
            ResponseEntity<Event> response = getEvent(inviteCode);
            eventRepo.deleteById(inviteCode);
            return response;
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * @param inviteCode invite code of the event
     * @param participant participant to add
     * @return participant with the id added by the server,
     * error response otherwise
     */
    @PostMapping("/{inviteCode}/participants")
    public ResponseEntity<Participant> addParticipant(@PathVariable("inviteCode") String inviteCode,
                                                      @RequestBody Participant participant) {
        if (eventRepo.findById(inviteCode).isPresent() && eventRepo.existsById(inviteCode)){
            Event event = eventRepo.findById(inviteCode).get();
            event.addParticipant(participant);
            eventRepo.save(event);
            return ResponseEntity.ok(participant);
        }
        return ResponseEntity.notFound().build();

    }

    /**
     * @param inviteCode invite code of the event
     * @param expense expense to post
     * @return the posted expense with the id added by the server,
     * notFound response otherwise
     */
    @PostMapping("/{inviteCode}/expenses")
    public ResponseEntity<Expense> addExpense(@PathVariable("inviteCode") String inviteCode,
                                                      @RequestBody Expense expense) {
        if (eventRepo.findById(inviteCode).isPresent() && eventRepo.existsById(inviteCode)){
            Event event = eventRepo.findById(inviteCode).get();
            event.addExpense(expense);
            eventRepo.save(event);
            return ResponseEntity.ok(expense);
        }
        return ResponseEntity.notFound().build();

    }

    /**
     * @param inviteCode invite code of the event
     * @param expense expense to delete
     * @return response code 200 or 404
     */
    @DeleteMapping("/{inviteCode}/expenses")
    public ResponseEntity<String> deleteExpense(@PathVariable("inviteCode") String inviteCode,
                                                          @RequestBody Expense expense) {

        if (eventRepo.existsById(inviteCode) && eventRepo.findById(inviteCode).isPresent()) {
            Event event = eventRepo.findById(inviteCode).get();
            event.getExpenses().remove(expense);
            eventRepo.save(event);
            return ResponseEntity.ok("Successfully deleted");
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * @param inviteCode invite code of the event
     * @param participant participant to delete
     * @return response code 200 or 404
     */
    @DeleteMapping("/{inviteCode}/participants")
    public ResponseEntity<String> deleteParticipant(@PathVariable("inviteCode") String inviteCode,
                                                          @RequestBody Participant participant) {

        if (eventRepo.existsById(inviteCode) && eventRepo.findById(inviteCode).isPresent()) {
            Event event = eventRepo.findById(inviteCode).get();
            event.getParticipants().remove(participant);
            eventRepo.save(event);
            return ResponseEntity.ok("Successfully deleted");
        }
        return ResponseEntity.notFound().build();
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
}
