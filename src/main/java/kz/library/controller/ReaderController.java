package kz.library.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import kz.library.dto.ReaderRequest;
import kz.library.dto.ReaderResponse;
import kz.library.service.ReaderService;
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
@RequestMapping("/api/readers")
public class ReaderController {
    private final ReaderService readers;

    public ReaderController(ReaderService readers) {
        this.readers = readers;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReaderResponse create(@Valid @RequestBody ReaderRequest request) {
        return readers.create(request);
    }

    @GetMapping
    public List<ReaderResponse> list() {
        return readers.list();
    }

    @GetMapping("/{id}")
    public ReaderResponse get(@PathVariable("id") @Positive Long id) {
        return readers.get(id);
    }

    @PutMapping("/{id}")
    public ReaderResponse update(@PathVariable("id") @Positive Long id,
                                 @Valid @RequestBody ReaderRequest request) {
        return readers.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") @Positive Long id) {
        readers.delete(id);
    }
}
