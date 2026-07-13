package controller;

import java.io.IOException;
import java.net.URL;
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
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.GrupPesanan;
import model.Pesanan;
import model.Produk;
import model.Repositori;
import model.RepositoriXml;
import model.Sesi;
import model.StatusPesanan;

import java.util.ArrayList;
import java.util.List;

public class RiwayatController implements Initializable {

    private final RepositoriXml<Pesanan> repo = Repositori.pesanan();
    private final RepositoriXml<Produk> repoProduk = Repositori.produk();

    private final ObservableList<GrupPesanan> data = FXCollections.observableArrayList();

    private final ObservableList<Pesanan> item = FXCollections.observableArrayList();

    private List<Produk> produkCache = new ArrayList<>();

    @FXML private TableView<GrupPesanan> tabel;

    @FXML private TableColumn<GrupPesanan, String> colTanggal;

    @FXML private TableColumn<GrupPesanan, String> colProduk;

    @FXML private TableColumn<GrupPesanan, Number> colItem;

    @FXML private TableColumn<GrupPesanan, String> colTotal;

    @FXML private TableColumn<GrupPesanan, String> colStatusBayar;

    @FXML private TableColumn<GrupPesanan, String> colStatus;

    @FXML private Label lblGrup;

    @FXML private TableView<Pesanan> tabelItem;

    @FXML private TableColumn<Pesanan, Pesanan> colItemFoto;

    @FXML private TableColumn<Pesanan, String> colItemProduk;

    @FXML private TableColumn<Pesanan, Number> colItemJumlah;

    @FXML private TableColumn<Pesanan, String> colItemSubtotal;

    @FXML private Button btnBayar;

    @FXML private Button btnTerima;

    @FXML private Button btnRefund;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colTanggal.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTanggalPesan()));
        colProduk.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().ringkasProduk()));
        colItem.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().jumlahItem()));
        colTotal.setCellValueFactory(c -> new SimpleStringProperty(Format.rupiah(c.getValue().totalHarga())));
        colStatusBayar.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().statusBayar().getLabel()));

        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().status().labelPelanggan()));

        FotoUtil.kolomFoto(colItemFoto, this::fotoPesanan, Pesanan::getNamaProduk);
        colItemProduk.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNamaProduk()));
        colItemJumlah.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getJumlah()));
        colItemSubtotal.setCellValueFactory(c -> new SimpleStringProperty(Format.rupiah(c.getValue().getTotalHarga())));

        tabel.setItems(data);
        tabelItem.setItems(item);

        tabel.getSelectionModel().selectedItemProperty().addListener((obs, lama, baru) -> tampilkanDetail(baru));

        muatData();
        tampilkanDetail(null);
    }

    private void muatData() {
        String username = Sesi.usernameAktif();
        String nama = Sesi.namaPelangganAktif();
        data.clear();
        produkCache = repoProduk.muatSemua();
        for (GrupPesanan g : GrupPesanan.dari(repo.muatSemua())) {
            if (g.milik(username, nama)) {
                data.add(g);
            }
        }
    }

    private String fotoPesanan(Pesanan p) {
        Produk pr = Produk.cariByNama(p.getNamaProduk(), produkCache);
        return pr == null ? "" : pr.getPathFoto();
    }

    private void tampilkanDetail(GrupPesanan g) {

        if (g == null) {
            lblGrup.setText("Belum ada pesanan dipilih.");
            item.clear();
            btnBayar.setDisable(true);
            btnTerima.setDisable(true);
            btnRefund.setDisable(true);
            return;
        }

        lblGrup.setText("Dibuat: " + g.getTanggalPesan()
                + "\nStatus pesanan: " + g.status().labelPelanggan()
                + "\nStatus bayar: " + g.statusBayar().getLabel()
                + "\nTotal: " + Format.rupiah(g.totalHarga()));
        item.setAll(g.getItem());

        btnBayar.setDisable(!g.perluBayar() || sedangRefund(g));

        btnTerima.setDisable(!g.semuaStatus(StatusPesanan.DIKIRIM));

        btnRefund.setDisable(!g.status().sedangBerjalan() || sedangRefund(g));
    }

    private boolean sedangRefund(GrupPesanan g) {
        StatusPesanan s = g.status();
        return s == StatusPesanan.REFUND_DIAJUKAN || s == StatusPesanan.DIREFUND;
    }

    private GrupPesanan terpilih() {
        GrupPesanan g = tabel.getSelectionModel().getSelectedItem();
        if (g == null) {
            Dialog.peringatan("Silakan pilih dulu pesanan di tabel kiri.");
        }
        return g;
    }

    @FXML
    private void bayar() {
        GrupPesanan g = terpilih();
        if (g == null) {
            return;
        }

        if (sedangRefund(g)) {
            Dialog.peringatan("Pesanan ini berstatus \"" + g.status().labelPelanggan()
                    + "\", jadi tidak bisa dibayar lagi.");
            return;
        }

        if (!g.perluBayar()) {
            Dialog.peringatan("Pesanan ini sudah dibayar (status: "
                    + g.statusBayar().getLabel() + "), jadi tidak perlu dibayar lagi.");
            return;
        }
        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/PembayaranView.fxml"));
            Parent akar = loader.load();
            PembayaranController pc = loader.getController();
            pc.siapkanGrup(g.getItem());
            Stage panggung = new Stage();
            panggung.setTitle("Pembayaran Pesanan");
            panggung.initModality(Modality.APPLICATION_MODAL);
            panggung.initOwner(tabel.getScene().getWindow());
            panggung.setScene(new Scene(akar));
            panggung.showAndWait();

            muatData();
            tampilkanDetail(null);
        } catch (IOException e) {
            Dialog.galat("Gagal membuka layar pembayaran: " + e.getMessage());
        }
    }

    @FXML
    private void tandaiDiterima() {
        GrupPesanan g = terpilih();
        if (g == null) {
            return;
        }

        if (!g.semuaStatus(StatusPesanan.DIKIRIM)) {
            Dialog.peringatan("Pesanan ini belum semuanya berstatus DIKIRIM, "
                    + "jadi belum bisa ditandai diterima.");
            return;
        }

        if (!Dialog.konfirmasi("Konfirmasi bahwa seluruh barang pada pesanan tanggal "
                + g.getTanggalPesan() + " (" + g.ringkasProduk()
                + ") sudah Anda terima dengan baik?")) {
            return;
        }

        for (Pesanan p : g.getItem()) {
            p.setStatus(StatusPesanan.DITERIMA);
            repo.perbarui(p);
        }
        muatData();
        tampilkanDetail(null);
        Dialog.info("Terima kasih.");
    }

    @FXML
    private void ajukanRefund() {
        GrupPesanan g = terpilih();
        if (g == null) {
            return;
        }

        if (!g.status().sedangBerjalan() || sedangRefund(g)) {
            Dialog.peringatan("Pesanan ini tidak bisa diajukan refund (status saat ini: "
                    + g.status().labelPelanggan() + ").");
            return;
        }

        if (!Dialog.konfirmasi("Ajukan refund untuk pesanan tanggal " + g.getTanggalPesan()
                + " (" + g.ringkasProduk() + ")? Pengajuan ini akan menunggu persetujuan staf.")) {
            return;
        }

        for (Pesanan p : g.getItem()) {
            p.setStatusSebelumRefund(p.getStatus());
            p.setStatus(StatusPesanan.REFUND_DIAJUKAN);
            repo.perbarui(p);
        }
        muatData();
        tampilkanDetail(null);
        Dialog.info("Refund telah diajukan, menunggu persetujuan staf.");
    }

    @FXML
    private void muatUlang() {
        muatData();
        tampilkanDetail(null);
    }
}
