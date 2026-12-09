package kz.library.repository;

import java.util.Optional;

import jakarta.persistence.LockModeType;
import kz.library.entity.Reader;
import org.springframework.data.jpa.repository.*;

public interface ReaderRepository extends JpaRepository<Reader, Long> {
    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Reader r where r.id = :id")
    Optional<Reader> findByIdForUpdate(Long id);
}
