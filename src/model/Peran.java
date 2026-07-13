package model;

public enum Peran {

    PEMILIK("Pemilik Usaha"),
    STAF("Staf Administrasi"),
    PELANGGAN("Pelanggan");

    private final String label;

    Peran(String label) {

        this.label = label;
    }

    public String getLabel() {

        return label;
    }
}
