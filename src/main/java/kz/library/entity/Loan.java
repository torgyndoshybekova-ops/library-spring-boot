package kz.library.entity;

import java.time.LocalDate;

import jakarta.persistence.*;

@Entity
@Table(name = "loans", indexes = {
        @Index(name = "ix_loans_reader_open", columnList = "reader_id, return_date"),
        @Index(name = "ix_loans_book_open", columnList = "book_id, return_date"),
        @Index(name = "ix_loans_overdue", columnList = "return_date, due_date")
})
public class Loan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id")
    private Book book;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reader_id")
    private Reader reader;

    // Keep IDs in returned loans even after the catalog record is deleted.
    @Column(nullable = false, updatable = false)
    private Long originalBookId;

    @Column(nullable = false, updatable = false)
    private Long originalReaderId;

    @Column(nullable = false)
    private LocalDate loanDate;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "return_date")
    private LocalDate returnDate;

    protected Loan() {
    }

    public Loan(Book book, Reader reader, LocalDate loanDate, LocalDate dueDate) {
        this.book = book;
        this.reader = reader;
        this.originalBookId = book.getId();
        this.originalReaderId = reader.getId();
        this.loanDate = loanDate;
        this.dueDate = dueDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public Long getId() {
        return id;
    }

    public Book getBook() {
        return book;
    }

    public Long getOriginalBookId() {
        return originalBookId;
    }

    public Long getOriginalReaderId() {
        return originalReaderId;
    }

    public LocalDate getLoanDate() {
        return loanDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }
}
