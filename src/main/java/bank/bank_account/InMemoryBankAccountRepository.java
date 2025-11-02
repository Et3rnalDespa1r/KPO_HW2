package bank.bank_account;

import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryBankAccountRepository implements BankAccountRepository {
    private final Map<Long, BankAccount> store = new ConcurrentHashMap<>();

    @Override
    public BankAccount save(BankAccount a) {
        store.put(a.getId(), a);
        return a;
    }

    @Override
    public Optional<BankAccount> findById(long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<BankAccount> findAll() {
        return List.copyOf(store.values());
    }

    @Override
    public void deleteById(long id) {
        store.remove(id);
    }
}
