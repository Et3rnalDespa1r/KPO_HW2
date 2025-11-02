package bank.app.cat;

import bank.app.Command;
import bank.category.Category;
import bank.category.CategoryFacade;

public class RenameCategoryCmd implements Command<Category> {
    private final CategoryFacade facade;
    private final long id;
    private final String newName;

    public RenameCategoryCmd(CategoryFacade facade, long id, String newName) {
        this.facade = facade; this.id = id; this.newName = newName;
    }

    @Override public String name() { return "cat.rename#" + id; }

    @Override public Category execute() { return facade.rename(id, newName); }
}
