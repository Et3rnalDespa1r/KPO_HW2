package bank.operation;

import bank.IdGenerator;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class OperationFactory {
    private final IdGenerator ids;
    public OperationFactory(@Qualifier("operationIds") IdGenerator ids) { this.ids = ids; }

    public Operation create(OperationType type, long bankAccountId, long categoryId,
                            double amount, LocalDate date, String desc) {
        if (type == null) throw new IllegalArgumentException("type is required");
        if (!Double.isFinite(amount) || amount <= 0) throw new IllegalArgumentException("amount must be > 0");
        if (date == null) date = LocalDate.now();
        String d = (desc == null) ? "" : desc.trim();
        return new Operation(ids.nextId(), type, bankAccountId, categoryId, amount, date, d);
    }
}
