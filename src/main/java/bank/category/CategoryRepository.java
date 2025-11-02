package bank.category;


import java.util.List;
import java.util.Optional;

public interface CategoryRepository {
    Category save(Category c);
    Optional<Category> findById(long id);
    List<Category> findAll();
    void deleteById(long id);
}

