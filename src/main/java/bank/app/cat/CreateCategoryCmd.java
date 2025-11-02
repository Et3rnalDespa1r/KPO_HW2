package bank.app.cat;

import bank.app.Command;
import bank.category.Category;
import bank.category.CategoryFacade;
import bank.category.CategoryType;

public class CreateCategoryCmd implements Command<Category> {
    private final CategoryFacade facade;
    private final CategoryType type;
    private final String name;

    public CreateCategoryCmd(CategoryFacade facade, CategoryType type, String name) {
        this.facade = facade; this.type = type; this.name = name;
    }

    @Override public String name() { return "cat.create"; }

    @Override public Category execute() { return facade.create(type, name); }
}
