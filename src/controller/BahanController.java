package controller;

import java.io.IOException;
import java.net.URL;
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
import model.Repositori;
import model.RepositoriXml;

public class BahanController implements Initializable {

    private final RepositoriXml<BahanBaku> repo = Repositori.bahan();

    private final ObservableList<BahanBaku> data = FXCollections.observableArrayList();

    @FXML
    private TableView<BahanBaku> tabel;
    @FXML
    private TableColumn<BahanBaku, BahanBaku> colFoto;
    @FXML
    private TableColumn<BahanBaku, Number> colId;
    @FXML
    private TableColumn<BahanBaku, String> colJenis;
    @FXML
    private TableColumn<BahanBaku, Number> colJumlah;
    @FXML
    private TableColumn<BahanBaku, String> colSatuan;
    @FXML
    private TableColumn<BahanBaku, String> colStatus;
    @FXML
    private TextField cariField;

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        FotoUtil.kolomFoto(colFoto, BahanBaku::getPathFoto, BahanBaku::getJenisBahan);

        colId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()));
        colJenis.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getJenisBahan()));
        colJumlah.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getJumlahTersisa()));
        colSatuan.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSatuan()));

        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatusStok().getLabel()));

        FilteredList<BahanBaku> tersaring = new FilteredList<>(data, b -> true);

        cariField.textProperty().addListener((obs, lama, baru) -> {
            String kata = baru == null ? "" : baru.toLowerCase().trim();
            tersaring.setPredicate(bahan -> kata.isEmpty()
                    || bahan.getJenisBahan().toLowerCase().contains(kata));
        });

        tabel.setItems(tersaring);

        muatData();
    }

    private void muatData() {
        data.setAll(repo.muatSemua());
    }

    @FXML
    private void tambahBahan() {
        bukaForm(null, "Tambah Bahan Baku");
    }

    @FXML
    private void editBahan() {

        BahanBaku terpilih = tabel.getSelectionModel().getSelectedItem();

        if (terpilih == null) {
            Dialog.peringatan("Silakan pilih bahan yang ingin diedit terlebih dahulu.");
            return;
        }

        bukaForm(terpilih, "Edit Bahan Baku");
    }

    @FXML
    private void hapusBahan() {
        BahanBaku terpilih = tabel.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            Dialog.peringatan("Silakan pilih bahan yang ingin dihapus terlebih dahulu.");
            return;
        }

        if (Dialog.konfirmasi("Hapus bahan \"" + terpilih.getJenisBahan() + "\"?")) {

            repo.hapus(terpilih.getId());

            muatData();
            Dialog.info("Bahan baku berhasil dihapus.");
        }
    }

    private void bukaForm(BahanBaku bahan, String judul) {

        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/BahanForm.fxml"));

            Parent akar = loader.load();

            BahanFormController form = loader.getController();

            if (bahan == null) {
                form.siapkanTambah();
            } else {
                form.siapkanEdit(bahan);
            }

            Stage panggung = new Stage();
            panggung.setTitle(judul);

            panggung.initModality(Modality.APPLICATION_MODAL);

            panggung.setScene(new Scene(akar));

            panggung.showAndWait();

            muatData();
        } catch (IOException e) {
            Dialog.galat("Gagal membuka form: " + e.getMessage());
        }
    }
}
