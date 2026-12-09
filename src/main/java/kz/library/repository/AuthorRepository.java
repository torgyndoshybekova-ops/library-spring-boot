package kz.library.repository;

import java.util.Optional;

import jakarta.persistence.LockModeType;
import kz.library.entity.Author;
import org.springframework.data.jpa.repository.*;

public interface AuthorRepository extends JpaRepository<Author, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Author a where a.id = :id")
    Optional<Author> findByIdForUpdate(Long id);
}
