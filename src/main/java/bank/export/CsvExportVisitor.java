package bank.export;

import bank.bank_account.BankAccount;
import bank.category.Category;
import bank.operation.Operation;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class CsvExportVisitor implements ExportVisitor {

    private enum Kind { NONE, ACC, CAT, OP }
    private final StringBuilder sb = new StringBuilder();
    private Kind kind = Kind.NONE;
    private boolean headerPrinted = false;
    private final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE;

    @Override public void visit(BankAccount a) {
        ensureKind(Kind.ACC);
        if (!headerPrinted) { sb.append("id,name,balance\n"); headerPrinted = true; }
        sb.append(a.getId()).append(',')
                .append(csv(a.getName())).append(',')
                .append(fmt(a.getBalance()))
                .append('\n');
    }

    @Override public void visit(Category c) {
        ensureKind(Kind.CAT);
        if (!headerPrinted) { sb.append("id,type,name\n"); headerPrinted = true; }
        sb.append(c.getId()).append(',')
                .append(c.getType().name()).append(',')
                .append(csv(c.getName()))
                .append('\n');
    }

    @Override public void visit(Operation o) {
        ensureKind(Kind.OP);
        if (!headerPrinted) { sb.append("id,type,bankAccountId,categoryId,amount,date,description\n"); headerPrinted = true; }
        sb.append(o.getId()).append(',')
                .append(o.getType().name()).append(',')
                .append(o.getBankAccountId()).append(',')
                .append(o.getCategoryId()).append(',')
                .append(fmt(o.getAmount())).append(',')
                .append(o.getDate().format(ISO)).append(',')
                .append(csv(o.getDescription()))
                .append('\n');
    }

    @Override public String finish() { return sb.toString(); }

    private void ensureKind(Kind k) {
        if (kind == Kind.NONE) { kind = k; return; }
        if (kind != k) throw new IllegalStateException("Смешанный экспорт разных сущностей в один CSV");
    }

    private static String fmt(double v) {
        return String.format(Locale.ROOT, "%.2f", v);
    }

    private static String csv(String s) {
        if (s == null) return "";
        boolean needQuotes = s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r");
        String v = s.replace("\"", "\"\"");
        return needQuotes ? "\"" + v + "\"" : v;
    }
}
