package kz.library.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record LoanRequest(@NotNull @Positive Long readerId, @NotNull @Positive Long bookId) {
}
