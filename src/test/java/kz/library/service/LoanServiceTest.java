package kz.library.service;

import kz.library.dto.LoanRequest;
import kz.library.entity.Author;
import kz.library.entity.Book;
import kz.library.entity.Loan;
import kz.library.entity.Reader;
import kz.library.exception.ConflictException;
import kz.library.repository.BookRepository;
import kz.library.repository.LoanRepository;
import kz.library.repository.ReaderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {
    private static final Long READER_ID = 1L;
    private static final Long BOOK_ID = 2L;
    private static final Long LOAN_ID = 3L;
    private static final LocalDate TODAY = LocalDate.of(2026, 4, 25);
    private static final LoanRequest REQUEST = new LoanRequest(READER_ID, BOOK_ID);

    @Mock private LoanRepository loans;
    @Mock private BookRepository books;
    @Mock private ReaderRepository readers;

    private LoanService service;
    private Reader reader;
    private Book book;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(TODAY.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        service = new LoanService(loans, books, readers, clock);
        reader = new Reader("Мира Абая", "mira@example.test", "+77012345678");
        book = new Book("Гиперион", "9780553283686", 1989, 2, new Author("Дэн Симмонс", 1948));
        ReflectionTestUtils.setField(reader, "id", READER_ID);
        ReflectionTestUtils.setField(book, "id", BOOK_ID);
    }

    @Test
    void issueDecreasesAvailableCopiesAndSetsDueDateFourteenDaysLater() {
        stubIssueLookups();
        when(loans.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.issue(REQUEST);

        ArgumentCaptor<Loan> savedLoan = ArgumentCaptor.forClass(Loan.class);
        verify(loans).save(savedLoan.capture());
        Loan loan = savedLoan.getValue();
        assertThat(book.getAvailableCopies()).isEqualTo(1);
        assertThat(loan.getOriginalReaderId()).isEqualTo(READER_ID);
        assertThat(loan.getBook()).isSameAs(book);
        assertThat(loan.getLoanDate()).isEqualTo(TODAY);
        assertThat(loan.getDueDate()).isEqualTo(TODAY.plusDays(14));
        assertThat(loan.getReturnDate()).isNull();
    }

    @Test
    void issueRejectsBookWithNoAvailableCopies() {
        stubIssueLookups();
        ReflectionTestUtils.setField(book, "availableCopies", 0);

        assertThatThrownBy(() -> service.issue(REQUEST)).isInstanceOf(ConflictException.class);
        assertThat(book.getAvailableCopies()).isZero();
        verify(loans, never()).save(any(Loan.class));
    }

    @Test
    void issueRejectsReaderWithThreeActiveLoans() {
        stubIssueLookups();
        when(loans.countByReaderIdAndReturnDateIsNull(READER_ID)).thenReturn(3L);

        assertThatThrownBy(() -> service.issue(REQUEST)).isInstanceOf(ConflictException.class);
        assertThat(book.getAvailableCopies()).isEqualTo(2);
        verify(loans, never()).save(any(Loan.class));
    }

    @Test
    void issueAllowsThirdActiveLoan() {
        stubIssueLookups();
        when(loans.countByReaderIdAndReturnDateIsNull(READER_ID)).thenReturn(2L);
        when(loans.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.issue(REQUEST);

        assertThat(book.getAvailableCopies()).isEqualTo(1);
        verify(loans).save(any(Loan.class));
    }

    @Test
    void issueRejectsReaderWithOverdueLoan() {
        stubIssueLookups();
        when(loans.existsByReaderIdAndReturnDateIsNullAndDueDateBefore(READER_ID, TODAY))
                .thenReturn(true);

        assertThatThrownBy(() -> service.issue(REQUEST)).isInstanceOf(ConflictException.class);
        assertThat(book.getAvailableCopies()).isEqualTo(2);
        verify(loans, never()).save(any(Loan.class));
    }

    @Test
    void returnIncreasesAvailableCopiesAndRecordsTheReturnDate() {
        Loan loan = stubReturnLookup();
        ReflectionTestUtils.setField(book, "availableCopies", 1);

        service.returnBook(LOAN_ID);

        assertThat(loan.getReturnDate()).isEqualTo(TODAY);
        assertThat(book.getAvailableCopies()).isEqualTo(2);
    }

    @Test
    void returnRejectsAlreadyReturnedLoanWithoutChangingInventory() {
        Loan loan = stubReturnLookup();
        LocalDate previousReturn = TODAY.minusDays(1);
        ReflectionTestUtils.setField(loan, "returnDate", previousReturn);

        assertThatThrownBy(() -> service.returnBook(LOAN_ID)).isInstanceOf(ConflictException.class);
        assertThat(loan.getReturnDate()).isEqualTo(previousReturn);
        assertThat(book.getAvailableCopies()).isEqualTo(2);
    }

    private void stubIssueLookups() {
        lenient().when(readers.findByIdForUpdate(READER_ID)).thenReturn(Optional.of(reader));
        lenient().when(books.findByIdForUpdate(BOOK_ID)).thenReturn(Optional.of(book));
    }

    private Loan stubReturnLookup() {
        Loan loan = new Loan(book, reader, TODAY.minusDays(2), TODAY.plusDays(12));
        ReflectionTestUtils.setField(loan, "id", LOAN_ID);
        when(loans.findByIdForUpdate(LOAN_ID)).thenReturn(Optional.of(loan));
        lenient().when(books.findByIdForUpdate(BOOK_ID)).thenReturn(Optional.of(book));
        lenient().when(readers.findByIdForUpdate(READER_ID)).thenReturn(Optional.of(reader));
        lenient().when(loans.save(loan)).thenReturn(loan);
        return loan;
    }
}
