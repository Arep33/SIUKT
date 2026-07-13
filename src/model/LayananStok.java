package model;

import java.util.ArrayList;
import java.util.List;

public final class LayananStok {

    private LayananStok() {
    }

    public static String periksaKetersediaan(List<ItemKeranjang> keranjang) {

        List<Produk> semua = Repositori.produk().muatSemua();
        StringBuilder masalah = new StringBuilder();
        for (ItemKeranjang item : keranjang) {

            if (item.getJenis() == JenisPesanan.KUSTOM) {
                continue;
            }
            Produk pr = cari(semua, item.getProduk(), item.getNamaProduk());
            if (pr == null) {
                continue;
            }

            if (item.getJumlah() > pr.getStok()) {

                masalah.append("• ").append(pr.getNamaProduk())
                        .append(": diminta ").append(item.getJumlah())
                        .append(", stok tersisa ").append(pr.getStok()).append("\n");
            }
        }
        return masalah.toString().trim();
    }

    public static void kurangiUntukKeranjang(List<ItemKeranjang> keranjang) {
        List<Produk> semua = Repositori.produk().muatSemua();
        boolean berubah = false;
        for (ItemKeranjang item : keranjang) {
            if (item.getJenis() == JenisPesanan.KUSTOM) {
                continue;
            }
            Produk pr = cari(semua, item.getProduk(), item.getNamaProduk());
            if (pr != null) {
                pr.kurangiStok(item.getJumlah());
                berubah = true;
            }
        }

        if (berubah) {
            Repositori.produk().simpanSemua(semua);
        }
    }

    public static void kembalikanUntukPesanan(List<Pesanan> pesananItems) {
        List<Produk> semua = Repositori.produk().muatSemua();
        boolean berubah = false;
        for (Pesanan p : pesananItems) {
            if (p.getJenis() == JenisPesanan.KUSTOM) {
                continue;
            }
            Produk pr = cariNama(semua, p.getNamaProduk());
            if (pr != null) {
                pr.tambahStok(p.getJumlah());
                berubah = true;
            }
        }
        if (berubah) {
            Repositori.produk().simpanSemua(semua);
        }
    }

    public static void kembalikanUntukPesanan(Pesanan p) {
        List<Pesanan> satu = new ArrayList<>();
        satu.add(p);
        kembalikanUntukPesanan(satu);
    }

    private static Produk cari(List<Produk> semua, Produk acuan, String nama) {
        if (acuan != null) {
            for (Produk p : semua) {
                if (p.getId() == acuan.getId()) {
                    return p;
                }
            }
        }
        return cariNama(semua, nama);
    }

    private static Produk cariNama(List<Produk> semua, String nama) {
        if (nama == null) {
            return null;
        }
        String cari = nama.trim();
        for (Produk p : semua) {
            if (p.getNamaProduk() != null && p.getNamaProduk().equalsIgnoreCase(cari)) {
                return p;
            }
        }
        return null;
    }
}
