package kz.library.dto;

import jakarta.validation.constraints.*;

public record ReaderRequest(
        @NotBlank @Size(max = 255) String fullName,
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(max = 40) String phone
) {
}
