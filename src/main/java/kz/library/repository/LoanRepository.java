package kz.library.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;
import kz.library.entity.Loan;
import org.springframework.data.jpa.repository.*;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    long countByReaderIdAndReturnDateIsNull(Long readerId);

    boolean existsByReaderIdAndReturnDateIsNullAndDueDateBefore(Long readerId, LocalDate today);

    boolean existsByReaderIdAndReturnDateIsNull(Long readerId);

    boolean existsByBookIdAndReturnDateIsNull(Long bookId);

    List<Loan> findByReturnDateIsNullAndDueDateBeforeOrderByDueDateAscIdAsc(LocalDate today);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from Loan l where l.id = :id")
    Optional<Loan> findByIdForUpdate(Long id);

    @Query("""
            select l from Loan l
            where (:readerId is null or l.originalReaderId = :readerId)
              and (:active is null
                   or (:active = true and l.returnDate is null)
                   or (:active = false and l.returnDate is not null))
            order by l.id
            """)
    List<Loan> findLoans(Long readerId, Boolean active);

    @Modifying
    @Query("update Loan l set l.book = null where l.book.id = :id and l.returnDate is not null")
    void detachReturnedBook(Long id);

    @Modifying
    @Query("update Loan l set l.reader = null where l.reader.id = :id and l.returnDate is not null")
    void detachReturnedReader(Long id);
}
