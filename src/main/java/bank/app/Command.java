package bank.app;

public interface Command<R> {
    String name();
    R execute();
}