package bank.importer;

import bank.category.CategoryFacade;
import bank.category.CategoryRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class JsonCategoryImporter extends CategoryImportTemplate {
    private final ObjectMapper mapper = new ObjectMapper();

    public JsonCategoryImporter(CategoryRepository repo, CategoryFacade facade) {
        super(repo, facade);
    }

    @Override
    protected List<CategoryRow> parse(String text) throws Exception {
        List<Map<String, Object>> raw = mapper.readValue(text, new TypeReference<>() {});
        List<CategoryRow> out = new ArrayList<>();
        for (Map<String, Object> m : raw) {
            Long id = asLongObj(m.get("id"));
            String type = str(m.get("type"));
            String name = str(m.get("name"));
            out.add(new CategoryRow(id, type, name));
        }
        return out;
    }

    private static String str(Object o) { return o == null ? null : String.valueOf(o); }
    private static Long asLongObj(Object o) { return (o == null) ? null : ((o instanceof Number n) ? n.longValue() : Long.parseLong(str(o))); }
}
