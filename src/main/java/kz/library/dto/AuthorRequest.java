package kz.library.dto;

import jakarta.validation.constraints.*;

public record AuthorRequest(
        @NotBlank @Size(max = 255) String fullName,
        @NotNull @Min(1) Integer birthYear
) {
}
