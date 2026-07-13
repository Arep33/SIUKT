package controller;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.BahanBaku;
import model.Repositori;
import model.RepositoriXml;

public class BahanFormController {

    private final RepositoriXml<BahanBaku> repo = Repositori.bahan();

    private BahanBaku bahanEdit;

    private static final String[] SATUAN_BAWAAN = {
        "pcs", "gulung", "meter", "kg", "gram", "liter", "ikat", "lembar", "pack"
    };

    @FXML
    private Label judul;
    @FXML
    private TextField tfJenis;
    @FXML
    private TextField tfJumlah;
    @FXML
    private ComboBox<String> cbSatuan;
    @FXML
    private TextField tfFoto;
    @FXML
    private StackPane kotakPratinjau;

    @FXML
    private void initialize() {

        cbSatuan.setItems(FXCollections.observableArrayList(SATUAN_BAWAAN));

        tfFoto.textProperty().addListener((obs, lama, baru) -> segarkanPratinjau());
        segarkanPratinjau();
    }

    private void segarkanPratinjau() {
        kotakPratinjau.getChildren().setAll(
                FotoUtil.bingkai(tfFoto.getText(), tfJenis.getText(), 90, 68));
    }

    public void siapkanTambah() {
        this.bahanEdit = null;
        judul.setText("Tambah Bahan Baku");
    }

    public void siapkanEdit(BahanBaku bahan) {
        this.bahanEdit = bahan;
        judul.setText("Edit Bahan Baku");
        tfJenis.setText(bahan.getJenisBahan());
        tfJumlah.setText(String.valueOf(bahan.getJumlahTersisa()));
        cbSatuan.setValue(bahan.getSatuan());
        tfFoto.setText(bahan.getPathFoto());
        segarkanPratinjau();
    }

    @FXML
    private void simpan() {
        String jenis = tfJenis.getText().trim();
        String satuan = cbSatuan.getValue() == null ? "" : cbSatuan.getValue().trim();

        if (jenis.isEmpty()) {
            Dialog.peringatan("Jenis bahan wajib diisi.");
            return;
        }

        int jumlah;
        try {

            jumlah = Integer.parseInt(tfJumlah.getText().trim());
        } catch (NumberFormatException e) {
            Dialog.peringatan("Jumlah harus berupa bilangan bulat.");
            return;
        }

        if (jumlah < 0) {
            Dialog.peringatan("Jumlah tidak boleh negatif.");
            return;
        }

        if (bahanEdit == null) {
            BahanBaku baru = new BahanBaku(
                    repo.idAcak8Digit(), jenis, jumlah, satuan, tfFoto.getText().trim());
            repo.tambah(baru);
            Dialog.info("Bahan baku baru berhasil disimpan.");
        } else {

            bahanEdit.setJenisBahan(jenis);
            bahanEdit.setJumlahTersisa(jumlah);
            bahanEdit.setSatuan(satuan);
            bahanEdit.setPathFoto(tfFoto.getText().trim());
            repo.perbarui(bahanEdit);
            Dialog.info("Perubahan bahan baku berhasil disimpan.");
        }

        tutup();
    }

    @FXML
    private void pilihFoto() {
        FileChooser pemilih = new FileChooser();
        pemilih.setTitle("Pilih Foto Bahan Baku");
        pemilih.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Gambar", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"));
        File dipilih = pemilih.showOpenDialog(tfFoto.getScene().getWindow());
        if (dipilih == null) {
            return;
        }
        try {
            File folder = new File("aset/bahan");
            if (!folder.exists()) {
                folder.mkdirs();
            }
            String namaFile = System.currentTimeMillis() + "_" + dipilih.getName();
            Path tujuan = new File(folder, namaFile).toPath();
            Files.copy(dipilih.toPath(), tujuan, StandardCopyOption.REPLACE_EXISTING);

            tfFoto.setText("aset/bahan/" + namaFile);
        } catch (Exception e) {
            Dialog.galat("Gagal menyalin file foto: " + e.getMessage());
        }
    }

    @FXML
    private void batal() {
        tutup();
    }

    private void tutup() {
        Stage panggung = (Stage) tfJenis.getScene().getWindow();
        panggung.close();
    }
}
