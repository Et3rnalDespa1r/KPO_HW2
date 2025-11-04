package bank.bank_account;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class BankAccountFacade {
    private static final double EPS = 1e-6;

    private final BankAccountRepository repo;
    private final BankAccountFactory factory;

    public BankAccountFacade(BankAccountRepository repo, BankAccountFactory factory) {
        this.repo = repo;
        this.factory = factory;
    }

    public BankAccount create(String name, double openingBalance) {
        return repo.save(factory.create(name, openingBalance));
    }

    public BankAccount rename(long id, String newName) {
        var acc = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("not found: " + id));
        return repo.save(factory.rename(acc, newName));
    }

    public BankAccount deposit(long id, double amount) {
        if (!Double.isFinite(amount) || amount <= EPS)
            throw new IllegalArgumentException("amount must be > 0");
        var acc = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("not found: " + id));
        double newBal = (acc.getBalance() + amount);
        return repo.save(new BankAccount(acc.getId(), acc.getName(), newBal));
    }

    public BankAccount withdraw(long id, double amount) {
        if (!Double.isFinite(amount) || amount <= EPS)
            throw new IllegalArgumentException("amount must be > 0");
        var acc = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("not found: " + id));
        double newBal = (acc.getBalance() - amount);
        if (newBal < -EPS) throw new IllegalArgumentException("insufficient funds");
        if (Math.abs(newBal) < EPS) newBal = 0.0; // избегаем -0.00
        return repo.save(new BankAccount(acc.getId(), acc.getName(), newBal));
    }


    public List<BankAccount> list() { return repo.findAll(); }
    public boolean exists(long id) { return repo.findById(id).isPresent(); }
    public void delete(long id) {
        repo.deleteById(id);
    }
}
