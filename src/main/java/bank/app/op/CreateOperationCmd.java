package bank.app.op;

import bank.app.Command;
import bank.operation.Operation;
import bank.operation.OperationFacade;
import bank.operation.OperationType;

import java.time.LocalDate;

public class CreateOperationCmd implements Command<Operation> {
    private final OperationFacade facade;
    private final OperationType type;
    private final long accId;
    private final long catId;
    private final double amount;
    private final LocalDate date;
    private final String desc;

    public CreateOperationCmd(OperationFacade facade,
                              OperationType type,
                              long accId,
                              long catId,
                              double amount,
                              LocalDate date,
                              String desc) {
        this.facade = facade;
        this.type = type;
        this.accId = accId;
        this.catId = catId;
        this.amount = amount;
        this.date = (date == null ? LocalDate.now() : date);
        this.desc = (desc == null ? "" : desc);
    }

    @Override public String name() { return "op.create[" + type + "]"; }

    @Override public Operation execute() {
        return facade.create(type, accId, catId, amount, date, desc);
    }
}
