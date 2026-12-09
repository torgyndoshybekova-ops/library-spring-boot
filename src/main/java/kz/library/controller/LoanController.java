package kz.library.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import kz.library.dto.LoanRequest;
import kz.library.dto.LoanResponse;
import kz.library.service.LoanService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
public class LoanController {
    private final LoanService loans;

    public LoanController(LoanService loans) {
        this.loans = loans;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LoanResponse issue(@Valid @RequestBody LoanRequest request) {
        return loans.issue(request);
    }

    @PostMapping("/{id}/return")
    public LoanResponse returnBook(@PathVariable("id") @Positive Long id) {
        return loans.returnBook(id);
    }

    @GetMapping
    public List<LoanResponse> list(
            @RequestParam(name = "readerId", required = false) @Positive Long readerId,
            @RequestParam(name = "active", required = false) Boolean active) {
        return loans.list(readerId, active);
    }

    @GetMapping("/overdue")
    public List<LoanResponse> overdue() {
        return loans.overdue();
    }
}
