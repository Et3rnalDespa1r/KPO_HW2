package bank.bank_account;

import bank.IdGenerator;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
public class BankAccountFactory {
    private final IdGenerator ids;
    public BankAccountFactory(@Qualifier("accountIds") IdGenerator ids) { this.ids = ids; }

    public BankAccount create(String name, double balance) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("name is required");
        if (!Double.isFinite(balance) || balance < 0) throw new IllegalArgumentException("balance must be non-negative");
        return new BankAccount(ids.nextId(), name.trim(), balance);
    }

    public BankAccount rename(BankAccount acc, String newName) {
        if (newName == null || newName.trim().isEmpty()) throw new IllegalArgumentException("name is required");
        return new BankAccount(acc.getId(), newName.trim(), acc.getBalance());
    }
}
