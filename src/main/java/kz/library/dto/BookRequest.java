package kz.library.dto;

import jakarta.validation.constraints.*;

public record BookRequest(
        @NotBlank @Size(max = 255) String title,
        @NotBlank @Size(max = 255) String isbn,
        @NotNull @Min(1) Integer publishYear,
        @NotNull @Min(0) Integer totalCopies,
        @NotNull @Positive Long authorId
) {
}
