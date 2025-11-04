package bank.importer;

import java.time.LocalDate;

public class OperationRow {
    private String type;
    private long accountId;
    private long categoryId;
    private double amount;
    private LocalDate date;
    private String description;

    public OperationRow() {}

    public OperationRow(String type, long accountId, long categoryId,
                        double amount, LocalDate date, String description) {
        this.type = type;
        this.accountId = accountId;
        this.categoryId = categoryId;
        this.amount = amount;
        this.date = date;
        this.description = description;
    }

    public String getType() { return type; }
    public long getAccountId() { return accountId; }
    public long getCategoryId() { return categoryId; }
    public double getAmount() { return amount; }
    public LocalDate getDate() { return date; }
    public String getDescription() { return description; }

    public void setType(String type) { this.type = type; }
    public void setAccountId(long accountId) { this.accountId = accountId; }
    public void setCategoryId(long categoryId) { this.categoryId = categoryId; }
    public void setAmount(double amount) { this.amount = amount; }
    public void setDate(LocalDate date) { this.date = date; }
    public void setDescription(String description) { this.description = description; }

    @Override public String toString() {
        return "OperationRow{type=%s,acc=%d,cat=%d,amount=%.2f,date=%s,desc=%s}"
                .formatted(type, accountId, categoryId, amount, date, description);
    }
}
