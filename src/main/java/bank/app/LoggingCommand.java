package bank.app;

public class LoggingCommand<R> implements Command<R> {
    private final Command<R> delegate;

    public LoggingCommand(Command<R> delegate) {
        this.delegate = delegate;
    }

    @Override public String name() { return delegate.name(); }

    @Override
    public R execute() {
        System.out.println("[RUN ] " + name());
        R r = delegate.execute();
        System.out.println("[DONE] " + name());
        return r;
    }
}
