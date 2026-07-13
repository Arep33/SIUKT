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
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.Peran;
import model.Pesanan;
import model.Produk;
import model.Repositori;
import model.RepositoriXml;
import model.StatusPesanan;

public class PesananPemilikController implements Initializable {

    private final RepositoriXml<Pesanan> repo = Repositori.pesanan();

    private final RepositoriXml<Produk> repoProduk = Repositori.produk();

    private final ObservableList<Pesanan> data = FXCollections.observableArrayList();

    private List<Produk> produkCache = new ArrayList<>();

    @FXML private TableView<Pesanan> tabel;
    @FXML private TableColumn<Pesanan, Pesanan> colFoto;
    @FXML private TableColumn<Pesanan, Number> colId;
    @FXML private TableColumn<Pesanan, String> colProduk;
    @FXML private TableColumn<Pesanan, String> colJenis;
    @FXML private TableColumn<Pesanan, Number> colJumlah;
    @FXML private TableColumn<Pesanan, String> colCatatan;
    @FXML private TableColumn<Pesanan, String> colBayar;
    @FXML private TableColumn<Pesanan, String> colStatusBayar;
    @FXML private TableColumn<Pesanan, String> colStatus;
    @FXML private Button btnAksi;

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        FotoUtil.kolomFoto(colFoto, this::fotoPesanan, Pesanan::getNamaProduk);
        colId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()));
        colProduk.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNamaProduk()));
        colJenis.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getJenis().getLabel()));
        colJumlah.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getJumlah()));

        colCatatan.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().isKustom() ? c.getValue().getCatatanKustom() : "-"));
        colBayar.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMetodePembayaran()));
        colStatusBayar.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatusBayar().getLabel()));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().getLabel()));

        tabel.setItems(data);

        tabel.getSelectionModel().selectedItemProperty().addListener((obs, lama, baru) -> segarkanTombol(baru));

        muatData();
        segarkanTombol(null);
    }

    private String fotoPesanan(Pesanan p) {
        Produk pr = Produk.cariByNama(p.getNamaProduk(), produkCache);
        return pr == null ? "" : pr.getPathFoto();
    }

    private void muatData() {
        data.clear();
        produkCache = repoProduk.muatSemua();
        for (Pesanan p : repo.muatSemua()) {
            StatusPesanan s = p.getStatus();

            if (s != StatusPesanan.MENUNGGU_KONFIRMASI && s.sedangBerjalan()) {
                data.add(p);
            }
        }
    }

    private void segarkanTombol(Pesanan p) {
        if (btnAksi == null) {

            return;
        }
        if (p == null) {

            btnAksi.setText("Pilih pesanan");
            btnAksi.setDisable(true);
            return;
        }
        StatusPesanan s = p.getStatus();
        if (s.peranPengubah() != Peran.PEMILIK) {

            btnAksi.setText("Menunggu " + (s.peranPengubah() == null
                    ? "peran lain" : s.peranPengubah().getLabel()));
            btnAksi.setDisable(true);
            return;
        }

        btnAksi.setText(s.labelAksi());
        btnAksi.setDisable(false);
    }

    @FXML
    private void ubahStatus() {
        Pesanan p = tabel.getSelectionModel().getSelectedItem();
        if (p == null) {

            Dialog.peringatan("Silakan pilih pesanan yang ingin dikerjakan dulu.");
            return;
        }
        StatusPesanan sekarang = p.getStatus();
        if (sekarang.peranPengubah() != Peran.PEMILIK) {

            Dialog.peringatan("Tahap ini bukan giliran pemilik. Tunggu "
                    + (sekarang.peranPengubah() == null ? "-" : sekarang.peranPengubah().getLabel())
                    + " menjalankannya dulu.");
            return;
        }
        StatusPesanan berikut = sekarang.lanjutan();

        if (!Dialog.konfirmasi("Ubah status pesanan #" + p.getId()
                + " dari \"" + sekarang.getLabel() + "\" menjadi \"" + berikut.getLabel() + "\"?")) {
            return;
        }
        p.setStatus(berikut);
        repo.perbarui(p);
        muatData();
        pilihUlang(p.getId());
        Dialog.info("Status pesanan #" + p.getId() + " kini \"" + berikut.getLabel() + "\".");
    }

    @FXML
    private void lihatRincian() {
        Pesanan p = tabel.getSelectionModel().getSelectedItem();
        if (p == null) {
            Dialog.peringatan("Pilih pesanan yang ingin dilihat rinciannya.");
            return;
        }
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
        segarkanTombol(null);
    }

    private void pilihUlang(int id) {
        for (Pesanan p : data) {
            if (p.getId() == id) {
                tabel.getSelectionModel().select(p);
                return;
            }
        }

        segarkanTombol(null);
    }
}
