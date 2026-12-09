package kz.library.dto;

public record BookResponse(Long id, String title, String isbn, int publishYear,
                           int totalCopies, int availableCopies, AuthorResponse author) {
}
