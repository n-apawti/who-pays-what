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
@RequestMapping("/api/{inviteCode}/expenses")
public class ExpenseController extends EventController{
    public ExpenseController(EventRepository eventRepo) {
        super(eventRepo);
    }

    /**
     * Gets all the Events in the repository
     *
     * @return List of all the events in the repository
     */
    @GetMapping(path = {"", "/"})
    public ResponseEntity<List<Expense>> getAllExpenses(@PathVariable("inviteCode") String inviteCode) {
        if (eventRepo.existsById(inviteCode)) {
            return ResponseEntity.ok(eventRepo.findById(inviteCode).get().getExpenses());
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/{expenseId}")
    public ResponseEntity<Expense> getExpenseById(@PathVariable("inviteCode") String inviteCode
            , @PathVariable("expenseId") long id) {
        if (eventRepo.existsById(inviteCode)) {
            Event event = eventRepo.findById(inviteCode).get();
            Optional<Expense> expenseOptional = event.getExpenses().stream()
                    .filter(expense -> expense.getId() == id)
                    .findAny();
            return ResponseEntity.ok(expenseOptional.get());
        }
        return ResponseEntity.badRequest().build();
    }

    @PutMapping("/{expenseId}")
    public ResponseEntity<Expense> updateExpense(@PathVariable("inviteCode") String inviteCode,
                                                 @PathVariable("expenseId") Long expenseId,
                                                 @RequestBody Expense expense) {
        if (eventRepo.existsById(inviteCode)) {
            List<Expense> expenses = eventRepo.findById(inviteCode).get().getExpenses();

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

    @PostMapping(path = {"", "/"})
    public ResponseEntity<Expense> addExpense(@PathVariable("inviteCode") String inviteCode,
                                              @RequestBody Expense expense) {
        Optional<Event> eventOptional = eventRepo.findById(inviteCode);
        if (eventOptional.isPresent()) {
            Event event = eventOptional.get();
            event.getExpenses().add(expense);

            eventRepo.save(event); //May not be needed
            return ResponseEntity.ok(expense);
        }
        return ResponseEntity.badRequest().build();
    }

    @DeleteMapping("/{expenseId}")
    public ResponseEntity<Expense> deleteExpense(@PathVariable("inviteCode") String inviteCode,
                                                 @PathVariable("expenseId") Long expenseId) {
        Optional<Event> eventOptional = eventRepo.findById(inviteCode);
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
