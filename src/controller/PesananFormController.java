package controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import model.Peran;
import model.Pesanan;
import model.Produk;
import model.Repositori;
import model.Sesi;

public class PesananFormController {

    @FXML
    private StackPane kotakFoto;

    @FXML
    private Label lblIdCaption;

    @FXML
    private Label lblId;

    @FXML
    private Label lblPelanggan;

    @FXML
    private Label lblProduk;

    @FXML
    private Label lblJenis;

    @FXML
    private Label lblCatatan;

    @FXML
    private Label lblJumlah;

    @FXML
    private Label lblHarga;

    @FXML
    private Label lblTotal;

    @FXML
    private Label lblBayar;

    @FXML
    private Label lblStatusBayar;

    @FXML
    private Label lblTanggal;

    @FXML
    private Label lblStatus;

    @FXML
    private Label lblAlamat;

    @FXML
    private Label lblTelepon;

    @FXML
    private Label lblBukti;

    public void tampilkan(Pesanan p) {

        boolean pelanggan = Sesi.pengguna() != null && Sesi.pengguna().getPeran() == Peran.PELANGGAN;

        Produk pr = Produk.cariByNama(p.getNamaProduk(), Repositori.produk().muatSemua());
        kotakFoto.getChildren().setAll(
                FotoUtil.bingkai(pr == null ? "" : pr.getPathFoto(), p.getNamaProduk(), 140, 105));

        lblIdCaption.setVisible(!pelanggan);
        lblIdCaption.setManaged(!pelanggan);
        lblId.setVisible(!pelanggan);
        lblId.setManaged(!pelanggan);
        lblId.setText("#" + p.getId());
        lblPelanggan.setText(kosongJadiStrip(p.getNamaPelanggan()));
        lblProduk.setText(kosongJadiStrip(p.getNamaProduk()));
        lblJenis.setText(p.getJenis().getLabel());

        lblCatatan.setText(p.isKustom() ? kosongJadiStrip(p.getCatatanKustom()) : "(bukan pesanan kustom)");
        lblJumlah.setText(String.valueOf(p.getJumlah()));
        lblHarga.setText(Format.rupiah(p.getHargaSatuan()));
        lblTotal.setText(Format.rupiah(p.getTotalHarga()));
        lblBayar.setText(kosongJadiStrip(p.getMetodePembayaran()));
        lblStatusBayar.setText(p.getStatusBayar().getLabel());
        lblTanggal.setText(kosongJadiStrip(p.getTanggalPesan()));

        lblStatus.setText(pelanggan ? p.getStatus().labelPelanggan() : p.getStatus().getLabel());
        lblAlamat.setText(kosongJadiStrip(p.getAlamat()));
        lblTelepon.setText(kosongJadiStrip(p.getNomorTelepon()));
        lblBukti.setText(p.adaBuktiPembayaran() ? p.getBuktiPembayaran() : "(tidak ada)");
    }

    private String kosongJadiStrip(String teks) {
        return (teks == null || teks.trim().isEmpty()) ? "-" : teks;
    }

    @FXML
    private void tutup() {
        Stage panggung = (Stage) lblId.getScene().getWindow();
        panggung.close();
    }
}
