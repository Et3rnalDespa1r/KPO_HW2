package bank.app.op;

import bank.app.Command;
import bank.operation.OperationFacade;

public class DeleteOperationCmd implements Command<Void> {
    private final OperationFacade facade;
    private final long opId;

    public DeleteOperationCmd(OperationFacade facade, long opId) {
        this.facade = facade; this.opId = opId;
    }

    @Override public String name() { return "op.delete#" + opId; }

    @Override public Void execute() {
        facade.delete(opId);
        return null;
    }
}
