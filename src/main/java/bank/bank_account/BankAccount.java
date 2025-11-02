package bank.bank_account;

public class BankAccount {
    private final long id;
    private final String name;
    private final double balance; // <- double

    public BankAccount(long id, String name, double balance) {
        this.id = id;
        this.name = name;
        this.balance = balance;
    }

    public long getId() { return id; }
    public String getName() { return name; }
    public double getBalance() { return balance; }
}

