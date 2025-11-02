package bank.category;

import org.springframework.stereotype.Repository;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryCategoryRepository implements CategoryRepository {
    private final Map<Long, Category> store = new ConcurrentHashMap<>();
    @Override
    public Category save(Category c) {
        store.put(c.getId(), c);
        return c;
    }

    @Override
    public Optional<Category> findById(long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Category> findAll() {
        return List.copyOf(store.values());

    }

    @Override
    public void deleteById(long id) {
        store.remove(id);
    }
}