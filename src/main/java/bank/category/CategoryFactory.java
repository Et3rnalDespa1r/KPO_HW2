package bank.category;
import org.springframework.stereotype.Component;
import bank.IdGenerator;
@Component
public class CategoryFactory {
    private final IdGenerator ids;

    public CategoryFactory(IdGenerator ids) { this.ids = ids; }

    public Category create(CategoryType type, String name) {
        if (type == null) throw new IllegalArgumentException("type is required");
        String n = (name == null ? "" : name.trim());
        if (n.isEmpty()) throw new IllegalArgumentException("name is required");
        return new Category(ids.nextId(), type, n);
    }

    public Category rename(Category c, String newName) {
        String n = (newName == null ? "" : newName.trim());
        if (n.isEmpty()) throw new IllegalArgumentException("name is required");
        return new Category(c.getId(), c.getType(), n);
    }
}
