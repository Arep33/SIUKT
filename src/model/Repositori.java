package model;

public final class Repositori {

    public static final String FILE_PRODUK = "produk.xml";
    public static final String FILE_BAHAN = "bahan.xml";
    public static final String FILE_PESANAN = "pesanan.xml";
    public static final String FILE_PENGGUNA = "pengguna.xml";

    private Repositori() {

    }

    public static RepositoriXml<Produk> produk() {
        return new RepositoriXml<>(
                FILE_PRODUK, "produk", Produk.class,
                KatalogProduk.class, KatalogProduk::new);
    }

    public static RepositoriXml<BahanBaku> bahan() {
        return new RepositoriXml<>(
                FILE_BAHAN, "bahan", BahanBaku.class,
                GudangBahan.class, GudangBahan::new);
    }

    public static RepositoriXml<Pesanan> pesanan() {
        return new RepositoriXml<>(
                FILE_PESANAN, "pesanan", Pesanan.class,
                DaftarPesanan.class, DaftarPesanan::new);
    }

    public static RepositoriXml<Pengguna> pengguna() {
        return new RepositoriXml<>(
                FILE_PENGGUNA, "pengguna", Pengguna.class,
                DaftarPengguna.class, DaftarPengguna::new);
    }
}
