package bank.importer;

import bank.category.CategoryFacade;
import bank.category.CategoryRepository;
import org.springframework.stereotype.Component;
import org.yaml.snakeyaml.Yaml;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class YamlCategoryImporter extends CategoryImportTemplate {
    private final Yaml yaml = new Yaml();

    public YamlCategoryImporter(CategoryRepository repo, CategoryFacade facade) {
        super(repo, facade);
    }

    @Override
    protected List<CategoryRow> parse(String text) {
        Object data = yaml.load(text);
        List<CategoryRow> out = new ArrayList<>();
        if (data instanceof List<?> list) {
            for (Object el : list) {
                if (!(el instanceof Map<?, ?> m)) continue;
                Long id = asLongObj(m.get("id"));
                String type = str(m.get("type"));
                String name = str(m.get("name"));
                out.add(new CategoryRow(id, type, name));
            }
        }
        return out;
    }

    private static String str(Object o) { return o == null ? null : String.valueOf(o); }
    private static Long asLongObj(Object o) { return (o == null) ? null : ((o instanceof Number n) ? n.longValue() : Long.parseLong(str(o))); }
}
