package bank.importer;

import bank.bank_account.BankAccountFacade;
import bank.bank_account.BankAccountRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class JsonAccountImporter extends AccountImportTemplate {
    private final ObjectMapper mapper = new ObjectMapper();

    public JsonAccountImporter(BankAccountRepository repo, BankAccountFacade facade) {
        super(repo, facade);
    }

    @Override
    protected List<AccountRow> parse(String text) throws Exception {
        List<Map<String, Object>> raw = mapper.readValue(text, new TypeReference<>() {});
        List<AccountRow> out = new ArrayList<>();
        for (Map<String, Object> m : raw) {
            Long id = asLongObj(m.get("id"));
            String name = str(m.get("name"));
            Double bal = asDoubleObj(m.get("balance"));
            out.add(new AccountRow(id, name, bal));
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
