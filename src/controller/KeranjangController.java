package controller;

import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import model.ItemKeranjang;
import model.LayananStok;
import model.Pesanan;
import model.Repositori;
import model.RepositoriXml;
import model.Sesi;
import model.StatusPesanan;

public class KeranjangController implements Initializable {

    private final RepositoriXml<Pesanan> repo = Repositori.pesanan();

    private final ObservableList<ItemKeranjang> data = FXCollections.observableArrayList();

    @FXML
    private TableView<ItemKeranjang> tabel;

    @FXML
    private TableColumn<ItemKeranjang, String> colNama;

    @FXML
    private TableColumn<ItemKeranjang, String> colJenis;

    @FXML
    private TableColumn<ItemKeranjang, Number> colJumlah;

    @FXML
    private TableColumn<ItemKeranjang, String> colHarga;

    @FXML
    private TableColumn<ItemKeranjang, String> colSubtotal;

    @FXML
    private TableColumn<ItemKeranjang, String> colCatatan;

    @FXML
    private Label lblTotal;

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        colNama.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNamaProduk()));
        colJenis.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getJenis().getLabel()));
        colJumlah.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getJumlah()));
        colHarga.setCellValueFactory(c -> new SimpleStringProperty(Format.rupiah(c.getValue().getHargaSatuan())));
        colSubtotal.setCellValueFactory(c -> new SimpleStringProperty(Format.rupiah(c.getValue().getSubtotal())));
        colCatatan.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCatatanKustom()));

        tabel.setItems(data);
        segarkan();
    }

    private void segarkan() {
        data.setAll(Sesi.keranjang().daftarItem());
        lblTotal.setText("Total: " + Format.rupiah(Sesi.keranjang().total()));
    }

    private ItemKeranjang terpilih() {
        ItemKeranjang item = tabel.getSelectionModel().getSelectedItem();
        if (item == null) {
            Dialog.peringatan("Pilih dulu item di keranjang yang ingin diubah.");
        }
        return item;
    }

    @FXML
    private void tambahJumlah() {
        ItemKeranjang item = terpilih();
        if (item == null) {
            return;
        }
        item.setJumlah(item.getJumlah() + 1);
        segarkanPertahankanPilihan(item);
    }

    @FXML
    private void kurangiJumlah() {
        ItemKeranjang item = terpilih();
        if (item == null) {
            return;
        }
        if (item.getJumlah() <= 1) {

            if (Dialog.konfirmasi("Jumlah sudah 1. Hapus \"" + item.getNamaProduk()
                    + "\" dari keranjang?")) {
                Sesi.keranjang().hapus(item);
                segarkan();
            }
            return;
        }
        item.setJumlah(item.getJumlah() - 1);
        segarkanPertahankanPilihan(item);
    }

    @FXML
    private void hapusItem() {
        ItemKeranjang item = terpilih();
        if (item == null) {
            return;
        }
        Sesi.keranjang().hapus(item);
        segarkan();
    }

    private void segarkanPertahankanPilihan(ItemKeranjang item) {
        segarkan();
        tabel.getSelectionModel().select(item);
        tabel.refresh();
    }

    @FXML
    private void kosongkan() {

        if (Sesi.keranjang().kosong()) {
            return;
        }
        if (Dialog.konfirmasi("Kosongkan seluruh keranjang?")) {
            Sesi.keranjang().kosongkan();
            segarkan();
        }
    }

    @FXML
    private void buatPesanan() {

        if (Sesi.keranjang().kosong()) {
            Dialog.peringatan("Keranjang masih kosong.");
            return;
        }

        List<ItemKeranjang> isi = Sesi.keranjang().daftarItem();

        String kurang = LayananStok.periksaKetersediaan(isi);
        if (!kurang.isEmpty()) {
            Dialog.peringatan("Pesanan belum bisa dibuat karena stok berikut tidak mencukupi:\n\n"
                    + kurang + "\n\nKurangi jumlah di keranjang atau pilih produk lain dulu.");
            return;
        }

        String pelanggan = Sesi.namaPelangganAktif();
        String username = Sesi.usernameAktif();

        String tanggal = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

        String kodeGrup = "TRX" + System.currentTimeMillis();

        if (!Dialog.konfirmasi("Buat pesanan untuk " + Sesi.keranjang().jumlahItem()
                + " item senilai " + Format.rupiah(Sesi.keranjang().total()))) {
            return;
        }

        for (ItemKeranjang item : isi) {
            Pesanan pesanan = new Pesanan(repo.idAcak8Digit(), pelanggan,
                    item.getNamaProduk(), item.getJumlah(), item.getHargaSatuan(),
                    "", tanggal, StatusPesanan.MENUNGGU_KONFIRMASI);
            pesanan.setUsernamePelanggan(username);
            pesanan.setJenis(item.getJenis());
            pesanan.setCatatanKustom(item.getCatatanKustom());
            pesanan.setKodeGrup(kodeGrup);
            repo.tambah(pesanan);
        }

        LayananStok.kurangiUntukKeranjang(isi);

        Sesi.keranjang().kosongkan();
        segarkan();
        Dialog.info("Pesanan berhasil dibuat");
    }
}
