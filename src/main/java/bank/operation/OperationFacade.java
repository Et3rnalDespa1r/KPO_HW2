package bank.operation;

import bank.bank_account.BankAccountFacade;
import bank.bank_account.BankAccountRepository;
import bank.category.CategoryRepository;
import bank.category.CategoryType;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class OperationFacade {
    private final OperationRepository ops;
    private final OperationFactory factory;
    private final BankAccountFacade accounts;
    private final BankAccountRepository accountRepo;
    private final CategoryRepository categoryRepo;

    public OperationFacade(OperationRepository ops, OperationFactory factory, BankAccountFacade accounts, BankAccountRepository accountRepo, CategoryRepository categoryRepo) {
        this.ops = ops;
        this.factory = factory;
        this.accounts = accounts;
        this.accountRepo = accountRepo;
        this.categoryRepo = categoryRepo;
    }

    public Operation create(OperationType type,
                            long accountId,
                            long categoryId,
                            double amount,
                            LocalDate date,
                            String description) {
        var acc = accountRepo.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Счёт не найден: " + accountId));
        var cat = categoryRepo.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Категория не найдена: " + categoryId));

        if (type == OperationType.INCOME && cat.getType() != CategoryType.INCOME)
            throw new IllegalArgumentException("Категория должна быть типа INCOME");
        if (type == OperationType.EXPENSE && cat.getType() != CategoryType.EXPENSE)
            throw new IllegalArgumentException("Категория должна быть типа EXPENSE");

        switch (type) {
            case INCOME  -> accounts.deposit(acc.getId(), amount);
            case EXPENSE -> accounts.withdraw(acc.getId(), amount);
        }

        var op = factory.create(type, accountId, categoryId, amount, date, description);
        return ops.save(op);
    }

    public void delete(long opId) {
        var op = ops.findById(opId).orElseThrow(() -> new IllegalArgumentException("Операция не найдена: " + opId));
        switch (op.getType()) {
            case INCOME  -> accounts.withdraw(op.getBankAccountId(), op.getAmount());
            case EXPENSE -> accounts.deposit(op.getBankAccountId(), op.getAmount());
        }
        ops.deleteById(opId);
    }

    public List<Operation> list() { return ops.findAll(); }
    public List<Operation> listByAccount(long accountId) { return ops.findAllByAccount(accountId); }
    public List<Operation> listByCategory(long categoryId) { return ops.findAllByCategory(categoryId); }
}
