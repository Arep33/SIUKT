package model;

public enum StatusStok {
    AMAN("Aman"),
    MENIPIS("Menipis"),
    HABIS("Habis");

    private final String label;

    StatusStok(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
