package kz.library.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import kz.library.dto.LoanRequest;
import kz.library.dto.LoanResponse;
import kz.library.entity.Book;
import kz.library.entity.Loan;
import kz.library.entity.Reader;
import kz.library.exception.ConflictException;
import kz.library.exception.NotFoundException;
import kz.library.repository.BookRepository;
import kz.library.repository.LoanRepository;
import kz.library.repository.ReaderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class LoanService {
    private static final int MAX_ACTIVE_LOANS = 3;
    private static final int LOAN_DAYS = 14;

    private final LoanRepository loans;
    private final BookRepository books;
    private final ReaderRepository readers;
    private final Clock clock;

    public LoanService(LoanRepository loans, BookRepository books, ReaderRepository readers, Clock clock) {
        this.loans = loans;
        this.books = books;
        this.readers = readers;
        this.clock = clock;
    }

    @Transactional
    public LoanResponse issue(LoanRequest request) {
        Long readerId = request.readerId();
        Reader reader = readers.findByIdForUpdate(readerId)
                .orElseThrow(() -> new NotFoundException("Reader " + readerId + " was not found"));
        Book book = lockBook(request.bookId());
        LocalDate today = LocalDate.now(clock);

        if (book.getAvailableCopies() <= 0) {
            throw new ConflictException("No copies of the book are available");
        }
        if (loans.countByReaderIdAndReturnDateIsNull(readerId) >= MAX_ACTIVE_LOANS) {
            throw new ConflictException("The reader already has three active loans");
        }
        if (loans.existsByReaderIdAndReturnDateIsNullAndDueDateBefore(readerId, today)) {
            throw new ConflictException("A reader with an overdue loan cannot borrow a book");
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        Loan loan = new Loan(book, reader, today, today.plusDays(LOAN_DAYS));
        return response(loans.save(loan));
    }

    @Transactional
    public LoanResponse returnBook(Long id) {
        Loan loan = loans.findByIdForUpdate(id)
                .orElseThrow(() -> new NotFoundException("Loan " + id + " was not found"));
        if (loan.getReturnDate() != null) {
            throw new ConflictException("This loan has already been returned");
        }
        Book book = lockBook(loan.getOriginalBookId());
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        loan.setReturnDate(LocalDate.now(clock));
        return response(loan);
    }

    public List<LoanResponse> list(Long readerId, Boolean active) {
        return loans.findLoans(readerId, active).stream().map(LoanService::response).toList();
    }

    public List<LoanResponse> overdue() {
        return loans.findByReturnDateIsNullAndDueDateBeforeOrderByDueDateAscIdAsc(LocalDate.now(clock))
                .stream().map(LoanService::response).toList();
    }

    private Book lockBook(Long id) {
        return books.findByIdForUpdate(id)
                .orElseThrow(() -> new NotFoundException("Book " + id + " was not found"));
    }

    private static LoanResponse response(Loan loan) {
        return new LoanResponse(loan.getId(), loan.getOriginalBookId(), loan.getOriginalReaderId(),
                loan.getLoanDate(), loan.getDueDate(), loan.getReturnDate());
    }
}
