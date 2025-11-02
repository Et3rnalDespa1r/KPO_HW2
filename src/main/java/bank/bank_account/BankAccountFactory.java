package bank.bank_account;
import org.springframework.stereotype.Component;
import bank.IdGenerator;

@Component
public class BankAccountFactory {
    private final IdGenerator idGenerator;
    public BankAccountFactory(IdGenerator idGenerator) {
        this.idGenerator = idGenerator;
    }

    public BankAccount create(String name, double balance) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("name is required");
        }
        if (balance < 0) {
            throw new IllegalArgumentException("balance must be non-negative");
        }
        return new BankAccount(idGenerator.nextId(), name.trim(), balance);
    }

    public BankAccount rename(BankAccount acc, String newName) {
        if (newName == null || newName.isBlank())
            throw new IllegalArgumentException("newName is required");
        return new BankAccount(acc.getId(), newName.trim(), acc.getBalance());
    }
}
