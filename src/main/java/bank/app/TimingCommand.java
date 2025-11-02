package bank.app;

public class TimingCommand<R> implements Command<R> {
    private final Command<R> delegate;

    public TimingCommand(Command<R> delegate) {
        this.delegate = delegate;
    }

    @Override public String name() { return delegate.name(); }

    @Override
    public R execute() {
        long t0 = System.nanoTime();
        try {
            return delegate.execute();
        } finally {
            long ms = (System.nanoTime() - t0) / 1_000_000;
            System.out.println("[Время] " + name() + " = " + ms + " мс");
        }
    }
}
