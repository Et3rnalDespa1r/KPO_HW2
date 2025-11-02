package bank.app.acc;

import bank.app.Command;
import bank.bank_account.BankAccount;
import bank.bank_account.BankAccountFacade;

public class RenameAccountCmd implements Command<BankAccount> {
    private final BankAccountFacade facade;
    private final long id;
    private final String newName;

    public RenameAccountCmd(BankAccountFacade facade, long id, String newName) {
        this.facade = facade; this.id = id; this.newName = newName;
    }

    @Override public String name() { return "acc.rename#" + id; }

    @Override public BankAccount execute() { return facade.rename(id, newName); }
}
