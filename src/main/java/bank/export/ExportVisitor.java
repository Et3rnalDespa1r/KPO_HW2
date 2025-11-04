package bank.export;

import bank.bank_account.BankAccount;
import bank.category.Category;
import bank.operation.Operation;

public interface ExportVisitor {
    void visit(BankAccount a);
    void visit(Category c);
    void visit(Operation o);
    String finish();
}
