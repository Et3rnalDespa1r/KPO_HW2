package bank.importer;

import bank.bank_account.BankAccountFacade;
import bank.bank_account.BankAccountRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class CsvAccountImporter extends AccountImportTemplate {

    public CsvAccountImporter(BankAccountRepository repo, BankAccountFacade facade) {
        super(repo, facade);
    }

    @Override
    protected List<AccountRow> parse(String text) {
        List<AccountRow> out = new ArrayList<>();
        String[] lines = text.replace("\r", "").split("\n");
        if (lines.length == 0) return out;

        String[] header = splitCsvLine(lines[0]);
        int idxId   = indexOf(header, "id");
        int idxName = indexOf(header, "name");
        int idxBal  = indexOf(header, "balance");

        if (idxName < 0 || idxBal < 0)
            throw new IllegalArgumentException("CSV must contain columns: name,balance (id optional)");

        for (int i = 1; i < lines.length; i++) {
            if (lines[i].isBlank()) continue;
            String[] cols = splitCsvLine(lines[i]);
            Long id = (idxId >= 0 && get(cols, idxId) != null && !get(cols, idxId).isBlank())
                    ? Long.parseLong(get(cols, idxId).trim()) : null;
            String name = get(cols, idxName);
            Double bal = Double.parseDouble(get(cols, idxBal).trim().replace(',', '.'));
            out.add(new AccountRow(id, name, bal));
        }
        return out;
    }

    private static int indexOf(String[] header, String key) {
        for (int i = 0; i < header.length; i++)
            if (key.equalsIgnoreCase(header[i].trim())) return i;
        return -1;
    }
    private static String get(String[] arr, int i) { return (i >= 0 && i < arr.length) ? arr[i] : ""; }

    private static String[] splitCsvLine(String line) {
        List<String> parts = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') { cur.append('"'); i++; }
                else { inQuotes = !inQuotes; }
            } else if (ch == ',' && !inQuotes) {
                parts.add(cur.toString().trim()); cur.setLength(0);
            } else { cur.append(ch); }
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
