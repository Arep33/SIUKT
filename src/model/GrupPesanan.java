package model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class GrupPesanan {

    private final String kode;
    private final List<Pesanan> item = new ArrayList<>();

    public GrupPesanan(String kode) {
        this.kode = kode;
    }

    public void tambah(Pesanan p) {
        item.add(p);
    }

    public String getKode() {
        return kode;
    }

    public List<Pesanan> getItem() {
        return item;
    }

    public Pesanan pertama() {
        return item.get(0);
    }

    public int jumlahItem() {
        return item.size();
    }

    public int totalKuantitas() {
        int total = 0;
        for (Pesanan p : item) {
            total += p.getJumlah();
        }
        return total;
    }

    public double totalHarga() {
        double total = 0;
        for (Pesanan p : item) {
            total += p.getTotalHarga();
        }
        return total;
    }

    public String getNamaPelanggan() {
        return pertama().getNamaPelanggan();
    }

    public String getUsernamePelanggan() {
        return pertama().getUsernamePelanggan();
    }

    public boolean milik(String username, String nama) {
        return pertama().milik(username, nama);
    }

    public String getTanggalPesan() {
        return pertama().getTanggalPesan();
    }

    public String getMetodePembayaran() {
        return pertama().getMetodePembayaran();
    }

    public String ringkasProduk() {
        StringBuilder sb = new StringBuilder();
        for (Pesanan p : item) {

            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(p.getNamaProduk());
        }
        return sb.toString();
    }

    public StatusBayar statusBayar() {
        StatusBayar hasil = null;
        for (Pesanan p : item) {
            StatusBayar sb = p.getStatusBayar();
            if (hasil == null || urutanBayar(sb) < urutanBayar(hasil)) {
                hasil = sb;
            }
        }
        return hasil == null ? StatusBayar.BELUM_BAYAR : hasil;
    }

    public StatusPesanan status() {
        StatusPesanan hasil = null;
        for (Pesanan p : item) {
            StatusPesanan s = p.getStatus();
            if (hasil == null || s.ordinal() < hasil.ordinal()) {
                hasil = s;
            }
        }
        return hasil == null ? StatusPesanan.MENUNGGU_KONFIRMASI : hasil;
    }

    public boolean semuaStatus(StatusPesanan target) {
        for (Pesanan p : item) {
            if (p.getStatus() != target) {
                return false;
            }
        }
        return true;
    }

    public boolean semuaStatusBayar(StatusBayar target) {
        for (Pesanan p : item) {
            if (p.getStatusBayar() != target) {
                return false;
            }
        }
        return true;
    }

    public boolean perluBayar() {
        StatusBayar sb = statusBayar();
        return sb == StatusBayar.BELUM_BAYAR || sb == StatusBayar.DITOLAK;
    }

    private static int urutanBayar(StatusBayar sb) {
        switch (sb) {
            case BELUM_BAYAR:         return 0;
            case DITOLAK:             return 1;
            case MENUNGGU_VERIFIKASI: return 2;
            case TERVERIFIKASI:       return 3;
            default:                  return 0;
        }
    }

    public static List<GrupPesanan> dari(List<Pesanan> semua) {
        Map<String, GrupPesanan> peta = new LinkedHashMap<>();
        for (Pesanan p : semua) {
            String kode = p.getKodeGrup();
            GrupPesanan grup = peta.get(kode);
            if (grup == null) {

                grup = new GrupPesanan(kode);
                peta.put(kode, grup);
            }
            grup.tambah(p);
        }

        return new ArrayList<>(peta.values());
    }
}
