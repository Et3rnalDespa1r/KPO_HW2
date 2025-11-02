package bank.app.acc;

import bank.app.Command;
import bank.bank_account.BankAccount;
import bank.bank_account.BankAccountFacade;

public class WithdrawCmd implements Command<BankAccount> {
    private final BankAccountFacade facade;
    private final long id;
    private final double amount;

    public WithdrawCmd(BankAccountFacade facade, long id, double amount) {
        this.facade = facade; this.id = id; this.amount = amount;
    }

    @Override public String name() { return "acc.withdraw#" + id; }

    @Override public BankAccount execute() { return facade.withdraw(id, amount); }
}
