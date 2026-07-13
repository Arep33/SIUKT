package controller;

import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.GrupPesanan;
import model.Pesanan;
import model.Produk;
import model.Repositori;
import model.RepositoriXml;
import model.StatusBayar;

public class VerifikasiController implements Initializable {

    private final RepositoriXml<Pesanan> repo = Repositori.pesanan();

    private final RepositoriXml<Produk> repoProduk = Repositori.produk();

    private final ObservableList<GrupPesanan> data = FXCollections.observableArrayList();

    private final ObservableList<Pesanan> item = FXCollections.observableArrayList();

    private List<Produk> produkCache = new ArrayList<>();

    @FXML private TableView<GrupPesanan> tabel;

    @FXML private TableColumn<GrupPesanan, String> colTanggal;
    @FXML private TableColumn<GrupPesanan, String> colPelanggan;
    @FXML private TableColumn<GrupPesanan, String> colProduk;
    @FXML private TableColumn<GrupPesanan, String> colTotal;
    @FXML private TableColumn<GrupPesanan, String> colBayar;

    @FXML private Label lblGrup;

    @FXML private TableView<Pesanan> tabelItem;

    @FXML private TableColumn<Pesanan, Pesanan> colItemFoto;
    @FXML private TableColumn<Pesanan, String> colItemProduk;
    @FXML private TableColumn<Pesanan, Number> colItemJumlah;
    @FXML private TableColumn<Pesanan, String> colItemSubtotal;

    @FXML private Button btnBukti;
    @FXML private Button btnVerifikasi;
    @FXML private Button btnTolak;

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        colTanggal.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTanggalPesan()));
        colPelanggan.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNamaPelanggan()));
        colProduk.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().ringkasProduk()));
        colTotal.setCellValueFactory(c -> new SimpleStringProperty(Format.rupiah(c.getValue().totalHarga())));
        colBayar.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMetodePembayaran()));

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

        data.clear();

        produkCache = repoProduk.muatSemua();

        for (GrupPesanan g : GrupPesanan.dari(repo.muatSemua())) {

            if (g.statusBayar() == StatusBayar.MENUNGGU_VERIFIKASI) {
                data.add(g);
            }
        }
    }

    private String fotoPesanan(Pesanan p) {

        Produk pr = Produk.cariByNama(p.getNamaProduk(), produkCache);

        return pr == null ? "" : pr.getPathFoto();
    }

    private GrupPesanan terpilih() {

        GrupPesanan g = tabel.getSelectionModel().getSelectedItem();

        if (g == null) {

            Dialog.peringatan("Silakan pilih pesanan yang ingin diproses terlebih dahulu.");
        }

        return g;
    }

    private void tampilkanDetail(GrupPesanan g) {

        boolean ada = g != null;

        btnBukti.setDisable(!ada);
        btnVerifikasi.setDisable(!ada);
        btnTolak.setDisable(!ada);

        if (!ada) {

            lblGrup.setText("Belum ada pesanan dipilih.");
            item.clear();
            return;
        }

        lblGrup.setText("Pelanggan: " + g.getNamaPelanggan()
                + "\nWaktu: " + g.getTanggalPesan()
                + "\nMetode: " + g.getMetodePembayaran()
                + "\nTotal: " + Format.rupiah(g.totalHarga()));

        item.setAll(g.getItem());
    }

    @FXML
    private void lihatBukti() {

        GrupPesanan g = terpilih();
        if (g == null) {
            return;
        }

        Pesanan wakil = g.getItem().get(0);

        VBox kotak = new VBox(10);

        kotak.setPadding(new Insets(18));

        kotak.getChildren().addAll(
                barisJudul("Detail Pembayaran Pesanan"),
                baris("Pelanggan", g.getNamaPelanggan()),

                baris("Alamat", wakil.getAlamat().isEmpty() ? "-" : wakil.getAlamat()),
                baris("Telepon", wakil.getNomorTelepon().isEmpty() ? "-" : wakil.getNomorTelepon()),
                baris("Isi Pesanan", g.ringkasProduk()),
                baris("Total", Format.rupiah(g.totalHarga())),
                baris("Metode", g.getMetodePembayaran()));

        if (wakil.adaBuktiPembayaran()) {

            File f = new File(wakil.getBuktiPembayaran());

            if (f.exists()) {

                ImageView gambar = new ImageView(new Image(f.toURI().toString(), 360, 0, true, true));
                kotak.getChildren().addAll(barisJudul("Bukti Pembayaran"), gambar);
            } else {

                kotak.getChildren().add(baris("Bukti", "File tidak ditemukan: " + wakil.getBuktiPembayaran()));
            }
        } else {

            kotak.getChildren().add(baris("Bukti", "Tidak ada bukti diunggah (mungkin COD/Tunai)."));
        }

        ScrollPane scroll = new ScrollPane(kotak);
        scroll.setFitToWidth(true);

        Stage panggung = new Stage();

        panggung.initModality(Modality.APPLICATION_MODAL);
        panggung.setTitle("Bukti & Detail Pembayaran");

        panggung.setScene(new Scene(scroll, 440, 560));

        panggung.showAndWait();
    }

    private Label barisJudul(String teks) {
        Label l = new Label(teks);

        l.getStyleClass().add("kartu-judul");
        return l;
    }

    private Label baris(String label, String nilai) {

        Label l = new Label(label + ": " + nilai);

        l.setWrapText(true);
        return l;
    }

    @FXML
    private void verifikasi() {
        GrupPesanan g = terpilih();
        if (g == null) {
            return;
        }

        if (!Dialog.konfirmasi("Verifikasi (terima) pembayaran pesanan atas nama "
                + g.getNamaPelanggan() + " senilai " + Format.rupiah(g.totalHarga())
                + "? Setelah ini pesanan bisa dikonfirmasi dan diproses.")) {
            return;
        }

        for (Pesanan p : g.getItem()) {

            p.setStatusBayar(StatusBayar.TERVERIFIKASI);

            repo.perbarui(p);
        }

        muatData();

        tampilkanDetail(null);

        Dialog.info("Pembayaran diverifikasi. Pesanan siap dikonfirmasi/diproses.");
    }

    @FXML
    private void tolak() {
        GrupPesanan g = terpilih();
        if (g == null) {
            return;
        }

        if (!Dialog.konfirmasi("Tolak pembayaran pesanan atas nama " + g.getNamaPelanggan()
                + "? Pelanggan harus membayar ulang dan mengunggah bukti yang benar.")) {
            return;
        }

        for (Pesanan p : g.getItem()) {

            p.setStatusBayar(StatusBayar.DITOLAK);
            repo.perbarui(p);
        }
        muatData();
        tampilkanDetail(null);
        Dialog.info("Pembayaran ditolak. Pelanggan akan diminta membayar ulang.");
    }

    @FXML
    private void muatUlang() {
        muatData();
        tampilkanDetail(null);
    }
}
