package model;

public enum StatusPesanan {
    MENUNGGU_KONFIRMASI("Menunggu Konfirmasi"),
    DIKONFIRMASI("Dikonfirmasi"),
    DIPROSES("Diproses"),
    SELESAI_PRODUKSI("Selesai (Produksi)"),
    DIKIRIM("Dikirim"),
    DITERIMA("Diterima"),
    SELESAI("Selesai"),
    DIBATALKAN("Dibatalkan"),
    REFUND_DIAJUKAN("Refund Diajukan"),
    DIREFUND("Direfund");

    private final String label;

    StatusPesanan(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public StatusPesanan lanjutan() {
        switch (this) {
            case MENUNGGU_KONFIRMASI: return DIKONFIRMASI;
            case DIKONFIRMASI:        return DIPROSES;
            case DIPROSES:            return SELESAI_PRODUKSI;
            case SELESAI_PRODUKSI:    return DIKIRIM;
            case DIKIRIM:             return DITERIMA;
            case DITERIMA:            return SELESAI;
            case REFUND_DIAJUKAN:     return DIREFUND;
            default:                  return null;
        }
    }

    public Peran peranPengubah() {
        switch (this) {
            case MENUNGGU_KONFIRMASI: return Peran.STAF;
            case DIKONFIRMASI:        return Peran.PEMILIK;
            case DIPROSES:            return Peran.PEMILIK;
            case SELESAI_PRODUKSI:    return Peran.STAF;
            case DIKIRIM:             return Peran.PELANGGAN;
            case DITERIMA:            return Peran.STAF;

            case REFUND_DIAJUKAN:     return Peran.STAF;
            default:                  return null;
        }
    }

    public String labelPelanggan() {
        switch (this) {
            case DIKONFIRMASI:
            case DIPROSES:
            case SELESAI_PRODUKSI:
                return "Diproses";
            case DITERIMA:
                return "Diterima";
            default:
                return label;
        }
    }

    public String labelAksi() {
        switch (this) {
            case MENUNGGU_KONFIRMASI: return "Konfirmasi Pesanan";
            case DIKONFIRMASI:        return "Proses Pesanan";
            case DIPROSES:            return "Tandai Selesai (Produksi)";
            case SELESAI_PRODUKSI:    return "Kirim ke Pelanggan";
            case DIKIRIM:             return "Konfirmasi Diterima";
            case DITERIMA:            return "Selesaikan Pesanan";
            case REFUND_DIAJUKAN:     return "Setujui Refund";
            default:                  return "-";
        }
    }

    public boolean final_() {
        return this == SELESAI || this == DIBATALKAN || this == DIREFUND;
    }

    public boolean sedangBerjalan() {
        return !final_();
    }

    public boolean bisaDibatalkan() {
        return this == MENUNGGU_KONFIRMASI
                || this == DIKONFIRMASI
                || this == DIPROSES
                || this == SELESAI_PRODUKSI;
    }

    public boolean bisaDihapus() {
        return this == SELESAI || this == DITERIMA || this == DIBATALKAN || this == DIREFUND;
    }

    public String kategori() {
        switch (this) {
            case MENUNGGU_KONFIRMASI:
                return "Baru";
            case DIKONFIRMASI:
            case DIPROSES:
            case SELESAI_PRODUKSI:
                return "Diproses";
            case DIKIRIM:
                return "Dikirim";
            case DITERIMA:
            case SELESAI:
                return "Selesai";
            case REFUND_DIAJUKAN:
            case DIREFUND:
                return "Refund";
            case DIBATALKAN:
            default:
                return "Dibatalkan";
        }
    }

    public static final String[] KATEGORI_FILTER = {
        "Semua", "Baru", "Diproses", "Dikirim", "Selesai", "Refund", "Dibatalkan"
    };
}
