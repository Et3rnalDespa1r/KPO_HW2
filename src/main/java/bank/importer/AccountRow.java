package bank.importer;

public class AccountRow {
    private Long id;
    private String name;
    private Double balance;

    public AccountRow() {}
    public AccountRow(Long id, String name, Double balance) {
        this.id = id; this.name = name; this.balance = balance;
    }
    public Long getId() { return id; }
    public String getName() { return name; }
    public Double getBalance() { return balance; }
    public void setId(Long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setBalance(Double balance) { this.balance = balance; }

    @Override public String toString() {
        return "AccountRow{id="+id+", name='"+name+"', balance="+balance+"}";
    }
}
