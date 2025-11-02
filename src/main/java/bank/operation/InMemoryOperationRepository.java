package bank.operation;

import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryOperationRepository implements OperationRepository {
    private final Map<Long, Operation> store = new ConcurrentHashMap<>();

    @Override public Operation save(Operation op) {
        store.put(op.getId(), op);
        return op;
    }

    @Override public Optional<Operation> findById(long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override public List<Operation> findAll() {
        return List.copyOf(store.values());
    }

    @Override public List<Operation> findAllByAccount(long accountId) {
        return store.values().stream().filter(o -> o.getBankAccountId() == accountId).toList();
    }

    @Override public List<Operation> findAllByCategory(long categoryId) {
        return store.values().stream().filter(o -> o.getCategoryId() == categoryId).toList();
    }

    @Override public List<Operation> findAllByDateRange(LocalDate from, LocalDate to) {
        return store.values().stream()
                .filter(o -> !o.getDate().isBefore(from) && !o.getDate().isAfter(to))
                .toList();
    }

    @Override public void deleteById(long id) {
        store.remove(id);
    }
}
