package model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Produk implements PunyaId {

    private int idProduk;
    private String namaProduk;
    private String kategori;
    private String bahan;
    private String ukuran;
    private String estimasiWaktu;
    private double harga;
    private int stok;
    private String pathFoto;

    public Produk() {
    }

    public Produk(int idProduk, String namaProduk, String kategori, String bahan,
                  String ukuran, String estimasiWaktu, double harga, int stok, String pathFoto) {
        this.idProduk = idProduk;
        this.namaProduk = namaProduk;
        this.kategori = kategori;
        this.bahan = bahan;
        this.ukuran = ukuran;
        this.estimasiWaktu = estimasiWaktu;
        this.harga = harga;
        this.stok = stok;
        this.pathFoto = pathFoto;
    }

    @Override
    public int getId() {
        return idProduk;
    }

    @Override
    public void setId(int id) {
        this.idProduk = id;
    }

    public String getNamaProduk() {
        return namaProduk;
    }

    public void setNamaProduk(String namaProduk) {
        this.namaProduk = namaProduk;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public String getBahan() {
        return bahan;
    }

    public void setBahan(String bahan) {
        this.bahan = bahan;
    }

    public String getUkuran() {
        return ukuran;
    }

    public void setUkuran(String ukuran) {
        this.ukuran = ukuran;
    }

    public String getEstimasiWaktu() {
        return estimasiWaktu;
    }

    public void setEstimasiWaktu(String estimasiWaktu) {
        this.estimasiWaktu = estimasiWaktu;
    }

    public double getHarga() {
        return harga;
    }

    public void setHarga(double harga) {
        this.harga = harga;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        this.stok = stok;
    }

    public String getPathFoto() {
        return pathFoto;
    }

    public void setPathFoto(String pathFoto) {
        this.pathFoto = pathFoto;
    }

    public boolean stokHabis() {
        return stok <= 0;
    }

    public void kurangiStok(int n) {
        if (n > 0) {

            stok = Math.max(0, stok - n);
        }
    }

    public void tambahStok(int n) {
        if (n > 0) {
            stok += n;
        }
    }

    public double skorKemiripan(Produk lain) {

        if (lain == null || lain.getId() == getId()) {
            return 0;
        }
        double skor = 0;

        String a = kategori == null ? "" : kategori.trim().toLowerCase();
        String b = lain.getKategori() == null ? "" : lain.getKategori().trim().toLowerCase();
        if (!a.isEmpty() && a.equals(b)) {
            skor += 3;
        }

        Set<String> bahanIni = new HashSet<>();
        for (String s : getDaftarBahan()) {
            bahanIni.add(s.toLowerCase());
        }

        Set<String> bahanLain = new HashSet<>();
        for (String s : lain.getDaftarBahan()) {
            bahanLain.add(s.toLowerCase());
        }
        if (!bahanIni.isEmpty() && !bahanLain.isEmpty()) {

            Set<String> irisan = new HashSet<>(bahanIni);

            irisan.retainAll(bahanLain);
            if (!irisan.isEmpty()) {

                Set<String> gabungan = new HashSet<>(bahanIni);
                gabungan.addAll(bahanLain);

                skor += 2.0 * irisan.size() / gabungan.size();
            }
        }

        return skor;
    }

    private static final int REKOMENDASI_MAKS_HOP = 2;

    private static final double REKOMENDASI_DISKON_PER_HOP = 0.5;

    public static List<Produk> rekomendasi(Produk target, List<Produk> semua) {
        List<Produk> hasil = new ArrayList<>();
        if (target == null || semua == null) {
            return hasil;
        }

        Map<Produk, Double> skorMasuk = new HashMap<>();

        List<Produk> lapisanSekarang = new ArrayList<>();
        lapisanSekarang.add(target);
        double diskon = 1.0;

        for (int hop = 1; hop <= REKOMENDASI_MAKS_HOP; hop++) {
            List<Produk> lapisanBerikut = new ArrayList<>();

            for (Produk asal : lapisanSekarang) {

                Double skorJalurAsal = skorMasuk.get(asal);

                for (Produk p : semua) {

                    if (p == null || p.getId() == target.getId() || p.getId() == asal.getId()) {

                        continue;
                    }
                    double skorEdge = asal.skorKemiripan(p);
                    if (skorEdge <= 0) {
                        continue;
                    }

                    double skorJalurBaru = (skorJalurAsal == null)
                            ? skorEdge * diskon
                            : ((skorJalurAsal + skorEdge) / 2.0) * diskon;
                    Double sebelumnya = skorMasuk.get(p);

                    if (sebelumnya == null || skorJalurBaru > sebelumnya) {
                        skorMasuk.put(p, skorJalurBaru);
                    }
                    lapisanBerikut.add(p);
                }
            }
            lapisanSekarang = lapisanBerikut;
            diskon *= REKOMENDASI_DISKON_PER_HOP;
        }

        for (Map.Entry<Produk, Double> entry : skorMasuk.entrySet()) {
            if (!entry.getKey().stokHabis()) {
                hasil.add(entry.getKey());
            }
        }

        hasil.sort((x, y) -> Double.compare(skorMasuk.get(y), skorMasuk.get(x)));
        return hasil;
    }

    public String statusKetersediaan() {
        if (!stokHabis()) {
            return "Tersedia";
        }
        String est = estimasiWaktu == null ? "" : estimasiWaktu.trim();
        if (est.isEmpty()) {
            return "Tidak tersedia (estimasi belum ditentukan)";
        }
        return "Tidak tersedia — estimasi " + est;
    }

    public List<String> getDaftarBahan() {
        List<String> hasil = new ArrayList<>();

        if (bahan == null || bahan.trim().isEmpty()) {
            return hasil;
        }

        for (String bagian : bahan.split(",")) {
            String nama = bagian.trim();

            if (!nama.isEmpty()) {
                hasil.add(nama);
            }
        }
        return hasil;
    }

    public static Produk cariByNama(String nama, List<Produk> semua) {
        if (nama == null || semua == null) {
            return null;
        }
        for (Produk p : semua) {
            if (p.getNamaProduk() != null && p.getNamaProduk().equalsIgnoreCase(nama.trim())) {
                return p;
            }
        }
        return null;
    }

    public static BahanBaku cariBahan(String namaBahan, List<BahanBaku> gudang) {
        if (namaBahan == null) {
            return null;
        }
        String cari = namaBahan.trim().toLowerCase();
        for (BahanBaku b : gudang) {
            String jenis = b.getJenisBahan() == null ? "" : b.getJenisBahan().trim().toLowerCase();
            boolean namaSamaPersis = jenis.equals(cari);

            boolean namaMengandungKataKunci = jenis.contains(cari);
            boolean kataKunciMengandungNama = !jenis.isEmpty() && cari.contains(jenis);

            if (namaSamaPersis || namaMengandungKataKunci || kataKunciMengandungNama) {
                return b;
            }
        }
        return null;
    }

    public boolean bisaDibuat(List<BahanBaku> gudang) {
        List<String> perlu = getDaftarBahan();
        if (perlu.isEmpty()) {
            return true;
        }
        for (String nama : perlu) {
            BahanBaku b = cariBahan(nama, gudang);

            if (b == null || !b.tersedia()) {
                return false;
            }
        }
        return true;
    }
}
