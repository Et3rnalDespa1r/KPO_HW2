package bank.app.acc;

import bank.app.Command;
import bank.bank_account.BankAccount;
import bank.bank_account.BankAccountFacade;

public class CreateAccountCmd implements Command<BankAccount> {
    private final BankAccountFacade facade;
    private final String name;
    private final double balance;

    public CreateAccountCmd(BankAccountFacade facade, String name, double balance) {
        this.facade = facade; this.name = name; this.balance = balance;
    }

    @Override public String name() { return "acc.create"; }

    @Override public BankAccount execute() { return facade.create(name, balance); }
}
