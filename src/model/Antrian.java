package model;

import java.util.ArrayList;
import java.util.List;

public class Antrian<T> {

    private static class Simpul<E> {
        private final E nilai;
        private Simpul<E> berikut;

        private Simpul(E nilai) {
            this.nilai = nilai;
        }
    }

    private Simpul<T> depan;

    private Simpul<T> belakang;

    private int ukuran;

    public void masuk(T nilai) {
        Simpul<T> simpulBaru = new Simpul<>(nilai);
        if (belakang == null) {

            depan = simpulBaru;
            belakang = simpulBaru;
        } else {

            belakang.berikut = simpulBaru;
            belakang = simpulBaru;
        }
        ukuran++;
    }

    public T keluar() {

        if (depan == null) {
            return null;
        }
        T nilai = depan.nilai;

        depan = depan.berikut;

        if (depan == null) {

            belakang = null;
        }
        ukuran--;
        return nilai;
    }

    public T lihatDepan() {
        return depan == null ? null : depan.nilai;
    }

    public boolean kosong() {
        return depan == null;
    }

    public int ukuran() {
        return ukuran;
    }

    public List<T> keSenarai() {
        List<T> hasil = new ArrayList<>();

        Simpul<T> penjelajah = depan;

        while (penjelajah != null) {
            hasil.add(penjelajah.nilai);
            penjelajah = penjelajah.berikut;
        }
        return hasil;
    }
}
