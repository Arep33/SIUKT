package model;

public enum JenisPesanan {
    REGULER("Reguler"),
    KUSTOM("Kustom");

    private final String label;

    JenisPesanan(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
