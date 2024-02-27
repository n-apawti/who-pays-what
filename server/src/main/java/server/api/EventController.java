//package server.api;
//
//import java.util.List;
//
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PathVariable;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//
//import commons.Event;
//import server.database.EventRepository;
//
//public class EventController {
//    private final EventRepository repo;
//
//    /**
//     * Constructor for EventController
//     *
//     * @param repo the repository to work with
//     */
//    public EventController(EventRepository repo) {
//        this.repo = repo;
//    }
//
//    /**
//     * Gets all the Events in the repository
//     *
//     * @return List of all the events in the repository
//     */
//    @GetMapping(path = { "", "/" })
//    public List<Event> getAll() {
//        return repo.findAll();
//    }
//
//    /**
//     * Adds an Event to the  repository
//     *
//     * @param event the Event to add
//     * @return if the invitation code doesn't exist it returns the added Event,
//     * otherwise bad request
//     */
//    @PostMapping(path = { "", "/" })
//    public ResponseEntity<Event> add(@RequestBody Event event) {
//        String code = event.getInviteCode();
//        if(repo.existsByInviteCode(code)){
//            ResponseEntity.badRequest();
//        }
//        Event saved = repo.save(event);
//        return ResponseEntity.ok(saved);
//    }
//
//    /**
//     * Searches for an inviteCode in the repository
//     *
//     * @param inviteCode the code to search for
//     * @return Bad request if it doesn't exist or left empty, true otherwise
//     */
//    @GetMapping("/{id}")
//    public ResponseEntity<Boolean> existsByInviteCode(@PathVariable("inviteCode")
//                                                          String inviteCode) {
//        if (inviteCode.isEmpty() || !repo.existsByInviteCode(inviteCode)) {
//            return ResponseEntity.badRequest().build();
//        }
//        return ResponseEntity.ok(true);
//    }
//}
