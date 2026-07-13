package controller;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.BahanBaku;
import model.GrupPesanan;
import model.LayananStok;
import model.Peran;
import model.Pesanan;
import model.Produk;
import model.Repositori;
import model.RepositoriXml;
import model.Sesi;
import model.StatusBayar;
import model.StatusPesanan;

public class PesananController implements Initializable {

    private final RepositoriXml<Pesanan> repo = Repositori.pesanan();

    private final RepositoriXml<Produk> repoProduk = Repositori.produk();

    private final RepositoriXml<BahanBaku> repoBahan = Repositori.bahan();

    private final ObservableList<GrupPesanan> data = FXCollections.observableArrayList();

    private final List<GrupPesanan> semuaGrup = new ArrayList<>();

    private final ObservableList<String> tampilanAntrian = FXCollections.observableArrayList();

    private List<Produk> produkCache = new ArrayList<>();

    @FXML
    private TableView<GrupPesanan> tabel;
    @FXML
    private TableColumn<GrupPesanan, String> colKode;
    @FXML
    private TableColumn<GrupPesanan, String> colPelanggan;
    @FXML
    private TableColumn<GrupPesanan, String> colProduk;
    @FXML
    private TableColumn<GrupPesanan, Number> colJumlah;
    @FXML
    private TableColumn<GrupPesanan, String> colTotal;
    @FXML
    private TableColumn<GrupPesanan, String> colBayar;
    @FXML
    private TableColumn<GrupPesanan, String> colStatusBayar;
    @FXML
    private TableColumn<GrupPesanan, String> colTanggal;
    @FXML
    private TableColumn<GrupPesanan, String> colStatus;

    @FXML
    private Label lblGrup;

    @FXML
    private ListView<String> daftarAntrian;
    @FXML
    private Button btnAksi;
    @FXML
    private ComboBox<String> cbKategori;
    @FXML
    private Label lblRingkas;

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        colKode.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getKode()));
        colPelanggan.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNamaPelanggan()));
        colProduk.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().ringkasProduk()));
        colJumlah.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().jumlahItem()));
        colTotal.setCellValueFactory(c -> new SimpleStringProperty(Format.rupiah(c.getValue().totalHarga())));
        colBayar.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMetodePembayaran()));
        colStatusBayar.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().statusBayar().getLabel()));
        colTanggal.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTanggalPesan()));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().status().getLabel()));

        tabel.setItems(data);
        daftarAntrian.setItems(tampilanAntrian);

        tabel.getSelectionModel().selectedItemProperty().addListener((obs, lama, baru) -> tampilkanDetail(baru));

        if (cbKategori != null) {
            cbKategori.setItems(FXCollections.observableArrayList(StatusPesanan.KATEGORI_FILTER));
            cbKategori.setValue("Semua");

            cbKategori.valueProperty().addListener((obs, lama, baru) -> terapkanFilter());
        }

        muatData();
        tampilkanDetail(null);
    }

    private String kategoriTerpilih() {
        if (cbKategori == null || cbKategori.getValue() == null) {
            return "Semua";
        }
        return cbKategori.getValue();
    }

    private void terapkanFilter() {
        String kategori = kategoriTerpilih();
        List<GrupPesanan> hasil = new ArrayList<>();
        for (GrupPesanan g : semuaGrup) {

            if (kategori.equals("Semua") || g.status().kategori().equals(kategori)) {
                hasil.add(g);
            }
        }
        data.setAll(hasil);
        if (lblRingkas != null) {
            lblRingkas.setText("Menampilkan " + hasil.size() + " dari " + semuaGrup.size() + " pesanan.");
        }
    }

    private Peran peranSaya() {
        return Sesi.pengguna() == null ? Peran.STAF : Sesi.pengguna().getPeran();
    }

    private void muatData() {
        semuaGrup.clear();
        semuaGrup.addAll(GrupPesanan.dari(repo.muatSemua()));
        produkCache = repoProduk.muatSemua();
        terapkanFilter();
        bangunAntrian();
    }

    private void tampilkanDetail(GrupPesanan g) {
        if (g == null) {
            lblGrup.setText("Belum ada pesanan dipilih.");
        } else {

            StringBuilder isi = new StringBuilder();
            for (Pesanan p : g.getItem()) {
                isi.append("\n- ").append(p.getNamaProduk())
                        .append(" (x").append(p.getJumlah()).append(") ")
                        .append(Format.rupiah(p.getTotalHarga()));
            }

            lblGrup.setText("Kode: " + g.getKode()
                    + "\nPelanggan: " + g.getNamaPelanggan()
                    + "\nDipesan: " + g.getTanggalPesan()
                    + "\nIsi pesanan:" + isi);
        }
        segarkanTombol(g);
    }

    private void bangunAntrian() {
        tampilanAntrian.clear();

        List<GrupPesanan> berjalan = new ArrayList<>();
        for (GrupPesanan g : semuaGrup) {
            if (g.status().sedangBerjalan()) {
                berjalan.add(g);
            }
        }

        if (berjalan.isEmpty()) {
            tampilanAntrian.add("Tidak ada pesanan yang belum selesai.");
            return;
        }

        tampilanAntrian.add("Pesanan belum selesai: " + berjalan.size());
        tampilanAntrian.add("──────────────────────────────");

        int nomor = 1;
        for (GrupPesanan g : berjalan) {

            String baris1 = String.format("%d.  Pesanan %s", nomor, g.getKode());
            String baris2 = "     Pemesan   : " + g.getNamaPelanggan();
            String baris3 = "     Produk    : " + g.ringkasProduk();
            String baris4 = "     Status    : " + g.status().getLabel();
            String baris5 = "     Pembayaran: " + g.statusBayar().getLabel();
            String baris6 = "     Dipesan   : " + g.getTanggalPesan();
            tampilanAntrian.add(baris1 + "\n" + baris2 + "\n" + baris3 + "\n"
                    + baris4 + "\n" + baris5 + "\n" + baris6);
            nomor++;
        }
    }

    private GrupPesanan terpilih(String aksi) {
        GrupPesanan g = tabel.getSelectionModel().getSelectedItem();
        if (g == null) {
            Dialog.peringatan("Silakan pilih pesanan yang ingin " + aksi + " terlebih dahulu.");
        }
        return g;
    }

    private void segarkanTombol(GrupPesanan g) {
        if (btnAksi == null) {
            return;
        }
        if (g == null) {

            btnAksi.setText("Pilih pesanan");
            btnAksi.setDisable(true);
            return;
        }
        StatusPesanan s = g.status();
        if (s.final_()) {

            btnAksi.setText("Status final: " + s.getLabel());
            btnAksi.setDisable(true);
            return;
        }
        Peran butuh = s.peranPengubah();
        if (butuh != peranSaya()) {

            btnAksi.setText("Menunggu " + (butuh == null ? "peran lain" : butuh.getLabel()));
            btnAksi.setDisable(true);
            return;
        }
        if (s == StatusPesanan.MENUNGGU_KONFIRMASI) {

            if (g.statusBayar() != StatusBayar.TERVERIFIKASI) {
                btnAksi.setText("Pembayaran belum dikonfirmasi");
                btnAksi.setDisable(true);
                return;
            }
            if (!semuaBisaDibuat(g)) {
                btnAksi.setText("Bahan baku habis");
                btnAksi.setDisable(true);
                return;
            }
        }

        btnAksi.setText(s.labelAksi());
        btnAksi.setDisable(false);
    }

    @FXML
    private void ubahStatus() {
        GrupPesanan g = terpilih("diubah statusnya");
        if (g == null) {
            return;
        }
        StatusPesanan sekarang = g.status();
        if (sekarang.final_()) {

            Dialog.peringatan("Status \"" + sekarang.getLabel() + "\" sudah final, tidak bisa dimajukan lagi.");
            return;
        }
        Peran butuh = sekarang.peranPengubah();
        if (butuh != peranSaya()) {

            Dialog.peringatan("Tahap ini adalah giliran " + (butuh == null ? "-" : butuh.getLabel())
                    + ", bukan " + peranSaya().getLabel() + ". Tunggu peran tersebut menjalankannya dulu.");
            return;
        }

        if (sekarang == StatusPesanan.MENUNGGU_KONFIRMASI
                && (g.statusBayar() != StatusBayar.TERVERIFIKASI || !semuaBisaDibuat(g))) {
            return;
        }

        StatusPesanan berikut = sekarang.lanjutan();

        if (!Dialog.konfirmasi("Ubah status pesanan " + g.getKode()
                + " (" + g.ringkasProduk() + ") dari \"" + sekarang.getLabel()
                + "\" menjadi \"" + berikut.getLabel() + "\"?")) {
            return;
        }

        for (Pesanan p : g.getItem()) {
            p.setStatus(berikut);
            p.setStatusSebelumRefund(null);
            repo.perbarui(p);
        }

        if (berikut == StatusPesanan.DIREFUND) {
            LayananStok.kembalikanUntukPesanan(g.getItem());
        }

        String kode = g.getKode();
        muatData();
        pilihUlang(kode);
        Dialog.info("Status pesanan " + kode + " kini \"" + berikut.getLabel() + "\".");
    }

    @FXML
    private void tolakRefund() {
        GrupPesanan g = terpilih("ditolak refund-nya");
        if (g == null) {
            return;
        }
        if (g.status() != StatusPesanan.REFUND_DIAJUKAN) {
            Dialog.peringatan("Pesanan " + g.getKode() + " tidak sedang mengajukan refund.");
            return;
        }
        Peran butuh = StatusPesanan.REFUND_DIAJUKAN.peranPengubah();
        if (butuh != peranSaya()) {
            Dialog.peringatan("Menolak refund adalah giliran " + butuh.getLabel()
                    + ", bukan " + peranSaya().getLabel() + ".");
            return;
        }

        if (!Dialog.konfirmasi("Tolak pengajuan refund untuk pesanan " + g.getKode()
                + " atas nama " + g.getNamaPelanggan() + "? Status pesanan akan dikembalikan seperti semula.")) {
            return;
        }

        for (Pesanan p : g.getItem()) {
            StatusPesanan semula = p.getStatusSebelumRefund();
            p.setStatus(semula == null ? StatusPesanan.DIKONFIRMASI : semula);
            p.setStatusSebelumRefund(null);
            repo.perbarui(p);
        }
        String kode = g.getKode();
        muatData();
        pilihUlang(kode);
        Dialog.info("Pengajuan refund pesanan " + kode + " telah ditolak.");
    }

    private boolean bisaDibuat(Pesanan p, List<BahanBaku> gudang) {
        for (Produk produk : produkCache) {
            if (produk.getNamaProduk() != null
                    && produk.getNamaProduk().equalsIgnoreCase(p.getNamaProduk())) {
                return produk.bisaDibuat(gudang);
            }
        }
        return true;
    }

    private boolean semuaBisaDibuat(GrupPesanan g) {
        List<BahanBaku> gudang = repoBahan.muatSemua();
        for (Pesanan p : g.getItem()) {
            if (!bisaDibuat(p, gudang)) {
                return false;
            }
        }
        return true;
    }

    @FXML
    private void batalkanPesanan() {
        GrupPesanan g = terpilih("dibatalkan");
        if (g == null) {
            return;
        }
        if (peranSaya() == Peran.PELANGGAN) {

            Dialog.peringatan("Pelanggan tidak dapat membatalkan dari halaman ini.");
            return;
        }
        if (!g.status().bisaDibatalkan()) {

            Dialog.peringatan("Pesanan berstatus \"" + g.status().getLabel()
                    + "\" tidak bisa dibatalkan lagi.");
            return;
        }

        if (Dialog.konfirmasi("Batalkan pesanan " + g.getKode()
                + " atas nama " + g.getNamaPelanggan() + " (" + g.ringkasProduk() + ")? "
                + "Status batal langsung tampil ke pelanggan. "
                + "Stok produk yang sempat dipesan akan dikembalikan.")) {

            for (Pesanan p : g.getItem()) {
                p.setStatus(StatusPesanan.DIBATALKAN);
                repo.perbarui(p);
                LayananStok.kembalikanUntukPesanan(p);
            }
            muatData();
            Dialog.info("Pesanan " + g.getKode() + " telah dibatalkan dan stok dikembalikan.");
        }
    }

    @FXML
    private void hapusPesanan() {
        GrupPesanan g = terpilih("dihapus");
        if (g == null) {
            return;
        }
        if (!g.status().bisaDihapus()) {

            Dialog.peringatan("Pesanan " + g.getKode() + " berstatus \""
                    + g.status().getLabel() + "\" dan masih berjalan, jadi belum bisa dihapus. "
                    + "Pesanan baru dapat dihapus setelah selesai (diterima pelanggan) "
                    + "atau setelah dibatalkan. Jika ingin menghentikannya sekarang, "
                    + "gunakan tombol \"Batalkan\" terlebih dahulu.");
            return;
        }

        if (Dialog.konfirmasi("Hapus permanen pesanan " + g.getKode()
                + " atas nama " + g.getNamaPelanggan() + " (status: "
                + g.status().getLabel() + ")?")) {

            for (Pesanan p : g.getItem()) {
                repo.hapus(p.getId());
            }
            muatData();
            Dialog.info("Pesanan " + g.getKode() + " telah dihapus.");
        }
    }

    @FXML
    private void lihatRincian() {

        GrupPesanan g = terpilih("dilihat rinciannya");
        if (g == null) {
            return;
        }
        Pesanan p = g.pertama();
        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/PesananForm.fxml"));
            Parent akar = loader.load();
            PesananFormController fc = loader.getController();
            fc.tampilkan(p);
            Stage panggung = new Stage();
            panggung.setTitle("Rincian Pesanan #" + p.getId());
            panggung.initModality(Modality.APPLICATION_MODAL);
            panggung.setScene(new Scene(akar));
            panggung.showAndWait();
        } catch (IOException e) {

            Dialog.galat("Gagal membuka rincian pesanan: " + e.getMessage());
        }
    }

    @FXML
    private void muatUlang() {
        muatData();
        tampilkanDetail(null);
    }

    private void pilihUlang(String kode) {
        for (GrupPesanan g : data) {
            if (g.getKode().equals(kode)) {
                tabel.getSelectionModel().select(g);
                return;
            }
        }
        tampilkanDetail(null);
    }
}
