package bank.operation;

import bank.IdGenerator;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class OperationFactory {
    private static final double EPS = 1e-6;
    private final IdGenerator ids;

    public OperationFactory(IdGenerator ids) { this.ids = ids; }

    public Operation create(OperationType type,
                            long bankAccountId,
                            long categoryId,
                            double amount,
                            LocalDate date,
                            String description) {
        if (type == null) throw new IllegalArgumentException("type is required");
        if (bankAccountId <= 0) throw new IllegalArgumentException("bankAccountId must be > 0");
        if (categoryId <= 0) throw new IllegalArgumentException("categoryId must be > 0");
        if (!Double.isFinite(amount) || amount <= EPS) throw new IllegalArgumentException("amount must be > 0");
        if (date == null) date = LocalDate.now();
        String desc = (description == null) ? "" : description.strip();

        return new Operation(
                ids.nextId(),
                type,
                bankAccountId,
                categoryId,
                amount,
                date,
                desc
        );
    }

    private static double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
