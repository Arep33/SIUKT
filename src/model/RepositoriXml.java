package model;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.Supplier;

import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.xml.StaxDriver;
import com.thoughtworks.xstream.security.NoTypePermission;

public class RepositoriXml<T extends PunyaId> {

    private final String namaFile;
    private final String aliasItem;
    private final Class<T> kelasItem;
    private final Class<? extends Wadah<T>> kelasWadah;
    private final Supplier<? extends Wadah<T>> pembuatWadah;

    public RepositoriXml(String namaFile,
                         String aliasItem,
                         Class<T> kelasItem,
                         Class<? extends Wadah<T>> kelasWadah,
                         Supplier<? extends Wadah<T>> pembuatWadah) {
        this.namaFile = namaFile;
        this.aliasItem = aliasItem;
        this.kelasItem = kelasItem;
        this.kelasWadah = kelasWadah;
        this.pembuatWadah = pembuatWadah;
    }

    private XStream siapkanXStream() {
        XStream xstream = new XStream(new StaxDriver());

        xstream.processAnnotations(kelasWadah);

        xstream.alias(aliasItem, kelasItem);

        xstream.ignoreUnknownElements();

        xstream.addPermission(NoTypePermission.NONE);
        xstream.allowTypes(new Class<?>[] { kelasWadah, kelasItem });
        xstream.allowTypesByWildcard(new String[] { "model.**" });
        return xstream;
    }

    public List<T> muatSemua() {
        File berkas = new File(namaFile);

        if (!berkas.exists()) {

            return new ArrayList<>();
        }

        try (FileReader pembaca = new FileReader(berkas)) {

            Object hasil = siapkanXStream().fromXML(pembaca);

            if (hasil instanceof Wadah) {

                @SuppressWarnings("unchecked")

                Wadah<T> wadah = (Wadah<T>) hasil;
                List<T> isi = wadah.getIsi();

                return isi != null ? new ArrayList<>(isi) : new ArrayList<>();
            }
            return new ArrayList<>();
        } catch (IOException e) {

            System.err.println("Gagal membaca " + namaFile + ": " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public void simpanSemua(List<T> data) {

        Wadah<T> wadah = pembuatWadah.get();
        wadah.setIsi(new ArrayList<>(data));

        try (FileOutputStream keluaran = new FileOutputStream(namaFile)) {
            siapkanXStream().toXML(wadah, keluaran);
        } catch (IOException e) {
            System.err.println("Gagal menyimpan " + namaFile + ": " + e.getMessage());
        }
    }

    public void tambah(T item) {
        List<T> data = muatSemua();
        data.add(item);
        simpanSemua(data);
    }

    public void perbarui(T item) {
        List<T> data = muatSemua();

        for (int i = 0; i < data.size(); i++) {
            if (data.get(i).getId() == item.getId()) {
                data.set(i, item);
                simpanSemua(data);
                return;
            }
        }
    }

    public void hapus(int id) {
        List<T> data = muatSemua();

        boolean adaYangDihapus = data.removeIf(item -> item.getId() == id);

        if (adaYangDihapus) {
            simpanSemua(data);
        }
    }

    public boolean adaId(int id) {
        List<T> data = muatSemua();
        for (T item : data) {
            if (item.getId() == id) {
                return true;
            }
        }
        return false;
    }

    public int idBerikutnya() {
        List<T> data = muatSemua();
        int idTerbesar = 0;
        for (T item : data) {
            if (item.getId() > idTerbesar) {
                idTerbesar = item.getId();
            }
        }
        return idTerbesar + 1;
    }

    public int idAcak8Digit() {
        List<T> data = muatSemua();

        Set<Integer> terpakai = new HashSet<>();
        for (T item : data) {
            terpakai.add(item.getId());
        }
        Random acak = new Random();
        int id;

        do {

            id = 10000000 + acak.nextInt(90000000);
        } while (terpakai.contains(id));
        return id;
    }
}
