package kz.library.service;

import java.util.List;
import java.util.Locale;

import kz.library.dto.ReaderRequest;
import kz.library.dto.ReaderResponse;
import kz.library.entity.Reader;
import kz.library.exception.ConflictException;
import kz.library.exception.NotFoundException;
import kz.library.repository.LoanRepository;
import kz.library.repository.ReaderRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ReaderService {
    private final ReaderRepository readers;
    private final LoanRepository loans;

    public ReaderService(ReaderRepository readers, LoanRepository loans) {
        this.readers = readers;
        this.loans = loans;
    }

    @Transactional
    public ReaderResponse create(ReaderRequest request) {
        String email = normalizedEmail(request);
        if (readers.existsByEmail(email)) {
            throw duplicateEmail();
        }
        Reader reader = new Reader(request.fullName().strip(), email, request.phone().strip());
        return response(readers.save(reader));
    }

    public List<ReaderResponse> list() {
        return readers.findAll(Sort.by("id")).stream().map(ReaderService::response).toList();
    }

    public ReaderResponse get(Long id) {
        return response(readers.findById(id).orElseThrow(() -> missing(id)));
    }

    @Transactional
    public ReaderResponse update(Long id, ReaderRequest request) {
        Reader reader = readers.findByIdForUpdate(id).orElseThrow(() -> missing(id));
        String email = normalizedEmail(request);
        if (readers.existsByEmailAndIdNot(email, id)) {
            throw duplicateEmail();
        }
        reader.update(request.fullName().strip(), email, request.phone().strip());
        return response(reader);
    }

    @Transactional
    public void delete(Long id) {
        Reader reader = readers.findByIdForUpdate(id).orElseThrow(() -> missing(id));
        if (loans.existsByReaderIdAndReturnDateIsNull(id)) {
            throw new ConflictException("A reader with active loans cannot be deleted");
        }
        loans.detachReturnedReader(id);
        readers.delete(reader);
    }

    private String normalizedEmail(ReaderRequest request) {
        return request.email().toLowerCase(Locale.ROOT);
    }

    private static ReaderResponse response(Reader reader) {
        return new ReaderResponse(reader.getId(), reader.getFullName(), reader.getEmail(), reader.getPhone());
    }

    private NotFoundException missing(Long id) {
        return new NotFoundException("Reader " + id + " was not found");
    }

    private ConflictException duplicateEmail() {
        return new ConflictException("A reader with this email already exists");
    }
}
