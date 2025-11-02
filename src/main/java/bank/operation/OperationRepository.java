package bank.operation;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface OperationRepository {
    Operation save(Operation op);
    Optional<Operation> findById(long id);
    List<Operation> findAll();
    List<Operation> findAllByAccount(long accountId);
    List<Operation> findAllByCategory(long categoryId);
    List<Operation> findAllByDateRange(LocalDate from, LocalDate to);
    void deleteById(long id);
}
