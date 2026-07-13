package controller;

import java.net.URL;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.ResourceBundle;
import java.util.Set;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.ItemKeranjang;
import model.JenisPesanan;
import model.Produk;
import model.Repositori;
import model.Sesi;

public class KatalogController implements Initializable {

    @FXML private TextField tfCari;
    @FXML private ComboBox<String> cbKategori;
    @FXML private FlowPane kotakKartu;
    @FXML private Label lblRingkas;

    private static final String SEMUA = "Semua Kategori";

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        List<String> kategori = new ArrayList<>();
        kategori.add(SEMUA);

        Set<String> unik = new LinkedHashSet<>();
        for (Produk p : Repositori.produk().muatSemua()) {
            if (p.getKategori() != null && !p.getKategori().trim().isEmpty()) {
                unik.add(p.getKategori().trim());
            }
        }
        kategori.addAll(unik);

        cbKategori.setItems(FXCollections.observableArrayList(kategori));
        cbKategori.setValue(SEMUA);

        cbKategori.valueProperty().addListener((obs, lama, baru) -> bangunKartu());
        tfCari.textProperty().addListener((obs, lama, baru) -> bangunKartu());

        bangunKartu();
    }

    private void bangunKartu() {

        kotakKartu.getChildren().clear();
        String kata = tfCari.getText() == null ? "" : tfCari.getText().trim().toLowerCase();
        String kategori = cbKategori.getValue() == null ? SEMUA : cbKategori.getValue();

        int tampil = 0;
        List<Produk> semua = Repositori.produk().muatSemua();

        for (Produk p : semua) {
            if (!cocokKategori(p, kategori) || !cocokKata(p, kata)) {
                continue;
            }
            kotakKartu.getChildren().add(buatKartu(p));
            tampil++;
        }

        if (tampil == 0) {

            Label kosong = new Label("Tidak ada produk yang cocok dengan pencarian ini.");
            kosong.getStyleClass().add("sub-halaman");
            kotakKartu.getChildren().add(kosong);
        }

        if (lblRingkas != null) {
            lblRingkas.setText(tampil + " produk ditampilkan.");
        }
    }

    private boolean cocokKategori(Produk p, String kategori) {
        if (SEMUA.equals(kategori)) {
            return true;
        }
        return p.getKategori() != null && p.getKategori().trim().equalsIgnoreCase(kategori);
    }

    private boolean cocokKata(Produk p, String kata) {

        if (kata.isEmpty()) {
            return true;
        }
        String nama = p.getNamaProduk() == null ? "" : p.getNamaProduk().toLowerCase();
        String kat = p.getKategori() == null ? "" : p.getKategori().toLowerCase();
        return nama.contains(kata) || kat.contains(kata);
    }

    private VBox buatKartu(Produk p) {

        VBox kartu = new VBox(8);
        kartu.getStyleClass().add("kartu-produk");
        kartu.setPrefWidth(200);
        kartu.setMaxWidth(200);

        kartu.getChildren().add(FotoUtil.bingkai(p.getPathFoto(), p.getNamaProduk(), 180, 135));

        Label nama = new Label(p.getNamaProduk());
        nama.getStyleClass().add("kartu-nama");
        nama.setWrapText(true);

        Label kategori = new Label(p.getKategori() == null ? "-" : p.getKategori());
        kategori.getStyleClass().add("kartu-kategori");

        Label harga = new Label(Format.rupiah(p.getHarga()));
        harga.getStyleClass().add("kartu-harga");

        Label badge = new Label(p.stokHabis()
                ? "Stok habis"
                : "Tersedia • stok " + p.getStok());
        badge.getStyleClass().add(p.stokHabis() ? "badge-habis" : "badge-tersedia");

        kartu.getChildren().addAll(nama, kategori, harga, badge);

        if (p.stokHabis()) {

            Button serupa = new Button("Cari yang Serupa");
            serupa.getStyleClass().add("tombol-utama");
            serupa.setMaxWidth(Double.MAX_VALUE);
            serupa.setOnAction(e -> tampilkanRekomendasi(p));
            kartu.getChildren().add(serupa);
        } else {

            TextField tfJumlah = new TextField("1");
            tfJumlah.setPrefWidth(50);
            Button tambah = new Button("+ Keranjang");
            tambah.getStyleClass().add("tombol-utama");
            tambah.setOnAction(e -> tambah(p, tfJumlah.getText()));

            HBox aksi = new HBox(6);
            aksi.setAlignment(Pos.CENTER_LEFT);
            aksi.getChildren().addAll(new Label("Jml"), tfJumlah, tambah);
            kartu.getChildren().add(aksi);
        }

        Button kustomisasi = new Button("Kustomisasi");
        kustomisasi.getStyleClass().add("tombol-kedua");
        kustomisasi.setMaxWidth(Double.MAX_VALUE);
        kustomisasi.setOnAction(e -> bukaDialogKustomisasi(p));
        kartu.getChildren().add(kustomisasi);

        return kartu;
    }

    private void tambah(Produk p, String jumlahTeks) {
        int jumlah;
        try {

            jumlah = Integer.parseInt(jumlahTeks.trim());
        } catch (NumberFormatException e) {
            Dialog.peringatan("Jumlah harus bilangan bulat, mis. 2.");
            return;
        }

        if (jumlah <= 0) {
            Dialog.peringatan("Jumlah minimal 1.");
            return;
        }

        if (jumlah > p.getStok()) {
            Dialog.peringatan("Stok \"" + p.getNamaProduk() + "\" tinggal " + p.getStok()
                    + ", tidak cukup untuk " + jumlah + ".");
            return;
        }

        Sesi.keranjang().tambah(new ItemKeranjang(p, jumlah, JenisPesanan.REGULER, "", p.getHarga()));
        Dialog.info(jumlah + "x " + p.getNamaProduk() + " ditambahkan ke keranjang.");
    }

    private void tampilkanRekomendasi(Produk target) {

        List<Produk> rekomendasi = Produk.rekomendasi(target, Repositori.produk().muatSemua());

        VBox isi = new VBox(12);
        isi.getStyleClass().add("konten");

        Label judul = new Label("\"" + target.getNamaProduk() + "\" sedang tidak tersedia");
        judul.getStyleClass().add("judul-halaman");
        judul.setWrapText(true);

        Label sub = new Label(rekomendasi.isEmpty()
                ? "Maaf, untuk saat ini belum ada produk pengganti yang tersedia."
                : "Berikut produk serupa yang stoknya masih ada dan bisa Anda pilih:");
        sub.getStyleClass().add("sub-halaman");
        sub.setWrapText(true);

        isi.getChildren().addAll(judul, sub);

        FlowPane fp = new FlowPane(14, 14);
        for (Produk r : rekomendasi) {
            fp.getChildren().add(buatKartu(r));
        }
        isi.getChildren().add(fp);

        ScrollPane scroll = new ScrollPane(isi);
        scroll.setFitToWidth(true);

        Stage panggung = new Stage();
        panggung.initModality(Modality.APPLICATION_MODAL);
        panggung.setTitle("Rekomendasi Produk Serupa");
        Scene scenePopup = new Scene(scroll, 660, 540);
        scenePopup.getStylesheets().add(getClass().getResource("/view/warna.css").toExternalForm());
        panggung.setScene(scenePopup);
        panggung.showAndWait();
    }

    private void bukaDialogKustomisasi(Produk p) {
        VBox isi = new VBox(14);
        isi.getStyleClass().add("konten");

        Label judul = new Label("Kustomisasi \"" + p.getNamaProduk() + "\"");
        judul.getStyleClass().add("judul-halaman");
        judul.setWrapText(true);

        TextField tfJumlah = new TextField("1");
        tfJumlah.setMaxWidth(Double.MAX_VALUE);

        ComboBox<JenisPesanan> cbJenis = new ComboBox<>(FXCollections.observableArrayList(JenisPesanan.values()));
        cbJenis.setValue(JenisPesanan.REGULER);
        cbJenis.setMaxWidth(Double.MAX_VALUE);

        TextField tfHargaKustom = new TextField();
        tfHargaKustom.setPromptText("opsional, mis. 90000");
        tfHargaKustom.setDisable(true);
        tfHargaKustom.setMaxWidth(Double.MAX_VALUE);

        TextArea taCatatan = new TextArea();
        taCatatan.setPromptText("mis. warna biru dongker, ukuran 30cm, tulisan nama \"Sari\"");
        taCatatan.setPrefRowCount(3);
        taCatatan.setWrapText(true);
        taCatatan.setDisable(true);

        cbJenis.valueProperty().addListener((obs, lama, baru) -> {
            boolean kustom = baru == JenisPesanan.KUSTOM;
            tfHargaKustom.setDisable(!kustom);
            taCatatan.setDisable(!kustom);
        });

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        ColumnConstraints kolomLabel = new ColumnConstraints(110);
        ColumnConstraints kolomIsian = new ColumnConstraints();
        kolomIsian.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(kolomLabel, kolomIsian);

        grid.addRow(0, new Label("Jumlah"), tfJumlah);
        grid.addRow(1, new Label("Jenis"), cbJenis);
        grid.addRow(2, new Label("Harga Kustom (Rp)"), tfHargaKustom);

        Label lblCatatan = new Label("Catatan kustom (wajib untuk pesanan kustom):");
        lblCatatan.getStyleClass().add("sub-halaman");
        lblCatatan.setWrapText(true);

        Stage panggung = new Stage();

        Button batal = new Button("Batal");
        batal.getStyleClass().add("tombol-kedua");
        batal.setOnAction(e -> panggung.close());

        Button tambah = new Button("Tambah ke Keranjang");
        tambah.getStyleClass().add("tombol-utama");
        tambah.setOnAction(e -> {
            boolean berhasil = prosesTambahKeKeranjang(p, tfJumlah.getText(), cbJenis.getValue(),
                    taCatatan.getText(), tfHargaKustom.getText());
            if (berhasil) {
                panggung.close();
            }
        });

        HBox aksi = new HBox(10, batal, tambah);
        aksi.setAlignment(Pos.CENTER_RIGHT);

        isi.getChildren().addAll(judul, grid, lblCatatan, taCatatan, aksi);

        panggung.initModality(Modality.APPLICATION_MODAL);
        panggung.setTitle("Kustomisasi Produk");
        Scene scenePopup = new Scene(isi, 420, 460);
        scenePopup.getStylesheets().add(getClass().getResource("/view/warna.css").toExternalForm());
        panggung.setScene(scenePopup);
        panggung.showAndWait();
    }

    private boolean prosesTambahKeKeranjang(Produk p, String jumlahTeks, JenisPesanan jenisDipilih,
                                            String catatanTeks, String hargaKustomTeks) {
        int jumlah;
        try {

            jumlah = Integer.parseInt(jumlahTeks.trim());
        } catch (NumberFormatException e) {
            Dialog.peringatan("Jumlah harus bilangan bulat, mis. 2.");
            return false;
        }
        if (jumlah <= 0) {
            Dialog.peringatan("Jumlah minimal 1.");
            return false;
        }

        JenisPesanan jenis = jenisDipilih == null ? JenisPesanan.REGULER : jenisDipilih;
        double harga = p.getHarga();
        String catatan = "";

        if (jenis == JenisPesanan.REGULER && jumlah > p.getStok()) {
            if (p.stokHabis()) {
                Dialog.peringatan("\"" + p.getNamaProduk() + "\" sedang habis. "
                        + "Gunakan \"Cari yang Serupa\" atau pilih jenis Kustom.");
            } else {
                Dialog.peringatan("Stok \"" + p.getNamaProduk() + "\" tinggal " + p.getStok()
                        + ", tidak cukup untuk " + jumlah + ".");
            }
            return false;
        }

        if (jenis == JenisPesanan.KUSTOM) {
            catatan = catatanTeks == null ? "" : catatanTeks.trim();
            if (catatan.isEmpty()) {
                Dialog.peringatan("Untuk pesanan kustom, mohon tuliskan catatan spesifikasinya.");
                return false;
            }
            String hargaTeks = hargaKustomTeks == null ? "" : hargaKustomTeks.trim();
            if (!hargaTeks.isEmpty()) {
                try {
                    harga = Double.parseDouble(hargaTeks);
                } catch (NumberFormatException e) {
                    Dialog.peringatan("Harga kustom harus angka, mis. 90000.");
                    return false;
                }
            }
        }

        Sesi.keranjang().tambah(new ItemKeranjang(p, jumlah, jenis, catatan, harga));
        Dialog.info(jumlah + "x " + p.getNamaProduk() + " (" + jenis.getLabel()
                + ") ditambahkan ke keranjang.");
        return true;
    }
}
