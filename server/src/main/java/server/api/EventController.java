package server.api;

import java.util.List;

import commons.Participant;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import commons.Event;
import server.database.EventRepository;
import server.database.ParticipantRepository;

import static commons.Participant.*;

public class EventController {
    private final EventRepository repo;

    private final ParticipantRepository participantRepo;

    /**
     * Constructor for EventController
     *
     * @param repo the repository to work with
     */
    public EventController(EventRepository repo, ParticipantRepository participantRepo) {
        this.repo = repo;
        this.participantRepo = participantRepo;
    }

    /**
     * Gets all the Events in the repository
     *
     * @return List of all the events in the repository
     */
    @GetMapping(path = { "", "/" })
    public List<Event> getAll() {
        return repo.findAll();
    }

    /**
     * Adds an Event to the  repository
     *
     * @param event the Event to add
     * @return if the invitation code doesn't exist it returns the added Event,
     * otherwise bad request
     */
    @PostMapping(path = { "", "/" })
    public ResponseEntity<Event> add(@RequestBody Event event) {

        if(repo.existsById(event.getInviteCode())){
            return ResponseEntity.badRequest().build();
        }
        Event saved = repo.save(event);
        return ResponseEntity.ok(saved);
    }

    /**
     * Searches for an inviteCode in the repository
     *
     * @param inviteCode the code to search for
     * @return Bad request if it doesn't exist or left empty, true otherwise
     */
    @GetMapping("/{id}")
    public ResponseEntity<Event> existsByInviteCode(@PathVariable("inviteCode")
                                                    Long inviteCode) {
        if ( !repo.existsById(inviteCode)) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(repo.findById(inviteCode).get());
    }

    @GetMapping("/{EventId}/participant/{partcipantId}")
    public ResponseEntity<Participant> getById(@PathVariable("eventId") Long eventId, @PathVariable("participantId") Long participantId) {
        if (repo.existsById(eventId) && participantRepo.existsById(participantId)) {
            Participant participant = participantRepo.findById(participantId).get();
            Event event = repo.findById(eventId).get();
            if(event.getParticipants().contains(participant)){
                return ResponseEntity.ok(participantRepo.findById(participantId).get());
            }
        }
        return ResponseEntity.badRequest().build();
    }


//    @GetMapping("/{id}")
//    public ResponseEntity<Participant> getById(@PathVariable("id") long id) {
//        if (id < 0 || !participantRepo.existsById(id)) {
//            return ResponseEntity.badRequest().build();
//        }
//        return ResponseEntity.ok(participantRepo.findById(id).get());
//    }




//
//    @PutMapping("/{id}")
//    public ResponseEntity<Participant> update(@PathVariable("id") long id, @RequestBody Participant participant) {
//        if (participantRepo.existsById(id) && participant.getName()!= null && participant.getEmail()!= null &&
//                participant.getIban()!= null && participant.getBic()!=null
//                && isValidEmail(participant.getEmail()) && isValidIban(participant.getIban())
//                && isValidBic(participant.getBic())){
//            Participant currentParticipant = participantRepo.findById(id).get();
//            currentParticipant.setName(participant.getName());
//            currentParticipant.setEmail(participant.getEmail());
//            currentParticipant.setIban(participant.getIban());
//            currentParticipant.setBic(participant.getBic());
//            participantRepo.save(currentParticipant);
//            return ResponseEntity.ok(currentParticipant);
//        }
//        return ResponseEntity.badRequest().build();
//    }

    @PostMapping(path = { "/{eventId}/participant/" })
    public ResponseEntity<Participant> add(@RequestBody Participant participant, @PathVariable("eventId") Long eventId) {
        if(participant.getName()!= null && participant.getEmail()!= null &&
                participant.getIban()!= null && participant.getBic()!=null
                && isValidEmail(participant.getEmail()) && isValidIban(participant.getIban())
                && isValidBic(participant.getBic())) {
            if(repo.existsById(eventId)) {
                Participant saved = participantRepo.save(participant);
                repo.findById(eventId).get().addParticipant(saved);

                return ResponseEntity.ok(saved);
            }
            else{
                return ResponseEntity.badRequest().build();
            }
        }
        else{
            return ResponseEntity.badRequest().build();
        }

    }

    @PutMapping("/{eventId}/participant/{participantId}")
    public ResponseEntity<Participant> update( @PathVariable("eventId") Long eventId,
                                               @PathVariable("participantId") Long participantId,
                                               @RequestBody Participant participant) {
        if(repo.existsById(eventId) && participantRepo.existsById(participantId) && repo.findById(eventId).get().getParticipants().contains(participantRepo.findById(participantId).get())){
            if (participant.getName()!= null && participant.getEmail()!= null && participant.getIban()!= null && participant.getBic()!=null && isValidEmail(participant.getEmail()) && isValidIban(participant.getIban()) && isValidBic(participant.getBic())){
                Participant oldParticipant = participantRepo.findById(participantId).get();
                oldParticipant.setName(participant.getName());
                oldParticipant.setEmail(participant.getEmail());
                oldParticipant.setIban(participant.getIban());
                oldParticipant.setBic(participant.getBic());
                participantRepo.save(oldParticipant);
                return ResponseEntity.ok(oldParticipant);
            } else{
                return ResponseEntity.badRequest().build();
            }

        }
        return ResponseEntity.badRequest().build();
    }


}
