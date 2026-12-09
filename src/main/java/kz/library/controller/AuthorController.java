package kz.library.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import kz.library.dto.AuthorRequest;
import kz.library.dto.AuthorResponse;
import kz.library.service.AuthorService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/authors")
public class AuthorController {
    private final AuthorService authors;

    public AuthorController(AuthorService authors) {
        this.authors = authors;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AuthorResponse create(@Valid @RequestBody AuthorRequest request) {
        return authors.create(request);
    }

    @GetMapping
    public List<AuthorResponse> list() {
        return authors.list();
    }

    @GetMapping("/{id}")
    public AuthorResponse get(@PathVariable("id") @Positive Long id) {
        return authors.get(id);
    }

    @PutMapping("/{id}")
    public AuthorResponse update(@PathVariable("id") @Positive Long id,
                                 @Valid @RequestBody AuthorRequest request) {
        return authors.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") @Positive Long id) {
        authors.delete(id);
    }
}
