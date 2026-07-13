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
import model.Produk;
import model.Repositori;
import model.RepositoriXml;

public class ProdukFormController {

    private final RepositoriXml<Produk> repo = Repositori.produk();

    private Produk produkEdit;

    @FXML
    private Label judul;

    private static final String[] KATEGORI_BAWAAN = {
        "Rajutan", "Anyaman", "Makrame", "Bordir", "Sulam", "Aksesoris"
    };

    @FXML
    private TextField tfNama;
    @FXML
    private ComboBox<String> cbKategori;
    @FXML
    private TextField tfBahan;
    @FXML
    private TextField tfUkuran;
    @FXML
    private TextField tfEstimasi;
    @FXML
    private TextField tfHarga;
    @FXML
    private TextField tfStok;
    @FXML
    private TextField tfFoto;
    @FXML
    private StackPane kotakPratinjau;

    @FXML
    private void initialize() {

        cbKategori.setItems(FXCollections.observableArrayList(KATEGORI_BAWAAN));

        tfFoto.textProperty().addListener((obs, lama, baru) -> segarkanPratinjau());
        segarkanPratinjau();
    }

    private void segarkanPratinjau() {

        kotakPratinjau.getChildren().setAll(
                FotoUtil.bingkai(tfFoto.getText(), tfNama.getText(), 90, 68));
    }

    public void siapkanTambah() {
        this.produkEdit = null;
        judul.setText("Tambah Produk");
    }

    public void siapkanEdit(Produk produk) {
        this.produkEdit = produk;
        judul.setText("Edit Produk");
        tfNama.setText(produk.getNamaProduk());
        cbKategori.setValue(produk.getKategori());
        tfBahan.setText(produk.getBahan());
        tfUkuran.setText(produk.getUkuran());
        tfEstimasi.setText(produk.getEstimasiWaktu());

        tfHarga.setText(String.valueOf(produk.getHarga()));
        tfStok.setText(String.valueOf(produk.getStok()));
        tfFoto.setText(produk.getPathFoto());
        segarkanPratinjau();
    }

    @FXML
    private void simpan() {
        String nama = tfNama.getText().trim();
        String kategori = cbKategori.getValue() == null ? "" : cbKategori.getValue().trim();

        if (nama.isEmpty()) {
            Dialog.peringatan("Nama produk wajib diisi.");
            return;
        }

        double harga;
        int stok;

        try {

            harga = Double.parseDouble(tfHarga.getText().trim());
        } catch (NumberFormatException e) {
            Dialog.peringatan("Harga harus berupa angka, misalnya 75000.");
            return;
        }
        try {

            stok = Integer.parseInt(tfStok.getText().trim());
        } catch (NumberFormatException e) {
            Dialog.peringatan("Stok harus berupa bilangan bulat, misalnya 12.");
            return;
        }

        if (harga < 0) {
            Dialog.peringatan("Harga tidak boleh negatif.");
            return;
        }

        if (stok < 0) {
            Dialog.peringatan("Stok tidak boleh negatif.");
            return;
        }

        if (produkEdit == null) {
            Produk baru = new Produk(
                    repo.idAcak8Digit(), nama, kategori,
                    tfBahan.getText().trim(), tfUkuran.getText().trim(),
                    tfEstimasi.getText().trim(), harga, stok, tfFoto.getText().trim());
            repo.tambah(baru);
            Dialog.info("Produk baru berhasil disimpan.");
        } else {

            produkEdit.setNamaProduk(nama);
            produkEdit.setKategori(kategori);
            produkEdit.setBahan(tfBahan.getText().trim());
            produkEdit.setUkuran(tfUkuran.getText().trim());
            produkEdit.setEstimasiWaktu(tfEstimasi.getText().trim());
            produkEdit.setHarga(harga);
            produkEdit.setStok(stok);
            produkEdit.setPathFoto(tfFoto.getText().trim());
            repo.perbarui(produkEdit);
            Dialog.info("Perubahan produk berhasil disimpan.");
        }

        tutup();
    }

    @FXML
    private void pilihFoto() {
        FileChooser pemilih = new FileChooser();
        pemilih.setTitle("Pilih Foto Produk");

        pemilih.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Gambar", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"));
        File dipilih = pemilih.showOpenDialog(tfFoto.getScene().getWindow());

        if (dipilih == null) {
            return;
        }
        try {

            File folder = new File("aset/produk");
            if (!folder.exists()) {
                folder.mkdirs();
            }

            String namaFile = System.currentTimeMillis() + "_" + dipilih.getName();
            Path tujuan = new File(folder, namaFile).toPath();

            Files.copy(dipilih.toPath(), tujuan, StandardCopyOption.REPLACE_EXISTING);

            tfFoto.setText("aset/produk/" + namaFile);
        } catch (Exception e) {
            Dialog.galat("Gagal menyalin file foto: " + e.getMessage());
        }
    }

    @FXML
    private void batal() {
        tutup();
    }

    private void tutup() {
        Stage panggung = (Stage) tfNama.getScene().getWindow();
        panggung.close();
    }
}
