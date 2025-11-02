package bank.operation;

import java.time.LocalDate;

public class Operation {
    private final long id;
    private final OperationType type;
    private final long bankAccountId;
    private final long categoryId;
    private final double amount;
    private final LocalDate date;
    private final String description;

    public Operation(long id, OperationType type, long bankAccountId, long categoryId, double amount, LocalDate date, String description) {
        this.id = id;
        this.type = type;
        this.bankAccountId = bankAccountId;
        this.categoryId = categoryId;
        this.amount = amount;
        this.date = date;
        this.description = description;
    }

    public long getId() { return id; }
    public OperationType getType() { return type; }
    public long getBankAccountId() { return bankAccountId; }
    public long getCategoryId() { return categoryId; }
    public double getAmount() { return amount; }
    public LocalDate getDate() { return date; }
    public String getDescription() { return description; }

}
