package controller;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.BahanBaku;
import model.Produk;
import model.Repositori;
import model.RepositoriXml;

public class ProdukController implements Initializable {

    private final RepositoriXml<Produk> repo = Repositori.produk();
    private final RepositoriXml<BahanBaku> repoBahan = Repositori.bahan();

    private final ObservableList<Produk> data = FXCollections.observableArrayList();

    private List<BahanBaku> gudang = FXCollections.observableArrayList();

    @FXML
    private TableView<Produk> tabel;
    @FXML
    private TableColumn<Produk, Produk> colFoto;
    @FXML
    private TableColumn<Produk, Number> colId;
    @FXML
    private TableColumn<Produk, String> colNama;
    @FXML
    private TableColumn<Produk, String> colKategori;
    @FXML
    private TableColumn<Produk, Number> colStok;
    @FXML
    private TableColumn<Produk, String> colBahan;
    @FXML
    private TableColumn<Produk, String> colEstimasi;
    @FXML
    private TableColumn<Produk, String> colHarga;
    @FXML
    private TableColumn<Produk, String> colStatus;
    @FXML
    private TextField cariField;

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        FotoUtil.kolomFoto(colFoto, Produk::getPathFoto, Produk::getNamaProduk);

        colId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()));
        colNama.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNamaProduk()));
        colKategori.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getKategori()));
        colStok.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getStok()));
        colBahan.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBahan()));
        colEstimasi.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().statusKetersediaan()));
        colHarga.setCellValueFactory(c -> new SimpleStringProperty(Format.rupiah(c.getValue().getHarga())));

        colStatus.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().bisaDibuat(gudang) ? "Bisa dibuat" : "Bahan habis"));

        FilteredList<Produk> tersaring = new FilteredList<>(data, p -> true);

        cariField.textProperty().addListener((obs, lama, baru) -> {
            String kata = baru == null ? "" : baru.toLowerCase().trim();
            tersaring.setPredicate(produk -> kata.isEmpty()
                    || produk.getNamaProduk().toLowerCase().contains(kata)
                    || produk.getKategori().toLowerCase().contains(kata));
        });
        tabel.setItems(tersaring);

        muatData();
    }

    private void muatData() {
        gudang = repoBahan.muatSemua();
        data.setAll(repo.muatSemua());

        tabel.refresh();
    }

    @FXML
    private void tambahProduk() {
        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/ProdukForm.fxml"));
            Parent akar = loader.load();
            ProdukFormController form = loader.getController();
            form.siapkanTambah();
            bukaModal(akar, "Tambah Produk");

            muatData();
        } catch (IOException e) {
            Dialog.galat("Gagal membuka form: " + e.getMessage());
        }
    }

    @FXML
    private void editProduk() {
        Produk terpilih = tabel.getSelectionModel().getSelectedItem();

        if (terpilih == null) {
            Dialog.peringatan("Silakan pilih produk yang ingin diedit terlebih dahulu.");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/ProdukForm.fxml"));
            Parent akar = loader.load();
            ProdukFormController form = loader.getController();
            form.siapkanEdit(terpilih);
            bukaModal(akar, "Edit Produk");

            muatData();
        } catch (IOException e) {
            Dialog.galat("Gagal membuka form: " + e.getMessage());
        }
    }

    @FXML
    private void hapusProduk() {
        Produk terpilih = tabel.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            Dialog.peringatan("Silakan pilih produk yang ingin dihapus terlebih dahulu.");
            return;
        }

        boolean setuju = Dialog.konfirmasi(
                "Hapus produk \"" + terpilih.getNamaProduk() + "\" (ID " + terpilih.getId() + ")?");
        if (setuju) {
            repo.hapus(terpilih.getId());
            muatData();
            Dialog.info("Produk berhasil dihapus.");
        }
    }

    @FXML
    private void rincianProduk() {
        Produk p = tabel.getSelectionModel().getSelectedItem();
        if (p == null) {
            Dialog.peringatan("Silakan pilih produk yang ingin dilihat rinciannya.");
            return;
        }
        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/ProdukDetailView.fxml"));
            Parent akar = loader.load();
            ProdukDetailController detail = loader.getController();
            detail.tampilkan(p, gudang);
            Stage panggung = new Stage();
            panggung.setTitle("Rincian Produk #" + p.getId());

            panggung.initModality(Modality.APPLICATION_MODAL);
            panggung.setScene(new Scene(akar));
            panggung.showAndWait();
        } catch (IOException e) {
            Dialog.galat("Gagal membuka rincian produk: " + e.getMessage());
        }
    }

    private void bukaModal(Parent akar, String judul) {
        Stage panggung = new Stage();
        panggung.setTitle(judul);
        panggung.initModality(Modality.APPLICATION_MODAL);
        panggung.setScene(new Scene(akar));
        panggung.showAndWait();
    }
}
