package bank.category;


public class Category {
    private final long id;
    private final CategoryType type;
    private final String name;

    public Category(long id, CategoryType type, String name) {
        this.id = id;
        this.type = type;
        this.name = name;
    }
    public long getId() { return id; }
    public CategoryType getType() { return type; }
    public String getName() { return name; }
}
