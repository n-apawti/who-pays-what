package server.database;

import org.springframework.data.jpa.repository.JpaRepository;
import commons.Event;

public interface EventRepository extends JpaRepository<Event, String>{
    /**
     * A method to indicate whether a code is present in the repository
     * @param inviteCode String the code to search for
     * @return true iff the code already exist in one the Events
     */
    boolean existsByInviteCode(String inviteCode);

    /**
     * @param inviteCode
     * @return The event with the inviteCode provided
     */
    Event findByInviteCode(String inviteCode);
}
