package server.api;

import commons.Event;
import commons.Participant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.database.EventRepository;
import server.database.ParticipantRepository;

import java.rmi.NoSuchObjectException;
import java.util.List;

import static commons.Participant.*;
import static commons.Participant.isValidBic;

@RestController
@RequestMapping("/api/participants")
public class ParticipantController {
    private final ParticipantRepository participantRepo;
    private final EventRepository eventRepo;

    @Autowired
    public ParticipantController(EventRepository eventRepository, ParticipantRepository participantRepo) {
        this.eventRepo = eventRepository;
        this.participantRepo = participantRepo;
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
        if (eventRepo.existsById(inviteCode) && participantRepo.existsById(participantId)
                && participantRepo.findById(participantId).isPresent()) {
            Participant participant = participantRepo.findById(participantId).get();
            if (eventRepo.findById(inviteCode).isPresent()) {
                Event event = eventRepo.findById(inviteCode).get();

                if (event.getParticipants().contains(participant)) {
                    return ResponseEntity.ok(participantRepo.findById(participantId).get());
                }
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
        if (participant.getDebts() != null
                && isValidEmail(participant.getEmail())
                && isValidIban(participant.getIban())
                && isValidBic(participant.getBic())
                && eventRepo.existsById(inviteCode)) {
            Participant saved = participantRepo.save(participant);

            if (eventRepo.findById(inviteCode).isPresent()) {
                eventRepo.findById(inviteCode).get().addParticipant(saved);
                return ResponseEntity.ok(saved);
            }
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
        if (eventRepo.existsById(inviteCode)
                && participantRepo.existsById(participantId)
                && eventRepo.findById(inviteCode).get().getParticipants().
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
     * @param inviteCode get the event by id
     * @return alll the participants in the event
     */
    @GetMapping(path = {"/{inviteCode}/participants", "/{inviteCode}/participants/"})
    public ResponseEntity<List<Participant>> getAllParticipants(@PathVariable("inviteCode") String inviteCode) {
        if (eventRepo.existsById(inviteCode)) {
            return ResponseEntity.ok(eventRepo.findById(inviteCode).get().getParticipants());
        }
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
                                                         @PathVariable("participantId") Long participantId)
            throws NoSuchObjectException {
        if (eventRepo.existsById(inviteCode) && participantRepo.existsById(participantId)) {
            Event event = eventRepo.findById(inviteCode).get();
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
