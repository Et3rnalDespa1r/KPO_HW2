package bank.bank_account;

import java.util.List;
import java.util.Optional;

public interface BankAccountRepository {
    BankAccount save(BankAccount a);          // create/update
    Optional<BankAccount> findById(long id);
    List<BankAccount> findAll();
    void deleteById(long id);
}
