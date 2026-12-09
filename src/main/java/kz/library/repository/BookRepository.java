package kz.library.repository;

import java.util.Optional;

import jakarta.persistence.LockModeType;
import kz.library.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;

public interface BookRepository extends JpaRepository<Book, Long>, JpaSpecificationExecutor<Book> {
    boolean existsByAuthorId(Long authorId);

    boolean existsByIsbn(String isbn);

    boolean existsByIsbnAndIdNot(String isbn, Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Book b where b.id = :id")
    Optional<Book> findByIdForUpdate(Long id);

    @Override
    @EntityGraph(attributePaths = "author")
    Page<Book> findAll(org.springframework.data.jpa.domain.Specification<Book> specification, Pageable pageable);
}
