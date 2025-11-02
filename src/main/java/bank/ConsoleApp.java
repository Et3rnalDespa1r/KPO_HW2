package bank;

import bank.app.Commands;
import bank.app.acc.CreateAccountCmd;
import bank.app.acc.DepositCmd;
import bank.app.acc.WithdrawCmd;
import bank.app.acc.RenameAccountCmd;
import bank.app.cat.CreateCategoryCmd;
import bank.app.cat.RenameCategoryCmd;
import bank.app.op.CreateOperationCmd;
import bank.app.op.DeleteOperationCmd;

import bank.bank_account.BankAccount;
import bank.bank_account.BankAccountFacade;
import bank.category.Category;
import bank.category.CategoryFacade;
import bank.category.CategoryType;
import bank.operation.Operation;
import bank.operation.OperationFacade;
import bank.operation.OperationType;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

@Component
public class ConsoleApp implements CommandLineRunner {

    private final BankAccountFacade accounts;
    private final CategoryFacade categories;
    private final OperationFacade operations;
    private final Scanner in = new Scanner(System.in);

    public ConsoleApp(BankAccountFacade accounts,
                      CategoryFacade categories,
                      OperationFacade operations) {
        this.accounts = accounts;
        this.categories = categories;
        this.operations = operations;
    }

    @Override
    public void run(String... args) {
        while (true) {
            printMainMenu();
            int pick = readInt("Выберите пункт: ");
            switch (pick) {
                case 1 -> accountsMenu();
                case 2 -> categoriesMenu();
                case 3 -> operationsMenu();
                case 0 -> {
                    System.out.println("Пока!");
                    return;
                }
                default -> System.out.println("Нет такого пункта.");
            }
        }
    }

    private void accountsMenu() {
        while (true) {
            System.out.println("\n=== Счета ===");
            System.out.println("1. Создать счёт");
            System.out.println("2. Пополнить");
            System.out.println("3. Списать");
            System.out.println("4. Переименовать");
            System.out.println("5. Показать все");
            System.out.println("6. Удалить");
            System.out.println("9. Назад");
            System.out.println("0. Выход");
            int pick = readInt("Выберите пункт: ");
            try {
                switch (pick) {
                    case 1 -> {
                        String name = readLine("Название счёта: ");
                        double bal = readDouble("Начальный баланс: ");
                        var a = Commands.run(new CreateAccountCmd(accounts, name, bal));
                        if (a != null) System.out.println("OK: " + fmt(a));
                    }
                    case 2 -> {
                        long id = readLong("ID счёта: ");
                        double amt = readDouble("Сумма пополнения: ");
                        var a = Commands.run(new DepositCmd(accounts, id, amt));
                        if (a != null) System.out.println("OK: " + fmt(a));
                    }
                    case 3 -> {
                        long id = readLong("ID счёта: ");
                        double amt = readDouble("Сумма списания: ");
                        var a = Commands.run(new WithdrawCmd(accounts, id, amt));
                        if (a != null) System.out.println("OK: " + fmt(a));
                    }
                    case 4 -> {
                        long id = readLong("ID счёта: ");
                        String newName = readLine("Новое название: ");
                        var a = Commands.run(new RenameAccountCmd(accounts, id, newName));
                        if (a != null) System.out.println("OK: " + fmt(a));
                    }
                    case 5 -> {
                        List<BankAccount> list = accounts.list();
                        if (list.isEmpty()) System.out.println("(список пуст)");
                        else list.forEach(x -> System.out.println(fmt(x)));
                    }
                    case 6 -> {
                        long id = readLong("ID счёта: ");
                        accounts.delete(id);
                        System.out.println("Удалено");
                    }
                    case 9 -> { return; }
                    case 0 -> { System.out.println("Пока!"); System.exit(0); }
                    default -> System.out.println("Нет такого пункта.");
                }
            } catch (Exception e) {
                System.out.println("ОШИБКА: " + e.getMessage());
            }
        }
    }

    private void categoriesMenu() {
        while (true) {
            System.out.println("\n=== Категории ===");
            System.out.println("1. Создать");
            System.out.println("2. Переименовать");
            System.out.println("3. Показать все");
            System.out.println("4. Удалить");
            System.out.println("9. Назад");
            System.out.println("0. Выход");
            int pick = readInt("Выберите пункт: ");
            try {
                switch (pick) {
                    case 1 -> {
                        CategoryType t = pickCategoryType();
                        String name = readLine("Название: ");
                        var c = Commands.run(new CreateCategoryCmd(categories, t, name));
                        if (c != null) System.out.println("OK: " + fmt(c));
                    }
                    case 2 -> {
                        long id = readLong("ID категории: ");
                        String newName = readLine("Новое название: ");
                        var c = Commands.run(new RenameCategoryCmd(categories, id, newName));
                        if (c != null) System.out.println("OK: " + fmt(c));
                    }
                    case 3 -> {
                        List<Category> list = categories.list();
                        if (list.isEmpty()) System.out.println("(список пуст)");
                        else list.forEach(x -> System.out.println(fmt(x)));
                    }
                    case 4 -> {
                        long id = readLong("ID категории: ");
                        categories.delete(id);
                        System.out.println("Удалено");
                    }
                    case 9 -> { return; }
                    case 0 -> { System.out.println("Пока!"); System.exit(0); }
                    default -> System.out.println("Нет такого пункта.");
                }
            } catch (Exception e) {
                System.out.println("ОШИБКА: " + e.getMessage());
            }
        }
    }

    private void operationsMenu() {
        while (true) {
            System.out.println("\n=== Операции ===");
            System.out.println("1. Создать операцию");
            System.out.println("2. Показать все операции");
            System.out.println("3. Показать по счёту");
            System.out.println("4. Показать по категории");
            System.out.println("5. Удалить операцию");
            System.out.println("9. Назад");
            System.out.println("0. Выход");
            int pick = readInt("Выберите пункт: ");
            try {
                switch (pick) {
                    case 1 -> createOperation();
                    case 2 -> {
                        List<Operation> list = operations.list();
                        if (list.isEmpty()) System.out.println("(список пуст)");
                        else list.forEach(x -> System.out.println(fmt(x)));
                    }
                    case 3 -> {
                        long accId = readLong("ID счёта: ");
                        List<Operation> list = operations.listByAccount(accId);
                        if (list.isEmpty()) System.out.println("(список пуст)");
                        else list.forEach(x -> System.out.println(fmt(x)));
                    }
                    case 4 -> {
                        long catId = readLong("ID категории: ");
                        List<Operation> list = operations.listByCategory(catId);
                        if (list.isEmpty()) System.out.println("(список пуст)");
                        else list.forEach(x -> System.out.println(fmt(x)));
                    }
                    case 5 -> {
                        long id = readLong("ID операции: ");
                        Commands.run(new DeleteOperationCmd(operations, id)); // фасад сам откатит баланс
                        System.out.println("Удалено (баланс откатан)");
                    }
                    case 9 -> { return; }
                    case 0 -> { System.out.println("Пока!"); System.exit(0); }
                    default -> System.out.println("Нет такого пункта.");
                }
            } catch (Exception e) {
                System.out.println("ОШИБКА: " + e.getMessage());
            }
        }
    }

    private void createOperation() {
        OperationType type = pickOperationType();
        long accId = readLong("ID счёта: ");
        long catId = readLong("ID категории: ");
        double amount = readDouble("Сумма (> 0): ");
        LocalDate date = readDateOrToday("Дата (YYYY-MM-DD, Enter = сегодня): ");
        String desc = readOptional("Описание (опционально): ");

        var op = Commands.run(new CreateOperationCmd(operations, type, accId, catId, amount, date, desc));
        if (op != null) System.out.println("OK: " + fmt(op));
    }

    // ====== В С П О М О Г А Т Е Л Ь Н О Е ======
    private void printMainMenu() {
        System.out.println("\n=== Консоль «Бюджет» ===");
        System.out.println("1. Счета");
        System.out.println("2. Категории");
        System.out.println("3. Операции");
        System.out.println("0. Выход");
    }

    private CategoryType pickCategoryType() {
        while (true) {
            System.out.println("Тип категории:");
            System.out.println("1. INCOME (доход)");
            System.out.println("2. EXPENSE (расход)");
            int t = readInt("Выберите 1/2: ");
            if (t == 1) return CategoryType.INCOME;
            if (t == 2) return CategoryType.EXPENSE;
            System.out.println("Нужно 1 или 2.");
        }
    }

    private OperationType pickOperationType() {
        while (true) {
            System.out.println("Тип операции:");
            System.out.println("1. INCOME (доход)");
            System.out.println("2. EXPENSE (расход)");
            int t = readInt("Выберите 1/2: ");
            if (t == 1) return OperationType.INCOME;
            if (t == 2) return OperationType.EXPENSE;
            System.out.println("Нужно 1 или 2.");
        }
    }

    private String fmt(BankAccount a) {
        return "Счёт{id=%d, name='%s', balance=%.2f}".formatted(a.getId(), a.getName(), a.getBalance());
    }
    private String fmt(Category c) {
        return "Категория{id=%d, type=%s, name='%s'}".formatted(c.getId(), c.getType(), c.getName());
    }
    private String fmt(Operation o) {
        String d = (o.getDescription() == null || o.getDescription().isBlank()) ? "-" : o.getDescription();
        return "Операция{id=%d, type=%s, accId=%d, catId=%d, amount=%.2f, date=%s, desc='%s'}"
                .formatted(o.getId(), o.getType(), o.getBankAccountId(), o.getCategoryId(), o.getAmount(), o.getDate(), d);
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = in.nextLine();
            try {
                return Integer.parseInt(s.trim());
            } catch (NumberFormatException e) {
                System.out.println("Это не целое число. Повторите.");
            }
        }
    }

    private long readLong(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = in.nextLine();
            try {
                return Long.parseLong(s.trim());
            } catch (NumberFormatException e) {
                System.out.println("Это не целое число. Повторите.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = in.nextLine().trim().replace(',', '.');
            try {
                double v = Double.parseDouble(s);
                if (!Double.isFinite(v)) throw new NumberFormatException();
                if (v <= 0.0) { System.out.println("Должно быть > 0."); continue; }
                return v;
            } catch (NumberFormatException e) {
                System.out.println("Это не число. Пример: 1000.50");
            }
        }
    }

    private String readLine(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = in.nextLine();
            if (s != null && !s.isBlank())
                return s.strip();
            System.out.println("Пустое значение нельзя. Повторите.");
        }
    }

    private String readOptional(String prompt) {
        System.out.print(prompt);
        String s = in.nextLine();
        return (s == null) ? "" : s.strip();
    }

    private LocalDate readDateOrToday(String prompt) {
        System.out.print(prompt);
        String s = in.nextLine().trim();
        if (s.isEmpty()) return LocalDate.now();
        try {
            return LocalDate.parse(s);
        } catch (Exception e) {
            System.out.println("Неверная дата. Использую сегодняшнюю.");
            return LocalDate.now();
        }
    }
}
