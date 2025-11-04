package bank.importer;

import bank.bank_account.BankAccountFacade;
import bank.bank_account.BankAccountRepository;
import org.springframework.stereotype.Component;
import org.yaml.snakeyaml.Yaml;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class YamlAccountImporter extends AccountImportTemplate {
    private final Yaml yaml = new Yaml();

    public YamlAccountImporter(BankAccountRepository repo, BankAccountFacade facade) {
        super(repo, facade);
    }

    @Override
    protected List<AccountRow> parse(String text) {
        Object data = yaml.load(text);
        List<AccountRow> out = new ArrayList<>();
        if (data instanceof List<?> list) {
            for (Object el : list) {
                if (!(el instanceof Map<?, ?> m)) continue;
                Long id = asLongObj(m.get("id"));
                String name = str(m.get("name"));
                Double bal = asDoubleObj(m.get("balance"));
                out.add(new AccountRow(id, name, bal));
            }
        }
        return out;
    }

    private static String str(Object o) { return o == null ? null : String.valueOf(o); }
    private static Long asLongObj(Object o) { return (o == null) ? null : ((o instanceof Number n) ? n.longValue() : Long.parseLong(str(o))); }
    private static Double asDoubleObj(Object o) {
        if (o == null) return null;
        if (o instanceof Number n) return n.doubleValue();
        return Double.parseDouble(str(o).replace(',', '.'));
    }
}
