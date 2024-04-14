package server.api;

import commons.Event;
import commons.Participant;
import commons.finance.Expense;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.async.DeferredResult;
import server.Main;
import server.database.EventRepository;


import java.rmi.NoSuchObjectException;
import java.util.*;
import java.util.function.Consumer;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static org.springframework.http.HttpStatus.OK;

@RestController
@RequestMapping("/api/events")
public class EventController {
    protected final EventRepository eventRepo;

    private Map<Object, Consumer<String>> listeners = new HashMap<>();
    private SimpMessagingTemplate messages;

    /**
     * Constructor for the EventController
     *
     * @param eventRepo the repository for the events
     */
    public EventController(EventRepository eventRepo, SimpMessagingTemplate messages) {
        this.eventRepo = eventRepo;
        this.messages = messages;
    }

    /**
     * Gets all the Events in the repository
     *
     * @return List of all the events in the repository
     */
    @GetMapping(path = {"", "/"})
    @ResponseBody
    public List<Event> getAllEvents() {
        return eventRepo.findAll();
    }

    /**
     * Searches for an inviteCode in the repository
     *
     * @param inviteCode the code to search for
     * @return Bad request if it doesn't exist, otherwise returns the Event
     */
    @GetMapping("/{inviteCode}")
    @ResponseBody
    public ResponseEntity<Event> getEvent(@PathVariable("inviteCode")
                                          String inviteCode) {

        if (eventRepo.existsById(inviteCode) && eventRepo.findById(inviteCode).isPresent()) {
            return ResponseEntity.ok(eventRepo.findById(inviteCode).get());
        }
        return ResponseEntity.notFound().build();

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

        try{
            messages.convertAndSend("/topic/events", "");
        } catch(Exception ignored){
            System.out.println("If you are not testing check your websocket connection");
        }
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{inviteCode}")
    public ResponseEntity<Event> updateEvent(@PathVariable("inviteCode") String inviteCode,
                                             @RequestBody Event updatedEvent) {
        Optional<Event> eventOptional = eventRepo.findById(inviteCode);
        if (eventOptional.isPresent()) {
            Event event = eventOptional.get();

            //event.setInviteCode(inviteCode);
            event.setEventName(updatedEvent.getEventName());
            event.setParticipants(updatedEvent.getParticipants());
            event.setExpenses(updatedEvent.getExpenses());

            eventRepo.save(event);

            try{
                messages.convertAndSend("/topic/events", "");
            } catch(Exception ignored){
                System.out.println("If you are not testing check your websocket connection");
            }
            return ResponseEntity.ok(event);
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * @param inviteCode invite code of the event
     * @return Confirmation message and code 200 if successful,
     * code 404 otherwise
     */
    @DeleteMapping("/{inviteCode}")
    public ResponseEntity<Event> deleteEventByInviteCode(@PathVariable("inviteCode") String inviteCode) {
        Optional<Event> eventOptional = eventRepo.findById(inviteCode);
        if (eventOptional.isPresent()) {
            Event event = eventOptional.get();
            eventRepo.deleteById(inviteCode);

            try{
                messages.convertAndSend("/topic/events", "");
            } catch(Exception ignored){
                System.out.println("If you are not testing check your websocket connection");
            }
            return ResponseEntity.ok(event);
        }
        return ResponseEntity.notFound().build();
    }
    /*-----------------------------------------------
      PARTICIPANT
     -----------------------------------------------*/

    /**
     * @param inviteCode get the event by id
     * @return alll the participants in the event
     */
    @GetMapping(path = {"/{inviteCode}/participants", "/{inviteCode}/participants/"})
    public ResponseEntity<List<Participant>> getAllParticipants(@PathVariable("inviteCode") String inviteCode) {
        if (eventRepo.existsById(inviteCode) && eventRepo.findById(inviteCode).isPresent()) {
            return ResponseEntity.ok(eventRepo.findById(inviteCode).get().getParticipants());
        }
        return ResponseEntity.badRequest().build();
    }

    /**
     * get a participant by id from the database
     *
     * @param inviteCode    the id of the Event to search for
     * @param participantId the id of the participant to search for
     * @return Bad request if it doesn't exist or left empty, the participant otherwise
     */
    @GetMapping("/{inviteCode}/participants/{participantId}")
    public ResponseEntity<Participant> getParticipantById(@PathVariable("inviteCode") String inviteCode,
                                                          @PathVariable("participantId") Long participantId) {
        ResponseEntity<List<Participant>> allParticipantsResponse = getAllParticipants(inviteCode);

        if (allParticipantsResponse.getStatusCode() == OK) {
            List<Participant> participants = allParticipantsResponse.getBody();

            Optional<Participant> optionalParticipant = Optional.empty();
            if (participants != null) {
                optionalParticipant = participants.stream()
                        .filter(x -> x.getId() == participantId)
                        .findAny();
            }

            if (optionalParticipant.isPresent()) {
                return ResponseEntity.ok(optionalParticipant.get());
            }
        }

        return ResponseEntity.badRequest().build();
    }

    /**
     * Adds a participant to the repository
     *
     * @param participant the participant to add
     * @param inviteCode  the id of the event to add the participant to
     * @return if the participant is valid and the event exists it returns the added participant,
     * otherwise bad request
     */
    @PostMapping(path = {"/{inviteCode}/participants", "/{inviteCode}/participants/"})
    public ResponseEntity<Participant> addParticipant(@RequestBody Participant participant,
                                                      @PathVariable("inviteCode") String inviteCode) {
        Event event = getEvent(inviteCode).getBody();
        if(event != null) {
            /**Add it back commented only for convenient testing*/
//            if (participant.getDebts() != null
//                    isValidName(participant.getName())
//                            && isValidEmail(participant.getEmail())
//                            && isValidIban(participant.getIban())
//                            && isValidBic(participant.getBic())){

                event.addParticipant(participant);
                eventRepo.save(event);
                return ResponseEntity.ok(participant);
//            }
        }
        return ResponseEntity.badRequest().build();
    }

    /**
     * update a participant in the database
     *
     * @param participant   the participant to update
     * @param inviteCode    the id of the event to update the participant in
     * @param participantId the id of the participant to update
     * @return if the participant is valid and the event exists it returns the updated participant,
     */
    @PutMapping("/{inviteCode}/participants/{participantId}")
    public ResponseEntity<Participant> updateParticipant(@PathVariable("inviteCode") String inviteCode,
                                                         @PathVariable("participantId") Long participantId,
                                                         @RequestBody Participant participant) {
        Optional<Event> eventOptional = eventRepo.findById(inviteCode);
        if (eventOptional.isPresent()) {
            Event event = eventOptional.get();
//            if (participant.getDebts() != null
//                    && isValidEmail(participant.getEmail())
//                    && isValidIban(participant.getIban())
//                    && isValidBic(participant.getBic())) {
                ResponseEntity<Participant> participantResponse = getParticipantById(inviteCode, participantId);

                if (participantResponse.getStatusCode() == OK) {
                    Participant existingParticipant = participantResponse.getBody();
                    if(existingParticipant == null) {
                        return ResponseEntity.badRequest().build();
                    }
                    existingParticipant.setName(participant.getName());
                    existingParticipant.setEmail(participant.getEmail());
                    existingParticipant.setIban(participant.getIban());
                    existingParticipant.setBic(participant.getBic());
                    existingParticipant.setDebts(participant.getDebts());

                    eventRepo.save(event);
                    return ResponseEntity.ok(existingParticipant);
                }
            //}
            // The new Participant is not valid
            return ResponseEntity.badRequest().body(participant);

        }
        // Event is not found
        return ResponseEntity.badRequest().build();
    }


    /**
     * delete a participant from the database
     *
     * @param inviteCode    the id of the event to delete the participant from
     * @param participantId the id of the participant to delete
     * @return the deleted participant
     */
    @DeleteMapping("/{inviteCode}/participants/{participantId}")
    public ResponseEntity<Participant> deleteParticipant(@PathVariable("inviteCode") String inviteCode,
                                                         @PathVariable("participantId") Long participantId) {
        ResponseEntity<Event> eventResponse = getEvent(inviteCode);
        if (eventResponse.getStatusCode() == OK) {
            ResponseEntity<Participant> participantResponse = getParticipantById(inviteCode, participantId);
            if (participantResponse.getStatusCode() == OK) {
                Event event = eventResponse.getBody();
                List<Participant> participants = event != null ? event.getParticipants() : null;
                Participant participantToRemove = participantResponse.getBody();
                if(participants == null || participantToRemove == null) {
                    return ResponseEntity.notFound().build();
                }
                participants.remove(participantToRemove);
                eventRepo.save(event);
                return ResponseEntity.ok().body(participantToRemove);
            }
            return ResponseEntity.notFound().build(); // Participant does not exist

        }
        return ResponseEntity.notFound().build(); // Event does not exist
    }
    /*---------------------------------------
    EXPENSE
     --------------------------------------*/

    /**
     * Gets all the Events in the repository
     * @param inviteCode invite code of the event
     * @return List of all the expenses in the repository
     */
    @GetMapping("/{inviteCode}/expenses")
    public ResponseEntity<List<Expense>> getAllExpenses(@PathVariable("inviteCode") String inviteCode) {
        if (eventRepo.existsById(inviteCode) && eventRepo.findById(inviteCode).isPresent()) {
            return ResponseEntity.ok(eventRepo.findById(inviteCode).get().getExpenses());
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * @param inviteCode invite code of the event
     * @param id id of the expense to get
     * @return the requested expense, or notFound response otherwise
     */
    @GetMapping("/{inviteCode}/expenses/{expenseId}")
    public ResponseEntity<Expense> getExpenseById(@PathVariable("inviteCode") String inviteCode
            , @PathVariable("expenseId") long id) {
        if (eventRepo.existsById(inviteCode) && eventRepo.findById(inviteCode).isPresent()) {
            Event event = eventRepo.findById(inviteCode).get();
            Optional<Expense> expenseOptional = event.getExpenses().stream()
                    .filter(expense -> expense.getId() == id)
                    .findAny();
            if(expenseOptional.isPresent()) {
                return ResponseEntity.ok(expenseOptional.get());
            }
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/{inviteCode}/expenses")
    public ResponseEntity<Expense> addExpense(@PathVariable("inviteCode") String inviteCode,
                                              @RequestBody Expense expense) {
        Event event = getEvent(inviteCode).getBody();
        if(event != null /*&& expense.isValidExpense()*/) {

            event.getExpenses().add(expense);
            event = addExpenseDebts(event, expense);

            eventRepo.save(event);

            messages.convertAndSend("/topic/expenses", expense);
            listeners.values().forEach(listener -> listener.accept(inviteCode)); // this makes sure that the frontend gets updated th

            return ResponseEntity.ok(expense);
        }
        return ResponseEntity.badRequest().build();
    }

    /**
     * @param inviteCode invite code of the event
     * @param expenseId expense identifier
     * @param expense expense to put
     * @return the added expense
     */
    @PutMapping("/{inviteCode}/expenses/{expenseId}")
    public ResponseEntity<Expense> updateExpense(@PathVariable("inviteCode") String inviteCode,
                                                 @PathVariable("expenseId") Long expenseId,
                                                 @RequestBody Expense expense) {
        if (eventRepo.existsById(inviteCode) && eventRepo.findById(inviteCode).isPresent()
               // && expense.isValidExpense()
        ) {
            Event event = eventRepo.findById(inviteCode).get();

            Optional<Expense> expenseOptional = event.getExpenses()
                    .stream()
                    .filter(x -> Objects.equals(x.getId(), expenseId))
                    .findAny();
            if (expenseOptional.isPresent()) {
                Expense oldExpense = expenseOptional.get();

                event = removeExpenseDebts(event, oldExpense);

                oldExpense.setBeneficiaries(expense.getBeneficiaries());
                oldExpense.setDate(expense.getDate());
                oldExpense.setEuroCents(expense.getEuroCents());
                oldExpense.setDescription(expense.getDescription());
                oldExpense.setPayer(expense.getPayer());
                oldExpense.setCategory(expense.getCategory());

                event = addExpenseDebts(event, oldExpense);

                eventRepo.save(event);

                try{
                    messages.convertAndSend("/topic/expenses", expense);
                } catch(Exception ignored){
                    System.out.println("If you are not testing check your websocket connection");
                }
                listeners.values().forEach(listener -> listener.accept(inviteCode));
                return ResponseEntity.ok(oldExpense);
            }
        }
        return ResponseEntity.badRequest().build();
    }

    @DeleteMapping("/{inviteCode}/expenses/{expenseId}")
    public ResponseEntity<Expense> deleteExpense(@PathVariable("inviteCode") String inviteCode,
                                                 @PathVariable("expenseId") Long expenseId) {

        if (eventRepo.existsById(inviteCode)) {
            Optional<Event> eventOptional = eventRepo.findById(inviteCode);
            if (eventOptional.isPresent()) {
                Event event = eventOptional.get();

                Optional<Expense> expenseOptional = event.getExpenses().stream()
                        .filter(expense -> expense.getId().equals(expenseId))
                        .findAny();

                if (expenseOptional.isPresent()) {
                    Expense expense = expenseOptional.get();
                    
                    event = removeExpenseDebts(event, expense);

                    event.getExpenses().remove(expenseOptional.get());
                    eventRepo.save(event); //May not be needed

                    try{
                        messages.convertAndSend("/topic/expenses", expense);
                    } catch(Exception ignored){
                        System.out.println("If you are not testing check your websocket connection");
                    }
                    listeners.values().forEach(listener -> listener.accept(inviteCode));
                    return ResponseEntity.noContent().build();
                }
            }
        }
        return ResponseEntity.badRequest().build();
    }


    @GetMapping("/{inviteCode}/updates")
    public DeferredResult<ResponseEntity<String>> getUpdates(@PathVariable("inviteCode") String inviteCode) {
        var no_content = ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        DeferredResult<ResponseEntity<String>> res = new DeferredResult<>(5000L,no_content);
        Object key = new Object();

        listeners.put(key, str -> {
            res.setResult(ResponseEntity.ok(str));
        });

        res.onCompletion(() -> listeners.remove(key));
        return res;
    }

    /**
     * @param event Event to add debts of the expense to
     * @param expense Expense from which to calculate new debts
     * @return Event with participants' debts changed
     *         This updates the debts of the participants
     *         For now this is only splitting it equally between everyone
     *         Negative means this participant should give
     *         Positive means this participant should receive
     */
    public Event addExpenseDebts(Event event, Expense expense) {

        List<Participant> beneficiaries = event.getParticipants().stream().filter(participant -> expense.getBeneficiaries().contains(participant)).toList();
        int bCount = beneficiaries.size();
        List<Participant> payers = event.getParticipants().stream().filter(participant -> participant.equals(expense.getPayer())).toList();
        if (payers.size() != 1) {
            return event;
        }
        Participant payer = event.getParticipants().stream().filter(participant -> participant.equals(expense.getPayer())).toList().get(0);
        double amount = expense.getEuroCents();
        for (Participant b : beneficiaries) {

            if (!(payer.getId() == b.getId())) {
                if (!payer.getDebts().containsKey(b.getId())) {
                    payer.getDebts().put(b.getId(), 0D);
                }

                payer.getDebts().put(b.getId(), payer.getDebts().get(b.getId()) - (amount / bCount));

                if (!b.getDebts().containsKey(payer.getId())) {
                    b.getDebts().put(payer.getId(), 0D);
                }

                b.getDebts().put(payer.getId(), b.getDebts().get(payer.getId()) + (amount / bCount));
            }
        }
        return event;
    }

    /**
     * @param event Event to change debts of
     * @param expense Expense to remove debts of
     * @return Event with debts removed
     */
    public Event removeExpenseDebts(Event event, Expense expense) {

        List<Participant> beneficiaries = event.getParticipants().stream().filter(participant -> expense.getBeneficiaries().contains(participant)).toList();
        int bCount = beneficiaries.size();
        List<Participant> payers = event.getParticipants().stream().filter(participant -> participant.equals(expense.getPayer())).toList();
        if (payers.size() != 1) {
            return event;
        }
        Participant payer = event.getParticipants().stream().filter(participant -> participant.equals(expense.getPayer())).toList().get(0);
        double amount = expense.getEuroCents();
        for (Participant b : beneficiaries) {

            if (!(payer.getId() == b.getId())) {
                if (!payer.getDebts().containsKey(b.getId())) {
                    payer.getDebts().put(b.getId(), 0D);
                }

                payer.getDebts().put(b.getId(), payer.getDebts().get(b.getId()) + (amount / bCount));

                if (!b.getDebts().containsKey(payer.getId())) {
                    b.getDebts().put(payer.getId(), 0D);
                }

                b.getDebts().put(payer.getId(), b.getDebts().get(payer.getId()) - (amount / bCount));
            }
        }
        return event;
    }
}
