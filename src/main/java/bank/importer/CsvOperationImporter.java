package bank.importer;

import bank.operation.OperationFacade;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class CsvOperationImporter extends OperationImportTemplate {

    public CsvOperationImporter(OperationFacade operations) {
        super(operations);
    }

    @Override
    protected List<OperationRow> parse(String text) {
        List<OperationRow> out = new ArrayList<>();
        String[] lines = text.replace("\r", "").split("\n");
        if (lines.length == 0) return out;

        // заголовок
        String[] header = splitCsvLine(lines[0]);
        int idxType = indexOf(header, "type");
        int idxAcc  = indexOf(header, "accountId");
        int idxCat  = indexOf(header, "categoryId");
        int idxAmt  = indexOf(header, "amount");
        int idxDate = indexOf(header, "date");
        int idxDesc = indexOf(header, "description");

        if (idxType < 0 || idxAcc < 0 || idxCat < 0 || idxAmt < 0)
            throw new IllegalArgumentException("CSV must contain at least: type,accountId,categoryId,amount");

        for (int i = 1; i < lines.length; i++) {
            if (lines[i].isBlank()) continue;
            String[] cols = splitCsvLine(lines[i]);

            String type = get(cols, idxType);
            long accId  = parseLong(get(cols, idxAcc));
            long catId  = parseLong(get(cols, idxCat));
            double amt  = parseDouble(get(cols, idxAmt));
            String dateStr = (idxDate >= 0 ? get(cols, idxDate) : "");
            String desc    = (idxDesc >= 0 ? get(cols, idxDesc) : "");
            LocalDate date = (dateStr == null || dateStr.isBlank()) ? null : LocalDate.parse(dateStr.trim());

            out.add(new OperationRow(type, accId, catId, amt, date, desc));
        }
        return out;
    }

    private static int indexOf(String[] header, String key) {
        for (int i = 0; i < header.length; i++) {
            if (key.equalsIgnoreCase(header[i].trim())) return i;
        }
        return -1;
    }
    private static String get(String[] arr, int i) { return (i >= 0 && i < arr.length) ? arr[i] : ""; }
    private static long parseLong(String s) { return Long.parseLong(s.trim()); }
    private static double parseDouble(String s) { return Double.parseDouble(s.trim().replace(',', '.')); }

    private static String[] splitCsvLine(String line) {
        List<String> parts = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    cur.append('"'); i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (ch == ',' && !inQuotes) {
                parts.add(cur.toString().trim());
                cur.setLength(0);
            } else {
                cur.append(ch);
            }
        }
        parts.add(cur.toString().trim());
        for (int i = 0; i < parts.size(); i++) {
            String p = parts.get(i);
            if (p.length() >= 2 && p.startsWith("\"") && p.endsWith("\""))
                parts.set(i, p.substring(1, p.length()-1));
        }
        return parts.toArray(String[]::new);
    }
}
