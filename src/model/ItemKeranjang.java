package model;

public class ItemKeranjang {

    private final Produk produk;
    private int jumlah;
    private JenisPesanan jenis;
    private String catatanKustom;
    private double hargaSatuan;

    public ItemKeranjang(Produk produk, int jumlah, JenisPesanan jenis,
                         String catatanKustom, double hargaSatuan) {
        this.produk = produk;
        this.jumlah = jumlah;

        this.jenis = jenis == null ? JenisPesanan.REGULER : jenis;

        this.catatanKustom = catatanKustom == null ? "" : catatanKustom;
        this.hargaSatuan = hargaSatuan;
    }

    public Produk getProduk() {
        return produk;
    }

    public String getNamaProduk() {
        return produk == null ? "-" : produk.getNamaProduk();
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
    }

    public JenisPesanan getJenis() {
        return jenis;
    }

    public void setJenis(JenisPesanan jenis) {
        this.jenis = jenis;
    }

    public String getCatatanKustom() {
        return catatanKustom;
    }

    public void setCatatanKustom(String catatanKustom) {
        this.catatanKustom = catatanKustom;
    }

    public double getHargaSatuan() {
        return hargaSatuan;
    }

    public void setHargaSatuan(double hargaSatuan) {
        this.hargaSatuan = hargaSatuan;
    }

    public double getSubtotal() {
        return jumlah * hargaSatuan;
    }
}
