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

import bank.importer.CsvOperationImporter;
import bank.importer.JsonOperationImporter;
import bank.importer.YamlOperationImporter;

import bank.importer.CsvAccountImporter;
import bank.importer.JsonAccountImporter;
import bank.importer.YamlAccountImporter;

import bank.importer.CsvCategoryImporter;
import bank.importer.JsonCategoryImporter;
import bank.importer.YamlCategoryImporter;

import bank.export.ExportService;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

@Component
public class ConsoleApp implements CommandLineRunner {

    private final BankAccountFacade accounts;
    private final CategoryFacade categories;
    private final OperationFacade operations;

    private final CsvOperationImporter csvOpImporter;
    private final JsonOperationImporter jsonOpImporter;
    private final YamlOperationImporter yamlOpImporter;

    private final CsvAccountImporter csvAccImporter;
    private final JsonAccountImporter jsonAccImporter;
    private final YamlAccountImporter yamlAccImporter;

    private final CsvCategoryImporter csvCatImporter;
    private final JsonCategoryImporter jsonCatImporter;
    private final YamlCategoryImporter yamlCatImporter;

    private final ExportService export;

    private final Scanner in = new Scanner(System.in);

    public ConsoleApp(BankAccountFacade accounts,
                      CategoryFacade categories,
                      OperationFacade operations,
                      CsvOperationImporter csvOpImporter,
                      JsonOperationImporter jsonOpImporter,
                      YamlOperationImporter yamlOpImporter,
                      CsvAccountImporter csvAccImporter,
                      JsonAccountImporter jsonAccImporter,
                      YamlAccountImporter yamlAccImporter,
                      CsvCategoryImporter csvCatImporter,
                      JsonCategoryImporter jsonCatImporter,
                      YamlCategoryImporter yamlCatImporter,
                      ExportService export) {
        this.accounts = accounts;
        this.categories = categories;
        this.operations = operations;

        this.csvOpImporter = csvOpImporter;
        this.jsonOpImporter = jsonOpImporter;
        this.yamlOpImporter = yamlOpImporter;

        this.csvAccImporter = csvAccImporter;
        this.jsonAccImporter = jsonAccImporter;
        this.yamlAccImporter = yamlAccImporter;

        this.csvCatImporter = csvCatImporter;
        this.jsonCatImporter = jsonCatImporter;
        this.yamlCatImporter = yamlCatImporter;

        this.export = export;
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
                case 0 -> { System.out.println("Пока!"); return; }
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
            System.out.println("7. Импорт счетов (CSV/JSON/YAML)");
            System.out.println("8. Экспорт счетов (CSV/JSON/YAML) — с режимом");
            System.out.println("9. Назад");
            System.out.println("0. Выход");
            int pick = readInt("Выберите пункт: ");
            try {
                switch (pick) {
                    case 1 -> {
                        String name = readLine("Название счёта: ");
                        double bal = readNonNegativeDouble("Начальный баланс (>= 0): ");
                        BankAccount a = Commands.run(new CreateAccountCmd(accounts, name, bal));
                        if (a != null) System.out.println("OK: " + fmt(a));
                    }
                    case 2 -> {
                        long id = readLong("ID счёта: ");
                        double amt = readPositiveDouble("Сумма пополнения (> 0): ");
                        BankAccount a = Commands.run(new DepositCmd(accounts, id, amt));
                        if (a != null) System.out.println("OK: " + fmt(a));
                    }
                    case 3 -> {
                        long id = readLong("ID счёта: ");
                        double amt = readPositiveDouble("Сумма списания (> 0): ");
                        BankAccount a = Commands.run(new WithdrawCmd(accounts, id, amt));
                        if (a != null) System.out.println("OK: " + fmt(a));
                    }
                    case 4 -> {
                        long id = readLong("ID счёта: ");
                        String newName = readLine("Новое название: ");
                        BankAccount a = Commands.run(new RenameAccountCmd(accounts, id, newName));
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
                    case 7 -> importAccounts();
                    case 8 -> exportAccounts();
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
            System.out.println("5. Импорт категорий (CSV/JSON/YAML)");
            System.out.println("6. Экспорт категорий (CSV/JSON/YAML) — с режимом");
            System.out.println("9. Назад");
            System.out.println("0. Выход");
            int pick = readInt("Выберите пункт: ");
            try {
                switch (pick) {
                    case 1 -> {
                        CategoryType t = pickCategoryType();
                        String name = readLine("Название: ");
                        Category c = Commands.run(new CreateCategoryCmd(categories, t, name));
                        if (c != null) System.out.println("OK: " + fmt(c));
                    }
                    case 2 -> {
                        long id = readLong("ID категории: ");
                        String newName = readLine("Новое название: ");
                        Category c = Commands.run(new RenameCategoryCmd(categories, id, newName));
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
                    case 5 -> importCategories();
                    case 6 -> exportCategories();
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
            System.out.println("6. Импорт операций (CSV/JSON/YAML)");
            System.out.println("7. Экспорт операций (CSV/JSON/YAML) — с режимом");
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
                        Commands.run(new DeleteOperationCmd(operations, id));
                        System.out.println("Удалено (баланс откатан)");
                    }
                    case 6 -> importOperations();
                    case 7 -> exportOperations();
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
        double amount = readPositiveDouble("Сумма (> 0): ");
        LocalDate date = readDateOrToday("Дата (YYYY-MM-DD, Enter = сегодня): ");
        String desc = readOptional("Описание (опционально): ");
        Operation op = Commands.run(new CreateOperationCmd(operations, type, accId, catId, amount, date, desc));
        if (op != null) System.out.println("OK: " + fmt(op));
    }

    private void importAccounts() {
        ExportService.Format fmt = pickExportFormat();
        Path path = askPathForFormat("Путь к файлу: ", fmt);
        try {
            int imported = switch (fmt) {
                case CSV -> csvAccImporter.importFrom(path);
                case JSON -> jsonAccImporter.importFrom(path);
                case YAML -> yamlAccImporter.importFrom(path);
            };
            System.out.println("Импортировано счетов: " + imported);
        } catch (Exception e) {
            System.out.println("ОШИБКА импорта счетов: " + e.getMessage());
        }
    }

    private void importCategories() {
        ExportService.Format fmt = pickExportFormat();
        Path path = askPathForFormat("Путь к файлу: ", fmt);
        try {
            int imported = switch (fmt) {
                case CSV -> csvCatImporter.importFrom(path);
                case JSON -> jsonCatImporter.importFrom(path);
                case YAML -> yamlCatImporter.importFrom(path);
            };
            System.out.println("Импортировано категорий: " + imported);
        } catch (Exception e) {
            System.out.println("ОШИБКА импорта категорий: " + e.getMessage());
        }
    }

    private void importOperations() {
        ExportService.Format fmt = pickExportFormat();
        Path path = askPathForFormat("Путь к файлу: ", fmt);
        try {
            int imported = switch (fmt) {
                case CSV -> csvOpImporter.importFrom(path);
                case JSON -> jsonOpImporter.importFrom(path);
                case YAML -> yamlOpImporter.importFrom(path);
            };
            System.out.println("Импортировано операций: " + imported);
        } catch (Exception e) {
            System.out.println("ОШИБКА импорта операций: " + e.getMessage());
        }
    }

    // ====== Э К С П О Р Т ======
    private void exportAccounts() {
        var fmt = pickExportFormat();
        var mode = pickExportMode();
        Path file = askPathForFormat("Путь к файлу (напр. exports/accounts.csv): ", fmt);
        try {
            export.exportAccounts(fmt, file, mode);
            System.out.println("Экспорт счетов: OK -> " + file);
        } catch (Exception e) {
            System.out.println("ОШИБКА экспорта счетов: " + e.getMessage());
        }
    }

    private void exportCategories() {
        var fmt = pickExportFormat();
        var mode = pickExportMode();
        Path file = askPathForFormat("Путь к файлу (напр. exports/categories.yaml): ", fmt);
        try {
            export.exportCategories(fmt, file, mode);
            System.out.println("Экспорт категорий: OK -> " + file);
        } catch (Exception e) {
            System.out.println("ОШИБКА экспорта категорий: " + e.getMessage());
        }
    }

    private void exportOperations() {
        var fmt = pickExportFormat();
        var mode = pickExportMode();
        Path file = askPathForFormat("Путь к файлу (напр. exports/operations.json): ", fmt);
        try {
            export.exportOperations(fmt, file, mode);
            System.out.println("Экспорт операций: OK -> " + file);
        } catch (Exception e) {
            System.out.println("ОШИБКА экспорта операций: " + e.getMessage());
        }
    }

    private ExportService.Format pickExportFormat() {
        while (true) {
            System.out.println("Формат файла:\n1. CSV\n2. JSON\n3. YAML");
            int t = readInt("Выберите 1/2/3: ");
            switch (t) {
                case 1: return ExportService.Format.CSV;
                case 2: return ExportService.Format.JSON;
                case 3: return ExportService.Format.YAML;
                default: System.out.println("Нет такого формата.");
            }
        }
    }

    private ExportService.Mode pickExportMode() {
        while (true) {
            System.out.println("Режим экспорта:");
            System.out.println("1. Добавить в существующий файл (append)");
            System.out.println("2. Перезаписать файл (overwrite)");
            System.out.println("3. Создать новый файл (ошибка, если уже есть)");
            int t = readInt("Выберите 1/2/3: ");
            switch (t) {
                case 1: return ExportService.Mode.APPEND;
                case 2: return ExportService.Mode.OVERWRITE;
                case 3: return ExportService.Mode.CREATE_NEW;
                default: System.out.println("Нет такого варианта.");
            }
        }
    }

    private ExportService.Format inferByExtension(Path path) {
        String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
        if (name.endsWith(".csv")) return ExportService.Format.CSV;
        if (name.endsWith(".json")) return ExportService.Format.JSON;
        if (name.endsWith(".yaml") || name.endsWith(".yml")) return ExportService.Format.YAML;
        return null;
    }

    private String extFor(ExportService.Format f) {
        return switch (f) {
            case CSV -> "csv";
            case JSON -> "json";
            case YAML -> "yaml";
        };
    }

    private Path replaceExtension(Path path, String newExt) {
        String name = path.getFileName().toString();
        int dot = name.lastIndexOf('.');
        String base = (dot >= 0 ? name.substring(0, dot) : name);
        Path parent = path.getParent();
        return (parent == null) ? Path.of(base + "." + newExt) : parent.resolve(base + "." + newExt);
    }

    private Path askPathForFormat(String prompt, ExportService.Format expected) {
        while (true) {
            String raw = readLine(prompt);
            Path path = Path.of(raw);
            var inferred = inferByExtension(path);

            if (inferred == null) {
                System.out.println("Не удалось определить формат по расширению. Используйте .csv / .json / .yaml");
                continue;
            }
            if (inferred != expected) {
                System.out.println("Несовпадение форматов: выбран " + expected + ", а по расширению файла — " + inferred + ".");
                String fix = readOptional("Исправить расширение на '." + extFor(expected) + "'? (y/n): ");
                if (fix.equalsIgnoreCase("y") || fix.equalsIgnoreCase("yes")
                        || fix.equalsIgnoreCase("д") || fix.equalsIgnoreCase("да")) {
                    path = replaceExtension(path, extFor(expected));
                    System.out.println("Использую: " + path);
                    return path;
                } else {
                    System.out.println("Введите путь заново.");
                    continue;
                }
            }
            return path;
        }
    }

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

    private double readPositiveDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = in.nextLine().trim().replace(',', '.');
            try {
                double v = Double.parseDouble(s);
                if (!Double.isFinite(v) || v <= 0.0) {
                    System.out.println("Должно быть > 0. Пример: 1000.50");
                    continue;
                }
                return v;
            } catch (NumberFormatException e) {
                System.out.println("Это не число. Пример: 1000.50");
            }
        }
    }

    private double readNonNegativeDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = in.nextLine().trim().replace(',', '.');
            try {
                double v = Double.parseDouble(s);
                if (!Double.isFinite(v) || v < 0.0) {
                    System.out.println("Должно быть >= 0. Пример: 0 или 12500.75");
                    continue;
                }
                return v;
            } catch (NumberFormatException e) {
                System.out.println("Это не число. Пример: 12500.75");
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
