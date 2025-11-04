package bank.importer;

import bank.operation.OperationFacade;
import bank.operation.OperationType;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

public abstract class OperationImportTemplate {

    protected final OperationFacade operations;

    protected OperationImportTemplate(OperationFacade operations) {
        this.operations = operations;
    }

    public final int importFrom(Path path) throws Exception {
        String text = Files.readString(path, StandardCharsets.UTF_8);
        List<OperationRow> rows = parse(text);
        int ok = 0;
        for (OperationRow r : rows) {
            try {
                validate(r);
                var type = OperationType.valueOf(r.getType().trim().toUpperCase());
                LocalDate date = (r.getDate() == null) ? LocalDate.now() : r.getDate();
                operations.create(type, r.getAccountId(), r.getCategoryId(),
                        r.getAmount(), date, nullToEmpty(r.getDescription()));
                ok++;
            } catch (Exception ex) {
                System.out.println("SKIP " + r + " -> " + ex.getMessage());
            }
        }
        return ok;
    }

    protected abstract List<OperationRow> parse(String text) throws Exception;

    protected void validate(OperationRow r) {
        if (r.getType() == null || r.getType().isBlank()) throw new IllegalArgumentException("type required");
        if (!(r.getType().equalsIgnoreCase("INCOME") || r.getType().equalsIgnoreCase("EXPENSE")))
            throw new IllegalArgumentException("type must be INCOME or EXPENSE");
        if (r.getAccountId() <= 0) throw new IllegalArgumentException("accountId must be > 0");
        if (r.getCategoryId() <= 0) throw new IllegalArgumentException("categoryId must be > 0");
        if (!Double.isFinite(r.getAmount()) || r.getAmount() <= 0.0) throw new IllegalArgumentException("amount must be > 0");
    }

    protected String nullToEmpty(String s) { return (s == null) ? "" : s; }
}
