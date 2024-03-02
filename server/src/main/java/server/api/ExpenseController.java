package server.api;

import commons.Event;
import commons.finance.Expense;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.database.EventRepository;
import server.database.ExpenseRepository;

import java.util.List;
import java.util.Optional;
@RestController
@RequestMapping("/api/expenses")
public class ExpenseController extends EventController{
    public ExpenseController(EventRepository eventRepo) {
        super(eventRepo);
    }

    /**
     * Gets all the Events in the repository
     *
     * @return List of all the events in the repository
     */
    @GetMapping("/{eventId}/expenses")
    public ResponseEntity<List<Expense>> getAllExpenses(@PathVariable("eventId") String eventId) {
        if (eventRepo.existsById(eventId)) {
            return ResponseEntity.ok(eventRepo.findById(eventId).get().getExpenses());
        }
        return ResponseEntity.badRequest().build();
    }

    @GetMapping("/{eventId}/expenses/{expenseId}")
    public ResponseEntity<Expense> getExpenseById(@PathVariable("eventId") String eventId
            , @PathVariable("expenseId") long id) {
        if (eventRepo.existsById(eventId)) {
            Event event = eventRepo.findById(eventId).get();
            Optional<Expense> expenseOptional = event.getExpenses().stream()
                    .filter(expense -> expense.getId() == id)
                    .findAny();
            return ResponseEntity.ok(expenseOptional.get());
        }
        return ResponseEntity.badRequest().build();
    }

    @PutMapping("/{eventId}/expenses/{expenseId}")
    public ResponseEntity<Expense> updateExpense(@PathVariable("eventId") String eventId,
                                                 @PathVariable("expenseId") Long expenseId,
                                                 @RequestBody Expense expense) {
        if (eventRepo.existsById(eventId)) {
            List<Expense> expenses = eventRepo.findById(eventId).get().getExpenses();

            Optional<Expense> expenseOptional = expenses.stream()
                    .filter(x -> x.getId() == expenseId)
                    .findAny();
            if (expenseOptional.isPresent()) {
                Expense oldExpense = expenseOptional.get();

                oldExpense.setBeneficiaries(expense.getBeneficiaries());
                oldExpense.setDate(expense.getDate());
                oldExpense.setMoney(expense.getMoney());
                oldExpense.setPayer(expense.getPayer());

                return ResponseEntity.ok(oldExpense);
            }
        }
        return ResponseEntity.badRequest().build();
    }

    @PostMapping("/{eventId}/expenses")
    public ResponseEntity<Expense> addExpense(@PathVariable("eventId") String eventId,
                                              @RequestBody Expense expense) {
        Optional<Event> eventOptional = eventRepo.findById(eventId);
        if (eventOptional.isPresent()) {
            Event event = eventOptional.get();
            event.getExpenses().add(expense);

            eventRepo.save(event); //May not be needed
            return ResponseEntity.ok(expense);
        }
        return ResponseEntity.badRequest().build();
    }

    @DeleteMapping("/{eventId}/expenses/{expenseId}")
    public ResponseEntity<Expense> deleteExpense(@PathVariable("eventId") String eventId,
                                                 @PathVariable("expenseId") Long expenseId) {
        Optional<Event> eventOptional = eventRepo.findById(eventId);
        if (eventOptional.isPresent()) {
            Event event = eventOptional.get();

            Optional<Expense> expenseOptional = event.getExpenses().stream()
                    .filter(expense -> expense.getId().equals(expenseId))
                    .findAny();

            if (expenseOptional.isPresent()) {
                event.getExpenses().remove(expenseOptional.get());
                eventRepo.save(event); //May not be needed
                return ResponseEntity.noContent().build();
            }
        }
        return ResponseEntity.badRequest().build();
    }
}
