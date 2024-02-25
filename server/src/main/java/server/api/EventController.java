package server.api;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import commons.Event;
import server.database.EventRepository;

public class EventController {
    private final EventRepository repo;

    public EventController(EventRepository repo) {
        this.repo = repo;
    }

    @GetMapping(path = { "", "/" })
    public List<Event> getAll() {
        return repo.findAll();
    }

    @PostMapping(path = { "", "/" })
    public ResponseEntity<Event> add(@RequestBody Event event) {
        String code = event.getInviteCode();
        if(repo.existsByInviteCode(code)){
            ResponseEntity.badRequest();
        }
        Event saved = repo.save(event);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Boolean> existsByInviteCode(@PathVariable("inviteCode") String inviteCode) {
        if (inviteCode.isEmpty() || !repo.existsByInviteCode(inviteCode)) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(repo.existsByInviteCode(inviteCode));
    }
}
