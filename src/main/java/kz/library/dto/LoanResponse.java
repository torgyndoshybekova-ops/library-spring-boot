package kz.library.dto;

import java.time.LocalDate;

public record LoanResponse(Long id, Long bookId, Long readerId, LocalDate loanDate,
                           LocalDate dueDate, LocalDate returnDate) {
}
