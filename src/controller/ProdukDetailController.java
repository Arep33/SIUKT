package controller;

import java.util.List;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import model.BahanBaku;
import model.Produk;

public class ProdukDetailController {

    @FXML
    private StackPane kotakFoto;

    @FXML
    private Label lblId;
    @FXML
    private Label lblNama;
    @FXML
    private Label lblKategori;
    @FXML
    private Label lblUkuran;
    @FXML
    private Label lblHarga;
    @FXML
    private Label lblStok;
    @FXML
    private Label lblBahan;
    @FXML
    private Label lblStatusProduksi;
    @FXML
    private Label lblEstimasi;

    public void tampilkan(Produk p, List<BahanBaku> gudang) {
        kotakFoto.getChildren().setAll(FotoUtil.bingkai(p.getPathFoto(), p.getNamaProduk(), 160, 120));
        lblId.setText("#" + p.getId());
        lblNama.setText(strip(p.getNamaProduk()));
        lblKategori.setText(strip(p.getKategori()));
        lblUkuran.setText(strip(p.getUkuran()));
        lblHarga.setText(Format.rupiah(p.getHarga()));

        lblStok.setText(p.getStok() + (p.stokHabis() ? "  (habis)" : "  (tersedia)"));

        lblBahan.setText(ringkasBahan(p, gudang));

        boolean bisa = p.bisaDibuat(gudang);
        lblStatusProduksi.setText(bisa ? "Bisa dibuat" : "Tidak bisa dibuat (ada bahan habis)");

        if (!p.stokHabis()) {
            lblEstimasi.setText("Tersedia");
        } else if (bisa) {

            lblEstimasi.setText(p.statusKetersediaan());
        } else {

            lblEstimasi.setText("Tidak tersedia (bahan baku habis, belum bisa dijanjikan)");
        }
    }

    private String ringkasBahan(Produk produk, List<BahanBaku> gudang) {
        List<String> perlu = produk.getDaftarBahan();

        if (perlu.isEmpty()) {
            return "(tidak dicatat)";
        }
        StringBuilder sb = new StringBuilder();
        for (String nama : perlu) {
            BahanBaku b = Produk.cariBahan(nama, gudang);
            String ket;
            if (b == null) {

                ket = "tidak dikenal di gudang";
            } else if (b.tersedia()) {
                ket = "tersedia (" + b.getJumlahTersisa() + " " + b.getSatuan() + ")";
            } else {
                ket = "HABIS";
            }

            if (sb.length() > 0) {
                sb.append("\n");
            }
            sb.append("• ").append(nama).append(" — ").append(ket);
        }
        return sb.toString();
    }

    private String strip(String teks) {
        return (teks == null || teks.trim().isEmpty()) ? "-" : teks;
    }

    @FXML
    private void tutup() {
        Stage panggung = (Stage) lblId.getScene().getWindow();
        panggung.close();
    }
}
