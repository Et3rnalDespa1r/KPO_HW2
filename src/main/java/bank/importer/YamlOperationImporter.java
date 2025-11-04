package bank.importer;

import bank.operation.OperationFacade;
import org.yaml.snakeyaml.Yaml;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class YamlOperationImporter extends OperationImportTemplate {

    private final Yaml yaml = new Yaml();

    public YamlOperationImporter(OperationFacade operations) {
        super(operations);
    }

    @Override
    protected List<OperationRow> parse(String text) {
        Object data = yaml.load(text);
        if (data == null) return List.of();

        List<OperationRow> out = new ArrayList<>();
        if (data instanceof List<?> list) {
            for (Object el : list) {
                if (!(el instanceof Map<?, ?> m)) continue;
                String type = str(m.get("type"));
                long accId  = asLong(m.get("accountId"));
                long catId  = asLong(m.get("categoryId"));
                double amt  = asDouble(m.get("amount"));
                String date = str(m.get("date"));
                String desc = str(m.get("description"));
                out.add(new OperationRow(type, accId, catId, amt,
                        (date == null || date.isBlank()) ? null : LocalDate.parse(date), desc));
            }
        }
        return out;
    }

    private static String str(Object o) { return o == null ? null : String.valueOf(o); }
    private static long asLong(Object o) { return (o instanceof Number n) ? n.longValue() : Long.parseLong(str(o)); }
    private static double asDouble(Object o) {
        if (o instanceof Number n) return n.doubleValue();
        return Double.parseDouble(str(o).replace(',', '.'));
    }
}
