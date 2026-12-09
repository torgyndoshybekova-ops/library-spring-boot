package kz.library.controller;

import io.swagger.v3.oas.annotations.Parameter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import kz.library.dto.BookPageResponse;
import kz.library.dto.BookRequest;
import kz.library.dto.BookResponse;
import kz.library.service.BookService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {
    private final BookService books;

    public BookController(BookService books) {
        this.books = books;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookResponse create(@Valid @RequestBody BookRequest request) {
        return books.create(request);
    }

    @GetMapping
    @Parameter(name = "sort", description = "Sort by field[,asc|desc]. Repeat for multiple fields.")
    public BookPageResponse list(
            @RequestParam(name = "title", required = false) String title,
            @RequestParam(name = "authorId", required = false) @Positive Long authorId,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) int size,
            HttpServletRequest request) {
        String[] sort = request.getParameterValues("sort");
        return books.list(title, authorId, page, size, sort == null ? List.of() : List.of(sort));
    }

    @GetMapping("/{id}")
    public BookResponse get(@PathVariable("id") @Positive Long id) {
        return books.get(id);
    }

    @PutMapping("/{id}")
    public BookResponse update(@PathVariable("id") @Positive Long id,
                               @Valid @RequestBody BookRequest request) {
        return books.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") @Positive Long id) {
        books.delete(id);
    }
}
