package bank.importer;

public class CategoryRow {
    private Long id;
    private String type;
    private String name;

    public CategoryRow() {}
    public CategoryRow(Long id, String type, String name) {
        this.id = id; this.type = type; this.name = name;
    }
    public Long getId() { return id; }
    public String getType() { return type; }
    public String getName() { return name; }
    public void setId(Long id) { this.id = id; }
    public void setType(String type) { this.type = type; }
    public void setName(String name) { this.name = name; }

    @Override public String toString() {
        return "CategoryRow{id="+id+", type='"+type+"', name='"+name+"'}";
    }
}

