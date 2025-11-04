package bank.export;

import bank.bank_account.BankAccountFacade;
import bank.category.CategoryFacade;
import bank.operation.OperationFacade;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.Yaml;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

@Service
public class ExportService {

    public enum Format { CSV, JSON, YAML }
    public enum Mode { APPEND, OVERWRITE, CREATE_NEW }

    private final BankAccountFacade accounts;
    private final CategoryFacade categories;
    private final OperationFacade operations;

    private final ObjectMapper mapper = new ObjectMapper();
    private final Yaml yaml;

    public ExportService(BankAccountFacade accounts,
                         CategoryFacade categories,
                         OperationFacade operations) {
        this.accounts = accounts;
        this.categories = categories;
        this.operations = operations;

        DumperOptions opt = new DumperOptions();
        opt.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
        opt.setPrettyFlow(true);
        this.yaml = new Yaml(opt);
    }


    public void exportAccounts(Format fmt, Path file, Mode mode) {
        String content = new CsvExportVisitor()
                .apply(acc -> accounts.list().forEach(acc::visit))
                .finishIf(fmt == Format.CSV);

        if (fmt == Format.JSON || fmt == Format.YAML) {
            var json = new JsonExportVisitor();
            accounts.list().forEach(json::visit);
            content = (fmt == Format.JSON) ? json.finish() : new YamlExportVisitorFromJson(json.finish(), yaml, mapper).finish();
        }

        writeWithMode(fmt, file, mode, content);
    }

    public void exportCategories(Format fmt, Path file, Mode mode) {
        String content = new CsvExportVisitor()
                .apply(exp -> categories.list().forEach(exp::visit))
                .finishIf(fmt == Format.CSV);

        if (fmt == Format.JSON || fmt == Format.YAML) {
            var json = new JsonExportVisitor();
            categories.list().forEach(json::visit);
            content = (fmt == Format.JSON) ? json.finish() : new YamlExportVisitorFromJson(json.finish(), yaml, mapper).finish();
        }

        writeWithMode(fmt, file, mode, content);
    }

    public void exportOperations(Format fmt, Path file, Mode mode) {
        String content = new CsvExportVisitor()
                .apply(exp -> operations.list().forEach(exp::visit))
                .finishIf(fmt == Format.CSV);

        if (fmt == Format.JSON || fmt == Format.YAML) {
            var json = new JsonExportVisitor();
            operations.list().forEach(json::visit);
            content = (fmt == Format.JSON) ? json.finish() : new YamlExportVisitorFromJson(json.finish(), yaml, mapper).finish();
        }

        writeWithMode(fmt, file, mode, content);
    }


    private void writeWithMode(Format fmt, Path file, Mode mode, String freshContent) {
        try {
            Path dir = file.getParent();
            if (dir != null) Files.createDirectories(dir);

            switch (mode) {
                case OVERWRITE -> {
                    Files.writeString(file, freshContent, StandardCharsets.UTF_8,
                            StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
                }
                case CREATE_NEW -> {
                    if (Files.exists(file)) {
                        throw new RuntimeException("Файл уже существует: " + file);
                    }
                    Files.writeString(file, freshContent, StandardCharsets.UTF_8,
                            StandardOpenOption.CREATE_NEW);
                }
                case APPEND -> {
                    if (!Files.exists(file) || Files.size(file) == 0) {
                        // нет файла — просто пишем целиком
                        Files.writeString(file, freshContent, StandardCharsets.UTF_8,
                                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
                        return;
                    }
                    switch (fmt) {
                        case CSV -> appendCsv(file, freshContent);
                        case JSON -> appendJson(file, freshContent);
                        case YAML -> appendYaml(file, freshContent);
                    }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Экспорт не удался: " + e.getMessage(), e);
        }
    }


    private void appendCsv(Path file, String freshContent) throws Exception {
        String rows = removeFirstLine(freshContent);
        if (rows.isBlank()) return;

        String existing = Files.readString(file, StandardCharsets.UTF_8);
        String toAppend = (existing.endsWith("\n") || existing.isEmpty()) ? rows : ("\n" + rows);
        Files.writeString(file, toAppend, StandardCharsets.UTF_8, StandardOpenOption.APPEND);
    }

    private static String removeFirstLine(String s) {
        int idx = s.indexOf('\n');
        if (idx < 0) return "";
        return s.substring(idx + 1);
    }


    private void appendJson(Path file, String freshContent) throws Exception {
        List<Map<String, Object>> oldList = readJsonArray(file);
        List<Map<String, Object>> newList = mapper.readValue(freshContent, new TypeReference<>(){});
        if (newList != null) oldList.addAll(newList);
        String merged = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(oldList);
        Files.writeString(file, merged, StandardCharsets.UTF_8,
                StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.CREATE);
    }

    private List<Map<String, Object>> readJsonArray(Path file) throws Exception {
        String raw = Files.readString(file, StandardCharsets.UTF_8).trim();
        if (raw.isEmpty()) return new ArrayList<>();
        var parsed = mapper.readValue(raw, new TypeReference<List<Map<String, Object>>>() {});
        return (parsed == null) ? new ArrayList<>() : parsed;
    }


    private void appendYaml(Path file, String freshContent) throws Exception {
        List<Object> oldList = readYamlArray(file);
        Object parsed = yaml.load(freshContent);
        List<?> newList = (parsed instanceof List<?>) ? (List<?>) parsed : Collections.emptyList();
        oldList.addAll(newList);
        String merged = yaml.dump(oldList);
        Files.writeString(file, merged, StandardCharsets.UTF_8,
                StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.CREATE);
    }

    private List<Object> readYamlArray(Path file) throws Exception {
        String raw = Files.readString(file, StandardCharsets.UTF_8).trim();
        if (raw.isEmpty()) return new ArrayList<>();
        Object parsed = yaml.load(raw);
        if (parsed == null) return new ArrayList<>();
        if (!(parsed instanceof List<?> l)) {
            throw new RuntimeException("Ожидался YAML-массив (список), но в файле другая структура");
        }
        return new ArrayList<>(l);
    }


    private static class CsvExportVisitor {
        private ExportVisitor delegate;

        CsvExportVisitor apply(java.util.function.Consumer<ExportVisitor> feeder) {
            delegate = new CsvExportVisitorImpl();
            feeder.accept(delegate);
            return this;
        }

        String finishIf(boolean csv) {
            return csv ? delegate.finish() : "";
        }
    }

    private static class CsvExportVisitorImpl implements ExportVisitor {
        private enum Kind { NONE, ACC, CAT, OP }
        private final StringBuilder sb = new StringBuilder();
        private Kind kind = Kind.NONE;
        private boolean headerPrinted = false;

        @Override public void visit(bank.bank_account.BankAccount a) {
            ensure(Kind.ACC);
            if (!headerPrinted) { sb.append("id,name,balance\n"); headerPrinted = true; }
            sb.append(a.getId()).append(',')
                    .append(csv(a.getName())).append(',')
                    .append(String.format(Locale.ROOT, "%.2f", a.getBalance()))
                    .append('\n');
        }
        @Override public void visit(bank.category.Category c) {
            ensure(Kind.CAT);
            if (!headerPrinted) { sb.append("id,type,name\n"); headerPrinted = true; }
            sb.append(c.getId()).append(',')
                    .append(c.getType().name()).append(',')
                    .append(csv(c.getName()))
                    .append('\n');
        }
        @Override public void visit(bank.operation.Operation o) {
            ensure(Kind.OP);
            if (!headerPrinted) { sb.append("id,type,bankAccountId,categoryId,amount,date,description\n"); headerPrinted = true; }
            sb.append(o.getId()).append(',')
                    .append(o.getType().name()).append(',')
                    .append(o.getBankAccountId()).append(',')
                    .append(o.getCategoryId()).append(',')
                    .append(String.format(Locale.ROOT, "%.2f", o.getAmount())).append(',')
                    .append(o.getDate()).append(',')
                    .append(csv(o.getDescription()))
                    .append('\n');
        }
        @Override public String finish() { return sb.toString(); }

        private void ensure(Kind k) {
            if (kind == Kind.NONE) { kind = k; return; }
            if (kind != k) throw new IllegalStateException("Нельзя смешивать сущности в один CSV");
        }
        private static String csv(String s) {
            if (s == null) return "";
            boolean needQuotes = s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r");
            String v = s.replace("\"", "\"\"");
            return needQuotes ? "\"" + v + "\"" : v;
        }
    }

    private static class YamlExportVisitorFromJson {
        private final String jsonArray;
        private final Yaml yaml;
        private final ObjectMapper mapper;

        YamlExportVisitorFromJson(String jsonArray, Yaml yaml, ObjectMapper mapper) {
            this.jsonArray = jsonArray;
            this.yaml = yaml;
            this.mapper = mapper;
        }

        String finish() {
            try {
                List<Map<String, Object>> list =
                        mapper.readValue(jsonArray, new TypeReference<List<Map<String, Object>>>() {});
                return yaml.dump(list);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }
}
