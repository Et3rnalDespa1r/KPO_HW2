package bank.importer;

import bank.bank_account.BankAccount;
import bank.bank_account.BankAccountFacade;
import bank.bank_account.BankAccountRepository;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public abstract class AccountImportTemplate {

    protected final BankAccountRepository repo;
    protected final BankAccountFacade facade;

    protected AccountImportTemplate(BankAccountRepository repo, BankAccountFacade facade) {
        this.repo = repo;
        this.facade = facade;
    }

    public final int importFrom(Path path) throws Exception {
        String text = Files.readString(path, StandardCharsets.UTF_8);
        List<AccountRow> rows = parse(text);
        int ok = 0;
        for (AccountRow r : rows) {
            try {
                validate(r);
                String name = r.getName().trim();
                double bal = r.getBalance();

                if (r.getId() == null) {
                    facade.create(name, bal);
                } else {
                    long id = r.getId();
                    repo.save(new BankAccount(id, name, bal));
                }
                ok++;
            } catch (Exception ex) {
                System.out.println("SKIP " + r + " -> " + ex.getMessage());
            }
        }
        return ok;
    }

    protected abstract List<AccountRow> parse(String text) throws Exception;

    protected void validate(AccountRow r) {
        if (r.getName() == null || r.getName().isBlank())
            throw new IllegalArgumentException("name required");
        if (r.getBalance() == null || !Double.isFinite(r.getBalance()) || r.getBalance() < 0.0)
            throw new IllegalArgumentException("balance must be >= 0");
    }
}
