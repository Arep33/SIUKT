package model;

import java.util.List;

public class Keranjang {

    private Antrian<ItemKeranjang> antrean = new Antrian<>();

    public void tambah(ItemKeranjang item) {
        if (item != null) {
            antrean.masuk(item);
        }
    }

    public void hapus(ItemKeranjang target) {
        Antrian<ItemKeranjang> baru = new Antrian<>();
        for (ItemKeranjang item : antrean.keSenarai()) {
            if (item != target) {
                baru.masuk(item);
            }
        }
        antrean = baru;
    }

    public void kosongkan() {
        antrean = new Antrian<>();
    }

    public boolean kosong() {
        return antrean.kosong();
    }

    public int jumlahItem() {
        return antrean.ukuran();
    }

    public List<ItemKeranjang> daftarItem() {
        return antrean.keSenarai();
    }

    public double total() {
        double jumlah = 0;
        for (ItemKeranjang item : antrean.keSenarai()) {
            jumlah += item.getSubtotal();
        }
        return jumlah;
    }
}
