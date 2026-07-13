package model;

public enum StatusBayar {
    BELUM_BAYAR("Belum Bayar"),
    MENUNGGU_VERIFIKASI("Menunggu Verifikasi"),
    TERVERIFIKASI("Terverifikasi"),
    DITOLAK("Ditolak");

    private final String label;

    StatusBayar(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
