package bank.category;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CategoryFacade {
    private final CategoryRepository repo;
    private final CategoryFactory factory;

    public CategoryFacade(CategoryRepository repo, CategoryFactory factory) {
        this.repo = repo;
        this.factory = factory;
    }

    public Category create(CategoryType type, String name) {
        return repo.save(factory.create(type, name));
    }

    public Category rename(long id, String newName) {
        var c = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("not found: " + id));
        return repo.save(factory.rename(c, newName));
    }

    public List<Category> list() { return repo.findAll(); }
    public void delete(long id) { repo.deleteById(id); }

    public Category get(long id) {
        return repo.findById(id).orElseThrow(() -> new IllegalArgumentException("not found: " + id));
    }
}
