package server.api;

import commons.Event;
import commons.Participant;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.database.EventRepository;
import server.database.ParticipantRepository;

import java.rmi.NoSuchObjectException;
import java.util.List;
import java.util.Optional;

import static commons.Participant.*;
import static commons.Participant.isValidBic;

public class ParticipantController extends EventController {
    private ParticipantRepository participantRepo;

    public ParticipantController(EventRepository eventRepo, ParticipantRepository participantRepo) {
        super(eventRepo);
        this.participantRepo = participantRepo;
    }

        /**
         * get a participant by id from the database
         *
         * @param eventId       the id of the Event to search for
         * @param participantId the id of the participant to search for
         * @return Bad request if it doesn't exist or left empty, the participant otherwise
         */
        @GetMapping("/{EventId}/participants/{participantId}")
        public ResponseEntity<Participant> getParticipantById(@PathVariable("eventId") String eventId,
                                                              @PathVariable("participantId") Long participantId) {
            Optional<Event> optionalEvent = eventRepo.findById(eventId);
            Optional<Participant> optionalParticipant = participantRepo.findById(participantId);

            if (optionalEvent.isPresent() && optionalParticipant.isPresent()) {
                Event event = optionalEvent.get();
                Participant participant = optionalParticipant.get();

                if (event.getParticipants().contains(participant)) {
                    return ResponseEntity.ok(participant);
                }
            }
            return ResponseEntity.badRequest().build();
        }


    /**
     * Adds a participant to the repository
     *
     * @param participant the participant to add
     * @param eventId     the id of the event to add the participant to
     * @return if the participant is valid and the event exists it returns the added participant,
     * otherwise bad request
     */
    @PostMapping(path = {"/{eventId}/participants/"})
    public ResponseEntity<Participant> addParticipant(@RequestBody Participant participant,
                                                      @PathVariable("eventId") String eventId) {
        if (participant.getDebts() != null
                && isValidEmail(participant.getEmail())
                && isValidIban(participant.getIban())
                && isValidBic(participant.getBic())
                && eventRepo.existsById(eventId)) {
            Participant saved = participantRepo.save(participant);

            if (eventRepo.findById(eventId).isPresent()) {
                eventRepo.findById(eventId).get().addParticipant(saved);
                return ResponseEntity.ok(saved);
            }
        }
        return ResponseEntity.badRequest().build();
    }

    /**
     * update a participant in the database
     *
     * @param participant   the participant to update
     * @param eventId       the id of the event to update the participant in
     * @param participantId the id of the participant to update
     * @return if the participant is valid and the event exists it returns the updated participant,
     */
    @PutMapping("/{eventId}/participants/{participantId}")
    public ResponseEntity<Participant> updateParticipant(@PathVariable("eventId") String eventId,
                                                         @PathVariable("participantId") Long participantId,
                                                         @RequestBody Participant participant) {
        if (eventRepo.existsById(eventId)
                && participantRepo.existsById(participantId)
                && eventRepo.findById(eventId).get().getParticipants().
                contains(participantRepo.findById(participantId).get())) {

            if (participant.getDebts() != null
                    && isValidEmail(participant.getEmail())
                    && isValidIban(participant.getIban())
                    && isValidBic(participant.getBic())) {
                Participant oldParticipant = participantRepo.findById(participantId).get();

                oldParticipant.setName(participant.getName());
                oldParticipant.setEmail(participant.getEmail());
                oldParticipant.setIban(participant.getIban());
                oldParticipant.setBic(participant.getBic());
                oldParticipant.setDebts(participant.getDebts());

                participantRepo.save(oldParticipant);
                return ResponseEntity.ok(oldParticipant);
            } else {
                return ResponseEntity.badRequest().build();
            }

        }
        return ResponseEntity.badRequest().build();
    }

    /**
     * @param eventId get the event by id
     * @return alll the participants in the event
     */
    @GetMapping("/{eventId}/participants")
    public ResponseEntity<List<Participant>> getAllParticipants(@PathVariable("eventId") String eventId) {
        if (eventRepo.existsById(eventId)) {
            return ResponseEntity.ok(eventRepo.findById(eventId).get().getParticipants());
        }
        return ResponseEntity.badRequest().build();
    }

    /**
     * delete a participant from the database
     *
     * @param eventId       the id of the event to delete the participant from
     * @param participantId the id of the participant to delete
     * @return the deleted participant
     */
    @DeleteMapping("/{eventId}/participants/{participantId}")
    public ResponseEntity<Participant> deleteParticipant(@PathVariable("eventId") String eventId,
                                                         @PathVariable("participantId") Long participantId) throws NoSuchObjectException {
        if (eventRepo.existsById(eventId) && participantRepo.existsById(participantId)) {
            Event event = eventRepo.findById(eventId).get();
            Participant participant = participantRepo.findById(participantId).get();

            if (event.getParticipants().contains(participant)) {
                event.removeParticipant(participant);
                eventRepo.save(event); //May not be needed

                participantRepo.delete(participant);
                return ResponseEntity.ok(participant);
            }
        }
        return ResponseEntity.badRequest().build();
    }
}
