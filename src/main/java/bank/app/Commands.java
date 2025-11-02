package bank.app;

public final class Commands {
    private Commands() {}

    public static <R> R run(Command<R> cmd) {
        return new TimingCommand<>(new LoggingCommand<>(cmd)).execute();
    }
}
