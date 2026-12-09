package kz.library.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import kz.library.dto.BookPageResponse;
import kz.library.dto.BookRequest;
import kz.library.dto.BookResponse;
import kz.library.entity.Author;
import kz.library.entity.Book;
import kz.library.exception.BadRequestException;
import kz.library.exception.ConflictException;
import kz.library.exception.NotFoundException;
import kz.library.repository.AuthorRepository;
import kz.library.repository.BookRepository;
import kz.library.repository.LoanRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class BookService {
    private static final Set<String> SORT_FIELDS =
            Set.of("id", "title", "isbn", "publishYear", "totalCopies", "availableCopies", "authorId");

    private final BookRepository books;
    private final AuthorRepository authors;
    private final LoanRepository loans;

    public BookService(BookRepository books, AuthorRepository authors, LoanRepository loans) {
        this.books = books;
        this.authors = authors;
        this.loans = loans;
    }

    @Transactional
    public BookResponse create(BookRequest request) {
        String isbn = request.isbn().strip();
        if (books.existsByIsbn(isbn)) {
            throw duplicateIsbn();
        }
        Book book = new Book(request.title().strip(), isbn, request.publishYear(),
                request.totalCopies(), lockAuthor(request.authorId()));
        return response(books.save(book));
    }

    public BookPageResponse list(String title, Long authorId, int page, int size, List<String> sort) {
        if ((long) page * size > Integer.MAX_VALUE) {
            throw new BadRequestException("The requested page is too far from the beginning");
        }
        Specification<Book> filters = (root, query, builder) -> builder.conjunction();
        if (title != null && !title.isBlank()) {
            String pattern = "%" + title.strip().toLowerCase(Locale.ROOT)
                    .replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
            filters = filters.and((root, query, builder) ->
                    builder.like(builder.lower(root.get("title")), pattern, '\\'));
        }
        if (authorId != null) {
            filters = filters.and((root, query, builder) ->
                    builder.equal(root.get("author").get("id"), authorId));
        }
        Page<BookResponse> result = books.findAll(filters, PageRequest.of(page, size, sortBy(sort)))
                .map(BookService::response);
        return new BookPageResponse(result.getContent(), result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages());
    }

    public BookResponse get(Long id) {
        return response(books.findById(id).orElseThrow(() -> missing(id)));
    }

    @Transactional
    public BookResponse update(Long id, BookRequest request) {
        Book book = books.findByIdForUpdate(id).orElseThrow(() -> missing(id));
        int checkedOut = book.getTotalCopies() - book.getAvailableCopies();
        if (request.totalCopies() < checkedOut) {
            throw new BadRequestException("Total copies cannot be less than the number currently on loan");
        }
        String isbn = request.isbn().strip();
        if (books.existsByIsbnAndIdNot(isbn, id)) {
            throw duplicateIsbn();
        }
        Author author = lockAuthor(request.authorId());
        book.update(request.title().strip(), isbn, request.publishYear(), request.totalCopies(),
                request.totalCopies() - checkedOut, author);
        return response(book);
    }

    @Transactional
    public void delete(Long id) {
        Book book = books.findByIdForUpdate(id).orElseThrow(() -> missing(id));
        if (loans.existsByBookIdAndReturnDateIsNull(id)) {
            throw new ConflictException("A book with active loans cannot be deleted");
        }
        loans.detachReturnedBook(id);
        books.delete(book);
    }

    private Sort sortBy(List<String> values) {
        List<Sort.Order> orders = new ArrayList<>();
        for (String value : values) {
            String[] parts = value.split(",", -1);
            String field = parts[0].strip();
            if (parts.length > 2 || !SORT_FIELDS.contains(field)) {
                throw new BadRequestException("Unsupported sort field or format: " + value);
            }
            Sort.Direction direction = Sort.Direction.ASC;
            if (parts.length == 2) {
                direction = Sort.Direction.fromOptionalString(parts[1].strip())
                        .orElseThrow(() -> new BadRequestException("Sort direction must be asc or desc"));
            }
            String property = "authorId".equals(field) ? "author.id" : field;
            orders.add(new Sort.Order(direction, property));
        }
        if (orders.stream().noneMatch(order -> "id".equals(order.getProperty()))) {
            orders.add(Sort.Order.asc("id"));
        }
        return Sort.by(orders);
    }

    private Author lockAuthor(Long id) {
        return authors.findByIdForUpdate(id)
                .orElseThrow(() -> new NotFoundException("Author " + id + " was not found"));
    }

    private static BookResponse response(Book book) {
        return new BookResponse(book.getId(), book.getTitle(), book.getIsbn(), book.getPublishYear(),
                book.getTotalCopies(), book.getAvailableCopies(), AuthorService.response(book.getAuthor()));
    }

    private NotFoundException missing(Long id) {
        return new NotFoundException("Book " + id + " was not found");
    }

    private ConflictException duplicateIsbn() {
        return new ConflictException("A book with this ISBN already exists");
    }
}
