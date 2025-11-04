package bank.export;

import bank.bank_account.BankAccount;
import bank.category.Category;
import bank.operation.Operation;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.Yaml;

import java.time.format.DateTimeFormatter;
import java.util.*;

public class YamlExportVisitor implements ExportVisitor {

    private enum Kind { NONE, ACC, CAT, OP }
    private Kind kind = Kind.NONE;
    private final List<Map<String, Object>> rows = new ArrayList<>();
    private final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE;

    @Override public void visit(BankAccount a) {
        ensureKind(Kind.ACC);
        rows.add(Map.of(
                "id", a.getId(),
                "name", a.getName(),
                "balance", a.getBalance()
        ));
    }

    @Override public void visit(Category c) {
        ensureKind(Kind.CAT);
        rows.add(Map.of(
                "id", c.getId(),
                "type", c.getType().name(),
                "name", c.getName()
        ));
    }

    @Override public void visit(Operation o) {
        ensureKind(Kind.OP);
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", o.getId());
        m.put("type", o.getType().name());
        m.put("bankAccountId", o.getBankAccountId());
        m.put("categoryId", o.getCategoryId());
        m.put("amount", o.getAmount());
        m.put("date", o.getDate().format(ISO));
        if (o.getDescription() != null && !o.getDescription().isBlank())
            m.put("description", o.getDescription());
        rows.add(m);
    }

    @Override public String finish() {
        DumperOptions opt = new DumperOptions();
        opt.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
        opt.setPrettyFlow(true);
        Yaml yaml = new Yaml(opt);
        return yaml.dump(rows);
    }

    private void ensureKind(Kind k) {
        if (kind == Kind.NONE) { kind = k; return; }
        if (kind != k) throw new IllegalStateException("Смешанный экспорт разных сущностей в один YAML");
    }
}
