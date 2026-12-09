package kz.library.service;

import java.util.List;

import kz.library.dto.AuthorRequest;
import kz.library.dto.AuthorResponse;
import kz.library.entity.Author;
import kz.library.exception.ConflictException;
import kz.library.exception.NotFoundException;
import kz.library.repository.AuthorRepository;
import kz.library.repository.BookRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AuthorService {
    private final AuthorRepository authors;
    private final BookRepository books;

    public AuthorService(AuthorRepository authors, BookRepository books) {
        this.authors = authors;
        this.books = books;
    }

    @Transactional
    public AuthorResponse create(AuthorRequest request) {
        Author author = new Author(request.fullName().strip(), request.birthYear());
        return response(authors.save(author));
    }

    public List<AuthorResponse> list() {
        return authors.findAll(Sort.by("id")).stream().map(AuthorService::response).toList();
    }

    public AuthorResponse get(Long id) {
        return response(authors.findById(id).orElseThrow(() -> missing(id)));
    }

    @Transactional
    public AuthorResponse update(Long id, AuthorRequest request) {
        Author author = authors.findByIdForUpdate(id).orElseThrow(() -> missing(id));
        author.update(request.fullName().strip(), request.birthYear());
        return response(author);
    }

    @Transactional
    public void delete(Long id) {
        Author author = authors.findByIdForUpdate(id).orElseThrow(() -> missing(id));
        if (books.existsByAuthorId(id)) {
            throw new ConflictException("An author with books cannot be deleted");
        }
        authors.delete(author);
    }

    static AuthorResponse response(Author author) {
        return new AuthorResponse(author.getId(), author.getFullName(), author.getBirthYear());
    }

    private NotFoundException missing(Long id) {
        return new NotFoundException("Author " + id + " was not found");
    }
}
