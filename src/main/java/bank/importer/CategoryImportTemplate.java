package bank.importer;

import bank.category.Category;
import bank.category.CategoryFacade;
import bank.category.CategoryRepository;
import bank.category.CategoryType;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public abstract class CategoryImportTemplate {

    protected final CategoryRepository repo;
    protected final CategoryFacade facade;

    protected CategoryImportTemplate(CategoryRepository repo, CategoryFacade facade) {
        this.repo = repo;
        this.facade = facade;
    }

    public final int importFrom(Path path) throws Exception {
        String text = Files.readString(path, StandardCharsets.UTF_8);
        List<CategoryRow> rows = parse(text);
        int ok = 0;
        for (CategoryRow r : rows) {
            try {
                validate(r);
                CategoryType type = CategoryType.valueOf(r.getType().trim().toUpperCase());
                String name = r.getName().trim();

                if (r.getId() == null) {
                    facade.create(type, name);
                } else {
                    long id = r.getId();
                    repo.save(new Category(id, type, name));
                }
                ok++;
            } catch (Exception ex) {
                System.out.println("SKIP " + r + " -> " + ex.getMessage());
            }
        }
        return ok;
    }

    protected abstract List<CategoryRow> parse(String text) throws Exception;

    protected void validate(CategoryRow r) {
        if (r.getType() == null || r.getType().isBlank())
            throw new IllegalArgumentException("type required");
        String t = r.getType().trim().toUpperCase();
        if (!(t.equals("INCOME") || t.equals("EXPENSE")))
            throw new IllegalArgumentException("type must be INCOME or EXPENSE");
        if (r.getName() == null || r.getName().isBlank())
            throw new IllegalArgumentException("name required");
    }
}
